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
	private final OrderCheckoutMaterializeCommitService commitService;

	public OrderCheckoutMaterializeService(
			OrderCheckoutSnapshotService snapshotService,
			OrderCheckoutMaterializeCommitService commitService) {
		this.snapshotService = snapshotService;
		this.commitService = commitService;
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
			commitService.refundTrade(trade, snap.getSnapshotId(), OrderCheckoutSnapshotStatus.REFUNDED);
			return;
		}
		String status = trim(snap.getStatus());
		try {
			switch (status) {
				case OrderCheckoutSnapshotStatus.PAYING, OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE ->
						commitService.materializeFromOccupied(snap);
				case OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER -> commitService.materializeFromOccupied(snap);
				case OrderCheckoutSnapshotStatus.TIMED_OUT -> commitService.materializeAfterReoccupy(snap);
				case OrderCheckoutSnapshotStatus.VOIDED ->
						commitService.refundTrade(trade, snap.getSnapshotId(), OrderCheckoutSnapshotStatus.REFUNDED);
				default ->
						log.debug(
								"checkout materialize ignored snapshotId={} status={}",
								snap.getSnapshotId(),
								status);
			}
		} catch (ResourceException ex) {
			commitService.refundTrade(trade, snap.getSnapshotId(), OrderCheckoutSnapshotStatus.REFUNDED);
			log.warn(
					"checkout materialize resource failure snapshotId={} tradeId={}",
					snap.getSnapshotId(),
					trade.getTradeId(),
					ex);
		} catch (RuntimeException ex) {
			if (OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER.equals(status)) {
				commitService.refundTrade(trade, snap.getSnapshotId(), OrderCheckoutSnapshotStatus.REFUNDED);
				log.warn(
						"checkout materialize retry failed snapshotId={} tradeId={}",
						snap.getSnapshotId(),
						trade.getTradeId(),
						ex);
			} else {
				commitService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER);
				log.warn(
						"checkout materialize deferred snapshotId={} tradeId={}",
						snap.getSnapshotId(),
						trade.getTradeId(),
						ex);
			}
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