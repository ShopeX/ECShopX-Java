package cn.shopex.ecshopx.goods.service.inventoryrule;

import cn.shopex.ecshopx.distribution.domain.Distributor;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.distribution.mapper.DistributorMapper;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleMigrateLog;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverride;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideItem;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleGlobalMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleMigrateLogMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideItemMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 库存规则历史数据迁移（ECX-11192，F-237，路线A 忠实迁移）。
 *
 * <p>按公司执行，幂等（已有成功/部分记录直接返回）：
 *
 * <ol>
 *   <li>全局规则：按公司 INSERT 一条默认行——线上勾选仓库库存、线下勾选门店库存（用户拍板）；
 *   <li>覆盖规则：遍历 {@code distribution_distributor_items}（排除撤店/无效门店），按
 *       （门店， 商品）对的历史语义生成覆盖规则——{@code is_total_store=false}（门店库存）→
 *       线上门店开/仓库关；{@code is_platform_store_buy=true} → 线下仓库开。按（门店， 签名）
 *       聚合成规则，同签名商品挂同一规则；
 *   <li>留痕：{@code inventory_rule_migrate_log} 记录状态/计数/异常明细（AC-002/003）；
 *   <li>幂等：唯一键兜底 + 冲突按「设置重复」跳过不阻断（AC-003）。
 * </ol>
 *
 * <p>排除口径：撤店/无效门店（{@code distributor.is_valid != "true"}）；供应商商品不纳入（F-234）。
 */
@Slf4j
@Service
public class InventoryRuleMigrateService {

	private final InventoryRuleGlobalMapper inventoryRuleGlobalMapper;

	private final InventoryRuleOverrideMapper overrideMapper;

	private final InventoryRuleOverrideItemMapper overrideItemMapper;

	private final InventoryRuleMigrateLogMapper migrateLogMapper;

	private final DistributorMapper distributorMapper;

	private final DistributorItemsMapper distributorItemsMapper;

	public InventoryRuleMigrateService(
			InventoryRuleGlobalMapper inventoryRuleGlobalMapper,
			InventoryRuleOverrideMapper overrideMapper,
			InventoryRuleOverrideItemMapper overrideItemMapper,
			InventoryRuleMigrateLogMapper migrateLogMapper,
			DistributorMapper distributorMapper,
			DistributorItemsMapper distributorItemsMapper) {
		this.inventoryRuleGlobalMapper = inventoryRuleGlobalMapper;
		this.overrideMapper = overrideMapper;
		this.overrideItemMapper = overrideItemMapper;
		this.migrateLogMapper = migrateLogMapper;
		this.distributorMapper = distributorMapper;
		this.distributorItemsMapper = distributorItemsMapper;
	}

	/** 执行单公司迁移（幂等）。返回留痕记录。 */
	@Transactional
	public InventoryRuleMigrateLog migrateCompany(long companyId) {
		int now = (int) (Instant.now().getEpochSecond());
		InventoryRuleMigrateLog existing = migrateLogMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleMigrateLog>()
						.eq(InventoryRuleMigrateLog::getCompanyId, companyId));
		if (existing != null && !"failed".equals(existing.getStatus())) {
			return existing;
		}

		InventoryRuleMigrateLog logRow = existing == null ? new InventoryRuleMigrateLog() : existing;
		logRow.setCompanyId(companyId);
		logRow.setStatus("running");
		logRow.setCreated(logRow.getCreated() == null ? now : logRow.getCreated());
		logRow.setUpdated(now);
		if (existing == null) {
			migrateLogMapper.insert(logRow);
		} else {
			migrateLogMapper.updateById(logRow);
		}

		try {
			Long globalRuleId = ensureGlobalDefault(companyId, now);
			logRow.setGlobalRuleId(globalRuleId);

			MigrateOutcome outcome = migrateOverrides(companyId, now);
			logRow.setOverrideRuleCount(outcome.overrideRuleCount());
			logRow.setPairCount(outcome.pairCount());
			logRow.setSkippedCount(outcome.skippedCount());
			logRow.setErrorDetail(outcome.errorDetail().isEmpty() ? null : outcome.errorDetail());
			logRow.setStatus(outcome.failed() ? "failed" : (outcome.errorDetail().isEmpty() ? "success" : "partial"));
			logRow.setUpdated((int) (Instant.now().getEpochSecond()));
			migrateLogMapper.updateById(logRow);
			return logRow;
		} catch (Exception ex) {
			log.error("[inventory-rule-migrate] companyId={} failed", companyId, ex);
			logRow.setStatus("failed");
			logRow.setErrorDetail(truncate(ex.toString()));
			logRow.setUpdated((int) (Instant.now().getEpochSecond()));
			migrateLogMapper.updateById(logRow);
			return logRow;
		}
	}

	/** 全局默认规则：线上仓库开、线下门店开（用户拍板的迁移默认值）；已有则复用（幂等）。 */
	private Long ensureGlobalDefault(long companyId, int now) {
		InventoryRuleGlobal existing = inventoryRuleGlobalMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleGlobal>()
						.eq(InventoryRuleGlobal::getCompanyId, companyId));
		if (existing != null) {
			return existing.getId();
		}
		InventoryRuleGlobal row = new InventoryRuleGlobal();
		row.setCompanyId(companyId);
		row.setOnlineStoreEnabled(false);
		row.setOnlineWarehouseEnabled(true);
		row.setOnlinePriority(InventoryRuleGlobal.PRIORITY_WAREHOUSE_FIRST);
		row.setOfflineStoreEnabled(true);
		row.setOfflineWarehouseEnabled(false);
		row.setOfflinePriority(InventoryRuleGlobal.PRIORITY_STORE_FIRST);
		row.setConfigVersion(1L);
		row.setCreated(now);
		row.setUpdated(now);
		inventoryRuleGlobalMapper.insert(row);
		return row.getId();
	}

	/** 覆盖规则迁移：按（门店， 签名）聚合生成。 */
	private MigrateOutcome migrateOverrides(long companyId, int now) {
		int overrideCount = 0;
		int pairCount = 0;
		int skipped = 0;
		int pairSkipped = 0;
		List<String> errors = new ArrayList<>();

		// 有效门店白名单（排除撤店/无效）
		Set<Long> validDistributorIds = new LinkedHashSet<>();
		for (Distributor d : distributorMapper.selectList(
				new LambdaQueryWrapper<Distributor>().eq(Distributor::getCompanyId, companyId))) {
			if ("true".equalsIgnoreCase(d.getIsValid())) {
				validDistributorIds.add(d.getDistributorId() == null ? 0L : d.getDistributorId());
			}
		}

		// 按门店聚合历史行
		Map<Long, List<DistributorItems>> byDistributor = new LinkedHashMap<>();
		for (DistributorItems di : distributorItemsMapper.selectList(
				new LambdaQueryWrapper<DistributorItems>().eq(DistributorItems::getCompanyId, companyId))) {
			if (di.getDistributorId() == null || di.getItemId() == null) {
				continue;
			}
			if (!validDistributorIds.contains(di.getDistributorId())) {
				skipped++;
				continue;
			}
			byDistributor.computeIfAbsent(di.getDistributorId(), k -> new ArrayList<>()).add(di);
		}

		for (Map.Entry<Long, List<DistributorItems>> entry : byDistributor.entrySet()) {
			long distributorId = entry.getKey();
			// 签名 → 商品集合：onlineStoreOverride(门店库存历史) / offlineWarehouseOverride(云仓开关历史)
			Map<String, Set<Long>> signatureItems = new LinkedHashMap<>();
			Map<String, String> signatureNames = new LinkedHashMap<>();
			boolean distributorWarehouseOn = false;
			for (DistributorItems di : entry.getValue()) {
				if (di.getIsTotalStore() == null) {
					continue;
				}
				if (!Boolean.TRUE.equals(di.getIsTotalStore())) {
					signatureItems.computeIfAbsent("online_store", k -> new LinkedHashSet<>()).add(di.getItemId());
					signatureNames.putIfAbsent(
							"online_store", "历史门店库存商品(线上门店开/仓库关)");
				}
			}
			// 云仓开关是门店级：任一商品行所在门店开启即整店线下仓库开
			Distributor distributorRow = distributorMapper.selectById(distributorId);
			distributorWarehouseOn = distributorRow != null
					&& Boolean.TRUE.equals(distributorRow.getIsPlatformStoreBuy());

			for (Map.Entry<String, Set<Long>> sig : signatureItems.entrySet()) {
				Set<Long> items = sig.getValue();
				if (items.isEmpty()) {
					continue;
				}
				try {
					pairSkipped += createOverrideRule(
							companyId,
							distributorId,
							items,
							"online_store".equals(sig.getKey()),
							distributorWarehouseOn,
							now);
					overrideCount++;
					pairCount += items.size() - pairSkipped;
				} catch (Exception ex) {
					skipped += items.size();
					errors.add("distributor=" + distributorId + " sig=" + sig.getKey() + ": " + truncate(ex.toString()));
					log.warn("[inventory-rule-migrate] override create failed companyId={} distributorId={}",
							companyId, distributorId, ex);
				}
			}
			// 云仓开关开启但无门店库存商品的门店：仍需为整店商品生成线下仓库开覆盖（所有 item 行）
			if (distributorWarehouseOn) {
				Set<Long> allItems = new LinkedHashSet<>();
				for (DistributorItems di : entry.getValue()) {
					if (di.getItemId() != null) {
						allItems.add(di.getItemId());
					}
				}
				if (!allItems.isEmpty()) {
					try {
						pairSkipped += createOverrideRule(companyId, distributorId, allItems, false, true, now);
						overrideCount++;
						pairCount += allItems.size();
					} catch (Exception ex) {
						skipped += allItems.size();
						errors.add("distributor=" + distributorId + " sig=offline_warehouse: " + truncate(ex.toString()));
						log.warn("[inventory-rule-migrate] offline warehouse override failed companyId={} distributorId={}",
								companyId, distributorId, ex);
					}
				}
			}
		}
		skipped += pairSkipped;
		return new MigrateOutcome(overrideCount, pairCount, skipped, String.join("\n", errors), false);
	}

	/** 创建一条覆盖规则：指定门店 + 商品集合；返回因（门店， 商品）对冲突跳过的数量。 */
	private int createOverrideRule(
			long companyId, long distributorId, Set<Long> itemIds, boolean onlineStoreOnly, boolean offlineWarehouse, int now) {
		InventoryRuleOverride rule = new InventoryRuleOverride();
		rule.setCompanyId(companyId);
		rule.setIsAllItems(false);
		rule.setOnlineStoreEnabled(onlineStoreOnly);
		rule.setOnlineWarehouseEnabled(!onlineStoreOnly);
		rule.setOnlinePriority(InventoryRuleOverride.PRIORITY_STORE_FIRST);
		rule.setOfflineStoreEnabled(true);
		rule.setOfflineWarehouseEnabled(offlineWarehouse);
		rule.setOfflinePriority(InventoryRuleOverride.PRIORITY_STORE_FIRST);
		rule.setConfigVersion(1L);
		rule.setCreated(now);
		rule.setUpdated(now);
		overrideMapper.insert(rule);
		int pairSkipped = 0;
		for (Long itemId : itemIds) {
			InventoryRuleOverrideItem rel = new InventoryRuleOverrideItem();
			rel.setCompanyId(companyId);
			rel.setRuleId(rule.getId());
			rel.setDistributorId(distributorId);
			rel.setItemId(itemId);
			rel.setCreated(now);
			try {
				overrideItemMapper.insert(rel);
			} catch (DuplicateKeyException e) {
				// 同（门店， 商品）对已被其他规则/迁移占用：跳过（AC-003 不阻断）
				pairSkipped++;
				log.info("[inventory-rule-migrate] pair conflict companyId={} distributorId={} itemId={}",
						companyId, distributorId, itemId);
			}
		}
		return pairSkipped;
	}

	private static String truncate(String s) {
		return s == null ? null : (s.length() > 480 ? s.substring(0, 480) : s);
	}

	private record MigrateOutcome(int overrideRuleCount, int pairCount, int skippedCount, String errorDetail, boolean failed) {}
}
