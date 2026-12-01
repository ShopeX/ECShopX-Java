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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 云店线上规则感知库存服务（ECX-11188，F-235）。
 *
 * <ul>
 *   <li>合并可售：按生效规则求启用来源的库存和（未启用来源不计入，AC-001/003）；
 *   <li>原子扣减：双来源按优先级两段式扣减并补偿（先扣优先池、不足部分扣第二池、
 *       第二池不足回滚第一池，AC-002/004）；单来源退化为现有 Redis-first 单池扣减；
 *   <li>分池返还：按订单行记录的 {@code store_pool_num} 回补各池（规则变更不回写历史订单，
 *       F-237 AC-004）。
 * </ul>
 *
 * <p>Redis 键与 {@link ItemStoreService} 一致：仓库池 {@code item_store:{itemId}}，
 * 门店池 {@code item_store:{distributorId}_{itemId}}；DB 回写 {@code items.store} /
 * {@code distributor_items.store}。
 */
@Service
public class OnlineRuleInventoryService {

	private final InventoryRuleOverrideService inventoryRuleOverrideService;

	private final StringRedisTemplate companysRedisTemplate;

	private final ItemsMapper itemsMapper;

	private final DistributorItemsMapper distributorItemsMapper;

	private final ItemStoreService itemStoreService;

	private final InventoryRuleObservability observability;

	private final MessageSource messageSource;

	public OnlineRuleInventoryService(
			InventoryRuleOverrideService inventoryRuleOverrideService,
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate,
			ItemsMapper itemsMapper,
			DistributorItemsMapper distributorItemsMapper,
			ItemStoreService itemStoreService,
			InventoryRuleObservability observability,
			MessageSource messageSource) {
		this.inventoryRuleOverrideService = inventoryRuleOverrideService;
		this.companysRedisTemplate = companysRedisTemplate;
		this.itemsMapper = itemsMapper;
		this.distributorItemsMapper = distributorItemsMapper;
		this.itemStoreService = itemStoreService;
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

	/** 合并可售（单商品，DB 口径，与展示/加购校验一致）。 */
	public int mergedSellable(EffectiveSource src, long companyId, long distributorId, long itemId) {
		long warehouse = src.warehouseEnabled() ? readWarehouseStore(companyId, itemId) : 0L;
		long store = src.storeEnabled() && distributorId > 0L ? readStorePoolStore(companyId, distributorId, itemId) : 0L;
		return (int) Math.min(warehouse + store, Integer.MAX_VALUE);
	}

	/**
	 * 自提/同城可售：只计门店池。生效规则（覆盖或全局）未开线上门店库存 → 0；
	 * 已开启则读 distributor_items 门店库存（不含仓库池）。
	 */
	public int storePoolSellable(long companyId, long distributorId, long itemId) {
		EffectiveSource src = effectiveSource(companyId, distributorId, itemId);
		if (!src.storeEnabled() || distributorId <= 0L) {
			return 0;
		}
		return (int) Math.min(readStorePoolStore(companyId, distributorId, itemId), Integer.MAX_VALUE);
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

	/**
	 * 云店详情：主 SKU + 规格 SKU 的 {@code store} 改写为线上规则合并可售，并重算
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
		Map<Long, Integer> merged = mergedSellableBatch(companyId, distributorId, ids);
		Integer mainMerged = merged.get(mainItemId);
		if (mainMerged != null) {
			data.put("store", mainMerged);
		}
		int total = 0;
		if (specRows.isEmpty()) {
			total = mainMerged != null ? mainMerged : intValOf(data.get("store"));
		} else {
			for (Map<String, Object> row : specRows) {
				Integer m = merged.get(longValOf(row.get("item_id")));
				if (m != null) {
					row.put("store", m);
					total += m;
				} else {
					total += intValOf(row.get("store"));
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

	/**
	 * 自提/同城扣减：仅门店池。规则未开线上门店库存或无门店 ID / 库存不足 → null（拒单）。
	 */
	public DeductResult deductByStorePoolOnly(long companyId, long itemId, long distributorId, int need) {
		if (need <= 0) {
			return new DeductResult(true, 0, 0);
		}
		try {
			EffectiveSource src = effectiveSource(companyId, distributorId, itemId);
			if (!src.storeEnabled() || distributorId <= 0L) {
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
	 * <p>供应商商品由调用方先行走供应商池（规则不适用，F-234 排除口径）。
	 */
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
				boolean ok = itemStoreService.minusItemStore(itemId, need, 0L, false, companyId);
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

	/**
	 * 双来源两段式扣减：先扣优先池，不足部分扣第二池；第二池不足回滚第一池（AC-002/004）。
	 * 每步 INCRBY 原子，扣后回写对应 DB store（与 {@link ItemStoreService} 同口径）。
	 */
	private DeductResult deductDualSource(
			long companyId, long itemId, long distributorId, int need, boolean storeFirst) {
		String firstKey = storeFirst ? storeKey(distributorId, itemId) : warehouseKey(itemId);
		String secondKey = storeFirst ? warehouseKey(itemId) : storeKey(distributorId, itemId);
		boolean firstIsStore = storeFirst;

		Long newFirst = increment(firstKey, -need);
		if (newFirst != null && newFirst >= 0L) {
			writeBack(companyId, itemId, distributorId, firstIsStore, newFirst);
			return firstIsStore ? new DeductResult(true, need, 0) : new DeductResult(true, 0, need);
		}
		// 第一池不足：firstTaken = 扣前值（newFirst + need），且第一池清零
		long firstTaken = newFirst == null ? 0L : newFirst + need;
		long remainder = need - firstTaken;
		if (remainder <= 0L) {
			// 理论不可达（remainder=0 当且仅当 newFirst=0 已走 full 分支），防御性按失败处理
			increment(firstKey, need);
			return null;
		}
		Long newSecond = increment(secondKey, -remainder);
		if (newSecond == null || newSecond < 0L) {
			// 第二池不足：整单回滚（AC-004）。第一池按 +need 撤销整次 INCRBY(-need)；
			// 第二池若已扣成负，按 +remainder 撤销。
			increment(firstKey, need);
			if (newSecond != null && newSecond < 0L) {
				increment(secondKey, remainder);
			}
			return null;
		}
		// 第一池 INCRBY(-need) 后可能为负：补回到 0，避免 Redis 残留负数
		if (newFirst != null && newFirst < 0L) {
			increment(firstKey, -newFirst);
		}
		writeBack(companyId, itemId, distributorId, firstIsStore, 0L);
		writeBack(companyId, itemId, distributorId, !firstIsStore, newSecond);
		return firstIsStore
				? new DeductResult(true, (int) firstTaken, (int) remainder)
				: new DeductResult(true, (int) remainder, (int) firstTaken);
	}

	/** 按订单行记录分池返还：门店池回补 {@code storePoolNum}，其余回补仓库池（AC 取消/售后口径）。 */
	public void restoreBySplit(long companyId, long itemId, long distributorId, int storePoolNum, int restoreQty) {
		if (restoreQty <= 0) {
			return;
		}
		int storePart = distributorId > 0L ? Math.min(Math.max(storePoolNum, 0), restoreQty) : 0;
		int warehousePart = restoreQty - storePart;
		if (storePart > 0) {
			itemStoreService.minusItemStore(itemId, -storePart, distributorId, true, companyId);
		}
		if (warehousePart > 0) {
			itemStoreService.minusItemStore(itemId, -warehousePart, 0L, false, companyId);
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
	 * 店务/POS 立即购买扣减：仅总部仓库池（items.store），须线下仓库规则开启（与 fastbuy 校验一致）。
	 */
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
			if (!src.offlineWarehouseSellable()) {
				observability.deductFail(
						companyId, "pos", "warehouse", "no_source", distributorId, itemId);
				return null;
			}
			boolean ok = itemStoreService.minusItemStore(itemId, need, 0L, false, companyId);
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

	private String warehouseKey(long itemId) {
		return "item_store:" + itemId;
	}

	private String storeKey(long distributorId, long itemId) {
		return "item_store:" + distributorId + "_" + itemId;
	}

	private void writeBack(
			long companyId, long itemId, long distributorId, boolean isStorePool, long newStore) {
		int storeInt = (int) Math.min(newStore, Integer.MAX_VALUE);
		if (isStorePool && distributorId > 0L) {
			distributorItemsMapper.update(null, new LambdaUpdateWrapper<DistributorItems>()
					.eq(DistributorItems::getCompanyId, companyId)
					.eq(DistributorItems::getDistributorId, distributorId)
					.eq(DistributorItems::getItemId, itemId)
					.set(DistributorItems::getStore, (long) storeInt));
		} else if (!isStorePool) {
			itemsMapper.update(null, new LambdaUpdateWrapper<Items>()
					.eq(Items::getCompanyId, companyId)
					.eq(Items::getItemId, itemId)
					.set(Items::getStore, storeInt));
		}
	}

	private long readWarehouseStore(long companyId, long itemId) {
		Items item = itemsMapper.selectOne(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId)
				.eq(Items::getItemId, itemId));
		return item == null || item.getStore() == null ? 0L : item.getStore();
	}

	private long readStorePoolStore(long companyId, long distributorId, long itemId) {
		DistributorItems rel = distributorItemsMapper.selectOne(new LambdaQueryWrapper<DistributorItems>()
				.eq(DistributorItems::getCompanyId, companyId)
				.eq(DistributorItems::getDistributorId, distributorId)
				.eq(DistributorItems::getItemId, itemId));
		return rel == null || rel.getStore() == null ? 0L : rel.getStore();
	}

	private Map<Long, Long> readWarehouseStores(long companyId, List<Long> itemIds) {
		Map<Long, Long> out = new HashMap<>();
		for (Items item : itemsMapper.selectList(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId)
				.in(Items::getItemId, itemIds))) {
			out.put(item.getItemId(), item.getStore() == null ? 0L : item.getStore());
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

	/** 扣减分摊结果。 */
	public record DeductResult(boolean ok, int storePool, int warehousePool) {
	}
}
