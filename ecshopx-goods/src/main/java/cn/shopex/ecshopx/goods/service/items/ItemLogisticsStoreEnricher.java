/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.service.items;

import cn.shopex.ecshopx.distribution.service.DistributorDeliveryCapability;
import cn.shopex.ecshopx.distribution.service.DistributorDeliveryCapabilityService;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 供应商共享库存前台展示：填充 {@code logistics_store}；
 * <strong>仅供应商商品</strong>按店铺/总店配送方式合成展示 {@code store}，自营等非供应商商品保持本地库存。
 * 配送能力按<strong>商品归属</strong>{@code distributor_id} 解析（归属 0=总店），不按请求门店参数。
 * 拼团/秒杀仅保留活动库存、不叠加共享库存；限时特惠按配送能力合成（对齐 platform-inventory-flows）。
 */
@Service
public class ItemLogisticsStoreEnricher {

	/** 拼团/秒杀跳过配送合成；限时特惠走供应商/归属库存展示。 */
	private static final Set<String> ACTIVITY_SKIP_DISPLAY_TYPES = Set.of("group", "single_group", "seckill");

	private final ItemsRepository itemsRepository;
	private final SupplierItemsRepository supplierItemsRepository;
	private final DistributorDeliveryCapabilityService distributorDeliveryCapabilityService;
	private final ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	public ItemLogisticsStoreEnricher(
			ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository,
			DistributorDeliveryCapabilityService distributorDeliveryCapabilityService,
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver) {
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
		this.distributorDeliveryCapabilityService = distributorDeliveryCapabilityService;
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
	}

	public int resolveLogisticsStore(long companyId, Items item) {
		if (item == null || companyId <= 0L) {
			return 0;
		}
		long supplierItemId = item.getSupplierItemId() != null ? item.getSupplierItemId().longValue() : 0L;
		if (supplierItemId <= 0L) {
			return 0;
		}
		return loadSupplierStore(companyId, supplierItemId);
	}

	/** 供应商共享库存冻结数量。 */
	public int resolveLogisticsFrozen(long companyId, Items item) {
		if (item == null || companyId <= 0L) {
			return 0;
		}
		long supplierItemId = item.getSupplierItemId() != null ? item.getSupplierItemId().longValue() : 0L;
		if (supplierItemId <= 0L) {
			return 0;
		}
		SupplierItems row = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
		return row == null || row.getStoreFrozen() == null ? 0 : row.getStoreFrozen();
	}

	/** 加购校验用供应商可用库存 = 账面 − 冻结。 */
	public int resolveLogisticsAvailable(long companyId, Items item) {
		if (item == null || companyId <= 0L) {
			return 0;
		}
		long supplierItemId = item.getSupplierItemId() != null ? item.getSupplierItemId().longValue() : 0L;
		if (supplierItemId <= 0L) {
			return 0;
		}
		return loadSupplierAvailable(companyId, supplierItemId);
	}

	/**
	 * 加购/校验用有效库存：仅供应商商品按归属店配送方式合成本地与共享库存；非供应商直接返回本地库存。
	 * {@code requestDistributorId} 保留兼容，配送解析以 {@link Items#getDistributorId()} 为准。
	 */
	public int combineEffectiveStore(long companyId, long requestDistributorId, int localStore, Items item) {
		if (!isSupplierGoods(item)) {
			return Math.max(localStore, 0);
		}
		long ownerDistributorId = ownerDistributorId(item);
		return combineEffectiveStore(companyId, ownerDistributorId, localStore, resolveLogisticsStore(companyId, item));
	}

	/** 加购可买：本地可用与供应商可用按配送能力合成。 */
	public int combineEffectiveAvailable(long companyId, long requestDistributorId, int localAvailable, Items item) {
		if (!isSupplierGoods(item)) {
			return Math.max(localAvailable, 0);
		}
		long ownerDistributorId = ownerDistributorId(item);
		return combineEffectiveStore(
				companyId, ownerDistributorId, localAvailable, resolveLogisticsAvailable(companyId, item));
	}

	/**
	 * 按给定归属/门店 id 合成（无 Items 时由调用方传入库存所属店；列表店铺覆盖场景传店铺 id）。
	 */
	public int combineEffectiveStore(long companyId, long ownerDistributorId, int localStore, int logisticsStore) {
		DistributorDeliveryCapability cap =
				distributorDeliveryCapabilityService.resolveForFront(companyId, ownerDistributorId);
		return cap.combineDisplayStore(localStore, logisticsStore);
	}

	public Map<Long, Integer> mapLogisticsStoreByPlatformItemIds(long companyId, Collection<Long> platformItemIds) {
		if (companyId <= 0L || platformItemIds == null || platformItemIds.isEmpty()) {
			return Map.of();
		}
		List<Long> ids = platformItemIds.stream().filter(id -> id != null && id > 0L).distinct().toList();
		if (ids.isEmpty()) {
			return Map.of();
		}
		List<Items> rows = itemsRepository.listByCompanyAndItemIdsPreservingOrder(companyId, ids);
		Set<Long> supplierItemIds = new LinkedHashSet<>();
		Map<Long, Long> platformToSupplier = new HashMap<>();
		for (Items it : rows) {
			if (it.getItemId() == null) {
				continue;
			}
			long sid = it.getSupplierItemId() != null ? it.getSupplierItemId().longValue() : 0L;
			if (sid > 0L) {
				supplierItemIds.add(sid);
				platformToSupplier.put(it.getItemId(), sid);
			}
		}
		if (supplierItemIds.isEmpty()) {
			return Map.of();
		}
		Map<Long, Integer> supplierStore = loadSupplierStoreMap(companyId, supplierItemIds);
		Map<Long, Integer> out = new HashMap<>();
		for (Map.Entry<Long, Long> e : platformToSupplier.entrySet()) {
			out.put(e.getKey(), supplierStore.getOrDefault(e.getValue(), 0));
		}
		return out;
	}

	public void enrichDetailWithLogisticsStore(long companyId, Map<String, Object> detail) {
		if (detail == null || detail.isEmpty() || companyId <= 0L) {
			return;
		}
		List<Long> itemIds = new ArrayList<>();
		long mainId = toLong(detail.get("item_id"));
		if (mainId > 0L) {
			itemIds.add(mainId);
		}
		List<Map<String, Object>> specItems = extractSpecItems(detail.get("spec_items"));
		if (specItems != null) {
			for (Map<String, Object> row : specItems) {
				long sid = toLong(row.get("item_id"));
				if (sid > 0L) {
					itemIds.add(sid);
				}
			}
		}
		Map<Long, Integer> logisticsByItem = mapLogisticsStoreByPlatformItemIds(companyId, itemIds);
		Map<Long, Integer> logisticsFrozenByItem = mapLogisticsFrozenByPlatformItemIds(companyId, itemIds);
		if (mainId > 0L) {
			detail.put("logistics_store", logisticsByItem.getOrDefault(mainId, 0));
			detail.put("logistics_store_frozen", logisticsFrozenByItem.getOrDefault(mainId, 0));
		} else {
			detail.put("logistics_store", 0);
			detail.put("logistics_store_frozen", 0);
		}
		if (specItems != null) {
			for (Map<String, Object> row : specItems) {
				long sid = toLong(row.get("item_id"));
				row.put("logistics_store", logisticsByItem.getOrDefault(sid, 0));
				row.put("logistics_store_frozen", logisticsFrozenByItem.getOrDefault(sid, 0));
			}
		}
	}

	public void enrichListRowsWithLogisticsStore(long companyId, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty() || companyId <= 0L) {
			return;
		}
		List<Long> itemIds = new ArrayList<>();
		for (Map<String, Object> row : rows) {
			long id = toLong(row.get("item_id"));
			if (id > 0L) {
				itemIds.add(id);
			}
		}
		Map<Long, Integer> logisticsByItem = mapLogisticsStoreByPlatformItemIds(companyId, itemIds);
		Map<Long, Integer> logisticsFrozenByItem = mapLogisticsFrozenByPlatformItemIds(companyId, itemIds);
		for (Map<String, Object> row : rows) {
			long id = toLong(row.get("item_id"));
			row.put("logistics_store", logisticsByItem.getOrDefault(id, 0));
			row.put("logistics_store_frozen", logisticsFrozenByItem.getOrDefault(id, 0));
		}
	}

	/**
	 * 仅供应商商品按归属店配送方式合成展示库存；非供应商保持本地库存。活动行跳过（保持活动库存）。
	 * {@code requestDistributorId} 保留调用兼容，不参与配送解析。
	 */
	public void applyFrontDisplayStoreTotal(long companyId, long requestDistributorId, Map<String, Object> detail) {
		if (detail == null || detail.isEmpty()) {
			return;
		}
		if (isActivitySkipDisplay(detail)) {
			return;
		}
		long ownerDistributorId = ownerDistributorIdFromRow(detail);
		DistributorDeliveryCapability cap = null;
		if (isSupplierGoods(detail)) {
			cap = distributorDeliveryCapabilityService.resolveForFront(companyId, ownerDistributorId);
			applyCombineToRow(detail, cap, true);
		}
		List<Map<String, Object>> specItems = extractSpecItems(detail.get("spec_items"));
		if (specItems == null || specItems.isEmpty()) {
			return;
		}
		int newSpecSum = 0;
		boolean anySpec = false;
		for (Map<String, Object> row : specItems) {
			if (isActivitySkipDisplay(row)) {
				newSpecSum += toInt(row.get("store"));
				continue;
			}
			if (!isSupplierGoods(row) && !isSupplierGoods(detail)) {
				newSpecSum += toInt(row.get("store"));
				anySpec = true;
				continue;
			}
			long specOwner = ownerDistributorIdFromRow(row);
			if (specOwner <= 0L) {
				specOwner = ownerDistributorId;
			}
			DistributorDeliveryCapability specCap;
			if (specOwner == ownerDistributorId && cap != null) {
				specCap = cap;
			} else {
				specCap = distributorDeliveryCapabilityService.resolveForFront(companyId, specOwner);
			}
			applyCombineToRow(row, specCap, false);
			newSpecSum += toInt(row.get("store"));
			anySpec = true;
		}
		if (anySpec && detail.containsKey("item_total_store")) {
			detail.put("item_total_store", newSpecSum);
		}
	}

	/**
	 * 列表逐行：仅供应商商品按归属店合成。{@code requestDistributorId} 保留兼容，不参与解析。
	 */
	public void applyFrontDisplayStoreTotalList(long companyId, long requestDistributorId, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		for (Map<String, Object> row : rows) {
			if (isActivitySkipDisplay(row) || !isSupplierGoods(row)) {
				continue;
			}
			long ownerDistributorId = ownerDistributorIdFromRow(row);
			DistributorDeliveryCapability cap =
					distributorDeliveryCapabilityService.resolveForFront(companyId, ownerDistributorId);
			applyCombineToRow(row, cap, false);
		}
	}

	public void enrichListRowsAndApplyDisplayTotal(long companyId, long requestDistributorId, List<Map<String, Object>> rows) {
		enrichListRowsWithLogisticsStore(companyId, rows);
		applyFrontDisplayStoreTotalList(companyId, requestDistributorId, rows);
	}

	/**
	 * C 端商品列表：对齐 PHP FrontApi Items — 默认展示店存；仅 {@code isShopScreen=1} 时 {@code store += logistics_store}。
	 */
	public void enrichWxappListRows(long companyId, List<Map<String, Object>> rows, boolean shopScreen) {
		enrichListRowsWithLogisticsStore(companyId, rows);
		if (!shopScreen || rows == null) {
			return;
		}
		for (Map<String, Object> row : rows) {
			if (row == null || isActivitySkipDisplay(row)) {
				continue;
			}
			row.put("store", toInt(row.get("store")) + toInt(row.get("logistics_store")));
			row.put("store_frozen", toInt(row.get("store_frozen")) + toInt(row.get("logistics_store_frozen")));
		}
	}

		/**
		 * C 端商品详情库存展示。
		 *
		 * <p>供应商货：门店 merge 不会写入供应商 {@code logistics_store}（仅非供应商独立店存会把总部池子记到
		 * logistics），因此无论总店/门店都从供应商池补齐 logistics；非大屏再按门店配送能力合成进
		 * {@code store}（与列表有货口径一致）。大屏仍走累加。
		 *
		 * <p>非供应商：总店补 logistics（通常为 0）；门店默认保持 merge 结果；大屏累加 logistics。
		 */
		public void enrichDetailForWxapp(long companyId, long distributorId, Map<String, Object> detail, boolean shopScreen) {
			if (detail == null || detail.isEmpty() || isActivitySkipDisplay(detail)) {
				return;
			}
			boolean supplier = isSupplierGoods(detail);
			if (supplier || distributorId <= 0) {
				enrichDetailWithLogisticsStore(companyId, detail);
			}
			if (shopScreen) {
				applyShopScreenStoreAdditive(detail);
			} else if (supplier) {
				applyFrontDisplayStoreTotal(companyId, distributorId, detail);
			}
		}

	/**
	 * 对齐 PHP {@code isShopScreen} 分支（V2 Items.php）：主 SKU 与 spec_items 的 store 分别 += logistics_store。
	 */
	public void applyShopScreenStoreAdditive(Map<String, Object> detail) {
		if (detail == null || detail.isEmpty()) {
			return;
		}
		detail.put("store", toInt(detail.get("store")) + toInt(detail.get("logistics_store")));
		detail.put(
				"store_frozen",
				toInt(detail.get("store_frozen")) + toInt(detail.get("logistics_store_frozen")));
		int totalStore = toInt(detail.get("item_total_store"));
		detail.put("item_total_store", toInt(detail.get("store")));
		List<Map<String, Object>> specItems = extractSpecItems(detail.get("spec_items"));
		if (specItems == null || specItems.isEmpty()) {
			return;
		}
		for (Map<String, Object> row : specItems) {
			row.put("store", toInt(row.get("store")) + toInt(row.get("logistics_store")));
			row.put(
					"store_frozen",
					toInt(row.get("store_frozen")) + toInt(row.get("logistics_store_frozen")));
			totalStore += toInt(row.get("logistics_store"));
		}
		detail.put("item_total_store", totalStore);
	}

	public static boolean isShopScreenParam(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Number n) {
			return n.intValue() == 1;
		}
		String s = raw.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	/**
	 * 购物车等场景仍按配送能力合成展示库存（非 C 端详情默认逻辑）。
	 *
	 * @param applyDisplayTotal false 时仅填充 logistics_store（活动商品用）
	 * @param requestDistributorId 保留兼容，展示合成按详情内商品归属 {@code distributor_id}
	 */
	public void enrichDetailAndApplyDisplayTotal(
			long companyId, long requestDistributorId, Map<String, Object> detail, boolean applyDisplayTotal) {
		enrichDetailWithLogisticsStore(companyId, detail);
		if (applyDisplayTotal) {
			applyFrontDisplayStoreTotal(companyId, requestDistributorId, detail);
		}
	}

	/**
	 * 购物车列表（非结算）：{@code is_total_store=false} 覆盖为店铺本地库存后，
	 * 再按店铺配送方式把供应商 {@code logistics_store} 合入展示 {@code store}。
	 */
	public void applyCartLinesDisplayStoreAfterOverlay(
			long companyId, List<Map<String, Object>> lines, Map<Long, Map<String, Object>> skuByItem) {
		if (lines == null || lines.isEmpty() || companyId <= 0L) {
			return;
		}
		List<Long> itemIdsForFrozen = new ArrayList<>();
		for (Map<String, Object> line : lines) {
			if (isActivitySkipDisplay(line)) {
				continue;
			}
			boolean ruleConsumer =
					itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(companyId);
			if (!ruleConsumer && !Boolean.FALSE.equals(line.get("is_total_store"))) {
				continue;
			}
			long itemId = toLong(line.get("item_id"));
			if (itemId > 0L) {
				itemIdsForFrozen.add(itemId);
			}
		}
		Map<Long, Integer> logisticsFrozenByItem = mapLogisticsFrozenByPlatformItemIds(companyId, itemIdsForFrozen);
		for (Map<String, Object> line : lines) {
			if (isActivitySkipDisplay(line)) {
				continue;
			}
			boolean ruleConsumer =
					itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(companyId);
			if (!ruleConsumer && !Boolean.FALSE.equals(line.get("is_total_store"))) {
				continue;
			}
			long itemId = toLong(line.get("item_id"));
			Map<String, Object> sku = skuByItem != null ? skuByItem.get(itemId) : null;
			int logistics = sku != null ? toInt(sku.get("logistics_store")) : 0;
			if (logistics <= 0 && itemId > 0L) {
				Integer mapped = mapLogisticsStoreByPlatformItemIds(companyId, List.of(itemId)).get(itemId);
				logistics = mapped != null ? mapped : 0;
			}
			if (logistics <= 0) {
				continue;
			}
			long shopId = toLong(line.get("shop_id"));
			DistributorDeliveryCapability cap =
					distributorDeliveryCapabilityService.resolveForFront(companyId, shopId);
			int local = toInt(line.get("store"));
			line.put("cart_local_store_book", local);
			line.put("logistics_store", logistics);
			int logisticsFrozen = logisticsFrozenByItem.getOrDefault(itemId, 0);
			if (logisticsFrozen == 0 && sku != null && sku.containsKey("logistics_store_frozen")) {
				logisticsFrozen = toInt(sku.get("logistics_store_frozen"));
			}
			line.put("logistics_store_frozen", logisticsFrozen);
			line.put("store", cap.combineDisplayStore(local, logistics));
			line.put(
					"store_frozen",
					cap.combineDisplayStore(toInt(line.get("store_frozen")), logisticsFrozen));
		}
	}

	public Map<Long, Integer> mapLogisticsFrozenByPlatformItemIds(long companyId, Collection<Long> platformItemIds) {
		if (companyId <= 0L || platformItemIds == null || platformItemIds.isEmpty()) {
			return Map.of();
		}
		List<Long> ids = platformItemIds.stream().filter(id -> id != null && id > 0L).distinct().toList();
		if (ids.isEmpty()) {
			return Map.of();
		}
		List<Items> rows = itemsRepository.listByCompanyAndItemIdsPreservingOrder(companyId, ids);
		Map<Long, Integer> out = new HashMap<>();
		for (Items it : rows) {
			if (it.getItemId() == null) {
				continue;
			}
			out.put(it.getItemId(), Math.max(0, resolveLogisticsFrozen(companyId, it)));
		}
		return out;
	}

	public static boolean isActivitySkipDisplay(Map<String, Object> row) {
		if (row == null || row.isEmpty()) {
			return false;
		}
		if (isSkipActivityType(stringVal(row.get("activity_type")))) {
			return true;
		}
		Object acts = row.get("promotion_activity");
		if (acts instanceof List<?> list) {
			for (Object o : list) {
				if (!(o instanceof Map<?, ?> m)) {
					continue;
				}
				Object tag = m.get("tag_type");
				if (tag == null) {
					tag = m.get("activity_type");
				}
				if (isSkipActivityType(stringVal(tag))) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean isSkipActivityType(String type) {
		if (type == null || type.isBlank()) {
			return false;
		}
		return ACTIVITY_SKIP_DISPLAY_TYPES.contains(type.trim());
	}

	private void applyCombineToRow(Map<String, Object> row, DistributorDeliveryCapability cap, boolean touchTotal) {
		int logistics = toInt(row.get("logistics_store"));
		int logisticsFrozen = toInt(row.get("logistics_store_frozen"));
		Object storeRaw = row.get("store");
		if (!(logistics <= 0 && storeRaw == null)) {
			row.put("store", cap.combineDisplayStore(toInt(storeRaw), logistics));
			row.put("store_frozen", cap.combineDisplayStore(toInt(row.get("store_frozen")), logisticsFrozen));
		}
		if (touchTotal && row.containsKey("item_total_store")) {
			Object totalRaw = row.get("item_total_store");
			if (!(logistics <= 0 && totalRaw == null)) {
				row.put("item_total_store", cap.combineDisplayStore(toInt(totalRaw), logistics));
			}
		}
	}

	/** 商品归属店：详情/列表行 {@code distributor_id}；缺省 0（总店）。 */
	static long ownerDistributorIdFromRow(Map<String, Object> row) {
		if (row == null || row.isEmpty()) {
			return 0L;
		}
		return Math.max(0L, toLong(row.get("distributor_id")));
	}

	static long ownerDistributorId(Items item) {
		if (item == null || item.getDistributorId() == null) {
			return 0L;
		}
		return Math.max(0L, item.getDistributorId().longValue());
	}

	/** 供应商商品判定：{@code supplier_item_id > 0}，否则 {@code supplier_id > 0}。 */
	static boolean isSupplierGoods(Map<String, Object> row) {
		if (row == null || row.isEmpty()) {
			return false;
		}
		if (toLong(row.get("supplier_item_id")) > 0L) {
			return true;
		}
		return toLong(row.get("supplier_id")) > 0L;
	}

	static boolean isSupplierGoods(Items item) {
		if (item == null) {
			return false;
		}
		if (item.getSupplierItemId() != null && item.getSupplierItemId() > 0) {
			return true;
		}
		return item.getSupplierId() != null && item.getSupplierId() > 0;
	}

		private Map<Long, Integer> loadSupplierStoreMap(long companyId, Collection<Long> supplierItemIds) {
			List<SupplierItems> supplierRows = supplierItemsRepository.listByCompanyAndItemIds(companyId, supplierItemIds);
			Map<Long, Integer> out = new HashMap<>();
			for (SupplierItems si : supplierRows) {
				if (si.getItemId() != null) {
					out.put(si.getItemId(), supplierRawStore(si));
				}
			}
			return out;
		}

		private int loadSupplierStore(long companyId, long supplierItemId) {
			SupplierItems row = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
			return supplierRawStore(row);
		}

		private int loadSupplierAvailable(long companyId, long supplierItemId) {
			SupplierItems row = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
			int book = supplierRawStore(row);
			int frozen = row == null || row.getStoreFrozen() == null ? 0 : row.getStoreFrozen();
			return Math.max(0, book - frozen);
		}

		/**
		 * 供应商共享库存数字（忽略 {@code is_market}）。停售由上架态控制可售，不把市场开关叠进库存展示/有货判断。
		 */
		private static int supplierRawStore(SupplierItems row) {
			if (row == null || row.getStore() == null) {
				return 0;
			}
			return row.getStore();
		}

	@SuppressWarnings("unchecked")
	private static List<Map<String, Object>> extractSpecItems(Object raw) {
		if (!(raw instanceof List<?> list)) {
			return null;
		}
		List<Map<String, Object>> out = new ArrayList<>();
		for (Object o : list) {
			if (o instanceof Map<?, ?> m) {
				out.add((Map<String, Object>) m);
			}
		}
		return out;
	}

	private static String stringVal(Object o) {
		return o == null ? "" : o.toString().trim();
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(o.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int toInt(Object o) {
		if (o == null) {
			return 0;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(o.toString().trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
