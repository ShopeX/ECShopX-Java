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

package cn.shopex.ecshopx.orders.service.resource;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import java.util.function.ToIntFunction;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 从下单上下文构造库存行，并追加限购 / 限时特惠额度行。
 *
 * <p>同一列表同时交给 {@code freezeStock} 与 {@code reserveQuota}：库存端口跳过
 * {@code LIMIT}/{@code SECKILL_QUOTA}，额度端口只处理这两类行。
 */
@Service
public class OrderResourceLineFactory {

	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;

	public OrderResourceLineFactory(
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort) {
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.onlineInventoryRuleConsumerPort = onlineInventoryRuleConsumerPort;
	}

	public List<OrderResourceLine> fromCreateParams(NormalOrderCreateParams p) {
		Map<String, Object> od = p.getOrderData() == null ? Map.of() : p.getOrderData();
		Map<String, Object> pr = p.getParams() == null ? Map.of() : p.getParams();
		Map<String, Object> insert = p.getOrdersInsertResult() == null ? Map.of() : p.getOrdersInsertResult();
		long companyId = firstLong(insert.get("company_id"), od.get("company_id"), pr.get("company_id"));
		long orderId = firstLong(insert.get("order_id"), od.get("order_id"), pr.get("order_id"));
		List<NormalOrdersItems> persisted = loadPersistedItems(companyId, orderId);
		Map<String, Integer> persistedCursor = new HashMap<>();

		String orderClass = stringVal(od.get("order_class"));
		if (orderClass.isEmpty()) {
			orderClass = stringVal(insert.get("order_class"));
		}
		String receiptType = stringVal(od.get("receipt_type"));
		boolean presaleOrder = truthy(od.get("is_presale"));
		boolean shopadmin = isShopadmin(pr, od);
		boolean shopadminFastBuy = shopadmin && isShopadminFastBuy(pr, od);
		boolean employee = isEmployeePurchase(pr, od);
		boolean employeeShareStore = truthy(od.get("if_share_store"));
		long activityId = firstLong(pr.get("activity_id"), od.get("activity_id"), od.get("act_id"));
		long seckillId = firstLong(od.get("seckill_id"), pr.get("seckill_id"), od.get("act_id"), pr.get("bargain_id"));
		long groupsActId = firstLong(od.get("act_id"), pr.get("bargain_id"), od.get("activity_id"));
		long orderDistributorId = firstLong(od.get("distributor_id"), pr.get("distributor_id"));
		boolean usePlatformItemStock = truthy(od.get("uses_platform_item_stock"));
		boolean ruleConsumer = onlineInventoryRuleConsumerPort != null
				&& onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(companyId);

		List<OrderResourceLine> lines = new ArrayList<>();
		Object itemsRaw = od.get("items");
		if (itemsRaw instanceof List<?> list) {
			for (Object o : list) {
				if (!(o instanceof Map<?, ?> raw)) {
					continue;
				}
				@SuppressWarnings("unchecked")
				Map<String, Object> line = (Map<String, Object>) raw;
				long itemId = longVal(line.get("item_id"), 0L);
				int qty = intVal(line.get("num"), 0);
				if (itemId <= 0L || qty <= 0) {
					continue;
				}
				boolean gift = "gift".equalsIgnoreCase(stringVal(line.get("order_item_type")))
						|| truthy(line.get("is_gift"))
						|| truthy(line.get("gift"));
				boolean presale = presaleOrder || truthy(line.get("is_presale"));
				long distributorId = longVal(line.get("distributor_id"), 0L);
				long supplierId = longVal(line.get("supplier_id"), 0L);
				String poolType = resolvePoolType(
						orderClass,
						receiptType,
						presale,
						shopadmin,
						shopadminFastBuy,
						usePlatformItemStock,
						employee,
						employeeShareStore,
						ruleConsumer,
						line,
						supplierId,
						distributorId);
				long poolSupplierId = supplierId;
				String lineOrderClass = orderClass;
				if (employee && !employeeShareStore) {
					lineOrderClass = "employee_purchase";
					poolSupplierId = activityId;
				} else if (employee && employeeShareStore) {
					lineOrderClass = "normal";
				} else if ("seckill".equalsIgnoreCase(orderClass)) {
					poolSupplierId = firstLong(line.get("act_id"), line.get("seckill_id"), seckillId);
				} else if ("groups".equalsIgnoreCase(orderClass)) {
					poolSupplierId = firstLong(line.get("act_id"), groupsActId);
				}
				long orderItemId = longVal(line.get("order_item_id"), longVal(line.get("id"), 0L));
				if (orderItemId <= 0L) {
					orderItemId = nextPersistedId(persisted, persistedCursor, itemId, stringVal(line.get("order_item_type")));
				}
				int storePoolNum = intVal(line.get("store_pool_num"), 0);
				String orderItemType = stringVal(line.get("order_item_type"));
				if (orderItemType.isEmpty()) {
					orderItemType = gift ? "gift" : "normal";
				}
				OrderResourceLine resourceLine = new OrderResourceLine(
						orderItemId,
						itemId,
						qty,
						poolType,
						distributorId,
						poolSupplierId,
						storePoolNum,
						receiptType,
						lineOrderClass,
						presale,
						gift,
						orderItemType);
				boolean dualPool = "DUAL".equalsIgnoreCase(poolType) || "MERGED".equalsIgnoreCase(poolType);
				if (dualPool && truthy(line.get("store_pool_split_persisted"))) {
					resourceLine.setStorePoolSplitPersisted(true);
				}
				lines.add(resourceLine);
			}
		}
		appendLimitLines(lines, od, orderDistributorId);
		appendSeckillQuotaLines(lines, od, orderClass, seckillId);
		return lines;
	}

	/**
	 * 从已落库订单行构造释放行。{@code qtyOf} 给出本动作数量；双来源使用落库
	 * {@code store_pool_num} 并标记 {@code storePoolSplitPersisted}。
	 */
	public List<OrderResourceLine> fromPersistedOrder(
			NormalOrders order,
			List<NormalOrdersItems> items,
			List<OrderPromotions> promotions,
			boolean employeeShareStore,
			ToIntFunction<NormalOrdersItems> qtyOf) {
		return fromPersistedOrder(order, items, promotions, employeeShareStore, qtyOf, false, false);
	}

	public List<OrderResourceLine> fromPersistedOrder(
			NormalOrders order,
			List<NormalOrdersItems> items,
			List<OrderPromotions> promotions,
			boolean employeeShareStore,
			ToIntFunction<NormalOrdersItems> qtyOf,
			boolean liveRemainingFreeze) {
		return fromPersistedOrder(
				order, items, promotions, employeeShareStore, qtyOf, liveRemainingFreeze, false);
	}

	public List<OrderResourceLine> fromPersistedOrder(
			NormalOrders order,
			List<NormalOrdersItems> items,
			List<OrderPromotions> promotions,
			boolean employeeShareStore,
			ToIntFunction<NormalOrdersItems> qtyOf,
			boolean liveRemainingFreeze,
			boolean cancelQtyUnreleased) {
		if (order == null || items == null || items.isEmpty() || qtyOf == null) {
			return List.of();
		}
		long companyId = order.getCompanyId() == null ? 0L : order.getCompanyId();
		String orderClass = stringVal(order.getOrderClass());
		String receiptType = stringVal(order.getReceiptType());
		boolean presaleOrder = Boolean.TRUE.equals(order.getIsPresale());
		boolean shopadmin = "shopadmin".equalsIgnoreCase(orderClass)
				|| "normal_shopadmin".equalsIgnoreCase(stringVal(order.getOrderType()));
		boolean employee = "employee_purchase".equalsIgnoreCase(orderClass);
		boolean ruleConsumer = onlineInventoryRuleConsumerPort != null
				&& onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(companyId);
		long orderDistributorId = order.getDistributorId() == null ? 0L : order.getDistributorId();
		List<OrderResourceLine> lines = new ArrayList<>();
		Map<Long, Integer> qtyByItem = new HashMap<>();
		Map<Long, Long> distributorByItem = new HashMap<>();
		Map<Long, NormalOrdersItems> itemById = new LinkedHashMap<>();
		for (NormalOrdersItems item : items) {
			if (item == null || item.getItemId() == null || item.getItemId() <= 0L) {
				continue;
			}
			int qty = Math.max(0, qtyOf.applyAsInt(item));
			if (qty <= 0) {
				continue;
			}
			boolean gift = "gift".equalsIgnoreCase(stringVal(item.getOrderItemType()));
			boolean presale = presaleOrder;
			long distributorId = item.getDistributorId() == null ? 0L : item.getDistributorId();
			long supplierId = item.getSupplierId() == null ? 0L : item.getSupplierId().longValue();
			Map<String, Object> line = new HashMap<>();
			line.put("is_total_store", item.getIsTotalStore());
			line.put("distributor_id", distributorId);
			line.put("supplier_id", supplierId);
			String poolType = resolvePoolType(
					orderClass,
					receiptType,
					presale,
					shopadmin,
					false,
					false,
					employee,
					employeeShareStore,
					ruleConsumer,
					line,
					supplierId,
					distributorId);
			long poolSupplierId = supplierId;
			String lineOrderClass = orderClass;
			if (employee && !employeeShareStore) {
				lineOrderClass = "employee_purchase";
				poolSupplierId = item.getActId() == null ? 0L : item.getActId();
			} else if (employee && employeeShareStore) {
				lineOrderClass = "normal";
			} else if ("seckill".equalsIgnoreCase(orderClass) || "groups".equalsIgnoreCase(orderClass)) {
				poolSupplierId = item.getActId() == null ? supplierId : item.getActId();
			}
			boolean dualPoolType = "DUAL".equalsIgnoreCase(poolType) || "MERGED".equalsIgnoreCase(poolType);
			int storePoolNum =
					dualPoolType
							? remainingStoreSplit(item, qty, liveRemainingFreeze, cancelQtyUnreleased)
							: (item.getStorePoolNum() == null ? 0 : item.getStorePoolNum());
			String orderItemType = stringVal(item.getOrderItemType());
			if (orderItemType.isEmpty()) {
				orderItemType = gift ? "gift" : "normal";
			}
			OrderResourceLine resourceLine = new OrderResourceLine(
					item.getId() == null ? 0L : item.getId(),
					item.getItemId(),
					qty,
					poolType,
					distributorId,
					poolSupplierId,
					storePoolNum,
					receiptType,
					lineOrderClass,
					presale,
					gift,
					orderItemType);
			boolean dualPool = "DUAL".equalsIgnoreCase(poolType) || "MERGED".equalsIgnoreCase(poolType);
			resourceLine.setStorePoolSplitPersisted(!dualPool || item.getStorePoolNum() != null);
			lines.add(resourceLine);
			qtyByItem.merge(item.getItemId(), qty, Integer::sum);
			distributorByItem.putIfAbsent(item.getItemId(), distributorId);
			itemById.putIfAbsent(item.getItemId(), item);
		}
		appendPersistedLimitLines(lines, promotions, qtyByItem, distributorByItem, orderDistributorId, receiptType, orderClass);
		appendPersistedSeckillQuotaLines(lines, promotions, itemById, qtyByItem, orderClass, receiptType);
		return lines;
	}

	public List<String> couponCodesOf(NormalOrderCreateParams p) {
		List<String> codes = new ArrayList<>();
		collectCouponCodes(p.getOrdersInsertResult() == null ? null : p.getOrdersInsertResult().get("discount_info"), codes);
		if (codes.isEmpty() && p.getOrderData() != null) {
			collectCouponCodes(p.getOrderData().get("discount_info"), codes);
		}
		return codes;
	}

	public long companyIdOf(NormalOrderCreateParams p) {
		return firstLong(
				p.getOrdersInsertResult() == null ? null : p.getOrdersInsertResult().get("company_id"),
				p.getOrderData() == null ? null : p.getOrderData().get("company_id"),
				p.getParams() == null ? null : p.getParams().get("company_id"));
	}

	public long userIdOf(NormalOrderCreateParams p) {
		return firstLong(
				p.getOrdersInsertResult() == null ? null : p.getOrdersInsertResult().get("user_id"),
				p.getOrderData() == null ? null : p.getOrderData().get("user_id"),
				p.getParams() == null ? null : p.getParams().get("user_id"));
	}

	public long orderIdOf(NormalOrderCreateParams p) {
		return firstLong(
				p.getOrdersInsertResult() == null ? null : p.getOrdersInsertResult().get("order_id"),
				p.getOrderData() == null ? null : p.getOrderData().get("order_id"),
				p.getParams() == null ? null : p.getParams().get("order_id"));
	}

	public int pointOf(NormalOrderCreateParams p) {
		Map<String, Object> od = p.getOrderData();
		if (od == null) {
			return 0;
		}
		if ("pointsmall".equalsIgnoreCase(stringVal(od.get("order_class")))) {
			int orderPoint = intVal(od.get("point"), 0);
			if (orderPoint > 0) {
				return orderPoint;
			}
		}
		return intVal(od.get("point_use"), 0);
	}

	public int totalFeeOf(NormalOrderCreateParams p) {
		Object fromInsert = p.getOrdersInsertResult() == null ? null : p.getOrdersInsertResult().get("total_fee");
		if (fromInsert != null) {
			return intVal(fromInsert, 0);
		}
		return p.getOrderData() == null ? 0 : intVal(p.getOrderData().get("total_fee"), 0);
	}

	static int remainingStoreSplit(NormalOrdersItems item, int thisQty, boolean liveRemainingFreeze) {
		return remainingStoreSplit(item, thisQty, liveRemainingFreeze, false);
	}

	static int remainingStoreSplit(
			NormalOrdersItems item, int thisQty, boolean liveRemainingFreeze, boolean cancelQtyUnreleased) {
		int originalStore = item == null || item.getStorePoolNum() == null ? 0 : Math.max(0, item.getStorePoolNum());
		int delivered = item == null || item.getDeliveryItemNum() == null ? 0 : Math.max(0, item.getDeliveryItemNum());
		int cancelled = item == null || item.getCancelItemNum() == null ? 0 : Math.max(0, item.getCancelItemNum());
		int consumed;
		if (liveRemainingFreeze) {
			consumed = delivered + cancelled;
		} else if (cancelQtyUnreleased) {
			consumed = delivered;
		} else {
			consumed = delivered + Math.max(0, cancelled - Math.max(0, thisQty));
		}
		int storeConsumed = Math.min(consumed, originalStore);
		return Math.max(0, originalStore - storeConsumed);
	}

	private List<NormalOrdersItems> loadPersistedItems(long companyId, long orderId) {
		if (normalOrdersItemsMapper == null || companyId <= 0L || orderId <= 0L) {
			return List.of();
		}
		List<NormalOrdersItems> rows = normalOrdersItemsMapper.selectList(new LambdaQueryWrapper<NormalOrdersItems>()
				.eq(NormalOrdersItems::getCompanyId, companyId)
				.eq(NormalOrdersItems::getOrderId, orderId)
				.orderByAsc(NormalOrdersItems::getId));
		return rows == null ? List.of() : rows;
	}

	private static long nextPersistedId(
			List<NormalOrdersItems> persisted, Map<String, Integer> cursor, long itemId, String orderItemType) {
		String type = orderItemType == null || orderItemType.isBlank() ? "normal" : orderItemType;
		String key = itemId + ":" + type;
		int start = cursor.getOrDefault(key, 0);
		int seen = 0;
		for (NormalOrdersItems row : persisted) {
			if (row.getItemId() == null || row.getItemId() != itemId) {
				continue;
			}
			String rowType = row.getOrderItemType() == null || row.getOrderItemType().isBlank()
					? "normal"
					: row.getOrderItemType();
			if (!type.equals(rowType)) {
				continue;
			}
			if (seen++ < start) {
				continue;
			}
			cursor.put(key, start + 1);
			return row.getId() == null ? 0L : row.getId();
		}
		return 0L;
	}

	private static String resolvePoolType(
			String orderClass,
			String receiptType,
			boolean presale,
			boolean shopadmin,
			boolean shopadminFastBuy,
			boolean usePlatformItemStock,
			boolean employee,
			boolean employeeShareStore,
			boolean ruleConsumer,
			Map<String, Object> line,
			long supplierId,
			long distributorId) {
		if (presale) {
			return "PLATFORM";
		}
		if ("pointsmall".equalsIgnoreCase(orderClass)) {
			return "POINTSMALL";
		}
		if ("seckill".equalsIgnoreCase(orderClass)) {
			return "SECKILL";
		}
		if ("groups".equalsIgnoreCase(orderClass)) {
			return "GROUP";
		}
		if (employee && !employeeShareStore) {
			return "PLATFORM";
		}
		if (employee && employeeShareStore) {
			boolean totalStore = !Boolean.FALSE.equals(line.get("is_total_store"));
			if ("logistics".equalsIgnoreCase(receiptType) && supplierId > 0L) {
				return "SUPPLIER";
			}
			if (!totalStore && distributorId > 0L) {
				return "DISTRIBUTOR";
			}
			return "PLATFORM";
		}
		if (!ruleConsumer && "logistics".equalsIgnoreCase(receiptType) && supplierId > 0L) {
			return "SUPPLIER";
		}
		if (!ruleConsumer) {
			boolean totalStore = usePlatformItemStock || !Boolean.FALSE.equals(line.get("is_total_store"));
			if (!totalStore && distributorId > 0L) {
				return "DISTRIBUTOR";
			}
			return "PLATFORM";
		}
		if (shopadmin) {
			return shopadminFastBuy || usePlatformItemStock ? "PLATFORM" : "DISTRIBUTOR";
		}
		if ("ziti".equalsIgnoreCase(receiptType) || "merchant".equalsIgnoreCase(receiptType)) {
			return "DISTRIBUTOR";
		}
		return "DUAL";
	}

	private static void appendPersistedLimitLines(
			List<OrderResourceLine> lines,
			List<OrderPromotions> promotions,
			Map<Long, Integer> qtyByItem,
			Map<Long, Long> distributorByItem,
			long orderDistributorId,
			String receiptType,
			String orderClass) {
		if (promotions == null || promotions.isEmpty()) {
			return;
		}
		for (OrderPromotions promo : promotions) {
			if (promo == null || !"limited_buy".equals(stringVal(promo.getActivityType()))) {
				continue;
			}
			long itemId = promo.getItemId() == null ? 0L : promo.getItemId();
			int num = qtyByItem.getOrDefault(itemId, 0);
			long limitId = promo.getActivityId() == null ? 0L : promo.getActivityId();
			if (itemId <= 0L || num <= 0 || limitId <= 0L) {
				continue;
			}
			long distributorId = distributorByItem.getOrDefault(itemId, orderDistributorId);
			lines.add(new OrderResourceLine(
					0L, itemId, num, "LIMIT", distributorId, limitId, 0, receiptType, orderClass, false, false));
		}
	}

	private static void appendPersistedSeckillQuotaLines(
			List<OrderResourceLine> lines,
			List<OrderPromotions> promotions,
			Map<Long, NormalOrdersItems> itemById,
			Map<Long, Integer> qtyByItem,
			String orderClass,
			String receiptType) {
		boolean emitted = false;
		if (promotions != null) {
			for (OrderPromotions promo : promotions) {
				if (promo == null || !"limited_time_sale".equals(stringVal(promo.getActivityType()))) {
					continue;
				}
				long itemId = promo.getItemId() == null ? 0L : promo.getItemId();
				NormalOrdersItems item = itemById.get(itemId);
				int qty = qtyByItem.getOrDefault(itemId, 0);
				long activityId = promo.getActivityId() == null ? 0L : promo.getActivityId();
				if (item == null || qty <= 0 || activityId <= 0L) {
					continue;
				}
				int priceFen = persistedActivityPriceFen(item);
				int storePoolNum = (int) Math.min((long) priceFen * (long) qty, Integer.MAX_VALUE);
				lines.add(new OrderResourceLine(
						0L,
						itemId,
						qty,
						"SECKILL_QUOTA",
						item.getDistributorId() == null ? 0L : item.getDistributorId(),
						activityId,
						storePoolNum,
						receiptType,
						"seckill",
						false,
						false));
				emitted = true;
			}
		}
		if (!emitted && "seckill".equalsIgnoreCase(orderClass)) {
			for (Map.Entry<Long, NormalOrdersItems> e : itemById.entrySet()) {
				NormalOrdersItems item = e.getValue();
				int qty = qtyByItem.getOrDefault(e.getKey(), 0);
				long activityId = item.getActId() == null ? 0L : item.getActId();
				if (qty <= 0 || activityId <= 0L) {
					continue;
				}
				int priceFen = persistedActivityPriceFen(item);
				int storePoolNum = (int) Math.min((long) priceFen * (long) qty, Integer.MAX_VALUE);
				lines.add(new OrderResourceLine(
						0L,
						e.getKey(),
						qty,
						"SECKILL_QUOTA",
						item.getDistributorId() == null ? 0L : item.getDistributorId(),
						activityId,
						storePoolNum,
						receiptType,
						"seckill",
						false,
						false));
			}
		}
	}

	@SuppressWarnings("unchecked")
	private static void appendLimitLines(List<OrderResourceLine> lines, Map<String, Object> od, long orderDistributorId) {
		Object promoRaw = od.get("items_promotion");
		if (!(promoRaw instanceof List<?> promos) || promos.isEmpty()) {
			return;
		}
		Map<Long, Integer> numByItem = new HashMap<>();
		Map<Long, Long> distributorByItem = new HashMap<>();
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
					distributorByItem.putIfAbsent(itemId, longVal(row.get("distributor_id"), orderDistributorId));
				}
			}
		}
		for (Object o : promos) {
			if (!(o instanceof Map<?, ?> promoRawMap)) {
				continue;
			}
			Map<String, Object> promo = (Map<String, Object>) promoRawMap;
			if (!"limited_buy".equals(stringVal(promo.get("activity_type")))) {
				continue;
			}
			long itemId = longVal(promo.get("item_id"), 0L);
			int num = numByItem.getOrDefault(itemId, 0);
			long limitId = longVal(promo.get("activity_id"), 0L);
			if (itemId <= 0L || num <= 0 || limitId <= 0L) {
				continue;
			}
			long distributorId = longVal(promo.get("shop_id"), distributorByItem.getOrDefault(itemId, orderDistributorId));
			lines.add(new OrderResourceLine(
					0L, itemId, num, "LIMIT", distributorId, limitId, 0, stringVal(od.get("receipt_type")),
					stringVal(od.get("order_class")), false, false));
		}
	}

	@SuppressWarnings("unchecked")
	private static void appendSeckillQuotaLines(
			List<OrderResourceLine> lines, Map<String, Object> od, String orderClass, long seckillId) {
		Map<Long, Map<String, Object>> itemById = new LinkedHashMap<>();
		Object itemsRaw = od.get("items");
		if (itemsRaw instanceof List<?> items) {
			for (Object o : items) {
				if (!(o instanceof Map<?, ?> row)) {
					continue;
				}
				long itemId = longVal(row.get("item_id"), 0L);
				if (itemId > 0L) {
					itemById.put(itemId, (Map<String, Object>) row);
				}
			}
		}
		Object promoRaw = od.get("items_promotion");
		boolean emitted = false;
		if (promoRaw instanceof List<?> promos) {
			for (Object o : promos) {
				if (!(o instanceof Map<?, ?> promoRawMap)) {
					continue;
				}
				Map<String, Object> promo = (Map<String, Object>) promoRawMap;
				if (!"limited_time_sale".equals(stringVal(promo.get("activity_type")))) {
					continue;
				}
				long itemId = longVal(promo.get("item_id"), 0L);
				Map<String, Object> item = itemById.get(itemId);
				if (item == null) {
					continue;
				}
				int qty = intVal(item.get("num"), 0);
				if (qty <= 0) {
					continue;
				}
				long activityId = longVal(promo.get("activity_id"), 0L);
				if (activityId <= 0L) {
					continue;
				}
				int priceFen = activityPriceFen(item);
				lines.add(seckillQuotaLine(od, item, itemId, qty, activityId, priceFen));
				emitted = true;
			}
		}
		if (!emitted && "seckill".equalsIgnoreCase(orderClass) && seckillId > 0L) {
			for (Map.Entry<Long, Map<String, Object>> e : itemById.entrySet()) {
				Map<String, Object> item = e.getValue();
				int qty = intVal(item.get("num"), 0);
				if (qty <= 0) {
					continue;
				}
				long activityId = firstLong(item.get("act_id"), item.get("seckill_id"), seckillId);
				int priceFen = activityPriceFen(item);
				lines.add(seckillQuotaLine(od, item, e.getKey(), qty, activityId, priceFen));
			}
		}
	}

	private static OrderResourceLine seckillQuotaLine(
			Map<String, Object> od,
			Map<String, Object> item,
			long itemId,
			int qty,
			long activityId,
			int activityPriceFen) {
		int storePoolNum = (int) Math.min((long) activityPriceFen * (long) qty, Integer.MAX_VALUE);
		return new OrderResourceLine(
				0L,
				itemId,
				qty,
				"SECKILL_QUOTA",
				longVal(item.get("distributor_id"), 0L),
				activityId,
				storePoolNum,
				stringVal(od.get("receipt_type")),
				"seckill",
				false,
				false);
	}

	private static int activityPriceFen(Map<String, Object> item) {
		int activityPrice = intVal(item.get("activity_price"), 0);
		if (activityPrice <= 0) {
			activityPrice = intVal(item.get("price"), 0);
		}
		return Math.max(0, activityPrice);
	}

	private static int persistedActivityPriceFen(NormalOrdersItems item) {
		if (item == null) {
			return 0;
		}
		int price = item.getPrice() == null ? 0 : Math.max(0, item.getPrice());
		int num = item.getNum() == null ? 0 : item.getNum();
		int discountFee = item.getDiscountFee() == null ? 0 : Math.max(0, item.getDiscountFee());
		if (num > 0 && discountFee > 0) {
			int activity = (price * num - discountFee) / num;
			if (activity > 0) {
				return activity;
			}
		}
		return price;
	}

	private static void collectCouponCodes(Object discountInfoRaw, List<String> codes) {
		Iterable<?> rows = null;
		if (discountInfoRaw instanceof List<?> list) {
			rows = list;
		} else if (discountInfoRaw instanceof Map<?, ?> map) {
			rows = map.values();
		}
		if (rows == null) {
			return;
		}
		for (Object o : rows) {
			if (!(o instanceof Map<?, ?> row)) {
				continue;
			}
			Object codeObj = row.get("coupon_code");
			if (codeObj == null) {
				continue;
			}
			String code = codeObj.toString().trim();
			if (!code.isEmpty() && !codes.contains(code)) {
				codes.add(code);
			}
		}
	}

	private static boolean isShopadmin(Map<String, Object> pr, Map<String, Object> od) {
		return "normal_shopadmin".equals(stringVal(pr.get("order_type")))
				|| "normal_shopadmin".equals(stringVal(od.get("order_type")))
				|| "shopadmin".equals(stringVal(od.get("order_class")));
	}

	private static boolean isShopadminFastBuy(Map<String, Object> pr, Map<String, Object> od) {
		return "fastbuy".equals(stringVal(pr.get("cart_type"))) || truthy(od.get("uses_platform_item_stock"));
	}

	private static boolean isEmployeePurchase(Map<String, Object> pr, Map<String, Object> od) {
		return "normal_employee_purchase".equals(stringVal(pr.get("order_type")))
				|| "employee_purchase".equals(stringVal(od.get("order_class")));
	}

	private static boolean truthy(Object v) {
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

	private static long firstLong(Object... values) {
		for (Object v : values) {
			long n = longVal(v, 0L);
			if (n > 0L) {
				return n;
			}
		}
		return 0L;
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

	static List<OrderResourceLine> stockLinesOf(List<OrderResourceLine> lines) {
		List<OrderResourceLine> stock = new ArrayList<>();
		if (lines == null) {
			return stock;
		}
		for (OrderResourceLine line : lines) {
			if (line == null) {
				continue;
			}
			String pool = line.getPoolType() == null ? "" : line.getPoolType().trim();
			if ("LIMIT".equalsIgnoreCase(pool) || "SECKILL_QUOTA".equalsIgnoreCase(pool)) {
				continue;
			}
			stock.add(line);
		}
		return stock;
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
