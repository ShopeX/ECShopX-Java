package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persists checkout snapshot status transitions and refund records in their own transactions so they
 * survive rollback of {@link cn.shopex.ecshopx.orders.service.tradefinish.OrdersTradeFinishNormalOrderPaySuccessApplyService}.
 */
@Service
public class OrderCheckoutMaterializeCommitService {

	private static final Logger log = LoggerFactory.getLogger(OrderCheckoutMaterializeCommitService.class);

	private final OrderCheckoutSnapshotService snapshotService;
	private final OrderCheckoutResourceService resourceService;
	private final OrderCheckoutMaterializeService.OrderPersistGateway persistGateway;
	private final OrderCheckoutMaterializeService.RefundGateway refundGateway;

	public OrderCheckoutMaterializeCommitService(
			OrderCheckoutSnapshotService snapshotService,
			OrderCheckoutResourceService resourceService,
			OrderCheckoutMaterializeService.OrderPersistGateway persistGateway,
			OrderCheckoutMaterializeService.RefundGateway refundGateway) {
		this.snapshotService = snapshotService;
		this.resourceService = resourceService;
		this.persistGateway = persistGateway;
		this.refundGateway = refundGateway;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
	public void markStatus(long snapshotId, String status) {
		snapshotService.markStatus(snapshotId, status);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
	public void materializeFromOccupied(OrderCheckoutSnapshot snap) {
		persistGateway.persistReservedOrder(snap);
		maybeConfirmAssetsAfterMaterialize(snap);
		snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.ORDERED);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
	public void materializeAfterReoccupy(OrderCheckoutSnapshot snap) {
		try {
			resourceService.occupy(snap);
		} catch (RuntimeException ex) {
			throw new ResourceException("资源不足，无法完成建单");
		}
		persistGateway.persistReservedOrder(snap);
		maybeConfirmAssetsAfterMaterialize(snap);
		snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.ORDERED);
	}

	private void maybeConfirmAssetsAfterMaterialize(OrderCheckoutSnapshot snap) {
		if (OrderCheckoutSnapshotPresaleSupport.shouldDeferAssetConfirmAfterMaterialize(
				snap.getOrderDataJson())) {
			return;
		}
		resourceService.confirmAfterOrder(snap);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
	public void refundTrade(Trade trade, long snapshotId, String successStatus) {
		try {
			refundGateway.refund(trade);
			snapshotService.markStatus(snapshotId, successStatus);
		} catch (RuntimeException refundEx) {
			log.warn(
					"checkout refund failed snapshotId={} tradeId={}",
					snapshotId,
					trade == null ? null : trade.getTradeId(),
					refundEx);
			snapshotService.markStatus(snapshotId, OrderCheckoutSnapshotStatus.REFUND_FAILED);
		}
	}
}