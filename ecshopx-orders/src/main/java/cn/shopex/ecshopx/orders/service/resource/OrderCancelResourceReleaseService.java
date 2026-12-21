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
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 取消入口：先增加 {@code cancel_item_num} 并写入取消状态，再在同一事务内按取消数量释放冻结/已确认资源。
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
	private final AftersalesRefundMapper aftersalesRefundMapper;
	private final OrderCancelLeftoverRetry leftoverRetry;
	private TransactionTemplate releaseNestedTx;
	private OrderCancelUnpaidSideEffectService unpaidSideEffectService;

	public OrderCancelResourceReleaseService(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderPromotionsMapper orderPromotionsMapper,
			OrderResourceLineFactory orderResourceLineFactory,
			OrderStockResourcePort orderStockResourcePort,
			OrderCouponResourcePort orderCouponResourcePort,
			OrderPointResourcePort orderPointResourcePort,
			OrderQuotaResourcePort orderQuotaResourcePort,
			EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort,
			AftersalesRefundMapper aftersalesRefundMapper) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderPromotionsMapper = orderPromotionsMapper;
		this.orderResourceLineFactory = orderResourceLineFactory;
		this.orderStockResourcePort = orderStockResourcePort;
		this.orderCouponResourcePort = orderCouponResourcePort;
		this.orderPointResourcePort = orderPointResourcePort;
		this.orderQuotaResourcePort = orderQuotaResourcePort;
		this.employeePurchaseOrderCancelRestorePort = employeePurchaseOrderCancelRestorePort;
		this.aftersalesRefundMapper = aftersalesRefundMapper;
		this.leftoverRetry =
				new OrderCancelLeftoverRetry(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderPromotionsMapper,
						orderResourceLineFactory,
						orderStockResourcePort,
						orderQuotaResourcePort,
						orderCouponResourcePort,
						orderPointResourcePort,
						employeePurchaseOrderCancelRestorePort,
						aftersalesRefundMapper);
	}

	@Autowired(required = false)
	public void setUnpaidSideEffectService(OrderCancelUnpaidSideEffectService unpaidSideEffectService) {
		this.unpaidSideEffectService = unpaidSideEffectService;
	}

	@Autowired(required = false)
	public void setTransactionManager(PlatformTransactionManager transactionManager) {
		if (transactionManager == null) {
			this.releaseNestedTx = null;
			return;
		}
		TransactionTemplate template = new TransactionTemplate(transactionManager);
		template.setPropagationBehavior(TransactionDefinition.PROPAGATION_NESTED);
		this.releaseNestedTx = template;
	}

	public void beginLeftoverCronRun() {
		leftoverRetry.beginCronRun();
	}

	public void endLeftoverCronRun() {
		leftoverRetry.endCronRun();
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
		boolean fullyCanceledRemaining = shouldReleaseWholeOrderAssets(items);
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
		}
		if (cancelQtyByItemId.isEmpty()) {
			return;
		}
		markCancelResourcePending(order);
		Map<Long, Integer> previousUnreleasedByItemId = new LinkedHashMap<>();
		for (NormalOrdersItems item : items) {
			if (item.getId() == null) {
				continue;
			}
			int previousQty =
					Math.max(0, nz(item.getCancelItemNum()) - cancelQtyByItemId.getOrDefault(item.getId(), 0));
			if (previousQty > 0) {
				previousUnreleasedByItemId.put(item.getId(), previousQty);
			}
		}
		if (!previousUnreleasedByItemId.isEmpty()) {
			runReleaseInsideCancelTransaction(
					() -> releaseLeftoverStock(order, items, previousUnreleasedByItemId), true);
		}
		NormalOrders releaseOrder = order;
		boolean released =
				runReleaseInsideCancelTransaction(
						() ->
								releaseLines(
										releaseOrder, items, cancelQtyByItemId, fullyCanceledRemaining, true),
						false);
		if (fullyCanceledRemaining) {
			runEmployeeRestoreAfterCommit(releaseOrder, released);
		} else if (released) {
			markCancelResourcesReleasedIfDone(refreshCommittedOrder(releaseOrder));
		}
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
		order = refreshCommittedOrder(order);
		if (isUnapprovedPartialCancel(order)) {
			return;
		}
		RuntimeException leftoverError = null;
		try {
			if ("CANCEL".equalsIgnoreCase(safe(order.getOrderStatus()))
					&& hasRemainingFreeze(items)
					&& !hasCanceledQty(items)) {
				cancelRemainingAndRelease(order, 0L, false, true);
			} else {
				Map<Long, Integer> cancelQtyByItemId = new LinkedHashMap<>();
				for (NormalOrdersItems item : items) {
					int cancelQty = nz(item.getCancelItemNum());
					if (cancelQty > 0 && item.getId() != null) {
						cancelQtyByItemId.put(item.getId(), cancelQty);
					}
				}
				if (!cancelQtyByItemId.isEmpty()) {
					NormalOrders releaseOrder = order;
					runReleaseInsideCancelTransaction(
							() ->
									releaseLeftoverLines(
											releaseOrder,
											items,
											cancelQtyByItemId,
											shouldReleaseWholeOrderAssets(items)),
							true);
				}
			}
		} catch (RuntimeException e) {
			leftoverError = e;
		}
		if (unpaidSideEffectService != null) {
			try {
				unpaidSideEffectService.applyForLeftover(refreshCommittedOrder(order));
			} catch (RuntimeException e) {
				if (leftoverError == null) {
					leftoverError = e;
				} else {
					leftoverError.addSuppressed(e);
				}
			}
		}
		try {
			NormalOrders committed = refreshCommittedOrder(order);
			if (shouldRestoreAndMarkCancelResources(committed)) {
				if (shouldRestoreEmployeePurchaseNonStock(
						loadItems(committed.getCompanyId(), committed.getOrderId(), 0L, false))) {
					runEmployeeRestoreAfterCommit(committed, leftoverError == null);
				} else if (leftoverError == null) {
					markCancelResourcesReleasedIfDone(committed);
				}
			}
		} catch (RuntimeException e) {
			if (leftoverError == null) {
				throw e;
			}
			leftoverError.addSuppressed(e);
		}
		if (leftoverError != null) {
			throw leftoverError;
		}
	}

	private boolean cancelRemainingAndRelease(
			NormalOrders order, long supplierScope, boolean platformSelfOnly, boolean releaseAssets) {
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return false;
		}
		order = refreshCommittedOrder(order);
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
		markCancelResourcePending(order);
		boolean releaseAssetsNow = releaseAssets;
		if (supplierScope > 0L || platformSelfOnly) {
			releaseAssetsNow =
					releaseAssets
							&& shouldReleaseWholeOrderAssets(loadItems(companyId, orderId, 0L, false));
		} else {
			releaseAssetsNow = releaseAssets && shouldReleaseWholeOrderAssets(items);
		}
		NormalOrders releaseOrder = order;
		boolean releaseAssetsForCall = releaseAssetsNow;
		boolean released =
				runReleaseInsideCancelTransaction(
						() ->
								releaseLines(
										releaseOrder, items, claimedByItemId, releaseAssetsForCall, true),
						false);
		NormalOrders committed = refreshCommittedOrder(releaseOrder);
		if (shouldRestoreAndMarkCancelResources(committed) || shouldRestoreAndMarkCancelResources(releaseOrder)) {
			List<NormalOrdersItems> committedItems =
					loadItems(committed.getCompanyId(), committed.getOrderId(), 0L, false);
			if (shouldRestoreEmployeePurchaseNonStock(committedItems)) {
				runEmployeeRestoreAfterCommit(committed, released);
			} else if (released) {
				markCancelResourcesReleasedIfDone(committed);
			}
		}
		return true;
	}

	private boolean runReleaseInsideCancelTransaction(Runnable action, boolean rethrow) {
		try {
			if (releaseNestedTx != null
					&& TransactionSynchronizationManager.isActualTransactionActive()) {
				releaseNestedTx.executeWithoutResult(status -> action.run());
			} else {
				action.run();
			}
			return true;
		} catch (RuntimeException e) {
			orderStockResourcePort.discardUncommittedReleaseCache();
			log.error(
					"[cancelResourceRelease] release failed, cancel kept, leftover will retry",
					e);
			if (rethrow) {
				throw e;
			}
			return false;
		}
	}

	private void runEmployeeRestoreAfterCommit(NormalOrders order, boolean releaseSucceeded) {
		Runnable action =
				() -> {
					restoreEmployeePurchaseNonStock(order);
					if (!releaseSucceeded) {
						return;
					}
					NormalOrders committed = refreshCommittedOrder(order);
					if (shouldRestoreAndMarkCancelResources(committed)) {
						markCancelResourcesReleasedIfDone(committed);
					}
				};
		if (TransactionSynchronizationManager.isSynchronizationActive()
				&& TransactionSynchronizationManager.isActualTransactionActive()) {
			TransactionSynchronizationManager.registerSynchronization(
					new TransactionSynchronization() {
						@Override
						public void afterCommit() {
							boolean bound = bindCancelRestoreAfterCommit();
							try {
								action.run();
							} catch (RuntimeException e) {
								log.error(
										"[cancelResourceRelease] employee restore failed after cancel commit, leftover will retry",
										e);
							} finally {
								if (bound) {
									TransactionSynchronizationManager.unbindResourceIfPossible(
											EmployeePurchaseOrderCancelRestorePort
													.CANCEL_RESTORE_AFTER_COMMIT);
								}
							}
						}
					});
			return;
		}
		action.run();
	}

	private static boolean bindCancelRestoreAfterCommit() {
		if (!TransactionSynchronizationManager.isSynchronizationActive()
				|| TransactionSynchronizationManager.hasResource(
						EmployeePurchaseOrderCancelRestorePort.CANCEL_RESTORE_AFTER_COMMIT)) {
			return false;
		}
		TransactionSynchronizationManager.bindResource(
				EmployeePurchaseOrderCancelRestorePort.CANCEL_RESTORE_AFTER_COMMIT, Boolean.TRUE);
		return true;
	}

	private NormalOrders refreshCommittedOrder(NormalOrders order) {
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return order;
		}
		NormalOrders persisted = loadOrder(order.getCompanyId(), order.getOrderId());
		if (persisted == null) {
			return order;
		}
		if (shouldRestoreAndMarkCancelResources(persisted)) {
			return persisted;
		}
		return order;
	}

	private void markCancelResourcePending(NormalOrders order) {
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return;
		}
		normalOrdersMapper.update(
				null,
				new LambdaUpdateWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, order.getCompanyId())
						.eq(NormalOrders::getOrderId, order.getOrderId())
						.set(NormalOrders::getCancelResourcePending, 1));
		order.setCancelResourcePending(1);
	}

	private static boolean shouldRestoreAndMarkCancelResources(NormalOrders order) {
		if (order == null) {
			return false;
		}
		String status = safe(order.getOrderStatus());
		return "CANCEL".equalsIgnoreCase(status)
				|| OrderCancelLeftoverRetry.isPartialCancelLeftoverStatus(status);
	}

	private boolean employeeCancelRestoreUnfinished(NormalOrders order) {
		if (order == null || employeePurchaseOrderCancelRestorePort == null) {
			return false;
		}
		String orderClass = safe(order.getOrderClass());
		if (!"employee_purchase".equalsIgnoreCase(orderClass)
				&& !"normal_employee_purchase".equalsIgnoreCase(orderClass)) {
			return false;
		}
		if (order.getCompanyId() == null || order.getOrderId() == null) {
			return false;
		}
		return !employeePurchaseOrderCancelRestorePort.isCancelRestoreDone(
				order.getCompanyId(), order.getOrderId());
	}

	private void markCancelResourcesReleasedIfDone(NormalOrders order) {
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return;
		}
		if (!shouldRestoreAndMarkCancelResources(order)) {
			return;
		}
		List<NormalOrdersItems> items = loadItems(order.getCompanyId(), order.getOrderId(), 0L, false);
		if (hasRemainingFreeze(items) && !hasCanceledQty(items)) {
			return;
		}
		Map<Long, Integer> cancelQtyByItemId = new LinkedHashMap<>();
		for (NormalOrdersItems item : items) {
			int cancelQty = nz(item.getCancelItemNum());
			if (cancelQty > 0 && item.getId() != null) {
				cancelQtyByItemId.put(item.getId(), cancelQty);
			}
		}
		if (!cancelQtyByItemId.isEmpty()
				&& leftoverResourcesRemain(
						order, items, cancelQtyByItemId, shouldReleaseWholeOrderAssets(items))) {
			return;
		}
		if (shouldRestoreEmployeePurchaseNonStock(items) && employeeCancelRestoreUnfinished(order)) {
			return;
		}
		if (unpaidSideEffectService != null && unpaidSideEffectService.hasUnfinished(order)) {
			return;
		}
		normalOrdersMapper.update(
				null,
				new LambdaUpdateWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, order.getCompanyId())
						.eq(NormalOrders::getOrderId, order.getOrderId())
						.set(NormalOrders::getCancelResourcePending, 0));
		order.setCancelResourcePending(0);
	}

	private boolean leftoverResourcesRemain(
			NormalOrders order,
			List<NormalOrdersItems> items,
			Map<Long, Integer> qtyByItemId,
			boolean releaseAssets) {
		long companyId = order.getCompanyId();
		long orderId = order.getOrderId();
		long userId = order.getUserId() == null ? 0L : order.getUserId();
		boolean alreadyConfirmed = leftoverRetry.assetsAlreadyConfirmed(order);
		boolean skipPointRelease = shouldSkipPointReleaseForPresaleRefund(order);
		int point = pointOf(order);
		List<OrderPromotions> promotions =
				orderPromotionsMapper.selectList(
						new LambdaQueryWrapper<OrderPromotions>().eq(OrderPromotions::getMoid, orderId));
		boolean shareStore =
				"employee_purchase".equalsIgnoreCase(safe(order.getOrderClass()))
						&& employeePurchaseOrderCancelRestorePort != null
						&& employeePurchaseOrderCancelRestorePort.isShareStore(companyId, orderId);
		List<NormalOrdersItems> scoped = new ArrayList<>();
		for (NormalOrdersItems item : items) {
			if (item.getId() != null && qtyByItemId.containsKey(item.getId())) {
				scoped.add(item);
			}
		}
		List<OrderResourceLine> lines =
				withCumulativeSeckillQuota(
						orderResourceLineFactory.fromPersistedOrder(
								order,
								scoped,
								promotions == null ? List.of() : promotions,
								shareStore,
								item -> qtyByItemId.getOrDefault(item.getId(), 0),
								false,
								true),
						items);
		List<OrderResourceLine> originalStockLines = OrderCancelLeftoverRetry.stockLinesOf(lines);
		List<OrderResourceLine> stockLines =
				leftoverRetry.leftoverStockLines(companyId, orderId, originalStockLines);
		if (!stockLines.isEmpty() || releaseCacheBehind(companyId, originalStockLines)) {
			return true;
		}
		if (releaseAssets
				&& orderCouponResourcePort.hasUnreleasedCoupon(
						companyId, userId, orderId, alreadyConfirmed)) {
			return true;
		}
		int explainedFrozen = alreadyConfirmed ? 0 : leftoverRetry.explainedFrozenByOtherOpenOrders(order);
		if (releaseAssets
				&& !skipPointRelease
				&& point > 0
				&& orderPointResourcePort.hasUnreleasedPoint(
						companyId, userId, orderId, point, alreadyConfirmed, explainedFrozen)) {
			return true;
		}
		if (unpaidSideEffectService != null && unpaidSideEffectService.hasUnfinished(order)) {
			return true;
		}
		return !leftoverRetry.leftoverQuotaLines(companyId, orderId, lines, items).isEmpty();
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
			log.error(
					"[cancelResourceRelease] employee purchase prepaid/quota restore failed companyId={} orderId={}",
					order.getCompanyId(),
					order.getOrderId(),
					e);
			throw e;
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
		boolean alreadyConfirmed = leftoverRetry.assetsAlreadyConfirmed(order);
		boolean skipPointRelease = shouldSkipPointReleaseForPresaleRefund(order);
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
		List<OrderResourceLine> lines =
				withCumulativeSeckillQuota(
						orderResourceLineFactory.fromPersistedOrder(
								order,
								scoped,
								promotions == null ? List.of() : promotions,
								shareStore,
								item -> qtyByItemId.getOrDefault(item.getId(), 0)),
						items);
		List<OrderResourceLine> stockLines = OrderCancelLeftoverRetry.stockLinesOf(lines);
		ReleaseProgress progress = new ReleaseProgress();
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
					skipPointRelease,
					progress);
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
						skipPointRelease,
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

	private void releaseLeftoverStock(
			NormalOrders order, List<NormalOrdersItems> items, Map<Long, Integer> qtyByItemId) {
		long companyId = order.getCompanyId();
		long orderId = order.getOrderId();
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
		List<OrderResourceLine> lines =
				orderResourceLineFactory.fromPersistedOrder(
						order,
						scoped,
						promotions == null ? List.of() : promotions,
						shareStore,
						item -> qtyByItemId.getOrDefault(item.getId(), 0),
						false,
						true);
		List<OrderResourceLine> originalStockLines = OrderCancelLeftoverRetry.stockLinesOf(lines);
		List<OrderResourceLine> stockLines =
				leftoverRetry.leftoverStockLines(companyId, orderId, originalStockLines);
		if (stockLines.isEmpty() && !releaseCacheBehind(companyId, originalStockLines)) {
			return;
		}
		try {
			if (!stockLines.isEmpty()) {
				orderStockResourcePort.releaseStock(companyId, orderId, stockLines);
				leftoverRetry.consumeLeftoverStock(companyId, stockLines);
			}
			orderStockResourcePort.syncReleaseCacheIfBehind(companyId, originalStockLines);
		} catch (RuntimeException e) {
			log.error(
					"[cancelResourceRelease] leftover stock retry failed, cancel kept companyId={} orderId={}",
					companyId,
					orderId,
					e);
			throw e;
		}
	}

	private boolean releaseCacheBehind(long companyId, List<OrderResourceLine> stockLines) {
		if (stockLines == null || stockLines.isEmpty()) {
			return false;
		}
		for (OrderResourceLine line : stockLines) {
			if (orderStockResourcePort.hasUnreleasedReleaseCache(companyId, line)) {
				return true;
			}
		}
		return false;
	}

	private void releaseLeftoverLines(
			NormalOrders order,
			List<NormalOrdersItems> items,
			Map<Long, Integer> qtyByItemId,
			boolean releaseAssets) {
		long companyId = order.getCompanyId();
		long orderId = order.getOrderId();
		long userId = order.getUserId() == null ? 0L : order.getUserId();
		boolean alreadyConfirmed = leftoverRetry.assetsAlreadyConfirmed(order);
		boolean skipPointRelease = shouldSkipPointReleaseForPresaleRefund(order);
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
		List<OrderResourceLine> lines =
				withCumulativeSeckillQuota(
						orderResourceLineFactory.fromPersistedOrder(
								order,
								scoped,
								promotions == null ? List.of() : promotions,
								shareStore,
								item -> qtyByItemId.getOrDefault(item.getId(), 0),
								false,
								true),
						items);
		List<OrderResourceLine> originalStockLines = OrderCancelLeftoverRetry.stockLinesOf(lines);
		List<OrderResourceLine> stockLines =
				leftoverRetry.leftoverStockLines(companyId, orderId, originalStockLines);
		boolean stockLeft = !stockLines.isEmpty();
		boolean cacheLeft = releaseCacheBehind(companyId, originalStockLines);
		boolean couponLeft =
				releaseAssets
						&& orderCouponResourcePort.hasUnreleasedCoupon(
								companyId, userId, orderId, alreadyConfirmed);
		int explainedFrozen = alreadyConfirmed ? 0 : leftoverRetry.explainedFrozenByOtherOpenOrders(order);
		boolean pointLeft =
				releaseAssets
						&& !skipPointRelease
						&& point > 0
						&& orderPointResourcePort.hasUnreleasedPoint(
								companyId, userId, orderId, point, alreadyConfirmed, explainedFrozen);
		List<OrderResourceLine> quotaLines = leftoverRetry.leftoverQuotaLines(companyId, orderId, lines, items);
		boolean quotaLeft = !quotaLines.isEmpty();
		if (!stockLeft && !cacheLeft && !couponLeft && !pointLeft && !quotaLeft) {
			return;
		}
		try {
			if (stockLeft) {
				orderStockResourcePort.releaseStock(companyId, orderId, stockLines);
				leftoverRetry.consumeLeftoverStock(companyId, stockLines);
			}
			if (cacheLeft || stockLeft) {
				orderStockResourcePort.syncReleaseCacheIfBehind(companyId, originalStockLines);
			}
			if (couponLeft) {
				orderCouponResourcePort.releaseCoupon(companyId, userId, orderId, alreadyConfirmed);
			}
			if (pointLeft) {
				orderPointResourcePort.releasePoint(companyId, userId, orderId, point, alreadyConfirmed);
				if (!alreadyConfirmed) {
					leftoverRetry.consumeUnpaidPoint(order, point);
				}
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

	private static boolean isUnapprovedPartialCancel(NormalOrders order) {
		if (order == null) {
			return false;
		}
		if (!OrderCancelLeftoverRetry.isPartialCancelLeftoverStatus(order.getOrderStatus())) {
			return false;
		}
		Integer pending = order.getCancelResourcePending();
		return pending == null || pending != 1;
	}

	static boolean shouldReleaseWholeOrderAssets(List<NormalOrdersItems> items) {
		return !hasRemainingFreeze(items) && !hasDeliveredQty(items);
	}

	static boolean shouldRestoreEmployeePurchaseNonStock(List<NormalOrdersItems> items) {
		return !hasRemainingFreeze(items);
	}

	private static boolean hasDeliveredQty(List<NormalOrdersItems> items) {
		if (items == null) {
			return false;
		}
		for (NormalOrdersItems item : items) {
			if (nz(item.getDeliveryItemNum()) > 0) {
				return true;
			}
		}
		return false;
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
			boolean skipPointRelease,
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
				if (point > 0 && !skipPointRelease) {
					orderPointResourcePort.releasePoint(companyId, userId, orderId, point, alreadyConfirmed);
				}
				progress.pointDone = true;
			}
		} else {
			progress.couponDone = true;
			progress.pointDone = true;
		}
		if (!progress.quotaDone) {
			orderQuotaResourcePort.releaseQuota(
					companyId, userId, orderId, quotaLines == null ? List.of() : quotaLines);
			progress.quotaDone = true;
		}
	}

	private static final class ReleaseProgress {
		private boolean stockDone;
		private boolean couponDone;
		private boolean pointDone;
		private boolean quotaDone;
	}

	static List<OrderResourceLine> withCumulativeSeckillQuota(
			List<OrderResourceLine> lines, List<NormalOrdersItems> items) {
		if (lines == null || lines.isEmpty()) {
			return lines == null ? List.of() : lines;
		}
		Map<Long, Integer> cancelByItemId = new LinkedHashMap<>();
		if (items != null) {
			for (NormalOrdersItems item : items) {
				if (item == null || item.getItemId() == null || item.getItemId() <= 0L) {
					continue;
				}
				cancelByItemId.merge(item.getItemId(), nz(item.getCancelItemNum()), Integer::sum);
			}
		}
		List<OrderResourceLine> rewritten = new ArrayList<>(lines.size());
		for (OrderResourceLine line : lines) {
			if (line == null) {
				continue;
			}
			String pool = line.getPoolType() == null ? "" : line.getPoolType().trim();
			if (!"SECKILL_QUOTA".equalsIgnoreCase(pool)) {
				rewritten.add(line);
				continue;
			}
			int cumulative = cancelByItemId.getOrDefault(line.getItemId(), line.getQty());
			if (cumulative <= 0) {
				continue;
			}
			int storePoolNum = line.getStorePoolNum();
			if (line.getQty() > 0 && cumulative != line.getQty()) {
				storePoolNum =
						(int) Math.min((long) storePoolNum * (long) cumulative / (long) line.getQty(), Integer.MAX_VALUE);
			}
			OrderResourceLine copy =
					new OrderResourceLine(
							line.getOrderItemId(),
							line.getItemId(),
							cumulative,
							line.getPoolType(),
							line.getDistributorId(),
							line.getSupplierId(),
							storePoolNum,
							line.getReceiptType(),
							line.getOrderClass(),
							line.isPresale(),
							line.isGift(),
							line.getOrderItemType());
			copy.setStorePoolSplitPersisted(line.isStorePoolSplitPersisted());
			rewritten.add(copy);
		}
		return rewritten;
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
		return false;
	}

	static boolean confirmsAssetsAtCreate(NormalOrders order) {
		if (order == null) {
			return false;
		}
		if (isZeroFee(order)) {
			return true;
		}
		String orderClass = safe(order.getOrderClass());
		String orderType = safe(order.getOrderType());
		return "shopadmin".equalsIgnoreCase(orderClass) || "normal_shopadmin".equalsIgnoreCase(orderType);
	}

	private boolean shouldSkipPointReleaseForPresaleRefund(NormalOrders order) {
		if (order == null
				|| !Boolean.TRUE.equals(order.getIsPresale())
				|| aftersalesRefundMapper == null
				|| order.getCompanyId() == null
				|| order.getOrderId() == null) {
			return false;
		}
		List<AftersalesRefund> refunds =
				aftersalesRefundMapper.selectList(
						new LambdaQueryWrapper<AftersalesRefund>()
								.eq(AftersalesRefund::getCompanyId, order.getCompanyId())
								.eq(AftersalesRefund::getOrderId, order.getOrderId()));
		if (refunds == null || refunds.isEmpty()) {
			return false;
		}
		for (AftersalesRefund refund : refunds) {
			if (refund == null || refund.getAftersalesBn() != null) {
				continue;
			}
			Integer rp = refund.getRefundPoint();
			if (rp != null && rp > 0) {
				return true;
			}
		}
		return false;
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

	static int pointOf(NormalOrders order) {
		if (order == null) {
			return 0;
		}
		if ("pointsmall".equalsIgnoreCase(safe(order.getOrderClass()))
				&& order.getPoint() != null
				&& order.getPoint() > 0) {
			return order.getPoint();
		}
		return order.getPointUse() == null ? 0 : Math.max(0, order.getPointUse());
	}

	/** CANCEL leftover 分页重试。调用方保留 orderClass / payType 过滤。 */
	public void retryCanceledLeftoverReleases(LambdaQueryWrapper<NormalOrders> countQuery) {
		if (countQuery == null) {
			return;
		}
		long totalCount = normalOrdersMapper.selectCount(countQuery);
		if (totalCount <= 0L) {
			return;
		}
		int totalPage = (int) Math.ceil((double) totalCount / 20.0d);
		for (int i = 1; i <= totalPage; i++) {
			int offset = (i - 1) * 20;
			LambdaQueryWrapper<NormalOrders> pageQuery =
					countQuery.clone().orderByAsc(NormalOrders::getOrderId).last("LIMIT " + offset + "," + 20);
			List<NormalOrders> result = normalOrdersMapper.selectList(pageQuery);
			if (result == null || result.isEmpty()) {
				continue;
			}
			for (NormalOrders order : result) {
				try {
					retryReleaseFromCancelQty(order);
				} catch (RuntimeException e) {
					log.warn(
							"[cancelResourceRelease] leftover retry failed, cancel kept, orderId={}",
							order == null ? null : order.getOrderId(),
							e);
				}
			}
		}
	}

	public static LambdaQueryWrapper<NormalOrders> canceledLeftoverRetryQuery() {
		return new LambdaQueryWrapper<NormalOrders>()
				.eq(NormalOrders::getOrderStatus, "CANCEL")
				.and(
						w ->
								w.eq(NormalOrders::getCancelResourcePending, 1)
										.or()
										.apply(
												"EXISTS (SELECT 1 FROM orders_normal_orders_items i"
														+ " WHERE i.order_id = orders_normal_orders.order_id"
														+ " AND i.company_id = orders_normal_orders.company_id"
														+ " AND IFNULL(i.num,0) - IFNULL(i.delivery_item_num,0)"
														+ " - IFNULL(i.cancel_item_num,0) > 0)"));
	}

	/** 部分取消失败后，PAYED 且已写入取消数量的订单继续 leftover 释放。 */
	public void retryPayedPartialCancelLeftovers() {
		Map<Long, List<NormalOrders>> byCompany = new LinkedHashMap<>();
		for (NormalOrders order : leftoverRetry.payedPartialCancelLeftoverOrders()) {
			if (order == null || order.getCompanyId() == null || order.getCompanyId() <= 0L) {
				continue;
			}
			byCompany.computeIfAbsent(order.getCompanyId(), key -> new ArrayList<>()).add(order);
		}
		for (Long companyId : byCompany.keySet()) {
			retryPayedPartialCancelLeftovers(companyId);
		}
	}

	public void retryPayedPartialCancelLeftovers(long companyId) {
		for (NormalOrders order : leftoverRetry.payedPartialCancelLeftoverOrders(companyId)) {
			try {
				retryReleaseFromCancelQty(order);
			} catch (RuntimeException e) {
				log.warn(
						"[cancelResourceRelease] partial leftover retry failed, companyId={} orderId={}",
						companyId,
						order.getOrderId(),
						e);
			}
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
