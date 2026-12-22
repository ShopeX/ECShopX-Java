package cn.shopex.ecshopx.goods.service.items;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleErrorCodes;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleErrorMessages;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleObservability;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleOverrideService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 云店线上规则感知库存服务（ECX-11188，F-235）。
 *
 * <ul>
 *   <li>合并可售：按生效规则求启用来源的库存和（未启用来源不计入，AC-001/003）；
 *   <li>原子扣减：双来源按优先级分摊，库存不足时两池均不扣减；单来源使用 Redis-first 单池扣减；
 *   <li>分池返还：按订单行记录的 {@code store_pool_num} 回补各池（规则变更不回写历史订单，
 *       F-237 AC-004）。
 * </ul>
 *
 * <p>Redis 键与 {@link ItemStoreService} 一致：仓库池 {@code item_store:{itemId}}，
 * 供应商仓库池 {@code supplier_item_store:{supplierItemId}}，门店池
 * {@code item_store:{distributorId}_{itemId}}。DB 分别回写 {@code items.store}、
 * {@code supplier_items.store} 和 {@code distributor_items.store}。
 */
@Service
public class OnlineRuleInventoryService {

	// 两池在同一次 Redis 执行中检查并扣减，库存不足时保持原值。
	private static final DefaultRedisScript<List> DEDUCT_POOLS = new DefaultRedisScript<>(
			"local need = tonumber(ARGV[1]) "
					+ "local first = math.max(0, tonumber(redis.call('GET', KEYS[1])) or 0) "
					+ "local second = math.max(0, tonumber(redis.call('GET', KEYS[2])) or 0) "
					+ "if first + second < need then return {} end "
					+ "local taken = math.min(first, need) "
					+ "local remainder = need - taken "
					+ "redis.call('DECRBY', KEYS[1], taken) "
					+ "redis.call('DECRBY', KEYS[2], remainder) "
					+ "return {taken, remainder, first - taken, second - remainder}",
			List.class);

	private final InventoryRuleOverrideService inventoryRuleOverrideService;

	private final StringRedisTemplate companysRedisTemplate;

	private final ItemsMapper itemsMapper;

	private final DistributorItemsMapper distributorItemsMapper;

	private final ItemStoreService itemStoreService;

	private final SupplierItemStoreService supplierItemStoreService;

	private final InventoryRuleObservability observability;

	private final MessageSource messageSource;

	public OnlineRuleInventoryService(
			InventoryRuleOverrideService inventoryRuleOverrideService,
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate,
			ItemsMapper itemsMapper,
			DistributorItemsMapper distributorItemsMapper,
			ItemStoreService itemStoreService,
			SupplierItemStoreService supplierItemStoreService,
			InventoryRuleObservability observability,
			MessageSource messageSource) {
		this.inventoryRuleOverrideService = inventoryRuleOverrideService;
		this.companysRedisTemplate = companysRedisTemplate;
		this.itemsMapper = itemsMapper;
		this.distributorItemsMapper = distributorItemsMapper;
		this.itemStoreService = itemStoreService;
		this.supplierItemStoreService = supplierItemStoreService;
		this.observability = observability != null ? observability : new InventoryRuleObservability();
		this.messageSource = messageSource;
	}

	/** 生效来源（覆盖 > 全局）。读失败抛明确错误，禁止用未知库存继续（F-238 AC-003）。 */
	public EffectiveSource effectiveSource(long companyId, long distributorId, long itemId) {
		try {
			return inventoryRuleOverrideService.getEffectiveSource(companyId, distributorId, itemId);
		} catch (ResourceException ex) {
			throw ex;
		} catch (RuntimeException ex) {
			observability.ruleReadFail(
					companyId, "vshop", "unknown", reasonOf(ex), distributorId, itemId);
			throw unavailable();
		}
	}

	/** 合并可售（单商品，可用 = 账面 − 冻结）。 */
	public int mergedSellable(EffectiveSource src, long companyId, long distributorId, long itemId) {
		long warehouse = src.warehouseEnabled() ? readWarehouseAvailable(companyId, itemId) : 0L;
		long store = src.storeEnabled() && distributorId > 0L ? readStorePoolAvailable(companyId, distributorId, itemId) : 0L;
		return (int) Math.min(warehouse + store, Integer.MAX_VALUE);
	}

	/** 合并账面（展示用，不扣冻结）。 */
	public int mergedBook(EffectiveSource src, long companyId, long distributorId, long itemId) {
		long warehouse = src.warehouseEnabled() ? readWarehouseStore(companyId, itemId) : 0L;
		long store = src.storeEnabled() && distributorId > 0L ? readStorePoolStore(companyId, distributorId, itemId) : 0L;
		return (int) Math.min(warehouse + store, Integer.MAX_VALUE);
	}

	/** 合并冻结（展示用，仅计入生效规则启用的池）。 */
	public int mergedFrozen(EffectiveSource src, long companyId, long distributorId, long itemId) {
		long warehouse = src.warehouseEnabled() ? readWarehouseFrozen(companyId, itemId) : 0L;
		long store = src.storeEnabled() && distributorId > 0L ? readStorePoolFrozen(companyId, distributorId, itemId) : 0L;
		return (int) Math.min(warehouse + store, Integer.MAX_VALUE);
	}

	/** 自提/同城可售只计门店池可用库存。 */
	public int storePoolSellable(long companyId, long distributorId, long itemId) {
		if (distributorId <= 0L) {
			return 0;
		}
		return (int) Math.min(readStorePoolAvailable(companyId, distributorId, itemId), Integer.MAX_VALUE);
	}

	/** 合并可售（批量）：列表/详情多 SKU 一次解析来源 + 池库存。 */
	public Map<Long, Integer> mergedSellableBatch(long companyId, long distributorId, List<Long> itemIds) {
		Map<Long, Integer> out = new LinkedHashMap<>();
		if (itemIds == null || itemIds.isEmpty()) {
			return out;
		}
		List<Long> ids = itemIds.stream().filter(id -> id != null && id > 0L).distinct().toList();
		if (ids.isEmpty()) {
			return out;
		}
		Map<Long, EffectiveSource> sources =
				inventoryRuleOverrideService.getEffectiveSourceBatch(companyId, distributorId, ids);
		Map<Long, Long> warehouse = readWarehouseAvailables(companyId, ids);
		Map<Long, Long> storePool = distributorId > 0L
				? readStorePoolAvailables(companyId, distributorId, ids)
				: Map.of();
		for (Long itemId : ids) {
			EffectiveSource src = sources.getOrDefault(itemId, new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL));
			long merged = (src.warehouseEnabled() ? warehouse.getOrDefault(itemId, 0L) : 0L)
					+ (src.storeEnabled() ? storePool.getOrDefault(itemId, 0L) : 0L);
			out.put(itemId, (int) Math.min(merged, Integer.MAX_VALUE));
		}
		return out;
	}

	/** 合并账面（批量，详情/列表 {@code store} 展示）。 */
	public Map<Long, Integer> mergedBookBatch(long companyId, long distributorId, List<Long> itemIds) {
		Map<Long, Integer> out = new LinkedHashMap<>();
		if (itemIds == null || itemIds.isEmpty()) {
			return out;
		}
		List<Long> ids = itemIds.stream().filter(id -> id != null && id > 0L).distinct().toList();
		if (ids.isEmpty()) {
			return out;
		}
		Map<Long, EffectiveSource> sources =
				inventoryRuleOverrideService.getEffectiveSourceBatch(companyId, distributorId, ids);
		Map<Long, Long> warehouse = readWarehouseStores(companyId, ids);
		Map<Long, Long> storePool = distributorId > 0L
				? readStorePoolStores(companyId, distributorId, ids)
				: Map.of();
		for (Long itemId : ids) {
			EffectiveSource src = sources.getOrDefault(itemId, new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL));
			long merged = (src.warehouseEnabled() ? warehouse.getOrDefault(itemId, 0L) : 0L)
					+ (src.storeEnabled() ? storePool.getOrDefault(itemId, 0L) : 0L);
			out.put(itemId, (int) Math.min(merged, Integer.MAX_VALUE));
		}
		return out;
	}

	/** 合并冻结（批量，详情/列表 {@code store_frozen} 与合并账面同一口径）。 */
	public Map<Long, Integer> mergedFrozenBatch(long companyId, long distributorId, List<Long> itemIds) {
		Map<Long, Integer> out = new LinkedHashMap<>();
		if (itemIds == null || itemIds.isEmpty()) {
			return out;
		}
		List<Long> ids = itemIds.stream().filter(id -> id != null && id > 0L).distinct().toList();
		if (ids.isEmpty()) {
			return out;
		}
		Map<Long, EffectiveSource> sources =
				inventoryRuleOverrideService.getEffectiveSourceBatch(companyId, distributorId, ids);
		Map<Long, Long> warehouse = readWarehouseFrozens(companyId, ids);
		Map<Long, Long> storePool = distributorId > 0L
				? readStorePoolFrozens(companyId, distributorId, ids)
				: Map.of();
		for (Long itemId : ids) {
			EffectiveSource src = sources.getOrDefault(itemId, new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL));
			long merged = (src.warehouseEnabled() ? warehouse.getOrDefault(itemId, 0L) : 0L)
					+ (src.storeEnabled() ? storePool.getOrDefault(itemId, 0L) : 0L);
			out.put(itemId, (int) Math.min(merged, Integer.MAX_VALUE));
		}
		return out;
	}

	/**
	 * 云店详情：主 SKU + 规格 SKU 的 {@code store} 改写为线上规则合并账面，
	 * {@code store_frozen} 改写为同一规则下的合并冻结，并重算
	 * {@code item_total_store}（各规格合并后之和；无规格则等于主 {@code store}）。
	 */
	public void applyMergedSellableToDetail(
			Map<String, Object> data, long companyId, long distributorId, long mainItemId) {
		if (data == null || data.isEmpty() || mainItemId < 1L) {
			return;
		}
		List<Long> ids = new ArrayList<>();
		ids.add(mainItemId);
		List<Map<String, Object>> specRows = new ArrayList<>();
		Object specRaw = data.get("spec_items");
		if (specRaw instanceof List<?> list) {
			for (Object o : list) {
				if (!(o instanceof Map<?, ?> rm)) {
					continue;
				}
				@SuppressWarnings("unchecked")
				Map<String, Object> row = (Map<String, Object>) rm;
				long sid = longValOf(row.get("item_id"));
				if (sid > 0L) {
					ids.add(sid);
					specRows.add(row);
				}
			}
		}
		Map<Long, Integer> merged = mergedBookBatch(companyId, distributorId, ids);
		Map<Long, Integer> frozen = mergedFrozenBatch(companyId, distributorId, ids);
		Integer mainMerged = merged.get(mainItemId);
		if (mainMerged != null) {
			data.put("store", mainMerged);
		}
		Integer mainFrozen = frozen.get(mainItemId);
		if (mainFrozen != null) {
			data.put("store_frozen", mainFrozen);
		}
		int total = 0;
		if (specRows.isEmpty()) {
			total = mainMerged != null ? mainMerged : intValOf(data.get("store"));
		} else {
			for (Map<String, Object> row : specRows) {
				long sid = longValOf(row.get("item_id"));
				Integer m = merged.get(sid);
				if (m != null) {
					row.put("store", m);
					total += m;
				} else {
					total += intValOf(row.get("store"));
				}
				Integer f = frozen.get(sid);
				if (f != null) {
					row.put("store_frozen", f);
				}
			}
		}
		data.put("item_total_store", total);
	}

	private static long longValOf(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int intValOf(Object v) {
		long n = longValOf(v);
		if (n > Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		if (n < Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		return (int) n;
	}

	/** 自提/同城扣减仅使用门店池。 */
	public DeductResult deductByStorePoolOnly(long companyId, long itemId, long distributorId, int need) {
		if (need <= 0) {
			return new DeductResult(true, 0, 0);
		}
		try {
			if (distributorId <= 0L) {
				observability.deductFail(
						companyId, "vshop", "store", "no_source", distributorId, itemId);
				return null;
			}
			boolean ok = itemStoreService.minusItemStore(itemId, need, distributorId, true, companyId);
			if (!ok) {
				observability.deductFail(
						companyId, "vshop", "store", "insufficient", distributorId, itemId);
				return null;
			}
			return new DeductResult(true, need, 0);
		} catch (ResourceException ex) {
			throw ex;
		} catch (RuntimeException ex) {
			observability.deductFail(
					companyId, "vshop", "unknown", reasonOf(ex), distributorId, itemId);
			throw unavailable();
		}
	}

	/**
	 * 规则感知扣减。返回扣减分摊；库存不足返回 null（调用方据此拒单，AC-004）。
	 *
	 * <p>供应商商品仓库池使用 supplier_items，门店池使用 distributor_items。
	 */
	@Transactional
	public DeductResult deductByRule(long companyId, long itemId, long distributorId, int need) {
		if (need <= 0) {
			return new DeductResult(true, 0, 0);
		}
		try {
			EffectiveSource src = effectiveSource(companyId, distributorId, itemId);
			if (!src.storeEnabled() && !src.warehouseEnabled()) {
				observability.deductFail(
						companyId, "vshop", "none", "no_source", distributorId, itemId);
				return null;
			}
			DeductResult out;
			if (src.isDualSource()) {
				out = deductDualSource(companyId, itemId, distributorId, need, src.storeFirst());
			} else if (src.storeEnabled()) {
				if (distributorId <= 0L) {
					observability.deductFail(
							companyId, "vshop", "store", "no_distributor", distributorId, itemId);
					return null;
				}
				boolean ok = itemStoreService.minusItemStore(itemId, need, distributorId, true, companyId);
				out = ok ? new DeductResult(true, need, 0) : null;
			} else {
				boolean ok = minusWarehouse(companyId, itemId, need);
				out = ok ? new DeductResult(true, 0, need) : null;
			}
			if (out == null) {
				observability.deductFail(
						companyId,
						"vshop",
						src.storeEnabled() ? "store" : "warehouse",
						"insufficient",
						distributorId,
						itemId);
			}
			return out;
		} catch (ResourceException ex) {
			throw ex;
		} catch (RuntimeException ex) {
			observability.deductFail(
					companyId, "vshop", "unknown", reasonOf(ex), distributorId, itemId);
			throw unavailable();
		}
	}

	/** 双来源按优先级原子扣减，回写失败时返还本次实际扣减量。 */
	private DeductResult deductDualSource(
			long companyId, long itemId, long distributorId, int need, boolean storeFirst) {
		if (distributorId <= 0L) {
			boolean ok = minusWarehouse(companyId, itemId, need);
			return ok ? new DeductResult(true, 0, need) : null;
		}
		String warehouseKey = warehouseKey(companyId, itemId);
		String firstKey = storeFirst ? storeKey(distributorId, itemId) : warehouseKey;
		String secondKey = storeFirst ? warehouseKey : storeKey(distributorId, itemId);
		List<?> result = companysRedisTemplate.execute(DEDUCT_POOLS, List.of(firstKey, secondKey), String.valueOf(need));
		if (result == null || result.isEmpty()) {
			return null;
		}
		int firstTaken = ((Number) result.get(0)).intValue();
		int secondTaken = ((Number) result.get(1)).intValue();
		try {
			if (firstTaken > 0) {
				writeBack(companyId, itemId, distributorId, storeFirst, ((Number) result.get(2)).longValue());
			}
			if (secondTaken > 0) {
				writeBack(companyId, itemId, distributorId, !storeFirst, ((Number) result.get(3)).longValue());
			}
		} catch (RuntimeException ex) {
			increment(firstKey, firstTaken);
			increment(secondKey, secondTaken);
			throw ex;
		}
		return storeFirst
				? new DeductResult(true, firstTaken, secondTaken)
				: new DeductResult(true, secondTaken, firstTaken);
	}

	/** 按订单行记录分池返还：门店池回补 {@code storePoolNum}，其余回补仓库池（AC 取消/售后口径）。 */
	@Transactional
	public void restoreBySplit(long companyId, long itemId, long distributorId, int storePoolNum, int restoreQty) {
		if (restoreQty <= 0) {
			return;
		}
		int storePart = distributorId > 0L ? Math.min(Math.max(storePoolNum, 0), restoreQty) : 0;
		int warehousePart = restoreQty - storePart;
		if (storePart > 0 && !itemStoreService.minusItemStore(itemId, -storePart, distributorId, true, companyId)) {
			throw new ResourceException("门店库存返还失败");
		}
		try {
			if (warehousePart > 0 && !minusWarehouse(companyId, itemId, -warehousePart)) {
				throw new ResourceException("仓库库存返还失败");
			}
		} catch (RuntimeException ex) {
			if (storePart > 0) {
				itemStoreService.minusItemStore(itemId, storePart, distributorId, true, companyId);
			}
			throw ex;
		}
	}

	/**
	 * 店务/POS 收银加购扣减：仅门店池，不跨仓（与加购校验一致）。
	 */
	public DeductResult deductByOfflineStoreOnly(long companyId, long itemId, long distributorId, int need) {
		if (need <= 0) {
			return new DeductResult(true, 0, 0);
		}
		if (distributorId <= 0L) {
			observability.deductFail(
					companyId, "pos", "store", "no_distributor", distributorId, itemId);
			return null;
		}
		try {
			EffectiveSource src = inventoryRuleOverrideService.getOfflineEffectiveSource(companyId, distributorId, itemId);
			if (!src.storeEnabled()) {
				observability.deductFail(
						companyId, "pos", "store", "no_source", distributorId, itemId);
				return null;
			}
			boolean ok = itemStoreService.minusItemStore(itemId, need, distributorId, true, companyId);
			if (!ok) {
				observability.deductFail(
						companyId, "pos", "store", "insufficient", distributorId, itemId);
				return null;
			}
			return new DeductResult(true, need, 0);
		} catch (ResourceException ex) {
			throw ex;
		} catch (RuntimeException ex) {
			observability.ruleReadFail(
					companyId, "pos", "unknown", reasonOf(ex), distributorId, itemId);
			throw unavailable();
		}
	}

	/**
	 * 店务/POS 立即购买扣减：门店无库存且线下仓库规则开启时使用仓库池。
	 */
	@Transactional
	public DeductResult deductByOfflineWarehouseOnly(long companyId, long itemId, long distributorId, int need) {
		if (need <= 0) {
			return new DeductResult(true, 0, 0);
		}
		if (distributorId <= 0L) {
			observability.deductFail(
					companyId, "pos", "warehouse", "no_distributor", distributorId, itemId);
			return null;
		}
		try {
			EffectiveSource src = inventoryRuleOverrideService.getOfflineEffectiveSource(companyId, distributorId, itemId);
			if (!src.offlineWarehouseSellable() || readStorePoolAvailable(companyId, distributorId, itemId) > 0L) {
				observability.deductFail(
						companyId, "pos", "warehouse", "no_source", distributorId, itemId);
				return null;
			}
			boolean ok = minusWarehouse(companyId, itemId, need);
			if (!ok) {
				observability.deductFail(
						companyId, "pos", "warehouse", "insufficient", distributorId, itemId);
				return null;
			}
			return new DeductResult(true, 0, need);
		} catch (ResourceException ex) {
			throw ex;
		} catch (RuntimeException ex) {
			observability.ruleReadFail(
					companyId, "pos", "unknown", reasonOf(ex), distributorId, itemId);
			throw unavailable();
		}
	}

	/** 兼容旧调用：等价 {@link #deductByOfflineStoreOnly}（店务不再跨池扣仓）。 */
	public DeductResult deductByOfflineRule(long companyId, long itemId, long distributorId, int need) {
		return deductByOfflineStoreOnly(companyId, itemId, distributorId, need);
	}

	private ResourceException unavailable() {
		return new ResourceException(
				InventoryRuleErrorMessages.message(
						messageSource, InventoryRuleErrorCodes.SERVICE_UNAVAILABLE));
	}

	private static String reasonOf(Throwable ex) {
		String name = ex.getClass().getSimpleName();
		String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
		String nameLower = name.toLowerCase();
		if (msg.contains("timeout")
				|| msg.contains("timed out")
				|| nameLower.contains("timeout")) {
			return "timeout";
		}
		return name.isEmpty() ? "error" : name;
	}

	private Long increment(String key, long delta) {
		return companysRedisTemplate.opsForValue().increment(key, delta);
	}

	private String warehouseKey(long companyId, long itemId) {
		long supplierItemId = supplierItemId(companyId, itemId);
		return supplierItemId > 0L ? "supplier_item_store:" + supplierItemId : "item_store:" + itemId;
	}

	private long supplierItemId(long companyId, long itemId) {
		Items item = itemsMapper.selectOne(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId).eq(Items::getItemId, itemId));
		return item != null && item.getSupplierItemId() != null ? item.getSupplierItemId().longValue() : 0L;
	}

	private boolean minusWarehouse(long companyId, long itemId, int quantity) {
		long supplierItemId = supplierItemId(companyId, itemId);
		return supplierItemId > 0L
				? supplierItemStoreService.minusSupplierItemStore(supplierItemId, quantity, companyId)
				: itemStoreService.minusItemStore(itemId, quantity, 0L, false, companyId);
	}

	private String storeKey(long distributorId, long itemId) {
		return "item_store:" + distributorId + "_" + itemId;
	}

	private void writeBack(
			long companyId, long itemId, long distributorId, boolean isStorePool, long newStore) {
		int storeInt = (int) Math.min(newStore, Integer.MAX_VALUE);
		if (isStorePool && distributorId > 0L) {
			int rows = distributorItemsMapper.update(null, new LambdaUpdateWrapper<DistributorItems>()
					.eq(DistributorItems::getCompanyId, companyId)
					.eq(DistributorItems::getDistributorId, distributorId)
					.eq(DistributorItems::getItemId, itemId)
					.set(DistributorItems::getStore, (long) storeInt));
			if (rows < 1) {
				throw new ResourceException("门店商品库存记录不存在");
			}
		} else if (!isStorePool) {
			long supplierItemId = supplierItemId(companyId, itemId);
			if (supplierItemId > 0L) {
				supplierItemStoreService.writeStoreToDb(companyId, supplierItemId, storeInt);
			} else {
				int rows = itemsMapper.update(null, new LambdaUpdateWrapper<Items>()
						.eq(Items::getCompanyId, companyId)
						.eq(Items::getItemId, itemId)
						.set(Items::getStore, storeInt));
				if (rows < 1) {
					throw new ResourceException("商品库存记录不存在");
				}
			}
		}
	}

	private long readWarehouseStore(long companyId, long itemId) {
		Items item = itemsMapper.selectOne(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId)
				.eq(Items::getItemId, itemId));
		if (item != null && item.getSupplierItemId() != null && item.getSupplierItemId() > 0) {
			return supplierItemStoreService.getStoreFromDb(companyId, item.getSupplierItemId().longValue());
		}
		return item == null || item.getStore() == null ? 0L : item.getStore();
	}

	private long readWarehouseFrozen(long companyId, long itemId) {
		Items item = itemsMapper.selectOne(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId)
				.eq(Items::getItemId, itemId));
		if (item != null && item.getSupplierItemId() != null && item.getSupplierItemId() > 0) {
			return supplierItemStoreService.getFrozenFromDb(companyId, item.getSupplierItemId().longValue());
		}
		return item == null || item.getStoreFrozen() == null ? 0L : item.getStoreFrozen();
	}

	private long readWarehouseAvailable(long companyId, long itemId) {
		Items item = itemsMapper.selectOne(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId)
				.eq(Items::getItemId, itemId));
		if (item != null && item.getSupplierItemId() != null && item.getSupplierItemId() > 0) {
			return supplierItemStoreService.getAvailableFromDb(companyId, item.getSupplierItemId().longValue());
		}
		int book = item == null || item.getStore() == null ? 0 : item.getStore();
		int frozen = item == null || item.getStoreFrozen() == null ? 0 : item.getStoreFrozen();
		return Math.max(0, book - frozen);
	}

	private long readStorePoolStore(long companyId, long distributorId, long itemId) {
		DistributorItems rel = distributorItemsMapper.selectOne(new LambdaQueryWrapper<DistributorItems>()
				.eq(DistributorItems::getCompanyId, companyId)
				.eq(DistributorItems::getDistributorId, distributorId)
				.eq(DistributorItems::getItemId, itemId));
		return rel == null || rel.getStore() == null ? 0L : rel.getStore();
	}

	private long readStorePoolFrozen(long companyId, long distributorId, long itemId) {
		DistributorItems rel = distributorItemsMapper.selectOne(new LambdaQueryWrapper<DistributorItems>()
				.eq(DistributorItems::getCompanyId, companyId)
				.eq(DistributorItems::getDistributorId, distributorId)
				.eq(DistributorItems::getItemId, itemId));
		return rel == null || rel.getStoreFrozen() == null ? 0L : rel.getStoreFrozen();
	}

	private long readStorePoolAvailable(long companyId, long distributorId, long itemId) {
		DistributorItems rel = distributorItemsMapper.selectOne(new LambdaQueryWrapper<DistributorItems>()
				.eq(DistributorItems::getCompanyId, companyId)
				.eq(DistributorItems::getDistributorId, distributorId)
				.eq(DistributorItems::getItemId, itemId));
		long book = rel == null || rel.getStore() == null ? 0L : rel.getStore();
		long frozen = rel == null || rel.getStoreFrozen() == null ? 0L : rel.getStoreFrozen();
		return Math.max(0L, book - frozen);
	}

	private Map<Long, Long> readWarehouseStores(long companyId, List<Long> itemIds) {
		Map<Long, Long> out = new HashMap<>();
		for (Items item : itemsMapper.selectList(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId)
				.in(Items::getItemId, itemIds))) {
			long stock = item.getSupplierItemId() != null && item.getSupplierItemId() > 0
					? supplierItemStoreService.getStoreFromDb(companyId, item.getSupplierItemId().longValue())
					: item.getStore() == null ? 0L : item.getStore();
			out.put(item.getItemId(), stock);
		}
		return out;
	}

	private Map<Long, Long> readWarehouseFrozens(long companyId, List<Long> itemIds) {
		Map<Long, Long> out = new HashMap<>();
		for (Items item : itemsMapper.selectList(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId)
				.in(Items::getItemId, itemIds))) {
			long frozen = item.getSupplierItemId() != null && item.getSupplierItemId() > 0
					? supplierItemStoreService.getFrozenFromDb(companyId, item.getSupplierItemId().longValue())
					: item.getStoreFrozen() == null ? 0L : item.getStoreFrozen();
			out.put(item.getItemId(), frozen);
		}
		return out;
	}

	private Map<Long, Long> readWarehouseAvailables(long companyId, List<Long> itemIds) {
		Map<Long, Long> out = new HashMap<>();
		for (Items item : itemsMapper.selectList(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId)
				.in(Items::getItemId, itemIds))) {
			long stock = item.getSupplierItemId() != null && item.getSupplierItemId() > 0
					? supplierItemStoreService.getAvailableFromDb(companyId, item.getSupplierItemId().longValue())
					: Math.max(0, (item.getStore() == null ? 0 : item.getStore())
							- (item.getStoreFrozen() == null ? 0 : item.getStoreFrozen()));
			out.put(item.getItemId(), stock);
		}
		return out;
	}

	private Map<Long, Long> readStorePoolStores(long companyId, long distributorId, List<Long> itemIds) {
		Map<Long, Long> out = new HashMap<>();
		for (DistributorItems rel : distributorItemsMapper.selectList(new LambdaQueryWrapper<DistributorItems>()
				.eq(DistributorItems::getCompanyId, companyId)
				.eq(DistributorItems::getDistributorId, distributorId)
				.in(DistributorItems::getItemId, itemIds))) {
			out.put(rel.getItemId(), rel.getStore() == null ? 0L : rel.getStore());
		}
		return out;
	}

	private Map<Long, Long> readStorePoolFrozens(long companyId, long distributorId, List<Long> itemIds) {
		Map<Long, Long> out = new HashMap<>();
		for (DistributorItems rel : distributorItemsMapper.selectList(new LambdaQueryWrapper<DistributorItems>()
				.eq(DistributorItems::getCompanyId, companyId)
				.eq(DistributorItems::getDistributorId, distributorId)
				.in(DistributorItems::getItemId, itemIds))) {
			out.put(rel.getItemId(), rel.getStoreFrozen() == null ? 0L : rel.getStoreFrozen());
		}
		return out;
	}

	private Map<Long, Long> readStorePoolAvailables(long companyId, long distributorId, List<Long> itemIds) {
		Map<Long, Long> out = new HashMap<>();
		for (DistributorItems rel : distributorItemsMapper.selectList(new LambdaQueryWrapper<DistributorItems>()
				.eq(DistributorItems::getCompanyId, companyId)
				.eq(DistributorItems::getDistributorId, distributorId)
				.in(DistributorItems::getItemId, itemIds))) {
			long book = rel.getStore() == null ? 0L : rel.getStore();
			long frozen = rel.getStoreFrozen() == null ? 0L : rel.getStoreFrozen();
			out.put(rel.getItemId(), Math.max(0L, book - frozen));
		}
		return out;
	}

	/** 扣减分摊结果。 */
	public record DeductResult(boolean ok, int storePool, int warehousePool) {
	}
}
