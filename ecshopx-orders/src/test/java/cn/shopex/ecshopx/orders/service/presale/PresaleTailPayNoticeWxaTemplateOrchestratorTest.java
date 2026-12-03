package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.orders.PresaleTailPayNoticeWxaSubscribeSendPort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PresaleTailPayNoticeWxaTemplateOrchestratorTest {

	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private OrderPresalePaymentNodeMapper nodeMapper;
	@Mock private TradeMapper tradeMapper;
	@Mock private OrderPresalePaymentStateService paymentStateService;
	@Mock private PresaleTailPayNoticeWxaSubscribeSendPort sendPort;

	@InjectMocks private PresaleTailPayNoticeWxaTemplateOrchestrator orchestrator;

	@Test
	void formatTailTime_formatsShanghaiWallClock() {
		assertThat(PresaleTailPayNoticeWxaTemplateOrchestrator.formatTailTime(1_790_008_640))
				.matches(".*\\d{4}年\\d{2}月\\d{2}日 \\d{2}:\\d{2}");
	}

	@Test
	@DisplayName("orderId<=0 skips")
	void skipsWhenInvalidOrder() {
		orchestrator.dispatchIfApplicable(1L, 0L);
		verifyNoInteractions(normalOrdersMapper, sendPort);
	}

	@Test
	@DisplayName("sends presaleTailPayNotice for ADVANCE_PAY with unpaid tail")
	void sendsForAdvancePayUnpaidTail() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(88L);
		order.setIsPresale(true);
		order.setPayStatus("ADVANCE_PAY");
		order.setTitle("预售尾款商品");
		order.setPresaleSnapshot(
				"{\"presale_type\":\"deposit\",\"tail_start\":1790000000,\"tail_end\":1790008640}");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		OrderPresalePaymentNode tail = new OrderPresalePaymentNode();
		tail.setNodeType("tail");
		tail.setPayStatus("NOTPAY");
		tail.setAmount(14000);
		tail.setPointFee(0);
		tail.setDepositFee(0);
		when(nodeMapper.selectOne(any())).thenReturn(tail);
		when(paymentStateService.cashPayable(tail)).thenReturn(14000);

		Trade trade = new Trade();
		trade.setOpenId("oid");
		trade.setWxaAppid("wxapp");
		when(tradeMapper.selectOne(any())).thenReturn(trade);

		orchestrator.dispatchIfApplicable(1L, 88L);

		verify(paymentStateService).enterTailWindow(1L, 88L);
		verify(sendPort)
				.send(
						argThat(
								m -> {
									if (!"presaleTailPayNotice".equals(m.get("scenes_name"))) {
										return false;
									}
									if (!"wxapp".equals(m.get("appid")) || !"oid".equals(m.get("openid"))) {
										return false;
									}
									if (!"order_id=88".equals(m.get("page_query_str"))) {
										return false;
									}
									@SuppressWarnings("unchecked")
									Map<String, Object> data = (Map<String, Object>) m.get("data");
									return data != null
											&& "88".equals(data.get("order_id"))
											&& data.containsKey("tail_start_time")
											&& data.containsKey("tail_end_time");
								}),
						eq(true));
	}

	@Test
	@DisplayName("already PAYED skips send")
	void skipsWhenAlreadyPayed() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(88L);
		order.setIsPresale(true);
		order.setPayStatus("PAYED");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		orchestrator.dispatchIfApplicable(1L, 88L);

		verify(sendPort, never()).send(any(), eq(true));
		verifyNoInteractions(nodeMapper, tradeMapper);
	}
}
