package cn.shopex.ecshopx.payment.service.orderclose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.payment.PaymentSubjectDistributorIdPort;
import cn.shopex.ecshopx.payment.integration.alipay.AlipayNotifyOrderSidePort;
import cn.shopex.ecshopx.payment.integration.alipay.AlipayOpenapiClientFactory;
import cn.shopex.ecshopx.payment.service.AlipayOpenapiTradeQueryService;
import cn.shopex.ecshopx.payment.service.dto.AlipayTradeQueryParsedResponse;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradeCloseRequest;
import com.alipay.api.response.AlipayTradeCloseResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AlipayChannelCloseClientTest {

	@Mock private AlipayOpenapiClientFactory alipayOpenapiClientFactory;
	@Mock private AlipayOpenapiTradeQueryService alipayOpenapiTradeQueryService;
	@Mock private PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort;
	@Mock private AlipayNotifyOrderSidePort alipayNotifyOrderSidePort;
	@Mock private AlipayClient alipayClient;

	private AlipayChannelCloseClient client;

	@BeforeEach
	void setUp() {
		client =
				new AlipayChannelCloseClient(
						alipayOpenapiClientFactory,
						alipayOpenapiTradeQueryService,
						paymentSubjectDistributorIdPort,
						alipayNotifyOrderSidePort);
		when(alipayNotifyOrderSidePort.resolveDistributorIdForAlipayRedis(38L, "T-ALI")).thenReturn(129L);
		when(paymentSubjectDistributorIdPort.resolveActualDistributorId(38L, 129L)).thenReturn(129L);
	}

	private void stubMerchantAlipayClient() {
		when(alipayOpenapiClientFactory.alipayClient(38L, 129L)).thenReturn(alipayClient);
	}

	@Test
	void tradeNotExistOnCloseIsTreatedAsClosed() throws Exception {
		stubMerchantAlipayClient();
		AlipayTradeCloseResponse closeResp = new AlipayTradeCloseResponse();
		closeResp.setCode("40004");
		closeResp.setSubCode("ACQ.TRADE_NOT_EXIST");
		closeResp.setSubMsg("交易不存在");
		when(alipayClient.execute(any(AlipayTradeCloseRequest.class))).thenReturn(closeResp);

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-ALI"));
	}

	@Test
	void tradeClosedAfterStatusErrorIsTreatedAsClosed() throws Exception {
		stubMerchantAlipayClient();
		AlipayTradeCloseResponse closeResp = new AlipayTradeCloseResponse();
		closeResp.setCode("40004");
		closeResp.setSubCode("ACQ.TRADE_STATUS_ERROR");
		when(alipayClient.execute(any(AlipayTradeCloseRequest.class))).thenReturn(closeResp);
		when(alipayOpenapiTradeQueryService.queryTrade(38L, 129L, "T-ALI"))
				.thenReturn(new AlipayTradeQueryParsedResponse("10000", "TRADE_CLOSED", "", "", ""));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-ALI"));
	}

	@Test
	void queryTradeNotExistAfterCloseFailureIsTreatedAsClosed() throws Exception {
		stubMerchantAlipayClient();
		AlipayTradeCloseResponse closeResp = new AlipayTradeCloseResponse();
		closeResp.setCode("40004");
		closeResp.setSubCode("ACQ.SYSTEM_ERROR");
		when(alipayClient.execute(any(AlipayTradeCloseRequest.class))).thenReturn(closeResp);
		when(alipayOpenapiTradeQueryService.queryTrade(eq(38L), eq(129L), eq("T-ALI")))
				.thenThrow(new BadRequestException("交易不存在"));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-ALI"));
	}

	@Test
	void waitBuyerPayAfterFailedCloseStaysUnpaid() throws Exception {
		stubMerchantAlipayClient();
		AlipayTradeCloseResponse closeResp = new AlipayTradeCloseResponse();
		closeResp.setCode("40004");
		closeResp.setSubCode("ACQ.SYSTEM_ERROR");
		when(alipayClient.execute(any(AlipayTradeCloseRequest.class))).thenReturn(closeResp);
		when(alipayOpenapiTradeQueryService.queryTrade(anyLong(), anyLong(), eq("T-ALI")))
				.thenReturn(new AlipayTradeQueryParsedResponse("10000", "WAIT_BUYER_PAY", "", "", ""));

		assertEquals(CloseOutcome.STILL_UNPAID, client.closeOrQuery(38L, "T-ALI"));
	}

	@Test
	void invalidMerchantAppIdQueriesOnlyPaymentSettingAndStaysUnpaid() throws Exception {
		stubMerchantAlipayClient();
		AlipayTradeCloseResponse closeResp = new AlipayTradeCloseResponse();
		closeResp.setCode("40002");
		closeResp.setSubCode("isv.invalid-app-id");
		closeResp.setSubMsg("无效的AppID参数");
		when(alipayClient.execute(any(AlipayTradeCloseRequest.class))).thenReturn(closeResp);
		when(alipayOpenapiTradeQueryService.queryTrade(eq(38L), eq(129L), eq("T-ALI")))
				.thenThrow(new BadRequestException("无效的AppID参数"));

		assertEquals(CloseOutcome.STILL_UNPAID, client.closeOrQuery(38L, "T-ALI"));
		verify(alipayOpenapiTradeQueryService).queryTrade(38L, 129L, "T-ALI");
		verify(alipayOpenapiTradeQueryService, never()).queryTrade(38L, 0L, "T-ALI");
	}

	@Test
	void waitBuyerPayOnPaymentSettingQueryDoesNotQueryHq() throws Exception {
		stubMerchantAlipayClient();
		AlipayTradeCloseResponse closeResp = new AlipayTradeCloseResponse();
		closeResp.setCode("40004");
		closeResp.setSubCode("ACQ.SYSTEM_ERROR");
		when(alipayClient.execute(any(AlipayTradeCloseRequest.class))).thenReturn(closeResp);
		when(alipayOpenapiTradeQueryService.queryTrade(eq(38L), eq(129L), eq("T-ALI")))
				.thenReturn(new AlipayTradeQueryParsedResponse("10000", "WAIT_BUYER_PAY", "", "", ""));

		assertEquals(CloseOutcome.STILL_UNPAID, client.closeOrQuery(38L, "T-ALI"));
		verify(alipayOpenapiTradeQueryService, never()).queryTrade(38L, 0L, "T-ALI");
	}

	@Test
	void hqPaymentSettingQueryUsesHqConfigOnly() throws Exception {
		when(paymentSubjectDistributorIdPort.resolveActualDistributorId(38L, 129L)).thenReturn(0L);
		when(alipayOpenapiClientFactory.alipayClient(38L, 0L)).thenReturn(alipayClient);
		AlipayTradeCloseResponse closeResp = new AlipayTradeCloseResponse();
		closeResp.setCode("40004");
		closeResp.setSubCode("ACQ.SYSTEM_ERROR");
		when(alipayClient.execute(any(AlipayTradeCloseRequest.class))).thenReturn(closeResp);
		when(alipayOpenapiTradeQueryService.queryTrade(eq(38L), eq(0L), eq("T-ALI")))
				.thenThrow(new BadRequestException("交易不存在"));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-ALI"));
		verify(alipayOpenapiClientFactory).alipayClient(38L, 0L);
		verify(alipayOpenapiClientFactory, never()).alipayClient(38L, 129L);
		verify(alipayOpenapiTradeQueryService).queryTrade(38L, 0L, "T-ALI");
		verify(alipayOpenapiTradeQueryService, never()).queryTrade(38L, 129L, "T-ALI");
	}
}
