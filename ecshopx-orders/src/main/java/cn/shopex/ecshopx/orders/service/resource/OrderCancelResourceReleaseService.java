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
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 取消入口：先增加 {@code cancel_item_num}，再按取消数量释放冻结/已确认资源。
 * 释放失败时保留取消结果，并按本次取消数量重试释放。
 */
@Service
public class OrderCancelResourceReleaseService {

	private static final Logger log = LoggerFactory.getLogger(OrderCancelResourceReleaseService.class);

	private final NormalOrdersMapper normalOrdersMapper;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderPromotionsMapper orderPromotionsMapper;
	private final OrderResourceLineFactory orderResourceLineFactory;
	private final OrderStockResourcePort orderStockResourcePort;
	private final OrderCouponResourcePort orderCouponResourcePort;
	private final OrderPointResourcePort orderPointResourcePort;
	private final OrderQuotaResourcePort orderQuotaResourcePort;
	private final EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort;

	public OrderCancelResourceReleaseService(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderPromotionsMapper orderPromotionsMapper,
			OrderResourceLineFactory orderResourceLineFactory,
			OrderStockResourcePort orderStockResourcePort,
			OrderCouponResourcePort orderCouponResourcePort,
			OrderPointResourcePort orderPointResourcePort,
			OrderQuotaResourcePort orderQuotaResourcePort,
			EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderPromotionsMapper = orderPromotionsMapper;
		this.orderResourceLineFactory = orderResourceLineFactory;
		this.orderStockResourcePort = orderStockResourcePort;
		this.orderCouponResourcePort = orderCouponResourcePort;
		this.orderPointResourcePort = orderPointResourcePort;
		this.orderQuotaResourcePort = orderQuotaResourcePort;
		this.employeePurchaseOrderCancelRestorePort = employeePurchaseOrderCancelRestorePort;
	}

	/** 整单取消剩余未履约数量；取消数量不再增加时直接返回。 */
	public boolean cancelRemainingAndRelease(long companyId, long orderId) {
		return cancelRemainingAndRelease(loadOrder(companyId, orderId), 0L, false, true);
	}

	public boolean cancelRemainingAndRelease(NormalOrders order) {
		return cancelRemainingAndRelease(order, 0L, false, true);
	}

	public boolean cancelRemainingAndRelease(long companyId, long orderId, long supplierScope) {
		return cancelRemainingAndRelease(loadOrder(companyId, orderId), supplierScope, false, true);
	}

	public boolean cancelPlatformSelfRemainingAndRelease(long companyId, long orderId) {
		return cancelRemainingAndRelease(loadOrder(companyId, orderId), 0L, true, true);
	}

	/**
	 * 部分取消审核通过：{@code cancel_item_num} 已写入，按本次审批新增取消数量释放未履约冻结与限购。
	 * 券/积分仅在整单剩余未履约已全部取消时释放。
	 */
	public void releaseAlreadyCanceledQty(
			long companyId, long orderId, Map<Long, Integer> thisApprovalQtyByItemId) {
		NormalOrders order = loadOrder(companyId, orderId);
		if (order == null) {
			return;
		}
		List<NormalOrdersItems> items = loadItems(companyId, orderId, 0L, false);
		Map<Long, Integer> cancelQtyByItemId = new LinkedHashMap<>();
		boolean fullyCanceledRemaining = true;
		Map<Long, Integer> approvalQty =
				thisApprovalQtyByItemId == null ? Map.of() : thisApprovalQtyByItemId;
		for (NormalOrdersItems item : items) {
			int cancelQty = nz(item.getCancelItemNum());
			int releaseQty =
					item.getId() == null ? 0 : Math.max(0, approvalQty.getOrDefault(item.getId(), 0));
			if (cancelQty > 0) {
				releaseQty = Math.min(releaseQty, cancelQty);
			}
			if (releaseQty > 0 && item.getId() != null) {
				cancelQtyByItemId.put(item.getId(), releaseQty);
			}
			if (remainingFreezeQty(item) > 0) {
				fullyCanceledRemaining = false;
			}
		}
		if (cancelQtyByItemId.isEmpty()) {
			return;
		}
		releaseLeftoverLines(order, items, cancelQtyByItemId, fullyCanceledRemaining);
	}

	/** 仅重试释放：按当前取消数量释放仍未释放的资源，不再增加 {@code cancel_item_num}。 */
	public void retryReleaseFromCancelQty(long companyId, long orderId) {
		NormalOrders order = loadOrder(companyId, orderId);
		if (order == null) {
			return;
		}
		retryLeftoverRelease(order, loadItems(companyId, orderId, 0L, false));
	}

	public void retryReleaseFromCancelQty(NormalOrders order) {
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return;
		}
		retryLeftoverRelease(order, loadItems(order.getCompanyId(), order.getOrderId(), 0L, false));
	}

	private void retryLeftoverRelease(NormalOrders order, List<NormalOrdersItems> items) {
		if ("CANCEL".equalsIgnoreCase(safe(order.getOrderStatus())) && hasRemainingFreeze(items) && !hasCanceledQty(items)) {
			cancelRemainingAndRelease(order, 0L, false, true);
			return;
		}
		Map<Long, Integer> cancelQtyByItemId = new LinkedHashMap<>();
		for (NormalOrdersItems item : items) {
			int cancelQty = nz(item.getCancelItemNum());
			if (cancelQty > 0 && item.getId() != null) {
				cancelQtyByItemId.put(item.getId(), cancelQty);
			}
		}
		if (cancelQtyByItemId.isEmpty()) {
			return;
		}
		releaseLeftoverLines(order, items, cancelQtyByItemId, !hasRemainingFreeze(items));
	}

	private boolean cancelRemainingAndRelease(
			NormalOrders order, long supplierScope, boolean platformSelfOnly, boolean releaseAssets) {
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return false;
		}
		long companyId = order.getCompanyId();
		long orderId = order.getOrderId();
		List<NormalOrdersItems> items = loadItems(companyId, orderId, supplierScope, platformSelfOnly);
		Map<Long, Integer> pendingByItemId = new LinkedHashMap<>();
		int pendingTotal = 0;
		for (NormalOrdersItems item : items) {
			int pending = remainingFreezeQty(item);
			if (pending > 0 && item.getId() != null) {
				pendingByItemId.put(item.getId(), pending);
				pendingTotal += pending;
			}
		}
		if (pendingTotal <= 0) {
			if (hasCanceledQty(items)) {
				retryReleaseFromCancelQty(companyId, orderId);
			}
			return false;
		}
		Map<Long, Integer> claimedByItemId = new LinkedHashMap<>();
		for (NormalOrdersItems item : items) {
			Integer pending = item.getId() == null ? null : pendingByItemId.get(item.getId());
			if (pending == null || pending <= 0) {
				continue;
			}
			int currentCancel = nz(item.getCancelItemNum());
			int currentDelivery = nz(item.getDeliveryItemNum());
			int cancelled = currentCancel + pending;
			int rows =
					normalOrdersItemsMapper.update(
							null,
							new LambdaUpdateWrapper<NormalOrdersItems>()
									.eq(NormalOrdersItems::getId, item.getId())
									.eq(NormalOrdersItems::getCancelItemNum, currentCancel)
									.eq(NormalOrdersItems::getDeliveryItemNum, currentDelivery)
									.apply(
											"IFNULL(num,0) - IFNULL(delivery_item_num,0) - IFNULL(cancel_item_num,0) >= {0}",
											pending)
									.set(NormalOrdersItems::getCancelItemNum, cancelled));
			if (rows <= 0) {
				continue;
			}
			item.setCancelItemNum(cancelled);
			claimedByItemId.put(item.getId(), pending);
		}
		if (claimedByItemId.isEmpty()) {
			return false;
		}
		try {
			releaseLines(order, items, claimedByItemId, releaseAssets, true);
		} finally {
			restoreEmployeePurchaseNonStock(order);
		}
		return true;
	}

	private void restoreEmployeePurchaseNonStock(NormalOrders order) {
		if (order == null || employeePurchaseOrderCancelRestorePort == null) {
			return;
		}
		String orderClass = safe(order.getOrderClass());
		if (!"employee_purchase".equalsIgnoreCase(orderClass)
				&& !"normal_employee_purchase".equalsIgnoreCase(orderClass)) {
			return;
		}
		if (order.getOrderId() == null || order.getCompanyId() == null) {
			return;
		}
		try {
			employeePurchaseOrderCancelRestorePort.restoreOnOrderCancel(order.getOrderId(), order.getCompanyId());
		} catch (RuntimeException e) {
			log.warn(
					"[cancelResourceRelease] employee purchase prepaid/quota restore failed companyId={} orderId={}",
					order.getCompanyId(),
					order.getOrderId(),
					e);
		}
	}

	private void releaseLines(
			NormalOrders order,
			List<NormalOrdersItems> items,
			Map<Long, Integer> qtyByItemId,
			boolean releaseAssets,
			boolean retryOnFailure) {
		long companyId = order.getCompanyId();
		long orderId = order.getOrderId();
		long userId = order.getUserId() == null ? 0L : order.getUserId();
		boolean alreadyConfirmed = assetsAlreadyConfirmed(order);
		int point = pointOf(order);
		List<OrderPromotions> promotions = orderPromotionsMapper.selectList(
				new LambdaQueryWrapper<OrderPromotions>().eq(OrderPromotions::getMoid, orderId));
		boolean shareStore = "employee_purchase".equalsIgnoreCase(safe(order.getOrderClass()))
				&& employeePurchaseOrderCancelRestorePort != null
				&& employeePurchaseOrderCancelRestorePort.isShareStore(companyId, orderId);
		List<NormalOrdersItems> scoped = new ArrayList<>();
		for (NormalOrdersItems item : items) {
			if (item.getId() != null && qtyByItemId.containsKey(item.getId())) {
				scoped.add(item);
			}
		}
		List<OrderResourceLine> lines = orderResourceLineFactory.fromPersistedOrder(
				order,
				scoped,
				promotions == null ? List.of() : promotions,
				shareStore,
				item -> qtyByItemId.getOrDefault(item.getId(), 0));
		List<OrderResourceLine> stockLines = stockLinesOf(lines);
		ReleaseProgress progress = new ReleaseProgress();
		try {
			doRelease(
					companyId, userId, orderId, point, alreadyConfirmed, stockLines, lines, releaseAssets, progress);
		} catch (RuntimeException first) {
			if (!retryOnFailure) {
				throw first;
			}
			log.warn(
					"[cancelResourceRelease] release failed, retry remaining resources companyId={} orderId={}",
					companyId,
					orderId,
					first);
			try {
				doRelease(
						companyId,
						userId,
						orderId,
						point,
						alreadyConfirmed,
						stockLines,
						lines,
						releaseAssets,
						progress);
			} catch (RuntimeException retry) {
				log.error(
						"[cancelResourceRelease] retry release failed, cancel kept companyId={} orderId={}",
						companyId,
						orderId,
						retry);
				throw retry;
			}
		}
	}

	private void releaseLeftoverLines(
			NormalOrders order, List<NormalOrdersItems> items, Map<Long, Integer> qtyByItemId) {
		releaseLeftoverLines(order, items, qtyByItemId, true);
	}

	private void releaseLeftoverLines(
			NormalOrders order,
			List<NormalOrdersItems> items,
			Map<Long, Integer> qtyByItemId,
			boolean releaseAssets) {
		long companyId = order.getCompanyId();
		long orderId = order.getOrderId();
		long userId = order.getUserId() == null ? 0L : order.getUserId();
		boolean alreadyConfirmed = assetsAlreadyConfirmed(order);
		int point = pointOf(order);
		List<OrderPromotions> promotions = orderPromotionsMapper.selectList(
				new LambdaQueryWrapper<OrderPromotions>().eq(OrderPromotions::getMoid, orderId));
		boolean shareStore = "employee_purchase".equalsIgnoreCase(safe(order.getOrderClass()))
				&& employeePurchaseOrderCancelRestorePort != null
				&& employeePurchaseOrderCancelRestorePort.isShareStore(companyId, orderId);
		List<NormalOrdersItems> scoped = new ArrayList<>();
		for (NormalOrdersItems item : items) {
			if (item.getId() != null && qtyByItemId.containsKey(item.getId())) {
				scoped.add(item);
			}
		}
		List<OrderResourceLine> lines = orderResourceLineFactory.fromPersistedOrder(
				order,
				scoped,
				promotions == null ? List.of() : promotions,
				shareStore,
				item -> qtyByItemId.getOrDefault(item.getId(), 0));
		List<OrderResourceLine> stockLines = leftoverStockLines(companyId, orderId, stockLinesOf(lines));
		boolean stockLeft = !stockLines.isEmpty();
		boolean couponLeft =
				releaseAssets
						&& orderCouponResourcePort.hasUnreleasedCoupon(
								companyId, userId, orderId, alreadyConfirmed);
		int explainedFrozen = alreadyConfirmed ? 0 : explainedFrozenByOtherOpenOrders(order);
		boolean pointLeft =
				releaseAssets
						&& point > 0
						&& orderPointResourcePort.hasUnreleasedPoint(
								companyId, userId, orderId, point, alreadyConfirmed, explainedFrozen);
		List<OrderResourceLine> quotaLines = leftoverQuotaLines(companyId, orderId, items, lines);
		boolean quotaLeft = !quotaLines.isEmpty();
		if (!stockLeft && !couponLeft && !pointLeft && !quotaLeft) {
			return;
		}
		try {
			if (stockLeft) {
				orderStockResourcePort.releaseStock(companyId, orderId, stockLines);
			}
			if (couponLeft) {
				orderCouponResourcePort.releaseCoupon(companyId, userId, orderId, alreadyConfirmed);
			}
			if (pointLeft) {
				orderPointResourcePort.releasePoint(companyId, userId, orderId, point, alreadyConfirmed);
			}
			if (quotaLeft) {
				orderQuotaResourcePort.releaseQuota(companyId, userId, orderId, quotaLines);
			}
		} catch (RuntimeException e) {
			log.error(
					"[cancelResourceRelease] leftover retry failed, cancel kept companyId={} orderId={}",
					companyId,
					orderId,
					e);
			throw e;
		}
	}

	private static boolean hasRemainingFreeze(List<NormalOrdersItems> items) {
		if (items == null) {
			return false;
		}
		for (NormalOrdersItems item : items) {
			if (remainingFreezeQty(item) > 0) {
				return true;
			}
		}
		return false;
	}

	private static boolean hasCanceledQty(List<NormalOrdersItems> items) {
		if (items == null) {
			return false;
		}
		for (NormalOrdersItems item : items) {
			if (nz(item.getCancelItemNum()) > 0) {
				return true;
			}
		}
		return false;
	}

	private void doRelease(
			long companyId,
			long userId,
			long orderId,
			int point,
			boolean alreadyConfirmed,
			List<OrderResourceLine> stockLines,
			List<OrderResourceLine> quotaLines,
			boolean releaseAssets,
			ReleaseProgress progress) {
		if (!progress.stockDone) {
			if (!stockLines.isEmpty()) {
				orderStockResourcePort.releaseStock(companyId, orderId, stockLines);
			}
			progress.stockDone = true;
		}
		if (releaseAssets) {
			if (!progress.couponDone) {
				orderCouponResourcePort.releaseCoupon(companyId, userId, orderId, alreadyConfirmed);
				progress.couponDone = true;
			}
			if (!progress.pointDone) {
				if (point > 0) {
					orderPointResourcePort.releasePoint(companyId, userId, orderId, point, alreadyConfirmed);
				}
				progress.pointDone = true;
			}
		} else {
			progress.couponDone = true;
			progress.pointDone = true;
		}
		if (!progress.quotaDone) {
			if (!quotaLines.isEmpty()) {
				orderQuotaResourcePort.releaseQuota(companyId, userId, orderId, quotaLines);
			}
			progress.quotaDone = true;
		}
	}

	private static final class ReleaseProgress {
		private boolean stockDone;
		private boolean couponDone;
		private boolean pointDone;
		private boolean quotaDone;
	}

	static int remainingFreezeQty(NormalOrdersItems item) {
		if (item == null) {
			return 0;
		}
		return Math.max(0, nz(item.getNum()) - nz(item.getDeliveryItemNum()) - nz(item.getCancelItemNum()));
	}

	static boolean assetsAlreadyConfirmed(NormalOrders order) {
		if (order == null) {
			return false;
		}
		String payStatus = safe(order.getPayStatus());
		if ("ADVANCE_PAY".equalsIgnoreCase(payStatus) || "TAIL_PAY".equalsIgnoreCase(payStatus)) {
			return false;
		}
		if ("PAYED".equalsIgnoreCase(payStatus)) {
			return true;
		}
		String orderStatus = safe(order.getOrderStatus());
		if ("PAYED".equalsIgnoreCase(orderStatus)
				|| "DONE".equalsIgnoreCase(orderStatus)
				|| "WAIT_BUYER_CONFIRM".equalsIgnoreCase(orderStatus)
				|| "WAIT_GROUPS_SUCCESS".equalsIgnoreCase(orderStatus)) {
			return true;
		}
		return isZeroFee(order) && !"NOTPAY".equalsIgnoreCase(safe(order.getOrderStatus()));
	}

	private static boolean isZeroFee(NormalOrders order) {
		String fee = order.getTotalFee();
		if (fee == null || fee.isBlank()) {
			return false;
		}
		try {
			return new java.math.BigDecimal(fee.trim()).compareTo(java.math.BigDecimal.ZERO) == 0;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	private static int pointOf(NormalOrders order) {
		if (order == null || "point".equalsIgnoreCase(safe(order.getPayType()))) {
			return 0;
		}
		if ("pointsmall".equalsIgnoreCase(safe(order.getOrderClass()))
				&& order.getPoint() != null
				&& order.getPoint() > 0) {
			return order.getPoint();
		}
		return order.getPointUse() == null ? 0 : Math.max(0, order.getPointUse());
	}

	private List<OrderResourceLine> leftoverStockLines(
			long companyId, long orderId, List<OrderResourceLine> stockLines) {
		List<OrderResourceLine> retry = new ArrayList<>();
		if (stockLines == null || stockLines.isEmpty()) {
			return retry;
		}
		List<OrderResourceLine> openLines = openRemainingStockLines(companyId);
		for (OrderResourceLine line : stockLines) {
			if (line == null || line.getQty() <= 0) {
				continue;
			}
			int explained = 0;
			for (OrderResourceLine open : openLines) {
				if (orderStockResourcePort.sharesFrozenPool(companyId, line, open)) {
					explained += Math.max(0, open.getQty());
				}
			}
			int qty = orderStockResourcePort.leftoverReleaseQty(companyId, line, explained);
			if (qty > 0) {
				retry.add(copyLineWithQty(line, qty));
			}
		}
		return retry;
	}

	private List<OrderResourceLine> openRemainingStockLines(long companyId) {
		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>().eq(NormalOrdersItems::getCompanyId, companyId));
		if (items == null || items.isEmpty()) {
			return List.of();
		}
		Map<Long, List<NormalOrdersItems>> byOrder = new LinkedHashMap<>();
		for (NormalOrdersItems item : items) {
			if (item == null || item.getOrderId() == null || remainingFreezeQty(item) <= 0) {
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
									OrderCancelResourceReleaseService::remainingFreezeQty)));
		}
		return open;
	}

	private int explainedFrozenByOtherOpenOrders(NormalOrders order) {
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
		return explained;
	}

	private List<OrderResourceLine> leftoverQuotaLines(
			long companyId, long orderId, List<NormalOrdersItems> items, List<OrderResourceLine> lines) {
		List<OrderResourceLine> quota = new ArrayList<>();
		if (lines == null) {
			return quota;
		}
		Map<Long, Integer> remainingFreezeByItemId = new LinkedHashMap<>();
		if (items != null) {
			for (NormalOrdersItems item : items) {
				if (item == null || item.getItemId() == null) {
					continue;
				}
				remainingFreezeByItemId.merge(item.getItemId(), remainingFreezeQty(item), Integer::sum);
			}
		}
		boolean limitLeft = orderQuotaResourcePort.hasUnreleasedQuota(companyId, orderId);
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
				int freeze = remainingFreezeByItemId.getOrDefault(line.getItemId(), 0);
				int leftoverQty =
						remain <= 0 ? line.getQty() : Math.min(line.getQty(), Math.max(0, remain - freeze));
				if (leftoverQty > 0) {
					quota.add(copyLineWithQty(line, leftoverQty));
				}
			} else if ("SECKILL_QUOTA".equalsIgnoreCase(pool)) {
				quota.add(line);
			}
		}
		return quota;
	}

	/** 部分取消失败后，PAYED 且已写入取消数量的订单继续 leftover 释放。 */
	public void retryPayedPartialCancelLeftovers() {
		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>().gt(NormalOrdersItems::getCancelItemNum, 0));
		if (items == null || items.isEmpty()) {
			return;
		}
		Map<String, NormalOrdersItems> seen = new LinkedHashMap<>();
		for (NormalOrdersItems item : items) {
			if (item == null || item.getCompanyId() == null || item.getOrderId() == null) {
				continue;
			}
			seen.putIfAbsent(item.getCompanyId() + ":" + item.getOrderId(), item);
		}
		for (NormalOrdersItems item : seen.values()) {
			NormalOrders order = loadOrder(item.getCompanyId(), item.getOrderId());
			if (order == null || !"PAYED".equalsIgnoreCase(safe(order.getOrderStatus()))) {
				continue;
			}
			try {
				retryReleaseFromCancelQty(order);
			} catch (RuntimeException e) {
				log.warn(
						"[cancelResourceRelease] partial leftover retry failed, orderId={}",
						order.getOrderId(),
						e);
			}
		}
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
						source.getStorePoolNum(),
						source.getReceiptType(),
						source.getOrderClass(),
						source.isPresale(),
						source.isGift(),
						source.getOrderItemType());
		copy.setStorePoolSplitPersisted(source.isStorePoolSplitPersisted());
		return copy;
	}

	private static List<OrderResourceLine> stockLinesOf(List<OrderResourceLine> lines) {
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

	private List<NormalOrdersItems> loadItems(
			long companyId, long orderId, long supplierScope, boolean platformSelfOnly) {
		LambdaQueryWrapper<NormalOrdersItems> q = new LambdaQueryWrapper<NormalOrdersItems>()
				.eq(NormalOrdersItems::getCompanyId, companyId)
				.eq(NormalOrdersItems::getOrderId, orderId);
		if (platformSelfOnly) {
			q.eq(NormalOrdersItems::getSupplierId, 0);
		} else if (supplierScope > 0L) {
			q.eq(NormalOrdersItems::getSupplierId, (int) Math.min(supplierScope, Integer.MAX_VALUE));
		}
		List<NormalOrdersItems> items = normalOrdersItemsMapper.selectList(q);
		return items == null ? List.of() : items;
	}

	private static int nz(Integer v) {
		return v == null ? 0 : v;
	}

	private static String safe(String s) {
		return s == null ? "" : s.trim();
	}
}
