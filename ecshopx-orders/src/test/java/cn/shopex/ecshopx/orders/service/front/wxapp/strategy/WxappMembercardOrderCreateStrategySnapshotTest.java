package cn.shopex.ecshopx.orders.service.front.wxapp.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.front.VipGradeWxappOrderCreatePort;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutReplaceService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutSnapshotStatus;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCreateContext;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappMembercardOrderCreateStrategySnapshotTest {

	@Mock private VipGradeWxappOrderCreatePort vipGradeWxappOrderCreatePort;
	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutReplaceService replaceService;

	@Test
	void membercardSubmitVoidsActiveSnapshotThenCreates() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenReturn(OrderCheckoutReplaceService.AbandonResult.abandoned());
		when(vipGradeWxappOrderCreatePort.createOrder(any())).thenReturn(Map.of("order_id", "2001"));

		WxappMembercardOrderCreateStrategy strategy =
				new WxappMembercardOrderCreateStrategy(
						vipGradeWxappOrderCreatePort, snapshotService, replaceService);
		Map<String, Object> result = strategy.create(membercardCtx());

		verify(replaceService).abandonForCreateFirst(oldSnap);
		verify(vipGradeWxappOrderCreatePort).createOrder(any());
		assertEquals("2001", String.valueOf(result.get("order_id")));
	}

	@Test
	void membercardPaidWaitOrderDoesNotCreate() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		oldSnap.setStatus(OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER);
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenThrow(new ResourceException("支付处理中，请稍后查询"));

		WxappMembercardOrderCreateStrategy strategy =
				new WxappMembercardOrderCreateStrategy(
						vipGradeWxappOrderCreatePort, snapshotService, replaceService);
		assertThrows(ResourceException.class, () -> strategy.create(membercardCtx()));
		verify(vipGradeWxappOrderCreatePort, never()).createOrder(any());
	}

	@Test
	void membercardAlreadyPaidReturnsPopupWithoutCreating() {
		OrderCheckoutSnapshot oldSnap = payingSnap();
		when(snapshotService.findActive(1L, 9L, OrderCheckoutSnapshotStatus.SCOPE_FRONT))
				.thenReturn(Optional.of(oldSnap));
		when(replaceService.abandonForCreateFirst(oldSnap))
				.thenReturn(OrderCheckoutReplaceService.AbandonResult.popup(100L));

		WxappMembercardOrderCreateStrategy strategy =
				new WxappMembercardOrderCreateStrategy(
						vipGradeWxappOrderCreatePort, snapshotService, replaceService);
		Map<String, Object> result = strategy.create(membercardCtx());

		verify(vipGradeWxappOrderCreatePort, never()).createOrder(any());
		assertEquals(true, result.get("need_popup"));
		assertEquals("100", String.valueOf(result.get("old_order_id")));
	}

	private static WxappOrderCreateContext membercardCtx() {
		WxappOrderCreateContext ctx = new WxappOrderCreateContext();
		ctx.setCompanyId(1L);
		ctx.setUserId(9L);
		ctx.getParams().put("order_type", "membercard");
		return ctx;
	}

	private static OrderCheckoutSnapshot payingSnap() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setCompanyId(1L);
		snap.setUserId(9L);
		snap.setPayType("alipay");
		snap.setTradeId("T1");
		snap.setReservedOrderId(100L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		return snap;
	}
}
