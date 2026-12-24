package cn.shopex.ecshopx.payment.service.orderclose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.payment.PaymentSubjectDistributorIdPort;
import cn.shopex.ecshopx.payment.integration.alipay.AlipayNotifyOrderSidePort;
import cn.shopex.ecshopx.payment.support.PaymentSettingRedisKeys;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class WxpayChannelCloseClientTest {

	@Mock private StringRedisTemplate companysRedisTemplate;
	@Mock private ValueOperations<String, String> valueOperations;
	@Mock private PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort;
	@Mock private AlipayNotifyOrderSidePort alipayNotifyOrderSidePort;
	@Mock private WxpayChannelHttp wxpayChannelHttp;

	private WxpayChannelCloseClient client;

	@BeforeEach
	void setUp() {
		client = new WxpayChannelCloseClient(
				companysRedisTemplate,
				new ObjectMapper(),
				paymentSubjectDistributorIdPort,
				alipayNotifyOrderSidePort,
				wxpayChannelHttp);
		when(alipayNotifyOrderSidePort.resolveDistributorIdForAlipayRedis(38L, "T-WX")).thenReturn(129L);
		when(paymentSubjectDistributorIdPort.resolveActualDistributorId(38L, 129L)).thenReturn(129L);
		when(companysRedisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.get(PaymentSettingRedisKeys.wxpayRedisKey(38L, 129L)))
				.thenReturn("{\"app_id\":\"wx123\",\"merchant_id\":\"190000\",\"key\":\"testkey\",\"is_servicer\":\"false\"}");
	}

	@Test
	void orderNotExistOnCloseAndQueryIsTreatedAsClosed() {
		when(wxpayChannelHttp.postXml(anyString(), anyString())).thenReturn(wxFail("ORDERNOTEXIST", "订单不存在"));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-WX"));
	}

	@Test
	void orderClosedOnCloseIsTreatedAsClosed() {
		when(wxpayChannelHttp.postXml(anyString(), anyString())).thenReturn(wxFail("ORDERCLOSED", "订单已关闭"));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-WX"));
	}

	@Test
	void notPayAfterFailedCloseStaysUnpaid() {
		when(wxpayChannelHttp.postXml(anyString(), anyString()))
				.thenReturn(wxFail("SYSTEMERROR", "系统错误"))
				.thenReturn(wxQuery("NOTPAY"));

		assertEquals(CloseOutcome.STILL_UNPAID, client.closeOrQuery(38L, "T-WX"));
	}

	@Test
	void paidQueryAfterFailedCloseIsAlreadyPaid() {
		when(wxpayChannelHttp.postXml(anyString(), anyString()))
				.thenReturn(wxFail("SYSTEMERROR", "系统错误"))
				.thenReturn(wxQuery("SUCCESS"));

		assertEquals(CloseOutcome.ALREADY_PAID, client.closeOrQuery(38L, "T-WX"));
	}

	private static String wxFail(String errCode, String errDesc) {
		return "<xml><return_code>SUCCESS</return_code><result_code>FAIL</result_code>"
				+ "<err_code>" + errCode + "</err_code><err_code_des>" + errDesc + "</err_code_des></xml>";
	}

	private static String wxQuery(String tradeState) {
		return "<xml><return_code>SUCCESS</return_code><result_code>SUCCESS</result_code>"
				+ "<trade_state>" + tradeState + "</trade_state></xml>";
	}
}
