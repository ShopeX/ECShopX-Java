package cn.shopex.ecshopx.aftersales.service;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.domain.Aftersales;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesMapper;
import cn.shopex.ecshopx.common.port.aftersales.AftersalesSuccessWxaSubscribeSendPort;
import cn.shopex.ecshopx.common.port.order.OrderTradeMiniProgramRecipientLookupPort;
import cn.shopex.ecshopx.common.port.order.OrderTradeMiniProgramRecipientLookupPort.MiniProgramTradeRecipient;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AftersalesSuccessSendMsgJobServiceTest {

	@Mock
	private OrderTradeMiniProgramRecipientLookupPort orderTradeMiniProgramRecipientLookupPort;

	@Mock
	private AftersalesMapper aftersalesMapper;

	@Mock
	private AftersalesSuccessWxaSubscribeSendPort aftersalesSuccessWxaSubscribeSendPort;

	@InjectMocks
	private AftersalesSuccessSendMsgJobService service;

	@Test
	void sendsThirtyFenAsPointThreeYuan() {
		when(orderTradeMiniProgramRecipientLookupPort.findRecipient(1L, 100L))
				.thenReturn(Optional.of(new MiniProgramTradeRecipient("wx", "oid")));

		Aftersales aftersales = new Aftersales();
		aftersales.setOrderId(100L);
		aftersales.setRefundFee(30);
		when(aftersalesMapper.selectOne(org.mockito.ArgumentMatchers.any())).thenReturn(aftersales);

		service.execute(1L, 100L, 200L);

		verify(aftersalesSuccessWxaSubscribeSendPort)
				.send(
					argThat(
							payload -> payload.get("data") instanceof Map<?, ?> data
									&& "0.3元".equals(data.get("refund_fee"))),
					eq(false));
	}
}
