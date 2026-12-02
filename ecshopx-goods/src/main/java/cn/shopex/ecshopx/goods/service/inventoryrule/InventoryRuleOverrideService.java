package cn.shopex.ecshopx.goods.service.inventoryrule;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.distribution.mapper.DistributorMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverride;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideDistributor;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideGoods;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleGlobalMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideDistributorMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideDistributorRow;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideGoodsMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideGoodsRow;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideMapper;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsListRowMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 门店+商品库存覆盖规则读写与生效规则解析（ECX-11185，F-233）。
 *
 * <p>模型：规则头 {@link InventoryRuleOverride} + 门店关联 {@link InventoryRuleOverrideDistributor}
 * + 产品关联 {@link InventoryRuleOverrideGoods}（SPU）。语义范围 = 门店集合 × 产品集合（隐式笛卡尔积，不物化 scope 表）。
 *
 * <p>生效解析按下单 SKU 的 {@code items.goods_id} 命中规则内产品；冲突在保存时校验隐式 (门店, SPU) 与别规则交集。
 */
@Service
public class InventoryRuleOverrideService {

	/** 详情回显关联行上限（与查看弹窗 list 行字段一致；超大规则请用分页查看接口）。 */
	private static final int DETAIL_REL_ROW_LIMIT = 5_000;

	private static final String SOURCE_GLOBAL = "global";

	private static final String SOURCE_CUSTOM = "custom";

	private final InventoryRuleOverrideMapper overrideMapper;

	private final InventoryRuleOverrideGoodsMapper overrideGoodsMapper;

	private final InventoryRuleOverrideDistributorMapper overrideDistributorMapper;

	private final InventoryRuleGlobalMapper inventoryRuleGlobalMapper;

	private final ItemsMapper itemsMapper;

	private final DistributorItemsMapper distributorItemsMapper;

	private final DistributorMapper distributorMapper;

	private final GlobalInventoryRuleService globalInventoryRuleService;

	private final MessageSource messageSource;

	private final InventoryRuleObservability observability;

	private final InventoryRuleSaveDebounceGuard saveDebounceGuard;

	public InventoryRuleOverrideService(
			InventoryRuleOverrideMapper overrideMapper,
			InventoryRuleOverrideGoodsMapper overrideGoodsMapper,
			InventoryRuleOverrideDistributorMapper overrideDistributorMapper,
			InventoryRuleGlobalMapper inventoryRuleGlobalMapper,
			ItemsMapper itemsMapper,
			DistributorItemsMapper distributorItemsMapper,
			DistributorMapper distributorMapper,
			GlobalInventoryRuleService globalInventoryRuleService,
			MessageSource messageSource,
			InventoryRuleSaveDebounceGuard saveDebounceGuard) {
		this(
				overrideMapper,
				overrideGoodsMapper,
				overrideDistributorMapper,
				inventoryRuleGlobalMapper,
				itemsMapper,
				distributorItemsMapper,
				distributorMapper,
				globalInventoryRuleService,
				messageSource,
				saveDebounceGuard,
				new InventoryRuleObservability());
	}

	@Autowired
	public InventoryRuleOverrideService(
			InventoryRuleOverrideMapper overrideMapper,
			InventoryRuleOverrideGoodsMapper overrideGoodsMapper,
			InventoryRuleOverrideDistributorMapper overrideDistributorMapper,
			InventoryRuleGlobalMapper inventoryRuleGlobalMapper,
			ItemsMapper itemsMapper,
			DistributorItemsMapper distributorItemsMapper,
			DistributorMapper distributorMapper,
			GlobalInventoryRuleService globalInventoryRuleService,
			MessageSource messageSource,
			InventoryRuleSaveDebounceGuard saveDebounceGuard,
			InventoryRuleObservability observability) {
		this.overrideMapper = overrideMapper;
		this.overrideGoodsMapper = overrideGoodsMapper;
		this.overrideDistributorMapper = overrideDistributorMapper;
		this.inventoryRuleGlobalMapper = inventoryRuleGlobalMapper;
		this.itemsMapper = itemsMapper;
		this.distributorItemsMapper = distributorItemsMapper;
		this.distributorMapper = distributorMapper;
		this.globalInventoryRuleService = globalInventoryRuleService;
		this.messageSource = messageSource;
		this.saveDebounceGuard = saveDebounceGuard;
		this.observability = observability != null ? observability : new InventoryRuleObservability();
	}

	/**
	 * 读取（门店， 商品）当前生效规则：命中覆盖规则返回 custom 及其字段，否则返回全局值
	 * （AC-001）。覆盖命中的判定 = 商品在规则内 且 门店在规则内（规则只影响其关联对）。
	 */
	public Map<String, Object> getEffectiveRule(long companyId, long distributorId, long itemId) {
		try {
			InventoryRuleOverride rule = resolveRule(companyId, distributorId, itemId);
			if (rule == null) {
				Map<String, Object> out = new LinkedHashMap<>(globalInventoryRuleService.getGlobalRule(companyId));
				out.put("rule_source", SOURCE_GLOBAL);
				out.put("rule_id", null);
				return out;
			}
			Map<String, Object> out = new LinkedHashMap<>();
			out.put("rule_source", SOURCE_CUSTOM);
			out.put("rule_id", rule.getId());
			out.put("is_all_items", Boolean.TRUE.equals(rule.getIsAllItems()));
			out.put("online_store_enabled", Boolean.TRUE.equals(rule.getOnlineStoreEnabled()));
			out.put("online_warehouse_enabled", Boolean.TRUE.equals(rule.getOnlineWarehouseEnabled()));
			out.put("online_priority", rule.getOnlinePriority());
			out.put("offline_store_enabled", Boolean.TRUE.equals(rule.getOfflineStoreEnabled()));
			out.put("offline_warehouse_enabled", Boolean.TRUE.equals(rule.getOfflineWarehouseEnabled()));
			out.put("config_version", rule.getConfigVersion() == null ? 1L : rule.getConfigVersion());
			out.put("updated", rule.getUpdated());
			return out;
		} catch (ResourceException | BadRequestException ex) {
			throw ex;
		} catch (RuntimeException ex) {
			observability.ruleReadFail(companyId, "admin", "custom", ex.getClass().getSimpleName());
			throw new ResourceException(
					InventoryRuleErrorMessages.message(
							messageSource, InventoryRuleErrorCodes.SERVICE_UNAVAILABLE));
		}
	}

	/** 生效规则解析：商品关联优先于全部商品规则；命中后还须门店在规则内。供扣减消费端复用。 */
	/**
	 * 生效库存来源读取（ECX-11188/F-235 消费端口）：门店+商品覆盖规则优先，未命中读全局规则
	 * （全局行不存在时返回 PRD 默认值：门店开/仓库关/门店优先）。供应商商品由调用方先行排除。
	 */
	public EffectiveSource getEffectiveSource(long companyId, long distributorId, long itemId) {
		InventoryRuleOverride rule = resolveRule(companyId, distributorId, itemId);
		if (rule != null) {
			return new EffectiveSource(
					Boolean.TRUE.equals(rule.getOnlineStoreEnabled()),
					Boolean.TRUE.equals(rule.getOnlineWarehouseEnabled()),
					InventoryRuleOverride.PRIORITY_STORE_FIRST.equals(rule.getOnlinePriority()),
					EffectiveSource.SOURCE_CUSTOM);
		}
		InventoryRuleGlobal global = inventoryRuleGlobalMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleGlobal>()
						.eq(InventoryRuleGlobal::getCompanyId, companyId));
		return globalSource(global);
	}

	private EffectiveSource globalSource(InventoryRuleGlobal global) {
		return new EffectiveSource(
				global == null || Boolean.TRUE.equals(global.getOnlineStoreEnabled()),
				global != null && Boolean.TRUE.equals(global.getOnlineWarehouseEnabled()),
				global == null
						|| InventoryRuleGlobal.PRIORITY_STORE_FIRST.equals(global.getOnlinePriority()),
				EffectiveSource.SOURCE_GLOBAL);
	}

	/**
	 * 线下生效库存来源（ECX-11190/F-236 消费端口）：门店库存恒开、仓库开关取规则线下字段，
	 * 优先级固定门店→仓库（storeFirst=true）。覆盖规则优先于全局；全局行不存在时防御性默认：
	 * 门店开/仓库关（新客户初始化后必有全局行，此分支仅防御）。
	 */
	public EffectiveSource getOfflineEffectiveSource(long companyId, long distributorId, long itemId) {
		InventoryRuleOverride rule = resolveRule(companyId, distributorId, itemId);
		if (rule != null) {
			return new EffectiveSource(
					true,
					Boolean.TRUE.equals(rule.getOfflineWarehouseEnabled()),
					true,
					EffectiveSource.SOURCE_CUSTOM);
		}
		InventoryRuleGlobal global = inventoryRuleGlobalMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleGlobal>()
						.eq(InventoryRuleGlobal::getCompanyId, companyId));
		return new EffectiveSource(
				true,
				global != null && Boolean.TRUE.equals(global.getOfflineWarehouseEnabled()),
				true,
				EffectiveSource.SOURCE_GLOBAL);
	}

	/**
	 * @deprecated 列表级开关已废弃；POS 请读每行 {@code offline_warehouse_enabled}（{@link cn.shopex.ecshopx.goods.service.items.OfflineOnsaleStoreSupport}）。
	 */
	@Deprecated
	public boolean offlineWarehouseEnabledForOnsaleList(long companyId) {
		InventoryRuleGlobal global = inventoryRuleGlobalMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleGlobal>()
						.eq(InventoryRuleGlobal::getCompanyId, companyId));
		return global != null && Boolean.TRUE.equals(global.getOfflineWarehouseEnabled());
	}

	/**
	 * 批量生效来源解析（列表/详情多 SKU 用，ECX-11188）：
	 * 商品关联规则（且门店在规则内）> 全商品规则（且门店在规则内）> 全局。
	 */
	public Map<Long, EffectiveSource> getEffectiveSourceBatch(long companyId, long distributorId, List<Long> itemIds) {
		if (itemIds == null || itemIds.isEmpty()) {
			return Map.of();
		}
		Map<Long, EffectiveSource> out = new HashMap<>();
		for (Long itemId : itemIds) {
			out.put(itemId, getEffectiveSource(companyId, distributorId, itemId));
		}
		return out;
	}

	private EffectiveSource fromRule(InventoryRuleOverride rule, String source) {
		return new EffectiveSource(
				Boolean.TRUE.equals(rule.getOnlineStoreEnabled()),
				Boolean.TRUE.equals(rule.getOnlineWarehouseEnabled()),
				InventoryRuleOverride.PRIORITY_STORE_FIRST.equals(rule.getOnlinePriority()),
				source);
	}

	public InventoryRuleOverride resolveRule(long companyId, long distributorId, long itemId) {
		Long goodsId = goodsIdForItem(companyId, itemId);
		if (goodsId != null && goodsId > 0L) {
			List<InventoryRuleOverrideGoods> goodsRels = overrideGoodsMapper.selectList(
					new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
							.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
							.eq(InventoryRuleOverrideGoods::getGoodsId, goodsId));
			for (InventoryRuleOverrideGoods rel : goodsRels) {
				if (rel.getRuleId() == null) {
					continue;
				}
				if (!distributorInRule(companyId, rel.getRuleId(), distributorId)) {
					continue;
				}
				InventoryRuleOverride rule = overrideMapper.selectById(rel.getRuleId());
				if (rule != null && !Boolean.TRUE.equals(rule.getIsAllItems())) {
					return rule;
				}
			}
		}
		InventoryRuleOverride allItems =
				overrideMapper.selectOne(
						new LambdaQueryWrapper<InventoryRuleOverride>()
								.eq(InventoryRuleOverride::getCompanyId, companyId)
								.eq(InventoryRuleOverride::getIsAllItems, true)
								.last("LIMIT 1"));
		if (allItems != null && distributorInRule(companyId, allItems.getId(), distributorId)) {
			return allItems;
		}
		return null;
	}

	/** 覆盖规则分页列表（admin 管理用），附商品数/门店数。 */
	public Map<String, Object> listRules(long companyId, int page, int pageSize) {
		int p = Math.max(page, 1);
		int ps = Math.min(Math.max(pageSize, 1), 100);
		Page<InventoryRuleOverride> result =
				overrideMapper.selectPage(
						new Page<>(p, ps),
						new LambdaQueryWrapper<InventoryRuleOverride>()
								.eq(InventoryRuleOverride::getCompanyId, companyId)
								.orderByDesc(InventoryRuleOverride::getUpdated)
								.orderByDesc(InventoryRuleOverride::getId));
		List<Map<String, Object>> list = new ArrayList<>();
		List<InventoryRuleOverride> records = result.getRecords();
		List<InventoryRuleOverrideGoods> goodsRels = records.isEmpty()
				? List.of()
				: overrideGoodsMapper.selectList(
						new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
								.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
								.in(InventoryRuleOverrideGoods::getRuleId, ruleIds(records)));
		Map<Long, Long> goodsCounts = countByRule(goodsRels);
		Map<Long, Long> distributorCounts = countByRule(
				records.isEmpty()
						? List.of()
						: overrideDistributorMapper.selectList(
								new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
										.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
										.in(InventoryRuleOverrideDistributor::getRuleId, ruleIds(records))));
		for (InventoryRuleOverride rule : result.getRecords()) {
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("rule_id", rule.getId());
			row.put("name", rule.getName() == null ? "" : rule.getName());
			row.put("is_all_items", Boolean.TRUE.equals(rule.getIsAllItems()));
			row.put("goods_count", goodsCounts.getOrDefault(rule.getId(), 0L));
			long distCount = distributorCounts.getOrDefault(rule.getId(), 0L);
			row.put("distributor_count", distCount);
			row.put("online_store_enabled", Boolean.TRUE.equals(rule.getOnlineStoreEnabled()));
			row.put("online_warehouse_enabled", Boolean.TRUE.equals(rule.getOnlineWarehouseEnabled()));
			row.put("online_priority", rule.getOnlinePriority());
			row.put("offline_store_enabled", Boolean.TRUE.equals(rule.getOfflineStoreEnabled()));
			row.put("offline_warehouse_enabled", Boolean.TRUE.equals(rule.getOfflineWarehouseEnabled()));
			row.put("config_version", rule.getConfigVersion() == null ? 1L : rule.getConfigVersion());
			row.put("updated", rule.getUpdated());
			list.add(row);
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("total_count", result.getTotal());
		out.put("list", list);
		recordCoverage(companyId);
		return out;
	}

	/** F-238 AC-004：输出 override 条数与关联对数（不做全店覆盖率百分比）。 */
	void recordCoverage(long companyId) {
		Long ruleCount = overrideMapper.selectCount(
				new LambdaQueryWrapper<InventoryRuleOverride>()
						.eq(InventoryRuleOverride::getCompanyId, companyId));
		Long pairCount = overrideGoodsMapper.selectCount(
				new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
						.eq(InventoryRuleOverrideGoods::getCompanyId, companyId));
		observability.coverage(
				companyId,
				ruleCount == null ? 0 : ruleCount.intValue(),
				pairCount == null ? 0 : pairCount.intValue());
	}

	/** 规则详情：规则头 + 商品 ID 列表 + 门店 ID 列表（admin 编辑弹窗回显）。 */
	public Map<String, Object> getRuleDetail(long companyId, long ruleId) {
		InventoryRuleOverride rule = requireRule(companyId, ruleId);
		List<Long> goodsIds = relIds(
				overrideGoodsMapper.selectList(
						new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
								.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
								.eq(InventoryRuleOverrideGoods::getRuleId, ruleId)),
				InventoryRuleOverrideGoods::getGoodsId);
		List<Long> distributorIds = relIds(
				overrideDistributorMapper.selectList(
						new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
								.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
								.eq(InventoryRuleOverrideDistributor::getRuleId, ruleId)),
				InventoryRuleOverrideDistributor::getDistributorId);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("rule_id", rule.getId());
		out.put("name", rule.getName() == null ? "" : rule.getName());
		out.put("is_all_items", Boolean.TRUE.equals(rule.getIsAllItems()));
		out.put("goods_ids", goodsIds);
		out.put("distributor_ids", distributorIds);
		out.put(
				"distributors",
				mapDistributorRows(
						overrideDistributorMapper.selectRuleDistributors(
								companyId, ruleId, 0L, DETAIL_REL_ROW_LIMIT)));
		boolean allItems = Boolean.TRUE.equals(rule.getIsAllItems());
		if (allItems) {
			out.put("goods", List.of());
		} else {
			out.put(
					"goods",
					mapGoodsRows(
							overrideGoodsMapper.selectRuleGoods(
									companyId, ruleId, "", "", 0L, DETAIL_REL_ROW_LIMIT)));
		}
		out.put("online_store_enabled", Boolean.TRUE.equals(rule.getOnlineStoreEnabled()));
		out.put("online_warehouse_enabled", Boolean.TRUE.equals(rule.getOnlineWarehouseEnabled()));
		out.put("online_priority", rule.getOnlinePriority());
		out.put("offline_store_enabled", Boolean.TRUE.equals(rule.getOfflineStoreEnabled()));
		out.put("offline_warehouse_enabled", Boolean.TRUE.equals(rule.getOfflineWarehouseEnabled()));
		out.put("config_version", rule.getConfigVersion() == null ? 1L : rule.getConfigVersion());
		out.put("updated", rule.getUpdated());
		return out;
	}

	/**
	 * 保存覆盖规则（新建或乐观锁编辑）。
	 *
	 * <p>编辑时把商品集合改小/改空即恢复全局语义（AC-006）：商品移空（非全商品规则）连规则
	 * 一起删除，返回 {@code deleted=true}。全商品规则只能整条删除（DELETE 接口）。
	 */
	/** 规则参与门店分页（查看弹窗）。 */
	public Map<String, Object> listRuleDistributors(long companyId, long ruleId, int page, int pageSize) {
		requireRule(companyId, ruleId);
		int p = Math.max(page, 1);
		int ps = Math.min(Math.max(pageSize, 1), 100);
		long total = overrideDistributorMapper.countRuleDistributors(companyId, ruleId);
		long offset = (long) (p - 1) * ps;
		List<InventoryRuleOverrideDistributorRow> rows =
				overrideDistributorMapper.selectRuleDistributors(companyId, ruleId, offset, ps);
		List<Map<String, Object>> list = mapDistributorRows(rows);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("total_count", total);
		out.put("list", list);
		return out;
	}

	/** 规则适用产品分页（SPU；查看弹窗）。 */
	public Map<String, Object> listRuleGoods(
			long companyId, long ruleId, int page, int pageSize, String itemName, String goodsBn) {
		InventoryRuleOverride rule = requireRule(companyId, ruleId);
		if (Boolean.TRUE.equals(rule.getIsAllItems())) {
			Map<String, Object> out = new LinkedHashMap<>();
			out.put("is_all_items", true);
			out.put("total_count", 0L);
			out.put("list", List.of());
			return out;
		}
		int p = Math.max(page, 1);
		int ps = Math.min(Math.max(pageSize, 1), 100);
		String nameKw = itemName == null ? "" : itemName.trim();
		String bnExact = goodsBn == null ? "" : goodsBn.trim();
		long total = overrideGoodsMapper.countRuleGoods(companyId, ruleId, nameKw, bnExact);
		long offset = (long) (p - 1) * ps;
		List<InventoryRuleOverrideGoodsRow> rows =
				overrideGoodsMapper.selectRuleGoods(companyId, ruleId, nameKw, bnExact, offset, ps);
		List<Map<String, Object>> list = mapGoodsRows(rows);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("is_all_items", false);
		out.put("total_count", total);
		out.put("list", list);
		return out;
	}

	@Transactional
	public Map<String, Object> saveRule(long companyId, Map<String, Object> input) {
		Locale locale = LocaleContextHolder.getLocale();
		Long ruleIdForDebounce = parsePositiveId(input.get("rule_id"));
		saveDebounceGuard.assertDebounced(companyId, ruleIdForDebounce, input);
		lockCompanyOverrides(companyId);
		InventoryRuleSaveRules.NormalizedRule source =
				InventoryRuleSaveRules.normalize(input, messageSource, locale);
		int now = (int) (Instant.now().getEpochSecond());

		Set<Long> distributorIds = requiredIds(input.get("distributor_ids"));
		if (distributorIds.isEmpty()) {
			throw badRequest(locale, InventoryRuleErrorCodes.DISTRIBUTOR_EMPTY);
		}
		String name = parseRuleName(input.get("name"), locale);
		boolean isAllItems = InventoryRuleSaveRules.truthy(input.get("is_all_items"), false);

		Long ruleId = ruleIdForDebounce;
		InventoryRuleOverride existing = null;
		if (ruleId != null) {
			existing = requireRule(companyId, ruleId);
			long clientVersion =
					InventoryRuleSaveRules.parseRequiredConfigVersion(input.get("config_version"), messageSource, locale);
			long dbVersion = existing.getConfigVersion() == null ? 1L : existing.getConfigVersion();
			if (clientVersion != dbVersion) {
				throw conflict(locale);
			}
		}

		Set<Long> goodsIds;
		if (isAllItems) {
			goodsIds = Set.of();
			// F-233 AC-004：同门店内覆盖范围不可重叠（全商品 vs 任意规则 / 双全商品）
			validateScopeConflict(companyId, ruleId, distributorIds, goodsIds, true, locale);
		} else {
			goodsIds = parseGoodsIds(input.get("goods_ids"));
			if (goodsIds.isEmpty() && existing != null) {
				// AC-006 终态：产品移空 = 该规则整体退出覆盖，恢复全局
				deleteRuleRow(companyId, existing.getId());
				Map<String, Object> out = new LinkedHashMap<>();
				out.put("result", Boolean.TRUE);
				out.put("deleted", Boolean.TRUE);
				out.put("rule_id", existing.getId());
				return out;
			}
			if (goodsIds.isEmpty()) {
				throw badRequest(locale, InventoryRuleErrorCodes.GOODS_EMPTY);
			}
			validateGoods(companyId, goodsIds);
			validateGoodsSynced(companyId, distributorIds, goodsIds);
			validateScopeConflict(companyId, ruleId, distributorIds, goodsIds, false, locale);
		}

		if (existing == null) {
			return insertRule(companyId, source, name, isAllItems, distributorIds, goodsIds, now, locale);
		}
		return updateRule(companyId, existing, source, name, isAllItems, distributorIds, goodsIds, now, locale);
	}

	/** 删除整条覆盖规则（含商品/门店关联）：该规则覆盖的所有（门店， 商品）对恢复读全局（AC-006）。 */
	@Transactional
	public Map<String, Object> deleteRule(long companyId, long ruleId) {
		InventoryRuleOverride rule = requireRule(companyId, ruleId);
		deleteRuleRow(companyId, rule.getId());
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("result", Boolean.TRUE);
		out.put("deleted", Boolean.TRUE);
		out.put("rule_id", rule.getId());
		return out;
	}

	/** 按规则批量移出门店（至少保留 1 家；乐观锁）。 */
	@Transactional
	public Map<String, Object> batchRemoveRuleDistributors(long companyId, Map<String, Object> input) {
		return batchRemoveDistributors(companyId, input);
	}

	/** 按规则批量移出产品 SPU（至少保留 1 个；全商品规则拒绝）。 */
	@Transactional
	public Map<String, Object> batchRemoveRuleGoods(long companyId, Map<String, Object> input) {
		return batchRemoveGoods(companyId, input);
	}

	private Map<String, Object> batchRemoveDistributors(long companyId, Map<String, Object> input) {
		Locale locale = LocaleContextHolder.getLocale();
		Long ruleId = parsePositiveId(input.get("rule_id"));
		if (ruleId == null) {
			throw badRequest(locale, InventoryRuleErrorCodes.OVERRIDE_NOT_FOUND);
		}
		lockCompanyOverrides(companyId);
		InventoryRuleOverride rule = requireRuleWithVersion(companyId, ruleId, input, locale);
		Set<Long> toRemove = requiredIds(input.get("distributor_ids"));
		if (toRemove.isEmpty()) {
			throw badRequest(locale, InventoryRuleErrorCodes.REL_REMOVE_IDS_EMPTY);
		}
		long bound = countRuleDistributors(companyId, ruleId);
		for (Long distributorId : toRemove) {
			if (!distributorInRule(companyId, ruleId, distributorId)) {
				throw badRequest(locale, InventoryRuleErrorCodes.REL_NOT_IN_RULE);
			}
		}
		if (bound - toRemove.size() < 1L) {
			throw badRequest(locale, InventoryRuleErrorCodes.REL_MIN_DISTRIBUTOR);
		}
		overrideDistributorMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
						.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
						.eq(InventoryRuleOverrideDistributor::getRuleId, ruleId)
						.in(InventoryRuleOverrideDistributor::getDistributorId, toRemove));
		return bumpRuleVersion(rule, companyId, locale);
	}

	private Map<String, Object> batchRemoveGoods(long companyId, Map<String, Object> input) {
		Locale locale = LocaleContextHolder.getLocale();
		Long ruleId = parsePositiveId(input.get("rule_id"));
		if (ruleId == null) {
			throw badRequest(locale, InventoryRuleErrorCodes.OVERRIDE_NOT_FOUND);
		}
		lockCompanyOverrides(companyId);
		InventoryRuleOverride rule = requireRuleWithVersion(companyId, ruleId, input, locale);
		if (Boolean.TRUE.equals(rule.getIsAllItems())) {
			throw badRequest(locale, InventoryRuleErrorCodes.ALL_ITEMS_GOODS_REMOVE);
		}
		Set<Long> toRemove = parseGoodsIds(input.get("goods_ids"));
		if (toRemove.isEmpty()) {
			throw badRequest(locale, InventoryRuleErrorCodes.REL_REMOVE_IDS_EMPTY);
		}
		long bound = countRuleGoods(companyId, ruleId);
		for (Long goodsId : toRemove) {
			if (!goodsInRule(companyId, ruleId, goodsId)) {
				throw badRequest(locale, InventoryRuleErrorCodes.REL_NOT_IN_RULE);
			}
		}
		if (bound - toRemove.size() < 1L) {
			throw badRequest(locale, InventoryRuleErrorCodes.REL_MIN_GOODS);
		}
		overrideGoodsMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
						.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
						.eq(InventoryRuleOverrideGoods::getRuleId, ruleId)
						.in(InventoryRuleOverrideGoods::getGoodsId, toRemove));
		return bumpRuleVersion(rule, companyId, locale);
	}

	private InventoryRuleOverride requireRuleWithVersion(
			long companyId, long ruleId, Map<String, Object> input, Locale locale) {
		InventoryRuleOverride rule = requireRule(companyId, ruleId);
		long clientVersion = InventoryRuleSaveRules.parseRequiredConfigVersion(
				input.get("config_version"), messageSource, locale);
		long dbVersion = rule.getConfigVersion() == null ? 1L : rule.getConfigVersion();
		if (clientVersion != dbVersion) {
			throw conflict(locale);
		}
		return rule;
	}

	private Map<String, Object> bumpRuleVersion(InventoryRuleOverride rule, long companyId, Locale locale) {
		int now = (int) Instant.now().getEpochSecond();
		long dbVersion = rule.getConfigVersion() == null ? 1L : rule.getConfigVersion();
		LambdaUpdateWrapper<InventoryRuleOverride> wrapper = new LambdaUpdateWrapper<>();
		wrapper
				.eq(InventoryRuleOverride::getId, rule.getId())
				.eq(InventoryRuleOverride::getCompanyId, companyId)
				.eq(InventoryRuleOverride::getConfigVersion, dbVersion)
				.set(InventoryRuleOverride::getUpdated, now)
				.set(InventoryRuleOverride::getConfigVersion, dbVersion + 1L);
		int rows = overrideMapper.update(null, wrapper);
		if (rows == 0) {
			throw conflict(locale);
		}
		return savedResult(rule.getId(), dbVersion + 1L, now, false);
	}

	private long countRuleDistributors(long companyId, long ruleId) {
		Long cnt = overrideDistributorMapper.selectCount(
				new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
						.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
						.eq(InventoryRuleOverrideDistributor::getRuleId, ruleId));
		return cnt == null ? 0L : cnt;
	}

	private long countRuleGoods(long companyId, long ruleId) {
		Long cnt = overrideGoodsMapper.selectCount(
				new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
						.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
						.eq(InventoryRuleOverrideGoods::getRuleId, ruleId));
		return cnt == null ? 0L : cnt;
	}

	private boolean goodsInRule(long companyId, long ruleId, long goodsId) {
		Long cnt = overrideGoodsMapper.selectCount(
				new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
						.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
						.eq(InventoryRuleOverrideGoods::getRuleId, ruleId)
						.eq(InventoryRuleOverrideGoods::getGoodsId, goodsId));
		return cnt != null && cnt > 0L;
	}

	private Map<String, Object> insertRule(
			long companyId,
			InventoryRuleSaveRules.NormalizedRule source,
			String name,
			boolean isAllItems,
			Set<Long> distributorIds,
			Set<Long> goodsIds,
			int now,
			Locale locale) {
		InventoryRuleOverride rule = new InventoryRuleOverride();
		rule.setCompanyId(companyId);
		rule.setName(name);
		rule.setIsAllItems(isAllItems);
		rule.setOnlineStoreEnabled(source.onlineStoreEnabled());
		rule.setOnlineWarehouseEnabled(source.onlineWarehouseEnabled());
		rule.setOnlinePriority(source.onlinePriority());
			rule.setOfflineStoreEnabled(source.offlineStoreEnabled());
			rule.setOfflineWarehouseEnabled(source.offlineWarehouseEnabled());
			rule.setConfigVersion(1L);
		rule.setCreated(now);
		rule.setUpdated(now);
		try {
			overrideMapper.insert(rule);
		} catch (DuplicateKeyException e) {
			throw conflict(locale);
		}
		insertRels(companyId, rule.getId(), distributorIds, goodsIds, now, locale);
		return savedResult(rule.getId(), 1L, now, false);
	}

	private Map<String, Object> updateRule(
			long companyId,
			InventoryRuleOverride existing,
			InventoryRuleSaveRules.NormalizedRule source,
			String name,
			boolean isAllItems,
			Set<Long> distributorIds,
			Set<Long> goodsIds,
			int now,
			Locale locale) {
		long dbVersion = existing.getConfigVersion() == null ? 1L : existing.getConfigVersion();
		LambdaUpdateWrapper<InventoryRuleOverride> wrapper = new LambdaUpdateWrapper<>();
		wrapper
				.eq(InventoryRuleOverride::getId, existing.getId())
				.eq(InventoryRuleOverride::getCompanyId, companyId)
				.eq(InventoryRuleOverride::getConfigVersion, dbVersion)
				.set(InventoryRuleOverride::getName, name)
				.set(InventoryRuleOverride::getIsAllItems, isAllItems)
				.set(InventoryRuleOverride::getOnlineStoreEnabled, source.onlineStoreEnabled())
				.set(InventoryRuleOverride::getOnlineWarehouseEnabled, source.onlineWarehouseEnabled())
				.set(InventoryRuleOverride::getOnlinePriority, source.onlinePriority())
					.set(InventoryRuleOverride::getOfflineStoreEnabled, source.offlineStoreEnabled())
					.set(InventoryRuleOverride::getOfflineWarehouseEnabled, source.offlineWarehouseEnabled())
					.set(InventoryRuleOverride::getUpdated, now)
				.set(InventoryRuleOverride::getConfigVersion, dbVersion + 1L);
		int rows = overrideMapper.update(null, wrapper);
		if (rows == 0) {
			throw conflict(locale);
		}
		overrideGoodsMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
						.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
						.eq(InventoryRuleOverrideGoods::getRuleId, existing.getId()));
		overrideDistributorMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
						.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
						.eq(InventoryRuleOverrideDistributor::getRuleId, existing.getId()));
		insertRels(companyId, existing.getId(), distributorIds, goodsIds, now, locale);
		return savedResult(existing.getId(), dbVersion + 1L, now, false);
	}

	private void insertRels(
			long companyId, long ruleId, Set<Long> distributorIds, Set<Long> goodsIds, int now, Locale locale) {
		try {
			for (Long distributorId : distributorIds) {
				InventoryRuleOverrideDistributor rel = new InventoryRuleOverrideDistributor();
				rel.setCompanyId(companyId);
				rel.setRuleId(ruleId);
				rel.setDistributorId(distributorId);
				rel.setCreated(now);
				overrideDistributorMapper.insert(rel);
			}
			for (Long goodsId : goodsIds) {
				InventoryRuleOverrideGoods rel = new InventoryRuleOverrideGoods();
				rel.setCompanyId(companyId);
				rel.setRuleId(ruleId);
				rel.setGoodsId(goodsId);
				rel.setCreated(now);
				overrideGoodsMapper.insert(rel);
			}
		} catch (DuplicateKeyException e) {
			throw badRequest(locale, InventoryRuleErrorCodes.ITEM_CONFLICT);
		}
	}

	private void deleteRuleRow(long companyId, long ruleId) {
		overrideGoodsMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
						.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
						.eq(InventoryRuleOverrideGoods::getRuleId, ruleId));
		overrideDistributorMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
						.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
						.eq(InventoryRuleOverrideDistributor::getRuleId, ruleId));
		overrideMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverride>()
						.eq(InventoryRuleOverride::getCompanyId, companyId)
						.eq(InventoryRuleOverride::getId, ruleId));
	}

	private void lockCompanyOverrides(long companyId) {
		overrideMapper.selectAnyIdForCompanyUpdate(companyId);
	}

	private Long goodsIdForItem(long companyId, long itemId) {
		Items row =
				itemsMapper.selectOne(
						new LambdaQueryWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, itemId)
								.select(Items::getItemId, Items::getGoodsId)
								.last("LIMIT 1"));
		if (row == null || row.getGoodsId() == null || row.getGoodsId() <= 0L) {
			return null;
		}
		return row.getGoodsId();
	}

	private Items spuAnchorItem(long companyId, long goodsId) {
		Items row =
				itemsMapper.selectOne(
						new LambdaQueryWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getGoodsId, goodsId)
								.apply("items.is_default = {0}", 1)
								.last("LIMIT 1"));
		if (row != null) {
			return row;
		}
		return itemsMapper.selectOne(
				new LambdaQueryWrapper<Items>()
						.eq(Items::getCompanyId, companyId)
						.eq(Items::getGoodsId, goodsId)
						.orderByAsc(Items::getItemId)
						.last("LIMIT 1"));
	}

	/** SPU 校验：存在且非供应商产品（任一下游 SKU supplier_item_id>0 即拒绝）。 */
	private void validateGoods(long companyId, Set<Long> goodsIds) {
		for (Long goodsId : goodsIds) {
			Long supplier = itemsMapper.selectCount(
					new LambdaQueryWrapper<Items>()
							.eq(Items::getCompanyId, companyId)
							.eq(Items::getGoodsId, goodsId)
							.gt(Items::getSupplierItemId, 0));
			if (supplier != null && supplier > 0L) {
				throw badRequest(LocaleContextHolder.getLocale(), InventoryRuleErrorCodes.ITEM_SUPPLIER_FORBIDDEN);
			}
		}
	}

	/** 同步校验：每个 (门店, SPU) 至少有一个 SKU 在 distribution_distributor_items。 */
	private void validateGoodsSynced(long companyId, Set<Long> distributorIds, Set<Long> goodsIds) {
		Locale locale = LocaleContextHolder.getLocale();
		for (Long goodsId : goodsIds) {
			List<Items> skus =
					itemsMapper.selectList(
							new LambdaQueryWrapper<Items>()
									.eq(Items::getCompanyId, companyId)
									.eq(Items::getGoodsId, goodsId)
									.select(Items::getItemId));
			if (skus.isEmpty()) {
				throw badRequest(locale, InventoryRuleErrorCodes.ITEM_NOT_SYNCED);
			}
			List<Long> itemIds = new ArrayList<>();
			for (Items sku : skus) {
				if (sku.getItemId() != null) {
					itemIds.add(sku.getItemId());
				}
			}
			if (itemIds.isEmpty()) {
				throw badRequest(locale, InventoryRuleErrorCodes.ITEM_NOT_SYNCED);
			}
			for (Long distributorId : distributorIds) {
				Long synced = distributorItemsMapper.selectCount(
						new LambdaQueryWrapper<DistributorItems>()
								.eq(DistributorItems::getCompanyId, companyId)
								.eq(DistributorItems::getDistributorId, distributorId)
								.in(DistributorItems::getItemId, itemIds));
				if (synced == null || synced == 0L) {
					throw badRequest(locale, InventoryRuleErrorCodes.ITEM_NOT_SYNCED);
				}
			}
		}
	}

	/**
	 * 同门店内覆盖范围冲突校验：部分商品规则 (门店, SPU) 不得重复；全商品规则与同一门店上任意其它规则互斥（AC-004）。
	 */
	private void validateScopeConflict(
			long companyId,
			Long selfRuleId,
			Set<Long> distributorIds,
			Set<Long> goodsIds,
			boolean isAllItems,
			Locale locale) {
		List<InventoryRuleOverride> others =
				overrideMapper.selectList(
						new LambdaQueryWrapper<InventoryRuleOverride>()
								.eq(InventoryRuleOverride::getCompanyId, companyId)
								.ne(selfRuleId != null, InventoryRuleOverride::getId, selfRuleId));
		for (InventoryRuleOverride other : others) {
			if (other.getId() == null) {
				continue;
			}
			boolean otherAllItems = Boolean.TRUE.equals(other.getIsAllItems());
			Set<Long> otherDists = new HashSet<>(
					relIds(
							overrideDistributorMapper.selectList(
									new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
											.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
											.eq(InventoryRuleOverrideDistributor::getRuleId, other.getId())),
							InventoryRuleOverrideDistributor::getDistributorId));
			boolean storeOverlap = false;
			for (Long d : distributorIds) {
				if (otherDists.contains(d)) {
					storeOverlap = true;
					break;
				}
			}
			if (!storeOverlap) {
				continue;
			}
			if (isAllItems || otherAllItems) {
				throw badRequest(locale, InventoryRuleErrorCodes.ALL_ITEMS_CONFLICT);
			}
			Set<Long> otherGoods = new HashSet<>(
					relIds(
							overrideGoodsMapper.selectList(
									new LambdaQueryWrapper<InventoryRuleOverrideGoods>()
											.eq(InventoryRuleOverrideGoods::getCompanyId, companyId)
											.eq(InventoryRuleOverrideGoods::getRuleId, other.getId())),
							InventoryRuleOverrideGoods::getGoodsId));
			for (Long d : distributorIds) {
				if (!otherDists.contains(d)) {
					continue;
				}
				for (Long g : goodsIds) {
					if (otherGoods.contains(g)) {
						throw badRequest(locale, InventoryRuleErrorCodes.ITEM_CONFLICT);
					}
				}
			}
		}
	}

	private boolean distributorInRule(long companyId, Long ruleId, long distributorId) {
		if (ruleId == null) {
			return false;
		}
		Long cnt = overrideDistributorMapper.selectCount(
				new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
						.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
						.eq(InventoryRuleOverrideDistributor::getRuleId, ruleId)
						.eq(InventoryRuleOverrideDistributor::getDistributorId, distributorId));
		return cnt != null && cnt > 0L;
	}

	private InventoryRuleOverride requireRule(long companyId, long ruleId) {
		InventoryRuleOverride rule = overrideMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleOverride>()
						.eq(InventoryRuleOverride::getCompanyId, companyId)
						.eq(InventoryRuleOverride::getId, ruleId));
		if (rule == null) {
			throw badRequest(LocaleContextHolder.getLocale(), InventoryRuleErrorCodes.OVERRIDE_NOT_FOUND);
		}
		return rule;
	}

	private static Set<Long> parseGoodsIds(Object raw) {
		return new LinkedHashSet<>(parseLongList(raw));
	}

	private static Set<Long> requiredIds(Object raw) {
		return new LinkedHashSet<>(parseLongList(raw));
	}

	private static List<Long> parseLongList(Object raw) {
		List<Long> out = new ArrayList<>();
		if (raw instanceof List<?> list) {
			for (Object v : list) {
				Long id = parsePositive(v);
				if (id != null) {
					out.add(id);
				}
			}
		} else if (raw instanceof String s && !s.isBlank()) {
			for (String part : s.split("[,，]")) {
				Long id = parsePositive(part);
				if (id != null) {
					out.add(id);
				}
			}
		}
		return out;
	}

	private static Long parsePositive(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			return v > 0 ? v : null;
		}
		String s = raw.toString().trim();
		if (s.isEmpty()) {
			return null;
		}
		try {
			long v = Long.parseLong(s);
			return v > 0 ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static Long parsePositiveId(Object raw) {
		return parsePositive(raw);
	}

	private static List<Long> ruleIds(List<InventoryRuleOverride> rules) {
		List<Long> ids = new ArrayList<>();
		for (InventoryRuleOverride rule : rules) {
			ids.add(rule.getId());
		}
		return ids.isEmpty() ? List.of(-1L) : ids;
	}

	private static Map<Long, Long> countByRule(List<?> rels) {
		Map<Long, Long> counts = new HashMap<>();
		for (Object relObj : rels) {
			Long ruleId;
			if (relObj instanceof InventoryRuleOverrideGoods goods) {
				ruleId = goods.getRuleId();
			} else if (relObj instanceof InventoryRuleOverrideDistributor dist) {
				ruleId = dist.getRuleId();
			} else {
				continue;
			}
			counts.merge(ruleId, 1L, Long::sum);
		}
		return counts;
	}

	private String parseRuleName(Object raw, Locale locale) {
		if (raw == null) {
			throw badRequest(locale, InventoryRuleErrorCodes.NAME_EMPTY);
		}
		String s = raw.toString().trim();
		if (s.isEmpty()) {
			throw badRequest(locale, InventoryRuleErrorCodes.NAME_EMPTY);
		}
		return s.length() > 64 ? s.substring(0, 64) : s;
	}

	private static <T> List<Long> relIds(List<T> rels, java.util.function.Function<T, Long> extractor) {
		LinkedHashSet<Long> ids = new LinkedHashSet<>();
		for (T rel : rels) {
			Long id = extractor.apply(rel);
			if (id != null) {
				ids.add(id);
			}
		}
		return new ArrayList<>(ids);
	}

	private static List<Map<String, Object>> mapDistributorRows(List<InventoryRuleOverrideDistributorRow> rows) {
		List<Map<String, Object>> list = new ArrayList<>();
		for (InventoryRuleOverrideDistributorRow rel : rows) {
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("distributor_id", rel.getDistributorId());
			row.put("name", rel.getName() == null ? "" : rel.getName());
			row.put("shop_code", rel.getShopCode() == null ? "" : rel.getShopCode());
			row.put("is_valid", rel.getIsValid() == null ? "" : rel.getIsValid());
			list.add(row);
		}
		return list;
	}

	private static List<Map<String, Object>> mapGoodsRows(List<InventoryRuleOverrideGoodsRow> rows) {
		List<Map<String, Object>> list = new ArrayList<>();
		for (InventoryRuleOverrideGoodsRow rel : rows) {
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("goods_id", rel.getGoodsId());
			row.put("item_id", rel.getItemId());
			row.put("item_name", rel.getItemName() == null ? "" : rel.getItemName());
			row.put("goods_bn", rel.getGoodsBn() == null ? "" : rel.getGoodsBn());
			row.put("pics", GoodsItemsListRowMapper.resolvePicsForListRow(rel.getPics()));
			list.add(row);
		}
		return list;
	}

	private static Map<String, Object> savedResult(long ruleId, long configVersion, int updated, boolean deleted) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("result", Boolean.TRUE);
		out.put("deleted", deleted);
		out.put("rule_id", ruleId);
		out.put("config_version", configVersion);
		out.put("updated", updated);
		return out;
	}

	private BadRequestException badRequest(Locale locale, String errorCode) {
		return new BadRequestException(InventoryRuleErrorMessages.message(messageSource, errorCode, locale));
	}

	private BadRequestException conflict(Locale locale) {
		return badRequest(locale, InventoryRuleErrorCodes.CONFIG_VERSION_CONFLICT);
	}
}
