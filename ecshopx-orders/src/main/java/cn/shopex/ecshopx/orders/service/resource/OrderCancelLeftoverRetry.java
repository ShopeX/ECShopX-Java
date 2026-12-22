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

import cn.shopex.ecshopx.aftersales.domain.AftersalesRefund;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper;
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

	private static final String STILL_HELD_FREEZE_SQL =
			"IFNULL(num,0) - IFNULL(delivery_item_num,0) > 0";

	private final NormalOrdersMapper normalOrdersMapper;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderPromotionsMapper orderPromotionsMapper;
	private final OrderResourceLineFactory orderResourceLineFactory;
	private final OrderStockResourcePort orderStockResourcePort;
	private final OrderQuotaResourcePort orderQuotaResourcePort;
	private final OrderCouponResourcePort orderCouponResourcePort;
	private final OrderPointResourcePort orderPointResourcePort;
	private final EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort;
	private final AftersalesRefundMapper aftersalesRefundMapper;
	private final ThreadLocal<Map<Long, List<OpenStockLine>>> openLinesCache = new ThreadLocal<>();
	private final ThreadLocal<Map<Long, List<OrderResourceLine>>> consumedLeftoverStock = new ThreadLocal<>();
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
			EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort,
			AftersalesRefundMapper aftersalesRefundMapper) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderPromotionsMapper = orderPromotionsMapper;
		this.orderResourceLineFactory = orderResourceLineFactory;
		this.orderStockResourcePort = orderStockResourcePort;
		this.orderQuotaResourcePort = orderQuotaResourcePort;
		this.orderCouponResourcePort = orderCouponResourcePort;
		this.orderPointResourcePort = orderPointResourcePort;
		this.employeePurchaseOrderCancelRestorePort = employeePurchaseOrderCancelRestorePort;
		this.aftersalesRefundMapper = aftersalesRefundMapper;
	}

	void beginCronRun() {
		openLinesCache.set(new LinkedHashMap<>());
		consumedLeftoverStock.set(new LinkedHashMap<>());
		consumedUnpaidPoints.set(new LinkedHashMap<>());
	}

	void endCronRun() {
		openLinesCache.remove();
		consumedLeftoverStock.remove();
		consumedUnpaidPoints.remove();
	}

	List<OrderResourceLine> leftoverStockLines(
			long companyId, List<OrderResourceLine> stockLines) {
		return leftoverStockLines(companyId, 0L, stockLines);
	}

	List<OrderResourceLine> leftoverStockLines(
			long companyId, long excludeOrderId, List<OrderResourceLine> stockLines) {
		List<OrderResourceLine> retry = new ArrayList<>();
		if (stockLines == null || stockLines.isEmpty()) {
			return retry;
		}
		List<OrderResourceLine> openLines = openRemainingStockLines(companyId, excludeOrderId);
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
			int cancelQty = line.getQty();
			int safeQty = orderStockResourcePort.leftoverReleaseQty(companyId, line, explained);
			int qty = Math.min(cancelQty, Math.max(0, safeQty));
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
		int reservedPresale = orderQuotaResourcePort.unreleasedPresaleLimitQty(companyId, orderId);
		int remainingPresale = remainingPresaleLimitQty(items);
		boolean presaleLeft = reservedPresale > remainingPresale;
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
							0L,
							0L,
							Math.max(1, reservedPresale - remainingPresale),
							"PRESALE_LIMIT",
							0L,
							0L,
							0,
							"",
							"normal",
							true,
							false));
		}
		return quota;
	}

	void consumeLeftoverStock(long companyId, List<OrderResourceLine> stockLines) {
		Map<Long, List<OrderResourceLine>> consumed = consumedLeftoverStock.get();
		if (consumed == null || stockLines == null || stockLines.isEmpty() || companyId <= 0L) {
			return;
		}
		List<OrderResourceLine> companyConsumed =
				consumed.computeIfAbsent(companyId, key -> new ArrayList<>());
		for (OrderResourceLine line : stockLines) {
			if (line != null && line.getQty() > 0) {
				companyConsumed.add(line);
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
		List<OrderResourceLine> consumed = consumedLines(companyId);
		if (consumed.isEmpty() || line == null) {
			return 0;
		}
		int qty = 0;
		for (OrderResourceLine released : consumed) {
			qty += storeOccupancy(line, released);
		}
		return qty;
	}

	private int consumedLeftoverWarehouseQty(long companyId, OrderResourceLine line) {
		List<OrderResourceLine> consumed = consumedLines(companyId);
		if (consumed.isEmpty() || line == null) {
			return 0;
		}
		int qty = 0;
		for (OrderResourceLine released : consumed) {
			qty += warehouseOccupancy(line, released);
		}
		return qty;
	}

	private int consumedLeftoverStockQty(long companyId, OrderResourceLine line) {
		List<OrderResourceLine> consumed = consumedLines(companyId);
		if (consumed.isEmpty() || line == null) {
			return 0;
		}
		int qty = 0;
		for (OrderResourceLine released : consumed) {
			qty += occupancyForLeftover(companyId, line, released);
		}
		return qty;
	}

	private List<OrderResourceLine> consumedLines(long companyId) {
		Map<Long, List<OrderResourceLine>> consumed = consumedLeftoverStock.get();
		if (consumed == null || companyId <= 0L) {
			return List.of();
		}
		List<OrderResourceLine> lines = consumed.get(companyId);
		return lines == null ? List.of() : lines;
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

	private List<OrderResourceLine> openRemainingStockLines(long companyId, long excludeOrderId) {
		Map<Long, List<OpenStockLine>> cache = openLinesCache.get();
		List<OpenStockLine> loaded;
		if (cache != null && cache.containsKey(companyId)) {
			loaded = cache.get(companyId);
		} else {
			loaded = loadOpenRemainingStockLines(companyId);
			if (cache != null) {
				cache.put(companyId, loaded);
			}
		}
		List<OrderResourceLine> open = new ArrayList<>();
		for (OpenStockLine row : loaded) {
			if (row == null || row.line == null) {
				continue;
			}
			if (excludeOrderId > 0L && row.orderId == excludeOrderId) {
				continue;
			}
			open.add(row.line);
		}
		return open;
	}

	private List<OpenStockLine> loadOpenRemainingStockLines(long companyId) {
		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getCompanyId, companyId)
								.apply(STILL_HELD_FREEZE_SQL));
		if (items == null || items.isEmpty()) {
			return List.of();
		}
		Map<Long, List<NormalOrdersItems>> byOrder = new LinkedHashMap<>();
		for (NormalOrdersItems item : items) {
			if (item == null || item.getOrderId() == null) {
				continue;
			}
			byOrder.computeIfAbsent(item.getOrderId(), key -> new ArrayList<>()).add(item);
		}
		Map<Long, Integer> occupancyQtyByItemId = new LinkedHashMap<>();
		Map<Long, NormalOrders> ordersById = new LinkedHashMap<>();
		Map<Long, List<OrderPromotions>> promotionsByOrder = new LinkedHashMap<>();
		Map<Long, Boolean> shareStoreByOrder = new LinkedHashMap<>();
		for (Map.Entry<Long, List<NormalOrdersItems>> entry : byOrder.entrySet()) {
			NormalOrders openOrder = loadOrder(companyId, entry.getKey());
			if (openOrder == null) {
				throw new IllegalStateException(
						"open order missing for leftover occupancy companyId="
								+ companyId
								+ " orderId="
								+ entry.getKey());
			}
			ordersById.put(entry.getKey(), openOrder);
			List<OrderPromotions> promotions =
					orderPromotionsMapper.selectList(
							new LambdaQueryWrapper<OrderPromotions>().eq(OrderPromotions::getMoid, entry.getKey()));
			promotionsByOrder.put(entry.getKey(), promotions == null ? List.of() : promotions);
			boolean shareStore =
					"employee_purchase".equalsIgnoreCase(safe(openOrder.getOrderClass()))
							&& employeePurchaseOrderCancelRestorePort != null
							&& employeePurchaseOrderCancelRestorePort.isShareStore(companyId, entry.getKey());
			shareStoreByOrder.put(entry.getKey(), shareStore);
			for (NormalOrdersItems item : entry.getValue()) {
				if (item == null || item.getId() == null) {
					continue;
				}
				int held = stillHeldFreezeQty(openOrder, item);
				if (held > 0) {
					occupancyQtyByItemId.put(item.getId(), held);
				}
			}
		}
		List<OpenStockLine> passOne = occupancyLines(companyId, byOrder, ordersById, promotionsByOrder, shareStoreByOrder, occupancyQtyByItemId);
		for (Map.Entry<Long, List<NormalOrdersItems>> entry : byOrder.entrySet()) {
			NormalOrders openOrder = ordersById.get(entry.getKey());
			if (openOrder == null || cancelQtyStillHeld(openOrder)) {
				continue;
			}
			boolean hasCancelQty = false;
			for (NormalOrdersItems item : entry.getValue()) {
				if (item != null && nz(item.getCancelItemNum()) > 0) {
					hasCancelQty = true;
					break;
				}
			}
			if (!hasCancelQty) {
				continue;
			}
			List<OrderResourceLine> cancelledLines =
					stockLinesOf(
							orderResourceLineFactory.fromPersistedOrder(
									openOrder,
									entry.getValue(),
									promotionsByOrder.getOrDefault(entry.getKey(), List.of()),
									Boolean.TRUE.equals(shareStoreByOrder.get(entry.getKey())),
									item -> Math.max(0, nz(item.getCancelItemNum())),
									false,
									true));
			List<OrderResourceLine> otherOccupancy = new ArrayList<>();
			for (OpenStockLine row : passOne) {
				if (row != null && row.line != null && row.orderId != entry.getKey()) {
					otherOccupancy.add(row.line);
				}
			}
			for (NormalOrdersItems item : entry.getValue()) {
				if (item == null || item.getId() == null || nz(item.getCancelItemNum()) <= 0) {
					continue;
				}
				int explained = 0;
				OrderResourceLine cancelledLine = matchingLine(cancelledLines, item.getId());
				if (cancelledLine == null) {
					continue;
				}
				for (OrderResourceLine open : otherOccupancy) {
					explained += occupancyForLeftover(companyId, cancelledLine, open);
				}
				int leftover =
						Math.max(0, orderStockResourcePort.leftoverReleaseQty(companyId, cancelledLine, explained));
				if (leftover <= 0) {
					continue;
				}
				int unshipped = Math.max(0, nz(item.getNum()) - nz(item.getDeliveryItemNum()));
				int current = occupancyQtyByItemId.getOrDefault(item.getId(), 0);
				occupancyQtyByItemId.put(item.getId(), Math.min(unshipped, current + leftover));
			}
		}
		return occupancyLines(
				companyId, byOrder, ordersById, promotionsByOrder, shareStoreByOrder, occupancyQtyByItemId);
	}

	private List<OpenStockLine> occupancyLines(
			long companyId,
			Map<Long, List<NormalOrdersItems>> byOrder,
			Map<Long, NormalOrders> ordersById,
			Map<Long, List<OrderPromotions>> promotionsByOrder,
			Map<Long, Boolean> shareStoreByOrder,
			Map<Long, Integer> occupancyQtyByItemId) {
		List<OpenStockLine> open = new ArrayList<>();
		for (Map.Entry<Long, List<NormalOrdersItems>> entry : byOrder.entrySet()) {
			NormalOrders occupancyOrder = ordersById.get(entry.getKey());
			if (occupancyOrder == null) {
				continue;
			}
			List<NormalOrdersItems> heldItems = new ArrayList<>();
			for (NormalOrdersItems item : entry.getValue()) {
				if (item != null
						&& item.getId() != null
						&& occupancyQtyByItemId.getOrDefault(item.getId(), 0) > 0) {
					heldItems.add(item);
				}
			}
			if (heldItems.isEmpty()) {
				continue;
			}
			List<OrderResourceLine> lines =
					stockLinesOf(
							orderResourceLineFactory.fromPersistedOrder(
									occupancyOrder,
									heldItems,
									promotionsByOrder.getOrDefault(entry.getKey(), List.of()),
									Boolean.TRUE.equals(shareStoreByOrder.get(entry.getKey())),
									item -> occupancyQtyByItemId.getOrDefault(item.getId(), 0),
									true));
			for (OrderResourceLine line : lines) {
				open.add(new OpenStockLine(entry.getKey(), line));
			}
		}
		return open;
	}

	private static OrderResourceLine matchingLine(List<OrderResourceLine> lines, long itemId) {
		if (lines == null) {
			return null;
		}
		for (OrderResourceLine line : lines) {
			if (line != null && line.getOrderItemId() == itemId) {
				return line;
			}
		}
		return null;
	}

	private int stillHeldFreezeQty(NormalOrders order, NormalOrdersItems item) {
		if (item == null) {
			return 0;
		}
		int unshipped =
				Math.max(
						0,
						nz(item.getNum()) - nz(item.getDeliveryItemNum()));
		int cancelled = nz(item.getCancelItemNum());
		if (cancelled <= 0) {
			return unshipped;
		}
		if (cancelQtyStillHeld(order)) {
			return unshipped;
		}
		return Math.max(0, unshipped - cancelled);
	}

	boolean isUnapprovedPartialCancel(NormalOrders order) {
		if (order == null || !isPartialCancelLeftoverStatus(order.getOrderStatus())) {
			return false;
		}
		return cancelQtyStillHeld(order);
	}

	private boolean cancelQtyStillHeld(NormalOrders order) {
		if (order == null) {
			return true;
		}
		if ("CANCEL".equalsIgnoreCase(safe(order.getOrderStatus()))) {
			return false;
		}
		if (!isPartialCancelLeftoverStatus(order.getOrderStatus())) {
			return false;
		}
		if (aftersalesRefundMapper == null
				|| order.getCompanyId() == null
				|| order.getOrderId() == null) {
			return true;
		}
		List<AftersalesRefund> refunds =
				aftersalesRefundMapper.selectList(
						new LambdaQueryWrapper<AftersalesRefund>()
								.eq(AftersalesRefund::getCompanyId, order.getCompanyId())
								.eq(AftersalesRefund::getOrderId, order.getOrderId()));
		if (refunds == null || refunds.isEmpty()) {
			return true;
		}
		boolean sawApproved = false;
		for (AftersalesRefund refund : refunds) {
			if (refund == null) {
				continue;
			}
			String status = safe(refund.getRefundStatus());
			if (status.isEmpty() || "READY".equalsIgnoreCase(status)) {
				return true;
			}
			if ("AUDIT_SUCCESS".equalsIgnoreCase(status)
					|| "SUCCESS".equalsIgnoreCase(status)
					|| "PROCESSING".equalsIgnoreCase(status)
					|| "CHANGE".equalsIgnoreCase(status)) {
				sawApproved = true;
			}
		}
		return !sawApproved;
	}

	private static int remainingPresaleLimitQty(List<NormalOrdersItems> items) {
		if (items == null) {
			return 0;
		}
		int remaining = 0;
		for (NormalOrdersItems item : items) {
			if (item == null) {
				continue;
			}
			remaining += Math.max(0, nz(item.getNum()) - nz(item.getCancelItemNum()));
		}
		return remaining;
	}

	private static int nz(Integer v) {
		return v == null ? 0 : v;
	}

	private static final class OpenStockLine {
		private final long orderId;
		private final OrderResourceLine line;

		private OpenStockLine(long orderId, OrderResourceLine line) {
			this.orderId = orderId;
			this.line = line;
		}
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
