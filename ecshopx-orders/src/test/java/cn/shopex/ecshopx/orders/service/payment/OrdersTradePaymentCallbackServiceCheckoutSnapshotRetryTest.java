package cn.shopex.ecshopx.orders.service.payment;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.JushuitanTradeFinishDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.OrdersTradeFinishDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WdtErpTradeFinishDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.port.VipGradeMembercardTradePaidPort;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutTimeoutService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;

@ExtendWith(MockitoExtension.class)
class OrdersTradePaymentCallbackServiceCheckoutSnapshotRetryTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, Trade.class);
	}

	@Mock private TradeMapper tradeMapper;
	@Mock private StringRedisTemplate redisTemplate;
	@Mock private JushuitanTradeFinishDispatchPublisher jushuitanPublisher;
	@Mock private OrdersTradeFinishDispatchPublisher ordersTradeFinishPublisher;
	@Mock private WdtErpTradeFinishDispatchPublisher wdtPublisher;
	@Mock private ObjectProvider<VipGradeMembercardTradePaidPort> vipGradeMembercardTradePaidPort;
	@Mock private OrderCheckoutTimeoutService checkoutTimeoutService;

	@Test
	void alreadyFailedTradeStillCleansPayingSnapshot() {
		Trade trade = new Trade();
		trade.setTradeId("T1");
		trade.setTradeState("PAYERROR");
		trade.setSnapshotId(11L);
		when(tradeMapper.selectById("T1")).thenReturn(trade);
		when(tradeMapper.updateById(any(Trade.class))).thenReturn(1);

		@SuppressWarnings("unchecked")
		ObjectProvider<OrderCheckoutTimeoutService> timeoutProvider =
				org.mockito.Mockito.mock(ObjectProvider.class);
		when(timeoutProvider.getIfAvailable()).thenReturn(checkoutTimeoutService);

		OrdersTradePaymentCallbackService service =
				new OrdersTradePaymentCallbackService(
						tradeMapper,
						new ObjectMapper(),
						redisTemplate,
						jushuitanPublisher,
						ordersTradeFinishPublisher,
						wdtPublisher,
						vipGradeMembercardTradePaidPort,
						timeoutProvider);

		assertThrows(
				ResourceException.class,
				() ->
						service.applyTradePaymentNotify(
								"T1", "PAYERROR", Map.of("pay_type", "wxpay")));
		verify(checkoutTimeoutService).markPayFailedRetryableForTrade(trade);
	}
}