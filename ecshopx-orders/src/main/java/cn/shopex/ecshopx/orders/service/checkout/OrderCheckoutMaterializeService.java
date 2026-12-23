package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderCheckoutMaterializeService {

	private static final Logger log = LoggerFactory.getLogger(OrderCheckoutMaterializeService.class);

	private final OrderCheckoutSnapshotService snapshotService;
	private final OrderCheckoutResourceService resourceService;
	private final OrderPersistGateway persistGateway;
	private final RefundGateway refundGateway;

	public OrderCheckoutMaterializeService(
			OrderCheckoutSnapshotService snapshotService,
			OrderCheckoutResourceService resourceService,
			OrderPersistGateway persistGateway,
			RefundGateway refundGateway) {
		this.snapshotService = snapshotService;
		this.resourceService = resourceService;
		this.persistGateway = persistGateway;
		this.refundGateway = refundGateway;
	}

	public void onPaidTrade(Trade trade) {
		if (trade == null || trade.getSnapshotId() == null || trade.getSnapshotId() <= 0L) {
			return;
		}
		if (!"SUCCESS".equals(trim(trade.getTradeState()))) {
			return;
		}
		OrderCheckoutSnapshot snap = snapshotService.requireBySnapshotId(trade.getSnapshotId());
		if (OrderCheckoutSnapshotStatus.ORDERED.equals(snap.getStatus())) {
			return;
		}
		if (!amountMatches(trade, snap)) {
			refundAndMark(trade, snap, OrderCheckoutSnapshotStatus.REFUNDED);
			return;
		}
		String status = trim(snap.getStatus());
		try {
			switch (status) {
				case OrderCheckoutSnapshotStatus.PAYING, OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE ->
						materializeFromOccupied(snap);
				case OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER -> materializeFromOccupied(snap);
				case OrderCheckoutSnapshotStatus.TIMED_OUT -> materializeAfterReoccupy(snap);
				case OrderCheckoutSnapshotStatus.VOIDED -> refundAndMark(trade, snap, OrderCheckoutSnapshotStatus.REFUNDED);
				default -> log.debug("checkout materialize ignored snapshotId={} status={}", snap.getSnapshotId(), status);
			}
		} catch (ResourceException ex) {
			refundWithResourceFailure(trade, snap);
			throw ex;
		} catch (RuntimeException ex) {
			if (OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER.equals(status)) {
				refundWithResourceFailure(trade, snap);
			} else {
				snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER);
			}
			throw ex;
		}
	}

	private void materializeAfterReoccupy(OrderCheckoutSnapshot snap) {
		try {
			resourceService.occupy(snap);
		} catch (RuntimeException ex) {
			throw new ResourceException("资源不足，无法完成建单");
		}
		materializeFromOccupied(snap);
	}

	private void materializeFromOccupied(OrderCheckoutSnapshot snap) {
		persistGateway.persistReservedOrder(snap);
		resourceService.confirmAfterOrder(snap);
		snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.ORDERED);
	}

	private void refundWithResourceFailure(Trade trade, OrderCheckoutSnapshot snap) {
		try {
			refundGateway.refund(trade);
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.REFUNDED);
		} catch (RuntimeException refundEx) {
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.REFUND_FAILED);
			throw refundEx;
		}
	}

	private void refundAndMark(Trade trade, OrderCheckoutSnapshot snap, String successStatus) {
		try {
			refundGateway.refund(trade);
			snapshotService.markStatus(snap.getSnapshotId(), successStatus);
		} catch (RuntimeException refundEx) {
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.REFUND_FAILED);
			throw refundEx;
		}
	}

	static boolean amountMatches(Trade trade, OrderCheckoutSnapshot snap) {
		int paid = paidAmount(trade);
		int expected = snap.getTotalFee() == null ? 0 : snap.getTotalFee();
		return paid == expected;
	}

	static int paidAmount(Trade trade) {
		int payFee = trade.getPayFee() == null ? 0 : trade.getPayFee();
		int totalFee = trade.getTotalFee() == null ? 0 : trade.getTotalFee();
		return payFee > 0 ? payFee : totalFee;
	}

	private static String trim(String raw) {
		return raw == null ? "" : raw.trim();
	}

	public interface OrderPersistGateway {
		void persistReservedOrder(OrderCheckoutSnapshot snap);
	}

	public interface RefundGateway {
		void refund(Trade trade);
	}
}