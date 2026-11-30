package cn.shopex.ecshopx.goods.service.inventoryrule;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverride;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideDistributor;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideItem;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleGlobalMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideDistributorMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideItemMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideMapper;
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
 * <p>模型（ECX-11183 冻结方案）：规则头 {@link InventoryRuleOverride} + 商品关联
 * {@link InventoryRuleOverrideItem}（`uk(company_id, item_id)` 商品维度唯一）+ 门店关联
 * {@link InventoryRuleOverrideDistributor}（门店可重复出现在多个规则）。
 *
 * <p>语义：
 *
 * <ul>
 *   <li>规则只影响其关联的（门店， 商品）对；未命中的对象读全局（AC-001）
 *   <li>商品冲突三层防线：保存前「设置重复」校验（AC-003/004/005）+ DB 唯一键兜底 +
 *       规则级 {@code config_version} 乐观锁（AC-007）
 *   <li>「全部商品」规则与任何已有覆盖规则互斥（AC-004），同公司最多 1 条
 *   <li>恢复全局（AC-006）= 编辑规则移出商品（移空则删规则）或整条删除规则，无独立接口
 * </ul>
 */
@Service
public class InventoryRuleOverrideService {

	private static final String SOURCE_GLOBAL = "global";

	private static final String SOURCE_CUSTOM = "custom";

	private final InventoryRuleOverrideMapper overrideMapper;

	private final InventoryRuleOverrideItemMapper overrideItemMapper;

	private final InventoryRuleOverrideDistributorMapper overrideDistributorMapper;

	private final InventoryRuleGlobalMapper inventoryRuleGlobalMapper;

	private final ItemsMapper itemsMapper;

	private final DistributorItemsMapper distributorItemsMapper;

	private final GlobalInventoryRuleService globalInventoryRuleService;

	private final MessageSource messageSource;

	private final InventoryRuleObservability observability;

	public InventoryRuleOverrideService(
			InventoryRuleOverrideMapper overrideMapper,
			InventoryRuleOverrideItemMapper overrideItemMapper,
			InventoryRuleOverrideDistributorMapper overrideDistributorMapper,
			InventoryRuleGlobalMapper inventoryRuleGlobalMapper,
			ItemsMapper itemsMapper,
			DistributorItemsMapper distributorItemsMapper,
			GlobalInventoryRuleService globalInventoryRuleService,
			MessageSource messageSource) {
		this(
				overrideMapper,
				overrideItemMapper,
				overrideDistributorMapper,
				inventoryRuleGlobalMapper,
				itemsMapper,
				distributorItemsMapper,
				globalInventoryRuleService,
				messageSource,
				new InventoryRuleObservability());
	}

	@Autowired
	public InventoryRuleOverrideService(
			InventoryRuleOverrideMapper overrideMapper,
			InventoryRuleOverrideItemMapper overrideItemMapper,
			InventoryRuleOverrideDistributorMapper overrideDistributorMapper,
			InventoryRuleGlobalMapper inventoryRuleGlobalMapper,
			ItemsMapper itemsMapper,
			DistributorItemsMapper distributorItemsMapper,
			GlobalInventoryRuleService globalInventoryRuleService,
			MessageSource messageSource,
			InventoryRuleObservability observability) {
		this.overrideMapper = overrideMapper;
		this.overrideItemMapper = overrideItemMapper;
		this.overrideDistributorMapper = overrideDistributorMapper;
		this.inventoryRuleGlobalMapper = inventoryRuleGlobalMapper;
		this.itemsMapper = itemsMapper;
		this.distributorItemsMapper = distributorItemsMapper;
		this.globalInventoryRuleService = globalInventoryRuleService;
		this.messageSource = messageSource;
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
	 * POS onsale 列表级「线下仓库库存」开关：读公司全局规则（行级仍按 {@link #getOfflineEffectiveSource}）。
	 */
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
		InventoryRuleGlobal global = inventoryRuleGlobalMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleGlobal>()
						.eq(InventoryRuleGlobal::getCompanyId, companyId));
		EffectiveSource globalSrc = globalSource(global);
		Map<Long, EffectiveSource> out = new HashMap<>();
		List<InventoryRuleOverrideItem> rels = overrideItemMapper.selectList(
				new LambdaQueryWrapper<InventoryRuleOverrideItem>()
						.eq(InventoryRuleOverrideItem::getCompanyId, companyId)
						.eq(distributorId > 0L, InventoryRuleOverrideItem::getDistributorId, distributorId)
						.in(InventoryRuleOverrideItem::getItemId, itemIds));
		Map<Long, Long> itemRule = new HashMap<>();
		Set<Long> ruleIds = new HashSet<>();
		for (InventoryRuleOverrideItem rel : rels) {
			if (rel.getItemId() != null && rel.getRuleId() != null) {
				itemRule.put(rel.getItemId(), rel.getRuleId());
				ruleIds.add(rel.getRuleId());
			}
		}
		Map<Long, InventoryRuleOverride> rules = new HashMap<>();
		if (!ruleIds.isEmpty()) {
			for (InventoryRuleOverride rule : overrideMapper.selectList(
					new LambdaQueryWrapper<InventoryRuleOverride>()
							.eq(InventoryRuleOverride::getCompanyId, companyId)
							.in(InventoryRuleOverride::getId, ruleIds))) {
				rules.put(rule.getId(), rule);
			}
		}
		InventoryRuleOverride allItems = overrideMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleOverride>()
						.eq(InventoryRuleOverride::getCompanyId, companyId)
						.eq(InventoryRuleOverride::getIsAllItems, true)
						.last("LIMIT 1"));
		boolean allItemsCovers = allItems != null
				&& distributorId > 0L
				&& distributorInRule(companyId, allItems.getId(), distributorId);
		for (Long itemId : itemIds) {
			Long rid = itemRule.get(itemId);
			if (rid != null && rules.containsKey(rid)) {
				out.put(itemId, fromRule(rules.get(rid), EffectiveSource.SOURCE_CUSTOM));
				continue;
			}
			if (allItemsCovers && allItems != null) {
				out.put(itemId, fromRule(allItems, EffectiveSource.SOURCE_CUSTOM));
				continue;
			}
			out.put(itemId, globalSrc);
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
		// ECX-11192 路线A：商品关联按（公司， 门店， 商品）三键直接命中
		InventoryRuleOverrideItem itemRel =
				overrideItemMapper.selectOne(
						new LambdaQueryWrapper<InventoryRuleOverrideItem>()
								.eq(InventoryRuleOverrideItem::getCompanyId, companyId)
								.eq(InventoryRuleOverrideItem::getDistributorId, distributorId)
								.eq(InventoryRuleOverrideItem::getItemId, itemId));
		if (itemRel != null) {
			return overrideMapper.selectById(itemRel.getRuleId());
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
		List<InventoryRuleOverrideItem> itemRels = records.isEmpty()
				? List.of()
				: overrideItemMapper.selectList(
						new LambdaQueryWrapper<InventoryRuleOverrideItem>()
								.eq(InventoryRuleOverrideItem::getCompanyId, companyId)
								.in(InventoryRuleOverrideItem::getRuleId, ruleIds(records)));
		Map<Long, Long> itemCounts = countByRule(itemRels);
		Map<Long, Long> distributorCounts = countByRule(
				records.isEmpty()
						? List.of()
						: overrideDistributorMapper.selectList(
								new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
										.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
										.in(InventoryRuleOverrideDistributor::getRuleId, ruleIds(records))));
		Map<Long, Long> itemDistributorCounts = countDistinctDistributorsByRule(itemRels);
		for (InventoryRuleOverride rule : result.getRecords()) {
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("rule_id", rule.getId());
			row.put("name", rule.getName() == null ? "" : rule.getName());
			row.put("is_all_items", Boolean.TRUE.equals(rule.getIsAllItems()));
			row.put("item_count", itemCounts.getOrDefault(rule.getId(), 0L));
			long distCount = distributorCounts.getOrDefault(rule.getId(), 0L);
			if (distCount == 0L) {
				// 迁移早期只写了 item.distributor_id：回退用商品对上的门店去重计数
				distCount = itemDistributorCounts.getOrDefault(rule.getId(), 0L);
			}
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
		Long pairCount = overrideItemMapper.selectCount(
				new LambdaQueryWrapper<InventoryRuleOverrideItem>()
						.eq(InventoryRuleOverrideItem::getCompanyId, companyId));
		observability.coverage(
				companyId,
				ruleCount == null ? 0 : ruleCount.intValue(),
				pairCount == null ? 0 : pairCount.intValue());
	}

	/** 规则详情：规则头 + 商品 ID 列表 + 门店 ID 列表（admin 编辑弹窗回显）。 */
	public Map<String, Object> getRuleDetail(long companyId, long ruleId) {
		InventoryRuleOverride rule = requireRule(companyId, ruleId);
		List<InventoryRuleOverrideItem> itemRels = overrideItemMapper.selectList(
				new LambdaQueryWrapper<InventoryRuleOverrideItem>()
						.eq(InventoryRuleOverrideItem::getCompanyId, companyId)
						.eq(InventoryRuleOverrideItem::getRuleId, ruleId));
		List<Long> itemIds = relIds(itemRels, InventoryRuleOverrideItem::getItemId);
		List<Long> distributorIds = relIds(
				overrideDistributorMapper.selectList(
						new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
								.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
								.eq(InventoryRuleOverrideDistributor::getRuleId, ruleId)),
				InventoryRuleOverrideDistributor::getDistributorId);
		if (distributorIds.isEmpty()) {
			// 迁移早期只写了 item.distributor_id：详情回退去重门店，便于编辑回显
			distributorIds = relIds(itemRels, InventoryRuleOverrideItem::getDistributorId);
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("rule_id", rule.getId());
		out.put("name", rule.getName() == null ? "" : rule.getName());
		out.put("is_all_items", Boolean.TRUE.equals(rule.getIsAllItems()));
		out.put("item_ids", itemIds);
		out.put("distributor_ids", distributorIds);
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
	@Transactional
	public Map<String, Object> saveRule(long companyId, Map<String, Object> input) {
		Locale locale = LocaleContextHolder.getLocale();
		InventoryRuleSaveRules.NormalizedRule source =
				InventoryRuleSaveRules.normalize(input, messageSource, locale);
		int now = (int) (Instant.now().getEpochSecond());

		Set<Long> distributorIds = requiredIds(input.get("distributor_ids"));
		if (distributorIds.isEmpty()) {
			throw badRequest(locale, InventoryRuleErrorCodes.DISTRIBUTOR_EMPTY);
		}
		String name = parseRuleName(input.get("name"), locale);
		boolean isAllItems = InventoryRuleSaveRules.truthy(input.get("is_all_items"), false);

		Long ruleId = parsePositiveId(input.get("rule_id"));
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

		Set<Long> itemIds;
		if (isAllItems) {
			// F-233 AC-004：全部商品规则与任何已有覆盖规则互斥（同公司最多 1 条）
			Long otherRules = overrideMapper.selectCount(
					new LambdaQueryWrapper<InventoryRuleOverride>()
							.eq(InventoryRuleOverride::getCompanyId, companyId)
							.ne(ruleId != null, InventoryRuleOverride::getId, ruleId));
			if (otherRules != null && otherRules > 0L) {
				throw badRequest(locale, InventoryRuleErrorCodes.ALL_ITEMS_CONFLICT);
			}
			itemIds = Set.of();
		} else {
			itemIds = parseItemIds(input.get("item_ids"));
			if (itemIds.isEmpty() && existing != null) {
				// AC-006 终态：商品移空 = 该规则整体退出覆盖，恢复全局
				deleteRuleRow(companyId, existing.getId());
				Map<String, Object> out = new LinkedHashMap<>();
				out.put("result", Boolean.TRUE);
				out.put("deleted", Boolean.TRUE);
				out.put("rule_id", existing.getId());
				return out;
			}
			if (itemIds.isEmpty()) {
				throw badRequest(locale, InventoryRuleErrorCodes.ITEM_EMPTY);
			}
			validateItems(companyId, itemIds);
			validateItemsSynced(companyId, distributorIds, itemIds);
			validateItemsNotOwned(companyId, distributorIds, itemIds, ruleId);
		}

		if (existing == null) {
			return insertRule(companyId, source, name, isAllItems, distributorIds, itemIds, now, locale);
		}
		return updateRule(companyId, existing, source, name, isAllItems, distributorIds, itemIds, now, locale);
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

	private Map<String, Object> insertRule(
			long companyId,
			InventoryRuleSaveRules.NormalizedRule source,
			String name,
			boolean isAllItems,
			Set<Long> distributorIds,
			Set<Long> itemIds,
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
		insertRels(companyId, rule.getId(), distributorIds, itemIds, now, locale);
		return savedResult(rule.getId(), 1L, now, false);
	}

	private Map<String, Object> updateRule(
			long companyId,
			InventoryRuleOverride existing,
			InventoryRuleSaveRules.NormalizedRule source,
			String name,
			boolean isAllItems,
			Set<Long> distributorIds,
			Set<Long> itemIds,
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
		overrideItemMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideItem>()
						.eq(InventoryRuleOverrideItem::getCompanyId, companyId)
						.eq(InventoryRuleOverrideItem::getRuleId, existing.getId()));
		overrideDistributorMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
						.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
						.eq(InventoryRuleOverrideDistributor::getRuleId, existing.getId()));
		insertRels(companyId, existing.getId(), distributorIds, itemIds, now, locale);
		return savedResult(existing.getId(), dbVersion + 1L, now, false);
	}

	private void insertRels(
			long companyId, long ruleId, Set<Long> distributorIds, Set<Long> itemIds, int now, Locale locale) {
		try {
			for (Long distributorId : distributorIds) {
				InventoryRuleOverrideDistributor rel = new InventoryRuleOverrideDistributor();
				rel.setCompanyId(companyId);
				rel.setRuleId(ruleId);
				rel.setDistributorId(distributorId);
				rel.setCreated(now);
				overrideDistributorMapper.insert(rel);
			}
			// ECX-11192 路线A：商品关联按（门店， 商品）对写入（uk company+distributor+item）
			for (Long distributorId : distributorIds) {
				for (Long itemId : itemIds) {
					InventoryRuleOverrideItem rel = new InventoryRuleOverrideItem();
					rel.setCompanyId(companyId);
					rel.setRuleId(ruleId);
					rel.setDistributorId(distributorId);
					rel.setItemId(itemId);
					rel.setCreated(now);
					overrideItemMapper.insert(rel);
				}
			}
		} catch (DuplicateKeyException e) {
			// 并发下另一规则/请求先占了同一（门店， 商品）对（uk company+distributor+item）——按「设置重复」口径
			throw badRequest(locale, InventoryRuleErrorCodes.ITEM_CONFLICT);
		}
	}

	private void deleteRuleRow(long companyId, long ruleId) {
		overrideItemMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideItem>()
						.eq(InventoryRuleOverrideItem::getCompanyId, companyId)
						.eq(InventoryRuleOverrideItem::getRuleId, ruleId));
		overrideDistributorMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverrideDistributor>()
						.eq(InventoryRuleOverrideDistributor::getCompanyId, companyId)
						.eq(InventoryRuleOverrideDistributor::getRuleId, ruleId));
		overrideMapper.delete(
				new LambdaQueryWrapper<InventoryRuleOverride>()
						.eq(InventoryRuleOverride::getCompanyId, companyId)
						.eq(InventoryRuleOverride::getId, ruleId));
	}

	/** 商品本体校验：存在且非供应商商品（items.supplier_item_id>0 视为供应商商品）。 */
	private void validateItems(long companyId, Set<Long> itemIds) {
		List<Items> rows =
				itemsMapper.selectList(
						new LambdaQueryWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.in(Items::getItemId, itemIds));
		for (Items item : rows) {
			if (item.getSupplierItemId() != null && item.getSupplierItemId() > 0) {
				throw badRequest(LocaleContextHolder.getLocale(), InventoryRuleErrorCodes.ITEM_SUPPLIER_FORBIDDEN);
			}
		}
	}

	/** 同步校验：所选（门店， 商品）对必须全部存在于 distribution_distributor_items。 */
	private void validateItemsSynced(long companyId, Set<Long> distributorIds, Set<Long> itemIds) {
		Long synced = distributorItemsMapper.selectCount(
				new LambdaQueryWrapper<DistributorItems>()
						.eq(DistributorItems::getCompanyId, companyId)
						.in(DistributorItems::getDistributorId, distributorIds)
						.in(DistributorItems::getItemId, itemIds));
		long expected = (long) distributorIds.size() * itemIds.size();
		if (synced == null || synced < expected) {
			throw badRequest(LocaleContextHolder.getLocale(), InventoryRuleErrorCodes.ITEM_NOT_SYNCED);
		}
	}

	/** 唯一性校验（AC-003/005）：所选商品只要已归属任何其他规则即「设置重复」，跨门店不放宽。 */
	private void validateItemsNotOwned(
			long companyId, Set<Long> distributorIds, Set<Long> itemIds, Long selfRuleId) {
		// ECX-11192 路线A：（门店， 商品）对唯一；同门店同商品归属其他规则即「设置重复」，
		// 不同门店的同一商品允许各自归属规则（原 AC-005 跨门店唯一语义随路线A取消）
		Long owned = overrideItemMapper.selectCount(
				new LambdaQueryWrapper<InventoryRuleOverrideItem>()
						.eq(InventoryRuleOverrideItem::getCompanyId, companyId)
						.in(InventoryRuleOverrideItem::getDistributorId, distributorIds)
						.in(InventoryRuleOverrideItem::getItemId, itemIds)
						.ne(selfRuleId != null, InventoryRuleOverrideItem::getRuleId, selfRuleId));
		if (owned != null && owned > 0L) {
			throw badRequest(LocaleContextHolder.getLocale(), InventoryRuleErrorCodes.ITEM_CONFLICT);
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

	private static Set<Long> parseItemIds(Object raw) {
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
			if (relObj instanceof InventoryRuleOverrideItem item) {
				ruleId = item.getRuleId();
			} else if (relObj instanceof InventoryRuleOverrideDistributor dist) {
				ruleId = dist.getRuleId();
			} else {
				continue;
			}
			counts.merge(ruleId, 1L, Long::sum);
		}
		return counts;
	}

	/** 按规则统计商品关联上的去重门店数（迁移早期无 distributor 表时的列表回退）。 */
	private static Map<Long, Long> countDistinctDistributorsByRule(List<InventoryRuleOverrideItem> rels) {
		Map<Long, Set<Long>> byRule = new HashMap<>();
		for (InventoryRuleOverrideItem rel : rels) {
			if (rel.getRuleId() == null || rel.getDistributorId() == null) {
				continue;
			}
			byRule.computeIfAbsent(rel.getRuleId(), k -> new LinkedHashSet<>()).add(rel.getDistributorId());
		}
		Map<Long, Long> counts = new HashMap<>();
		for (Map.Entry<Long, Set<Long>> e : byRule.entrySet()) {
			counts.put(e.getKey(), (long) e.getValue().size());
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
