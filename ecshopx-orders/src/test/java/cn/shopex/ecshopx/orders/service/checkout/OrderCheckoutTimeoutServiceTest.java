package cn.shopex.ecshopx.orders.service.checkout;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.mapper.OrderCheckoutSnapshotMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutTimeoutServiceTest {

	@Mock private OrderCheckoutSnapshotMapper mapper;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private OrderCheckoutSnapshotService snapshotService;
	@InjectMocks private OrderCheckoutTimeoutService service;

	@Test
	void timeoutReleasesResourcesAndKeepsRow() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		when(mapper.selectList(any())).thenReturn(List.of(snap), List.of());
		service.markTimedOutSnapshots();
		verify(resourceService).releaseUnconfirmed(snap);
		verify(snapshotService).markStatus(11L, OrderCheckoutSnapshotStatus.TIMED_OUT);
	}

	@Test
	void expiredPayFailedRetryableMarkedTimedOutWithoutRelease() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(12L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		when(mapper.selectList(any())).thenReturn(List.of(), List.of(snap));
		service.markTimedOutSnapshots();
		verify(resourceService, never()).releaseUnconfirmed(any());
		verify(snapshotService).markStatus(12L, OrderCheckoutSnapshotStatus.TIMED_OUT);
	}

	@Test
	void payFailMarksRetryableWhenStillWithinExpire() {
		OrderCheckoutSnapshot snap = payingWithExpire(futureEpochSecond());
		service.markPayFailedRetryable(snap);
		verify(resourceService).releaseUnconfirmed(snap);
		verify(snapshotService).markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
	}

	@Test
	void payFailAfterExpireMarksTimedOut() {
		OrderCheckoutSnapshot snap = payingWithExpire(1L);
		service.markPayFailedRetryable(snap);
		verify(resourceService).releaseUnconfirmed(snap);
		verify(snapshotService).markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.TIMED_OUT);
	}

	private static OrderCheckoutSnapshot payingWithExpire(long expireAt) {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(21L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setExpireAt(expireAt);
		return snap;
	}

	private static long futureEpochSecond() {
		return System.currentTimeMillis() / 1000L + 3600L;
	}
}