package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.payment.service.orderclose.CloseOutcome;
import cn.shopex.ecshopx.payment.service.orderclose.PaymentChannelClosePort;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutReplaceServicePaidPopupTest {

	@Mock private PaymentChannelClosePort closePort;
	@Mock private OrderCheckoutMaterializeService materializeService;
	@Mock private OrderCheckoutSnapshotService snapshotService;
	@Mock private OrderCheckoutResourceService resourceService;
	@Mock private TradeMapper tradeMapper;
	@InjectMocks private OrderCheckoutReplaceService service;

	@Test
	void alreadyPaidReturnsPopupAndOldOrderId() {
		OrderCheckoutSnapshot oldSnap = new OrderCheckoutSnapshot();
		oldSnap.setSnapshotId(11L);
		oldSnap.setCompanyId(1L);
		oldSnap.setPayType("wxpay");
		oldSnap.setTradeId("T1");
		oldSnap.setReservedOrderId(100L);
		oldSnap.setTotalFee(100);
		oldSnap.setOrderDataJson("{\"fingerprint\":\"A\"}");
		when(closePort.closeUnpaidTrade(1L, "wxpay", "T1")).thenReturn(CloseOutcome.ALREADY_PAID);
		Trade trade = new Trade();
		trade.setTradeId("T1");
		when(tradeMapper.selectById("T1")).thenReturn(trade);
		OrderCheckoutReplaceService.ReplaceResult result =
				service.repay(oldSnap, Map.of("total_fee", 80, "fingerprint", "B"));
		assertTrue(result.needPopup());
		assertEquals(100L, result.oldOrderId());
	}
}