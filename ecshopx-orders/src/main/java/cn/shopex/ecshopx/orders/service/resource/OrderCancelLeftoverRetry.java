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

import cn.shopex.ecshopx.common.port.order.EmployeePurchaseOrderCancelRestorePort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 取消 leftover 检测与按公司扫描。库存/未支付积分仍用未完成剩余冻结做 surplus 推断。
 */
final class OrderCancelLeftoverRetry {

	private static final String REMAINING_FREEZE_SQL =
			"IFNULL(num,0) - IFNULL(delivery_item_num,0) - IFNULL(cancel_item_num,0) > 0";

	private final NormalOrdersMapper normalOrdersMapper;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderPromotionsMapper orderPromotionsMapper;
	private final OrderResourceLineFactory orderResourceLineFactory;
	private final OrderStockResourcePort orderStockResourcePort;
	private final OrderQuotaResourcePort orderQuotaResourcePort;
	private final OrderCouponResourcePort orderCouponResourcePort;
	private final OrderPointResourcePort orderPointResourcePort;
	private final EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort;
	private final ThreadLocal<Map<Long, List<OrderResourceLine>>> openLinesCache = new ThreadLocal<>();
	private final ThreadLocal<List<OrderResourceLine>> consumedLeftoverStock = new ThreadLocal<>();
	private final ThreadLocal<Map<String, Integer>> consumedUnpaidPoints = new ThreadLocal<>();

	OrderCancelLeftoverRetry(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderPromotionsMapper orderPromotionsMapper,
			OrderResourceLineFactory orderResourceLineFactory,
			OrderStockResourcePort orderStockResourcePort,
			OrderQuotaResourcePort orderQuotaResourcePort,
			OrderCouponResourcePort orderCouponResourcePort,
			OrderPointResourcePort orderPointResourcePort,
			EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderPromotionsMapper = orderPromotionsMapper;
		this.orderResourceLineFactory = orderResourceLineFactory;
		this.orderStockResourcePort = orderStockResourcePort;
		this.orderQuotaResourcePort = orderQuotaResourcePort;
		this.orderCouponResourcePort = orderCouponResourcePort;
		this.orderPointResourcePort = orderPointResourcePort;
		this.employeePurchaseOrderCancelRestorePort = employeePurchaseOrderCancelRestorePort;
	}

	void beginCronRun() {
		openLinesCache.set(new LinkedHashMap<>());
		consumedLeftoverStock.set(new ArrayList<>());
		consumedUnpaidPoints.set(new LinkedHashMap<>());
	}

	void endCronRun() {
		openLinesCache.remove();
		consumedLeftoverStock.remove();
		consumedUnpaidPoints.remove();
	}

	List<OrderResourceLine> leftoverStockLines(
			long companyId, List<OrderResourceLine> stockLines) {
		List<OrderResourceLine> retry = new ArrayList<>();
		if (stockLines == null || stockLines.isEmpty()) {
			return retry;
		}
		List<OrderResourceLine> openLines = openRemainingStockLines(companyId);
		for (OrderResourceLine line : stockLines) {
			if (line == null || line.getQty() <= 0) {
				continue;
			}
			String pool = line.getPoolType() == null ? "" : line.getPoolType().trim();
			if ("DUAL".equalsIgnoreCase(pool) || "MERGED".equalsIgnoreCase(pool)) {
				int explainedStore = 0;
				int explainedWarehouse = 0;
				for (OrderResourceLine open : openLines) {
					explainedStore += storeOccupancy(line, open);
					explainedWarehouse += warehouseOccupancy(line, open);
				}
				explainedStore += consumedLeftoverStoreQty(companyId, line);
				explainedWarehouse += consumedLeftoverWarehouseQty(companyId, line);
				OrderResourceLine dualLeft =
						orderStockResourcePort.leftoverDualReleaseLine(
								companyId, line, explainedStore, explainedWarehouse);
				if (dualLeft != null && dualLeft.getQty() > 0) {
					retry.add(dualLeft);
					continue;
				}
			}
			int explained = 0;
			for (OrderResourceLine open : openLines) {
				explained += occupancyForLeftover(companyId, line, open);
			}
			explained += consumedLeftoverStockQty(companyId, line);
			int qty = orderStockResourcePort.leftoverReleaseQty(companyId, line, explained);
			if (qty > 0) {
				retry.add(copyLineWithQty(line, qty));
			}
		}
		return retry;
	}

	List<OrderResourceLine> leftoverQuotaLines(
			long companyId, long orderId, List<OrderResourceLine> lines, List<NormalOrdersItems> items) {
		List<OrderResourceLine> quota = new ArrayList<>();
		if (lines == null) {
			return quota;
		}
		Map<Long, Integer> remainingFreezeByItemId = remainingFreezeByItemId(items);
		boolean limitLeft = orderQuotaResourcePort.hasUnreleasedQuota(companyId, orderId);
		boolean seckillLeft = orderQuotaResourcePort.hasUnreleasedSeckillQuota(companyId, orderId);
		boolean presaleLeft = orderQuotaResourcePort.hasUnreleasedPresaleLimit(companyId, orderId);
		for (OrderResourceLine line : lines) {
			if (line == null) {
				continue;
			}
			String pool = line.getPoolType() == null ? "" : line.getPoolType().trim();
			if ("LIMIT".equalsIgnoreCase(pool) && limitLeft) {
				int remain =
						orderQuotaResourcePort.unreleasedLimitQty(
								companyId,
								orderId,
								line.getSupplierId(),
								line.getItemId(),
								line.getDistributorId());
				if (remain <= 0) {
					continue;
				}
				int remainingFreeze = remainingFreezeByItemId.getOrDefault(line.getItemId(), 0);
				int leftoverQty = Math.min(line.getQty(), Math.max(0, remain - remainingFreeze));
				if (leftoverQty > 0) {
					quota.add(copyLineWithQty(line, leftoverQty));
				}
			} else if ("SECKILL_QUOTA".equalsIgnoreCase(pool) && seckillLeft) {
				quota.add(line);
			}
		}
		if (presaleLeft) {
			quota.add(
					new OrderResourceLine(
							0L, 0L, 1, "PRESALE_LIMIT", 0L, 0L, 0, "", "normal", true, false));
		}
		return quota;
	}

	void consumeLeftoverStock(List<OrderResourceLine> stockLines) {
		List<OrderResourceLine> consumed = consumedLeftoverStock.get();
		if (consumed == null || stockLines == null || stockLines.isEmpty()) {
			return;
		}
		for (OrderResourceLine line : stockLines) {
			if (line != null && line.getQty() > 0) {
				consumed.add(line);
			}
		}
	}

	void consumeUnpaidPoint(NormalOrders order, int point) {
		Map<String, Integer> consumed = consumedUnpaidPoints.get();
		if (consumed == null || order == null || point <= 0) {
			return;
		}
		if (order.getCompanyId() == null || order.getUserId() == null) {
			return;
		}
		consumed.merge(pointConsumeKey(order.getCompanyId(), order.getUserId()), point, Integer::sum);
	}

	int explainedFrozenByOtherOpenOrders(NormalOrders order) {
		if (order == null || order.getCompanyId() == null || order.getUserId() == null) {
			return 0;
		}
		List<NormalOrders> rows =
				normalOrdersMapper.selectList(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, order.getCompanyId())
								.eq(NormalOrders::getUserId, order.getUserId()));
		if (rows == null || rows.isEmpty()) {
			return 0;
		}
		int explained = 0;
		for (NormalOrders row : rows) {
			if (row == null || row.getOrderId() == null) {
				continue;
			}
			if (order.getOrderId() != null && row.getOrderId().longValue() == order.getOrderId().longValue()) {
				continue;
			}
			if ("CANCEL".equalsIgnoreCase(safe(row.getOrderStatus()))
					|| "DONE".equalsIgnoreCase(safe(row.getOrderStatus()))) {
				continue;
			}
			if (assetsAlreadyConfirmed(row)) {
				continue;
			}
			explained += pointOf(row);
		}
		explained += consumedUnpaidPointQty(order);
		return explained;
	}

	private int consumedLeftoverStoreQty(long companyId, OrderResourceLine line) {
		List<OrderResourceLine> consumed = consumedLeftoverStock.get();
		if (consumed == null || consumed.isEmpty() || line == null) {
			return 0;
		}
		int qty = 0;
		for (OrderResourceLine released : consumed) {
			qty += storeOccupancy(line, released);
		}
		return qty;
	}

	private int consumedLeftoverWarehouseQty(long companyId, OrderResourceLine line) {
		List<OrderResourceLine> consumed = consumedLeftoverStock.get();
		if (consumed == null || consumed.isEmpty() || line == null) {
			return 0;
		}
		int qty = 0;
		for (OrderResourceLine released : consumed) {
			qty += warehouseOccupancy(line, released);
		}
		return qty;
	}

	private int consumedLeftoverStockQty(long companyId, OrderResourceLine line) {
		List<OrderResourceLine> consumed = consumedLeftoverStock.get();
		if (consumed == null || consumed.isEmpty() || line == null) {
			return 0;
		}
		int qty = 0;
		for (OrderResourceLine released : consumed) {
			qty += occupancyForLeftover(companyId, line, released);
		}
		return qty;
	}

	private int occupancyForLeftover(long companyId, OrderResourceLine leftover, OrderResourceLine open) {
		if (leftover == null || open == null || leftover.getItemId() != open.getItemId()) {
			return 0;
		}
		String pool = leftover.getPoolType() == null ? "" : leftover.getPoolType().trim();
		if ("DISTRIBUTOR".equalsIgnoreCase(pool) || "SHOP".equalsIgnoreCase(pool)) {
			return storeOccupancy(leftover, open);
		}
		if ("PLATFORM".equalsIgnoreCase(pool)
				|| "SUPPLIER".equalsIgnoreCase(pool)
				|| pool.isEmpty()) {
			return warehouseOccupancy(leftover, open);
		}
		if (orderStockResourcePort.sharesFrozenPool(companyId, leftover, open)) {
			return Math.max(0, open.getQty());
		}
		return 0;
	}

	private static int storeOccupancy(OrderResourceLine leftover, OrderResourceLine open) {
		if (!sameItem(leftover, open) || isolatedPool(leftover) || isolatedPool(open)) {
			return 0;
		}
		if (leftover.getDistributorId() != open.getDistributorId()) {
			return 0;
		}
		String pool = open.getPoolType() == null ? "" : open.getPoolType().trim();
		if ("DISTRIBUTOR".equalsIgnoreCase(pool) || "SHOP".equalsIgnoreCase(pool)) {
			return Math.max(0, open.getQty());
		}
		if ("DUAL".equalsIgnoreCase(pool) || "MERGED".equalsIgnoreCase(pool)) {
			return Math.min(Math.max(0, open.getQty()), Math.max(0, open.getStorePoolNum()));
		}
		return 0;
	}

	private static int warehouseOccupancy(OrderResourceLine leftover, OrderResourceLine open) {
		if (!sameItem(leftover, open) || isolatedPool(leftover) || isolatedPool(open)) {
			return 0;
		}
		String pool = open.getPoolType() == null ? "" : open.getPoolType().trim();
		if ("PLATFORM".equalsIgnoreCase(pool) || "SUPPLIER".equalsIgnoreCase(pool) || pool.isEmpty()) {
			return Math.max(0, open.getQty());
		}
		if ("DUAL".equalsIgnoreCase(pool) || "MERGED".equalsIgnoreCase(pool)) {
			int store = Math.min(Math.max(0, open.getQty()), Math.max(0, open.getStorePoolNum()));
			return Math.max(0, open.getQty() - store);
		}
		return 0;
	}

	private static boolean sameItem(OrderResourceLine leftover, OrderResourceLine open) {
		return leftover != null
				&& open != null
				&& leftover.getItemId() > 0L
				&& leftover.getItemId() == open.getItemId();
	}

	private static boolean isolatedPool(OrderResourceLine line) {
		if (line == null) {
			return true;
		}
		if (line.isPresale()) {
			return true;
		}
		String orderClass = line.getOrderClass() == null ? "" : line.getOrderClass().trim();
		return "seckill".equalsIgnoreCase(orderClass)
				|| "groups".equalsIgnoreCase(orderClass)
				|| "pointsmall".equalsIgnoreCase(orderClass);
	}

	private int consumedUnpaidPointQty(NormalOrders order) {
		Map<String, Integer> consumed = consumedUnpaidPoints.get();
		if (consumed == null || order == null || order.getCompanyId() == null || order.getUserId() == null) {
			return 0;
		}
		return Math.max(0, consumed.getOrDefault(pointConsumeKey(order.getCompanyId(), order.getUserId()), 0));
	}

	private static String pointConsumeKey(long companyId, long userId) {
		return companyId + ":" + userId;
	}

	private static Map<Long, Integer> remainingFreezeByItemId(List<NormalOrdersItems> items) {
		Map<Long, Integer> remaining = new LinkedHashMap<>();
		if (items == null) {
			return remaining;
		}
		for (NormalOrdersItems item : items) {
			if (item == null || item.getItemId() == null || item.getItemId() <= 0L) {
				continue;
			}
			remaining.merge(
					item.getItemId(),
					OrderCancelResourceReleaseService.remainingFreezeQty(item),
					Integer::sum);
		}
		return remaining;
	}

	List<NormalOrders> payedPartialCancelLeftoverOrders() {
		return payedPartialCancelLeftoverOrders(null);
	}

	List<NormalOrders> payedPartialCancelLeftoverOrders(long companyId) {
		if (companyId <= 0L) {
			return List.of();
		}
		return payedPartialCancelLeftoverOrders(Long.valueOf(companyId));
	}

	private List<NormalOrders> payedPartialCancelLeftoverOrders(Long companyId) {
		LambdaQueryWrapper<NormalOrders> query =
				new LambdaQueryWrapper<NormalOrders>()
						.in(
								NormalOrders::getOrderStatus,
								"PAYED",
								"WAIT_BUYER_CONFIRM",
								"DONE",
								"WAIT_GROUPS_SUCCESS")
						.eq(NormalOrders::getCancelResourcePending, 1)
						.apply(
								"EXISTS (SELECT 1 FROM orders_normal_orders_items i"
										+ " WHERE i.order_id = orders_normal_orders.order_id"
										+ " AND i.company_id = orders_normal_orders.company_id"
										+ " AND IFNULL(i.cancel_item_num,0) > 0)");
		if (companyId != null) {
			query.eq(NormalOrders::getCompanyId, companyId);
		}
		List<NormalOrders> rows = normalOrdersMapper.selectList(query);
		if (rows == null || rows.isEmpty()) {
			return List.of();
		}
		List<NormalOrders> orders = new ArrayList<>();
		for (NormalOrders order : rows) {
			if (order != null && isPartialCancelLeftoverStatus(order.getOrderStatus())) {
				orders.add(order);
			}
		}
		return orders;
	}

	static boolean isPartialCancelLeftoverStatus(String orderStatus) {
		String status = safe(orderStatus);
		return "PAYED".equalsIgnoreCase(status)
				|| "WAIT_BUYER_CONFIRM".equalsIgnoreCase(status)
				|| "DONE".equalsIgnoreCase(status)
				|| "WAIT_GROUPS_SUCCESS".equalsIgnoreCase(status);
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

	boolean assetsAlreadyConfirmed(NormalOrders order) {
		if (OrderCancelResourceReleaseService.assetsAlreadyConfirmed(order)) {
			return true;
		}
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return false;
		}
		if (!OrderCancelResourceReleaseService.confirmsAssetsAtCreate(order)) {
			return false;
		}
		long companyId = order.getCompanyId();
		long orderId = order.getOrderId();
		long userId = order.getUserId() == null ? 0L : order.getUserId();
		int point = pointOf(order);
		if (orderCouponResourcePort.hasUnconfirmedCoupon(companyId, userId, orderId)) {
			return false;
		}
		if (point > 0 && orderPointResourcePort.hasUnconfirmedPoint(companyId, userId, orderId, point)) {
			return false;
		}
		return !orderQuotaResourcePort.hasUnconfirmedQuota(companyId, orderId);
	}

	private List<OrderResourceLine> openRemainingStockLines(long companyId) {
		Map<Long, List<OrderResourceLine>> cache = openLinesCache.get();
		if (cache != null && cache.containsKey(companyId)) {
			return cache.get(companyId);
		}
		List<OrderResourceLine> loaded = loadOpenRemainingStockLines(companyId);
		if (cache != null) {
			cache.put(companyId, loaded);
		}
		return loaded;
	}

	private List<OrderResourceLine> loadOpenRemainingStockLines(long companyId) {
		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getCompanyId, companyId)
								.apply(REMAINING_FREEZE_SQL));
		if (items == null || items.isEmpty()) {
			return List.of();
		}
		Map<Long, List<NormalOrdersItems>> byOrder = new LinkedHashMap<>();
		for (NormalOrdersItems item : items) {
			if (item == null
					|| item.getOrderId() == null
					|| OrderCancelResourceReleaseService.remainingFreezeQty(item) <= 0) {
				continue;
			}
			byOrder.computeIfAbsent(item.getOrderId(), key -> new ArrayList<>()).add(item);
		}
		List<OrderResourceLine> open = new ArrayList<>();
		for (Map.Entry<Long, List<NormalOrdersItems>> entry : byOrder.entrySet()) {
			NormalOrders openOrder = loadOrder(companyId, entry.getKey());
			if (openOrder == null) {
				openOrder = new NormalOrders();
				openOrder.setCompanyId(companyId);
				openOrder.setOrderId(entry.getKey());
				openOrder.setOrderClass("normal");
			}
			if ("CANCEL".equalsIgnoreCase(safe(openOrder.getOrderStatus()))) {
				continue;
			}
			List<OrderPromotions> promotions =
					orderPromotionsMapper.selectList(
							new LambdaQueryWrapper<OrderPromotions>().eq(OrderPromotions::getMoid, entry.getKey()));
			boolean shareStore =
					"employee_purchase".equalsIgnoreCase(safe(openOrder.getOrderClass()))
							&& employeePurchaseOrderCancelRestorePort != null
							&& employeePurchaseOrderCancelRestorePort.isShareStore(companyId, entry.getKey());
			open.addAll(
					stockLinesOf(
							orderResourceLineFactory.fromPersistedOrder(
									openOrder,
									entry.getValue(),
									promotions == null ? List.of() : promotions,
									shareStore,
									OrderCancelResourceReleaseService::remainingFreezeQty,
									true)));
		}
		return open;
	}

	private NormalOrders loadOrder(long companyId, long orderId) {
		if (companyId <= 0L || orderId <= 0L) {
			return null;
		}
		return normalOrdersMapper.selectOne(
				new LambdaQueryWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, companyId)
						.eq(NormalOrders::getOrderId, orderId)
						.last("LIMIT 1"));
	}

	private static OrderResourceLine copyLineWithQty(OrderResourceLine source, int qty) {
		OrderResourceLine copy =
				new OrderResourceLine(
						source.getOrderItemId(),
						source.getItemId(),
						qty,
						source.getPoolType(),
						source.getDistributorId(),
						source.getSupplierId(),
						clippedStorePoolNum(source, qty),
						source.getReceiptType(),
						source.getOrderClass(),
						source.isPresale(),
						source.isGift(),
						source.getOrderItemType());
		copy.setStorePoolSplitPersisted(source.isStorePoolSplitPersisted());
		return copy;
	}

	private static int clippedStorePoolNum(OrderResourceLine source, int qty) {
		String pool = source.getPoolType() == null ? "" : source.getPoolType().trim();
		if ("DUAL".equalsIgnoreCase(pool) || "MERGED".equalsIgnoreCase(pool)) {
			return Math.min(Math.max(0, qty), Math.max(0, source.getStorePoolNum()));
		}
		return source.getStorePoolNum();
	}

	private static int pointOf(NormalOrders order) {
		return OrderCancelResourceReleaseService.pointOf(order);
	}

	private static String safe(String s) {
		return s == null ? "" : s.trim();
	}
}
