package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.OrderCheckoutSnapshotMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderCheckoutTimeoutService {

	private static final int BATCH_SIZE = 500;

	private final OrderCheckoutSnapshotMapper mapper;
	private final OrderCheckoutResourceService resourceService;
	private final OrderCheckoutSnapshotService snapshotService;

	public OrderCheckoutTimeoutService(
			OrderCheckoutSnapshotMapper mapper,
			OrderCheckoutResourceService resourceService,
			OrderCheckoutSnapshotService snapshotService) {
		this.mapper = mapper;
		this.resourceService = resourceService;
		this.snapshotService = snapshotService;
	}

	/**
	 * Scans expired {@code PAYING} and {@code PAY_FAILED_RETRYABLE} snapshots; releases resources for
	 * still-occupied rows and marks {@code TIMED_OUT} without deleting rows.
	 */
	public int markTimedOutSnapshots() {
		long now = Instant.now().getEpochSecond();
		int count = 0;
		count += timeoutPayingSnapshots(now);
		count += timeoutRetryableSnapshots(now);
		return count;
	}

	public void markPayFailedRetryableForTrade(Trade trade) {
		if (trade == null || trade.getSnapshotId() == null || trade.getSnapshotId() <= 0L) {
			return;
		}
		markPayFailedRetryableBySnapshotId(trade.getSnapshotId());
	}

	public void markPayFailedRetryableBySnapshotId(long snapshotId) {
		if (snapshotId <= 0L) {
			return;
		}
		markPayFailedRetryable(snapshotService.requireBySnapshotId(snapshotId));
	}

	public void markPayFailedRetryable(OrderCheckoutSnapshot snap) {
		if (snap == null || !OrderCheckoutSnapshotStatus.PAYING.equals(trim(snap.getStatus()))) {
			return;
		}
		long now = Instant.now().getEpochSecond();
		long expireAt = snap.getExpireAt() == null ? 0L : snap.getExpireAt();
		resourceService.releaseUnconfirmed(snap);
		if (expireAt > 0L && expireAt <= now) {
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.TIMED_OUT);
		} else {
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		}
	}

	public static boolean isExplicitChannelPayFailure(String tradeState) {
		if (tradeState == null || tradeState.isBlank()) {
			return false;
		}
		return switch (tradeState.trim().toUpperCase()) {
			case "PAYERROR", "CLOSED", "REVOKED" -> true;
			default -> false;
		};
	}

	private int timeoutPayingSnapshots(long now) {
		List<OrderCheckoutSnapshot> rows =
				mapper.selectList(expiredQuery(OrderCheckoutSnapshotStatus.PAYING, now));
		for (OrderCheckoutSnapshot snap : rows) {
			resourceService.releaseUnconfirmed(snap);
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.TIMED_OUT);
		}
		return rows.size();
	}

	private int timeoutRetryableSnapshots(long now) {
		List<OrderCheckoutSnapshot> rows =
				mapper.selectList(expiredQuery(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE, now));
		for (OrderCheckoutSnapshot snap : rows) {
			snapshotService.markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.TIMED_OUT);
		}
		return rows.size();
	}

	private static LambdaQueryWrapper<OrderCheckoutSnapshot> expiredQuery(String status, long now) {
		return new LambdaQueryWrapper<OrderCheckoutSnapshot>()
				.eq(OrderCheckoutSnapshot::getStatus, status)
				.gt(OrderCheckoutSnapshot::getExpireAt, 0L)
				.lt(OrderCheckoutSnapshot::getExpireAt, now)
				.last("LIMIT " + BATCH_SIZE);
	}

	private static String trim(String raw) {
		return raw == null ? "" : raw.trim();
	}
}