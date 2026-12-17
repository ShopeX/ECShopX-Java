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

package cn.shopex.ecshopx.goods.service.order.normal;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.inventory.ItemInventoryLineContext;
import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreateInventoryPort;
import cn.shopex.ecshopx.common.port.order.PointsmallPartialCancelItemStorePort;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.items.ItemInventoryOrchestratorService;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.promotions.service.LimitPersonBuyService;
import cn.shopex.ecshopx.promotions.service.SeckillUserBuysStoreService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class OrderCreateInventoryPortImpl implements OrderCreateInventoryPort {

	private final ItemInventoryOrchestratorService itemInventoryOrchestratorService;
	private final PointsmallPartialCancelItemStorePort pointsmallPartialCancelItemStorePort;
	private final LimitPersonBuyService limitPersonBuyService;
	private final SeckillUserBuysStoreService seckillUserBuysStoreService;
	private final OnlineRuleInventoryService onlineRuleInventoryService;
	private final ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	public OrderCreateInventoryPortImpl(
			ItemInventoryOrchestratorService itemInventoryOrchestratorService,
			PointsmallPartialCancelItemStorePort pointsmallPartialCancelItemStorePort,
			LimitPersonBuyService limitPersonBuyService,
			SeckillUserBuysStoreService seckillUserBuysStoreService,
			OnlineRuleInventoryService onlineRuleInventoryService,
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver) {
		this.itemInventoryOrchestratorService = itemInventoryOrchestratorService;
		this.pointsmallPartialCancelItemStorePort = pointsmallPartialCancelItemStorePort;
		this.limitPersonBuyService = limitPersonBuyService;
		this.seckillUserBuysStoreService = seckillUserBuysStoreService;
		this.onlineRuleInventoryService = onlineRuleInventoryService;
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void minusStores(NormalOrderCreateParams p) {
		Map<String, Object> pr = p.getParams();
		if ("normal_employee_purchase".equals(stringVal(pr.get("order_type")))) {
			return;
		}
		Map<String, Object> od = p.getOrderData();
		// 预售单（ECX-10797，v0.5.1 单扣）：预售额度已在 prePersist 阶段锁定，普通库存不参与
		if (Boolean.parseBoolean(String.valueOf(od.get("is_presale")))) {
			return;
		}
		long companyId = longVal(od.get("company_id"), 0L);
		String receiptType = stringVal(od.get("receipt_type"));
			boolean pointsmallOrder = "pointsmall".equals(stringVal(od.get("order_class")));
			// format 后 orderData.order_type 常归一为 normal，需用 params / order_class 识别店务单
			boolean shopadminOrder = isShopadminOrder(pr, od);
			boolean usePlatformItemStock = truthyUsesPlatformItemStock(od.get("uses_platform_item_stock"));
		Object itemsRaw = od.get("items");
		if (!(itemsRaw instanceof List<?> list)) {
			return;
		}
		boolean ruleConsumer = itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(companyId);
		for (Object o : list) {
			if (!(o instanceof Map<?, ?> row)) {
				continue;
			}
			@SuppressWarnings("unchecked")
			Map<String, Object> line = (Map<String, Object>) row;
			long itemId = longVal(line.get("item_id"), 0L);
			int num = intVal(line.get("num"), 0);
			if (itemId <= 0L || num <= 0) {
				continue;
			}
			long distributorId = longVal(line.get("distributor_id"), 0L);
			boolean isTotalStore = resolveLineTotalStoreForDeduct(ruleConsumer, usePlatformItemStock, line);
			long supplierId = longVal(line.get("supplier_id"), 0L);
			boolean ok;
			if (pointsmallOrder) {
				ok = pointsmallPartialCancelItemStorePort.minusItemStore(companyId, itemId, num, isTotalStore);
			} else if (!ruleConsumer && "logistics".equalsIgnoreCase(receiptType) && supplierId > 0L) {
				// 旧渠道供应商快递单沿用供应商池扣减。
				ok = itemInventoryOrchestratorService.minusItemStore(
						ItemInventoryLineContext.of(
								companyId, itemId, supplierId, distributorId, isTotalStore, receiptType, 0L),
						num);
			} else if (!ruleConsumer) {
				ok = legacyMinusStore(
						companyId, itemId, num, distributorId, isTotalStore, supplierId, receiptType);
			} else if (shopadminOrder) {
				// ECX-11190/F-236：收银仅门店；立即买（fastbuy）仅仓，不跨池
				boolean shopadminFastBuy = isShopadminFastBuy(pr, od);
				OnlineRuleInventoryService.DeductResult split =
						shopadminFastBuy
								? onlineRuleInventoryService.deductByOfflineWarehouseOnly(
										companyId, itemId, distributorId, num)
								: onlineRuleInventoryService.deductByOfflineStoreOnly(
										companyId, itemId, distributorId, num);
				if (split == null || !split.ok()) {
					ok = false;
				} else {
					ok = true;
					line.put("store_pool_num", split.storePool());
					line.put("rule_deduct_is_total_store", split.storePool() < num);
				}
			} else if ("ziti".equalsIgnoreCase(receiptType) || "merchant".equalsIgnoreCase(receiptType)) {
				// 云店自提/同城使用门店库存，独立于线上渠道库存开关。
				OnlineRuleInventoryService.DeductResult split =
						onlineRuleInventoryService.deductByStorePoolOnly(companyId, itemId, distributorId, num);
				if (split == null || !split.ok()) {
					ok = false;
				} else {
					ok = true;
					line.put("store_pool_num", split.storePool());
					line.put("rule_deduct_is_total_store", Boolean.FALSE);
				}
			} else {
				// ECX-11188/F-235：云店线上普通行走规则感知扣减（双来源两段式/单来源退化）
				OnlineRuleInventoryService.DeductResult split =
						onlineRuleInventoryService.deductByRule(companyId, itemId, distributorId, num);
				if (split == null || !split.ok()) {
					ok = false;
				} else {
					ok = true;
					// 分摊写入行 map：orders 侧在扣减后回写订单行（store_pool_num + is_total_store）
					line.put("store_pool_num", split.storePool());
					line.put("rule_deduct_is_total_store", split.storePool() < num);
				}
			}
			if (!ok) {
				throw new ResourceException("商品库存不足");
			}
		}
		recordLimitedBuyPurchases(od);
		recordLimitedTimeSalePurchases(od);
	}

	/**
	 * standard 线上扣减走规则，行上不再依赖 {@code is_total_store}；platform 等仍对齐 PHP 行标记。
	 */
	private static boolean resolveLineTotalStoreForDeduct(
			boolean ruleConsumer, boolean usePlatformItemStock, Map<String, Object> line) {
		if (ruleConsumer) {
			return usePlatformItemStock;
		}
		return usePlatformItemStock || !Boolean.FALSE.equals(line.get("is_total_store"));
	}

	private boolean legacyMinusStore(
			long companyId,
			long itemId,
			int num,
			long distributorId,
			boolean isTotalStore,
			long supplierId,
			String receiptType) {
		return itemInventoryOrchestratorService.minusItemStore(
				ItemInventoryLineContext.of(
						companyId, itemId, supplierId, distributorId, isTotalStore, receiptType, 0L),
				num);
	}

	/** 对齐 PHP AbstractNormalOrder 扣库存后 createLimitPerson。 */
	@SuppressWarnings("unchecked")
	private void recordLimitedBuyPurchases(Map<String, Object> od) {
		Object promoRaw = od.get("items_promotion");
		if (!(promoRaw instanceof List<?> promos) || promos.isEmpty()) {
			return;
		}
		Map<Long, Integer> numByItem = new HashMap<>();
		Object itemsRaw = od.get("items");
		if (itemsRaw instanceof List<?> items) {
			for (Object o : items) {
				if (!(o instanceof Map<?, ?> row)) {
					continue;
				}
				long itemId = longVal(row.get("item_id"), 0L);
				int num = intVal(row.get("num"), 0);
				if (itemId > 0L && num > 0) {
					numByItem.merge(itemId, num, Integer::sum);
				}
			}
		}
		long orderDistributorId = longVal(od.get("distributor_id"), 0L);
		for (Object o : promos) {
			if (!(o instanceof Map<?, ?> promoRawMap)) {
				continue;
			}
			@SuppressWarnings("unchecked")
			Map<String, Object> promo = (Map<String, Object>) promoRawMap;
			if (!"limited_buy".equals(stringVal(promo.get("activity_type")))) {
				continue;
			}
			long itemId = longVal(promo.get("item_id"), 0L);
			int num = numByItem.getOrDefault(itemId, 0);
			if (itemId <= 0L || num <= 0) {
				continue;
			}
			int day = 0;
			Object ruleRaw = promo.get("activity_rule");
			if (ruleRaw instanceof Map<?, ?> ruleMap) {
				day = intVal(ruleMap.get("day"), 0);
			} else if (ruleRaw instanceof List<?> ruleList && !ruleList.isEmpty() && ruleList.get(0) instanceof Map<?, ?> first) {
				day = intVal(first.get("day"), 0);
			}
			long distributorId = longVal(promo.get("shop_id"), orderDistributorId);
			Map<String, Object> limitParams = new HashMap<>();
			limitParams.put("limit_id", longVal(promo.get("activity_id"), 0L));
			limitParams.put("user_id", longVal(promo.get("user_id"), longVal(od.get("user_id"), 0L)));
			limitParams.put("item_id", itemId);
			limitParams.put("company_id", longVal(promo.get("company_id"), longVal(od.get("company_id"), 0L)));
			limitParams.put("number", (long) num);
			limitParams.put("day", day);
			limitParams.put("distributor_id", distributorId);
			limitPersonBuyService.createLimitPerson(limitParams);
		}
	}

	@SuppressWarnings("unchecked")
	private void recordLimitedTimeSalePurchases(Map<String, Object> od) {
		Object promoRaw = od.get("items_promotion");
		if (!(promoRaw instanceof List<?> promos) || promos.isEmpty()) {
			return;
		}
		Map<Long, Map<String, Object>> itemOrder = new HashMap<>();
		Object itemsRaw = od.get("items");
		if (itemsRaw instanceof List<?> items) {
			for (Object o : items) {
				if (!(o instanceof Map<?, ?> row)) {
					continue;
				}
				long itemId = longVal(row.get("item_id"), 0L);
				if (itemId > 0L) {
					itemOrder.put(itemId, (Map<String, Object>) row);
				}
			}
		}
		for (Object o : promos) {
			if (!(o instanceof Map<?, ?> promoRawMap)) {
				continue;
			}
			@SuppressWarnings("unchecked")
			Map<String, Object> promo = (Map<String, Object>) promoRawMap;
			if (!"limited_time_sale".equals(stringVal(promo.get("activity_type")))) {
				continue;
			}
			long itemId = longVal(promo.get("item_id"), 0L);
			Map<String, Object> item = itemOrder.get(itemId);
			if (item == null) {
				continue;
			}
			int store = intVal(item.get("num"), 0);
			if (store <= 0) {
				continue;
			}
			int activityPrice = intVal(item.get("activity_price"), 0);
			if (activityPrice <= 0) {
				activityPrice = intVal(item.get("price"), 0);
			}
			long price = (long) activityPrice * (long) store;
			long activityId = longVal(promo.get("activity_id"), 0L);
			long companyId = longVal(promo.get("company_id"), longVal(od.get("company_id"), 0L));
			long userId = longVal(promo.get("user_id"), longVal(od.get("user_id"), 0L));
			seckillUserBuysStoreService.setUserBuysStore(activityId, companyId, userId, itemId, store, price);
		}
	}

		/** 店务立即买：与 format 的 uses_platform_item_stock 一致。 */
		private static boolean isShopadminFastBuy(Map<String, Object> pr, Map<String, Object> od) {
			if ("fastbuy".equals(stringVal(pr.get("cart_type")))) {
				return true;
			}
			return truthyUsesPlatformItemStock(od.get("uses_platform_item_stock"));
		}

		/** 店务/POS：params.order_type=normal_shopadmin，或 order_class=shopadmin。 */
		private static boolean isShopadminOrder(Map<String, Object> pr, Map<String, Object> od) {
			if ("normal_shopadmin".equals(stringVal(pr.get("order_type")))) {
				return true;
			}
			if ("normal_shopadmin".equals(stringVal(od.get("order_type")))) {
				return true;
			}
			return "shopadmin".equals(stringVal(od.get("order_class")));
		}

		private static boolean truthyUsesPlatformItemStock(Object v) {
			if (v == null) {
				return false;
			}
			if (v instanceof Boolean b) {
				return b;
			}
			if (v instanceof Number n) {
				return n.intValue() != 0;
			}
			String s = v.toString().trim();
			return "1".equals(s) || "true".equalsIgnoreCase(s);
		}

	private static String stringVal(Object v) {
		return v == null ? "" : v.toString().trim();
	}

	private static long longVal(Object v, long def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static int intVal(Object v, int def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}
}
