package cn.shopex.ecshopx.orders.service.checkout;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutResourceServiceTest {

	@Mock private OrderStockResourcePort stockPort;
	@Mock private OrderCouponResourcePort couponPort;
	@Mock private OrderPointResourcePort pointPort;
	@Mock private OrderQuotaResourcePort quotaPort;
	@Mock private OrderResourceLineFactory lineFactory;
	@Mock private OrderCheckoutSnapshotService snapshotService;
	@InjectMocks private OrderCheckoutResourceService service;

	@Test
	void occupyUsesReservedOrderId() {
		OrderCheckoutSnapshot snap = snapshot();
		when(lineFactory.fromCreateParams(any())).thenReturn(List.of());
		when(lineFactory.couponCodesOf(any())).thenReturn(List.of("C1"));
		when(lineFactory.pointOf(any())).thenReturn(20);
		service.occupy(snap);
		InOrder order = inOrder(stockPort, couponPort, pointPort, quotaPort);
		order.verify(stockPort).freezeStock(eq(1L), eq(100L), anyList());
		order.verify(couponPort).freezeCoupon(eq(1L), eq(9L), eq(100L), anyList());
		order.verify(pointPort).freezePoint(eq(1L), eq(9L), eq(100L), eq(20));
		order.verify(quotaPort).reserveQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void confirmAfterOrderConfirmsCouponPointQuota() {
		when(lineFactory.pointOf(any())).thenReturn(20);
		service.confirmAfterOrder(snapshot());
		verify(couponPort).confirmCoupon(1L, 9L, 100L);
		verify(pointPort).confirmPoint(1L, 9L, 100L, 20);
		verify(quotaPort).confirmQuota(1L, 100L);
	}

	@Test
	void payingReleaseUnconfirmedReleasesPorts() {
		OrderCheckoutSnapshot snap = snapshot();
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		when(lineFactory.fromCreateParams(any())).thenReturn(List.of());
		when(lineFactory.pointOf(any())).thenReturn(20);
		service.releaseUnconfirmed(snap);
		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort).releaseCoupon(1L, 9L, 100L, false);
		verify(pointPort).releasePoint(1L, 9L, 100L, 20, false);
		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void payFailedRetryableReleaseUnconfirmedSkipsAlreadyReleasedResources() {
		OrderCheckoutSnapshot snap = snapshot();
		snap.setStatus(OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE);
		service.releaseUnconfirmed(snap);
		verify(stockPort, never()).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort, never()).releaseCoupon(1L, 9L, 100L, false);
		verify(pointPort, never()).releasePoint(1L, 9L, 100L, 20, false);
		verify(quotaPort, never()).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void timedOutReleaseUnconfirmedSkipsAlreadyReleasedResources() {
		OrderCheckoutSnapshot snap = snapshot();
		snap.setStatus(OrderCheckoutSnapshotStatus.TIMED_OUT);
		service.releaseUnconfirmed(snap);
		verify(stockPort, never()).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort, never()).releaseCoupon(1L, 9L, 100L, false);
	}

	@Test
	void voidedReleaseUnconfirmedSkipsAlreadyReleasedResources() {
		OrderCheckoutSnapshot snap = snapshot();
		snap.setStatus(OrderCheckoutSnapshotStatus.VOIDED);
		service.releaseUnconfirmed(snap);
		verify(stockPort, never()).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort, never()).releaseCoupon(1L, 9L, 100L, false);
	}

	private static OrderCheckoutSnapshot snapshot() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setCompanyId(1L);
		snap.setUserId(9L);
		snap.setReservedOrderId(100L);
		snap.setOrderDataJson("{\"point\":20,\"coupon_codes\":[\"C1\"],\"items\":[]}");
		return snap;
	}
}