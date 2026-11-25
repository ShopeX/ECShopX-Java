package cn.shopex.ecshopx.orders.service.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.port.OrdersMiniProgramHfpayPayPort;
import cn.shopex.ecshopx.payment.service.AlipayExternalPaySdkService;
import cn.shopex.ecshopx.payment.service.AlipayPaymentConfigValidationService;
import cn.shopex.ecshopx.payment.service.DoumenIntlPaymentService;
import cn.shopex.ecshopx.payment.service.WxpayPaymentConfigValidationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;

/** offline_pay 回包须带 pay_fee（预售转账用节点现金，不是 total_fee）。 */
class OrdersExternalPayParamBuildServiceOfflinePayTest {

	@Test
	@SuppressWarnings("unchecked")
	void offlinePayReturnsTradePayFee() {
		OrdersExternalPayParamBuildService svc =
				new OrdersExternalPayParamBuildService(
						mock(StringRedisTemplate.class),
						new ObjectMapper(),
						mock(WxpayPaymentConfigValidationService.class),
						mock(AlipayPaymentConfigValidationService.class),
						mock(AlipayExternalPaySdkService.class),
						mock(DoumenIntlPaymentService.class),
						mock(NormalOrdersItemsMapper.class),
						mock(TradeMapper.class),
						(ObjectProvider<OrdersMiniProgramHfpayPayPort>) mock(ObjectProvider.class),
						"",
						"");

		Trade trade = new Trade();
		trade.setTradeId("T1");
		trade.setPayFee(200);
		trade.setTotalFee(1000);

		Map<String, Object> out =
				svc.buildPayParamsOrInvoke("offline_pay", 38L, 0L, Map.of(), Map.of(), trade);

		assertThat(out).containsEntry("pay_type", "offline_pay");
		assertThat(out).containsEntry("trade_id", "T1");
		assertThat(out).containsEntry("pay_fee", 200);
		assertThat(out).doesNotContainKey("total_fee");
	}
}
