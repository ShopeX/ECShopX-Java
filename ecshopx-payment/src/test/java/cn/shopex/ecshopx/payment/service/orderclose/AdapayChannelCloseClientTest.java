package cn.shopex.ecshopx.payment.service.orderclose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.order.TradeByIdReadPort;
import cn.shopex.ecshopx.payment.support.PaymentSettingRedisKeys;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class AdapayChannelCloseClientTest {

	@Mock private StringRedisTemplate companysRedisTemplate;
	@Mock private ValueOperations<String, String> valueOperations;
	@Mock private ObjectProvider<TradeByIdReadPort> tradeByIdReadPort;
	@Mock private TradeByIdReadPort tradePort;
	@Mock private AdapayChannelSdk adapayChannelSdk;

	private AdapayChannelCloseClient client;

	@BeforeEach
	void setUp() {
		client =
				new AdapayChannelCloseClient(
						companysRedisTemplate, new ObjectMapper(), tradeByIdReadPort, adapayChannelSdk);
		when(companysRedisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.get(PaymentSettingRedisKeys.adapaySettingKey(38L)))
				.thenReturn(
						"{\"app_id\":\"app_test\",\"live_api_key\":\"live\",\"test_api_key\":\"test\",\"rsa_private_key\":\"rsa\"}");
		when(tradeByIdReadPort.getIfAvailable()).thenReturn(tradePort);
	}

	@Test
	void paymentNotExistOnCloseIsTreatedAsClosed() throws Exception {
		stubTrade("PAY-1");
		when(adapayChannelSdk.close(any(), eq("38")))
				.thenReturn(adapayError("payment_order_not_exist", "支付交易不存在"));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-ADA"));
		verify(adapayChannelSdk, never()).query(anyString(), anyString());
	}

	@Test
	void paymentIdNotExistsOnCloseIsTreatedAsClosed() throws Exception {
		stubTrade("PAY-1");
		when(adapayChannelSdk.close(any(), eq("38")))
				.thenReturn(adapayError("payment_id_not_exists", "对应支付记录不存在"));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-ADA"));
	}

	@Test
	void pendingQueryAfterFailedCloseStaysUnpaid() throws Exception {
		stubTrade("PAY-1");
		when(adapayChannelSdk.close(any(), eq("38")))
				.thenReturn(adapayError("channel_close_fail", "通道关单失败"));
		when(adapayChannelSdk.query("PAY-1", "38")).thenReturn(adapayStatus("pending"));

		assertEquals(CloseOutcome.STILL_UNPAID, client.closeOrQuery(38L, "T-ADA"));
	}

	@Test
	void paidQueryAfterFailedCloseIsAlreadyPaid() throws Exception {
		stubTrade("PAY-1");
		when(adapayChannelSdk.close(any(), eq("38")))
				.thenReturn(adapayError("payment_order_is_succeeded", "交易已成功，不允许关单"));
		when(adapayChannelSdk.query("PAY-1", "38")).thenReturn(adapayStatus("succeeded"));

		assertEquals(CloseOutcome.ALREADY_PAID, client.closeOrQuery(38L, "T-ADA"));
	}

	@Test
	void closeSucceededIsTreatedAsClosed() throws Exception {
		stubTrade("PAY-1");
		when(adapayChannelSdk.close(any(), eq("38"))).thenReturn(adapayStatus("succeeded"));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-ADA"));
	}

	@Test
	void missingPaymentIdQueriesByOrderNoAndContinuesWhenTradeMissing() throws Exception {
		stubTrade("");
		when(adapayChannelSdk.queryList(any(), eq("38"))).thenReturn(adapayList());

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-ADA"));
		verify(adapayChannelSdk, never()).close(any(), anyString());
	}

	@Test
	void missingPaymentIdQueriesByOrderNoAndBlocksWhenPending() throws Exception {
		stubTrade("");
		when(adapayChannelSdk.queryList(any(), eq("38")))
				.thenReturn(adapayList(adapayPayment("PAY-9", "pending")));

		assertEquals(CloseOutcome.STILL_UNPAID, client.closeOrQuery(38L, "T-ADA"));
	}

	private void stubTrade(String paymentId) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("transaction_id", paymentId);
		when(tradePort.getByTradeId("T-ADA", 38L)).thenReturn(Optional.of(row));
	}

	private static Map<String, Object> adapayError(String code, String msg) {
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("error_code", code);
		root.put("error_msg", msg);
		root.put("status", "failed");
		return root;
	}

	private static Map<String, Object> adapayStatus(String status) {
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("status", status);
		return root;
	}

	private static Map<String, Object> adapayPayment(String id, String status) {
		Map<String, Object> payment = new LinkedHashMap<>();
		payment.put("id", id);
		payment.put("order_no", "T-ADA");
		payment.put("status", status);
		return payment;
	}

	@SafeVarargs
	private static Map<String, Object> adapayList(Map<String, Object>... payments) {
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("payments", List.of(payments));
		root.put("status", "succeeded");
		return root;
	}
}
