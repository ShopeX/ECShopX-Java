package cn.shopex.ecshopx.goods.service.inventoryrule;

import cn.shopex.ecshopx.distribution.domain.Distributor;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.distribution.mapper.DistributorMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleMigrateLog;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverride;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideDistributor;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideGoods;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleGlobalMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleMigrateLogMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideDistributorMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideGoodsMapper;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 库存规则历史数据迁移（按门店聚合；产品维度 SPU goods_id；供应商 SPU 与 save 一致不迁入）。 */
@Slf4j
@Service
public class InventoryRuleMigrateService {

	private final InventoryRuleGlobalMapper inventoryRuleGlobalMapper;

	private final InventoryRuleOverrideMapper overrideMapper;

	private final InventoryRuleOverrideGoodsMapper overrideGoodsMapper;

	private final InventoryRuleOverrideDistributorMapper overrideDistributorMapper;

	private final InventoryRuleMigrateLogMapper migrateLogMapper;

	private final DistributorMapper distributorMapper;

	private final DistributorItemsMapper distributorItemsMapper;

	private final ItemsMapper itemsMapper;

	public InventoryRuleMigrateService(
			InventoryRuleGlobalMapper inventoryRuleGlobalMapper,
			InventoryRuleOverrideMapper overrideMapper,
			InventoryRuleOverrideGoodsMapper overrideGoodsMapper,
			InventoryRuleOverrideDistributorMapper overrideDistributorMapper,
			InventoryRuleMigrateLogMapper migrateLogMapper,
			DistributorMapper distributorMapper,
			DistributorItemsMapper distributorItemsMapper,
			ItemsMapper itemsMapper) {
		this.inventoryRuleGlobalMapper = inventoryRuleGlobalMapper;
		this.overrideMapper = overrideMapper;
		this.overrideGoodsMapper = overrideGoodsMapper;
		this.overrideDistributorMapper = overrideDistributorMapper;
		this.migrateLogMapper = migrateLogMapper;
		this.distributorMapper = distributorMapper;
		this.distributorItemsMapper = distributorItemsMapper;
		this.itemsMapper = itemsMapper;
	}

	@Transactional
	public InventoryRuleMigrateLog migrateCompany(long companyId) {
		int now = (int) (Instant.now().getEpochSecond());
		InventoryRuleMigrateLog existing = migrateLogMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleMigrateLog>()
						.eq(InventoryRuleMigrateLog::getCompanyId, companyId));
		if (existing != null && !"failed".equals(existing.getStatus())) {
			backfillDisplayMeta(companyId, now);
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
		row.setConfigVersion(1L);
		row.setCreated(now);
		row.setUpdated(now);
		inventoryRuleGlobalMapper.insert(row);
		return row.getId();
	}

	private MigrateOutcome migrateOverrides(long companyId, int now) {
		int overrideCount = 0;
		int goodsLinked = 0;
		int skipped = 0;
		List<String> errors = new ArrayList<>();

		Set<Long> validDistributorIds = new LinkedHashSet<>();
		for (Distributor d : distributorMapper.selectList(
				new LambdaQueryWrapper<Distributor>().eq(Distributor::getCompanyId, companyId))) {
			if ("true".equalsIgnoreCase(d.getIsValid())) {
				validDistributorIds.add(d.getDistributorId() == null ? 0L : d.getDistributorId());
			}
		}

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
			Map<String, Set<Long>> signatureGoods = new LinkedHashMap<>();
			boolean distributorWarehouseOn = false;
			for (DistributorItems di : entry.getValue()) {
				if (di.getIsTotalStore() == null) {
					continue;
				}
				Long goodsId = resolveGoodsIdForMigrate(companyId, di.getItemId());
				if (goodsId == null) {
					skipped++;
					continue;
				}
				if (!Boolean.TRUE.equals(di.getIsTotalStore())) {
					signatureGoods.computeIfAbsent("online_store", k -> new LinkedHashSet<>()).add(goodsId);
				}
			}
			Distributor distributorRow = distributorMapper.selectById(distributorId);
			distributorWarehouseOn = distributorRow != null
					&& Boolean.TRUE.equals(distributorRow.getIsPlatformStoreBuy());
			String storeName = distributorRow == null ? null : distributorRow.getName();

			for (Map.Entry<String, Set<Long>> sig : signatureGoods.entrySet()) {
				Set<Long> goodsIds = sig.getValue();
				if (goodsIds.isEmpty()) {
					continue;
				}
				try {
					int linked = createOverrideRule(
							companyId,
							distributorId,
							goodsIds,
							"online_store".equals(sig.getKey()),
							distributorWarehouseOn,
							storeName,
							now);
					goodsLinked += linked;
					overrideCount++;
				} catch (Exception ex) {
					skipped += goodsIds.size();
					errors.add("distributor=" + distributorId + " sig=" + sig.getKey() + ": " + truncate(ex.toString()));
					log.warn("[inventory-rule-migrate] override create failed companyId={} distributorId={}",
							companyId, distributorId, ex);
				}
			}
			if (distributorWarehouseOn) {
				Set<Long> allGoods = new LinkedHashSet<>();
				for (DistributorItems di : entry.getValue()) {
					Long goodsId = resolveGoodsIdForMigrate(companyId, di.getItemId());
					if (goodsId != null) {
						allGoods.add(goodsId);
					} else {
						skipped++;
					}
				}
				if (!allGoods.isEmpty()) {
					try {
						int linked = createOverrideRule(
								companyId, distributorId, allGoods, false, true, storeName, now);
						goodsLinked += linked;
						overrideCount++;
					} catch (Exception ex) {
						skipped += allGoods.size();
						errors.add("distributor=" + distributorId + " sig=offline_warehouse: " + truncate(ex.toString()));
						log.warn("[inventory-rule-migrate] offline warehouse override failed companyId={} distributorId={}",
								companyId, distributorId, ex);
					}
				}
			}
		}
		return new MigrateOutcome(overrideCount, goodsLinked, skipped, String.join("\n", errors), false);
	}

	private int createOverrideRule(
			long companyId,
			long distributorId,
			Set<Long> goodsIds,
			boolean onlineStoreOnly,
			boolean offlineWarehouse,
			String storeName,
			int now) {
		InventoryRuleOverride rule = new InventoryRuleOverride();
		rule.setCompanyId(companyId);
		rule.setName(InventoryRuleMigrateService.buildRuleName(storeName, onlineStoreOnly, offlineWarehouse));
		rule.setIsAllItems(false);
		rule.setOnlineStoreEnabled(onlineStoreOnly);
		rule.setOnlineWarehouseEnabled(!onlineStoreOnly);
		// 单来源线上：与 save 口径一致——仅门店清空优先级；仅仓库用 warehouse_first 避免回显误解
		rule.setOnlinePriority(
				onlineStoreOnly ? null : InventoryRuleOverride.PRIORITY_WAREHOUSE_FIRST);
		rule.setOfflineStoreEnabled(true);
		rule.setOfflineWarehouseEnabled(offlineWarehouse);
		rule.setConfigVersion(1L);
		rule.setCreated(now);
		rule.setUpdated(now);
		overrideMapper.insert(rule);
		ensureDistributorRel(companyId, rule.getId(), distributorId, now);
		int linked = 0;
		for (Long goodsId : goodsIds) {
			if (goodsId == null || goodsId <= 0L) {
				continue;
			}
			if (isSupplierGoods(companyId, goodsId)) {
				log.info(
						"[inventory-rule-migrate] supplier goods skipped companyId={} distributorId={} goodsId={}",
						companyId,
						distributorId,
						goodsId);
				continue;
			}
			if (scopeConflict(companyId, rule.getId(), distributorId, goodsId)) {
				log.info("[inventory-rule-migrate] scope conflict companyId={} distributorId={} goodsId={}",
						companyId, distributorId, goodsId);
				continue;
			}
			InventoryRuleOverrideGoods rel = new InventoryRuleOverrideGoods();
			rel.setCompanyId(companyId);
			rel.setRuleId(rule.getId());
			rel.setGoodsId(goodsId);
			rel.setCreated(now);
			overrideGoodsMapper.insert(rel);
			linked++;
		}
		return linked;
	}

	private boolean scopeConflict(long companyId, Long selfRuleId, long distributorId, long goodsId) {
		List<InventoryRuleOverride> others =
				overrideMapper.selectList(
						new LambdaQueryWrapper<InventoryRuleOverride>()
								.eq(InventoryRuleOverride::getCompanyId, companyId)
								.eq(InventoryRuleOverride::getIsAllItems, false)
								.ne(selfRuleId != null, InventoryRuleOverride::getId, selfRuleId));
		for (InventoryRuleOverride other : others) {
			if (other.getId() == null) {
				continue;
			}
			Long hasDist = overrideDistributorMapper.selectCount(
					new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
							.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
							.eq(InventoryRuleOverrideDistributor::getRuleId, other.getId())
							.eq(InventoryRuleOverrideDistributor::getDistributorId, distributorId));
			Long hasGoods = overrideGoodsMapper.selectCount(
					new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
							.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
							.eq(InventoryRuleOverrideGoods::getRuleId, other.getId())
							.eq(InventoryRuleOverrideGoods::getGoodsId, goodsId));
			if (hasDist != null && hasDist > 0 && hasGoods != null && hasGoods > 0) {
				return true;
			}
		}
		return false;
	}

	void backfillDisplayMeta(long companyId, int now) {
		List<InventoryRuleOverride> rules = overrideMapper.selectList(
				new LambdaQueryWrapper<InventoryRuleOverride>()
						.eq(InventoryRuleOverride::getCompanyId, companyId));
		for (InventoryRuleOverride rule : rules) {
			if (rule.getId() == null) {
				continue;
			}
			if (rule.getName() != null && !rule.getName().isBlank()) {
				continue;
			}
			List<InventoryRuleOverrideDistributor> dists = overrideDistributorMapper.selectList(
					new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
							.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
							.eq(InventoryRuleOverrideDistributor::getRuleId, rule.getId()));
			String storeName = null;
			if (!dists.isEmpty() && dists.get(0).getDistributorId() != null) {
				Distributor d = distributorMapper.selectById(dists.get(0).getDistributorId());
				if (d != null) {
					storeName = d.getName();
				}
			}
			boolean onlineStoreOnly = Boolean.TRUE.equals(rule.getOnlineStoreEnabled())
					&& !Boolean.TRUE.equals(rule.getOnlineWarehouseEnabled());
			rule.setName(
					buildRuleName(
							storeName,
							onlineStoreOnly,
							Boolean.TRUE.equals(rule.getOfflineWarehouseEnabled())));
			rule.setUpdated(now);
			overrideMapper.updateById(rule);
		}
	}

	private Long goodsIdForItem(long companyId, long itemId) {
		Items row =
				itemsMapper.selectOne(
						new LambdaQueryWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, itemId)
								.select(Items::getGoodsId)
								.last("LIMIT 1"));
		if (row == null || row.getGoodsId() == null || row.getGoodsId() <= 0L) {
			return null;
		}
		return row.getGoodsId();
	}

	/** 解析可迁入 SPU；缺失或供应商商品返回 null（与 {@link InventoryRuleOverrideService} save 口径一致）。 */
	private Long resolveGoodsIdForMigrate(long companyId, long itemId) {
		Long goodsId = goodsIdForItem(companyId, itemId);
		if (goodsId == null) {
			return null;
		}
		return isSupplierGoods(companyId, goodsId) ? null : goodsId;
	}

	/** 任一下游 SKU {@code supplier_item_id>0} 视为供应商 SPU。 */
	private boolean isSupplierGoods(long companyId, long goodsId) {
		Long supplier = itemsMapper.selectCount(
				new LambdaQueryWrapper<Items>()
						.eq(Items::getCompanyId, companyId)
						.eq(Items::getGoodsId, goodsId)
						.gt(Items::getSupplierItemId, 0));
		return supplier != null && supplier > 0L;
	}

	private void ensureDistributorRel(long companyId, long ruleId, long distributorId, int now) {
		Long exists = overrideDistributorMapper.selectCount(
				new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
						.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
						.eq(InventoryRuleOverrideDistributor::getRuleId, ruleId)
						.eq(InventoryRuleOverrideDistributor::getDistributorId, distributorId));
		if (exists != null && exists > 0L) {
			return;
		}
		InventoryRuleOverrideDistributor rel = new InventoryRuleOverrideDistributor();
		rel.setCompanyId(companyId);
		rel.setRuleId(ruleId);
		rel.setDistributorId(distributorId);
		rel.setCreated(now);
		overrideDistributorMapper.insert(rel);
	}

	static String buildRuleName(String storeName, boolean onlineStoreOnly, boolean offlineWarehouse) {
		String base = storeName == null || storeName.isBlank() ? "门店" : storeName.trim();
		if (base.length() > 40) {
			base = base.substring(0, 40);
		}
		if (onlineStoreOnly) {
			return offlineWarehouse ? base + "-门店库存+仓库" : base + "-门店库存";
		}
		return base + "-仓库";
	}

	private static String truncate(String s) {
		return s == null ? null : (s.length() > 480 ? s.substring(0, 480) : s);
	}

	private record MigrateOutcome(int overrideRuleCount, int pairCount, int skippedCount, String errorDetail, boolean failed) {}
}