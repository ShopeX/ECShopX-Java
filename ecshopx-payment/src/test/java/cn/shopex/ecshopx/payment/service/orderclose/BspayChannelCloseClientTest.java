/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.payment.service.orderclose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.order.TradeByIdReadPort;
import cn.shopex.ecshopx.payment.support.PaymentSettingRedisKeys;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huifu.bspay.sdk.opps.core.request.V2TradePaymentScanpayCloseRequest;
import com.huifu.bspay.sdk.opps.core.request.V3TradePaymentScanpayQueryRequest;
import java.util.LinkedHashMap;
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
class BspayChannelCloseClientTest {

	@Mock private StringRedisTemplate companysRedisTemplate;
	@Mock private ValueOperations<String, String> valueOperations;
	@Mock private ObjectProvider<TradeByIdReadPort> tradeByIdReadPort;
	@Mock private TradeByIdReadPort tradePort;
	@Mock private BspayChannelSdk bspayChannelSdk;

	private BspayChannelCloseClient client;

	@BeforeEach
	void setUp() {
		client =
				new BspayChannelCloseClient(
						companysRedisTemplate, new ObjectMapper(), tradeByIdReadPort, bspayChannelSdk);
	}

	@Test
	void buildScanpayCloseRequest_includesOrgReqSeqIdFromTradeId() {
		V2TradePaymentScanpayCloseRequest req =
				BspayChannelCloseClient.buildScanpayCloseRequest("HF001", "20251201", "TRADE-ABC", null);

		assertEquals("HF001", req.getHuifuId());
		assertEquals("20251201", req.getOrgReqDate());
		Map<String, Object> ext = req.getExtendInfos();
		assertEquals("TRADE-ABC", ext.get("org_req_seq_id"));
		assertFalse(ext.containsKey("org_hf_seq_id"));
	}

	@Test
	void buildScanpayCloseRequest_addsOrgHfSeqIdWhenTransactionIdPresent() {
		V2TradePaymentScanpayCloseRequest req =
				BspayChannelCloseClient.buildScanpayCloseRequest(
						"HF001", "20251201", "TRADE-ABC", " HF-TX-99 ");

		Map<String, Object> ext = req.getExtendInfos();
		assertEquals("TRADE-ABC", ext.get("org_req_seq_id"));
		assertEquals("HF-TX-99", ext.get("org_hf_seq_id"));
	}

	@Test
	void tradeNotExistOnCloseIsTreatedAsClosed() throws Exception {
		stubRuntime();
		when(bspayChannelSdk.request(any(V2TradePaymentScanpayCloseRequest.class), eq("38")))
				.thenReturn(bspayResp("20000004", "交易不存在", ""));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-BS"));
	}

	@Test
	void processingQueryAfterFailedCloseStaysUnpaid() throws Exception {
		stubRuntime();
		when(bspayChannelSdk.request(any(V2TradePaymentScanpayCloseRequest.class), eq("38")))
				.thenReturn(bspayResp("10000018", "关单失败", "F"));
		when(bspayChannelSdk.request(any(V3TradePaymentScanpayQueryRequest.class), eq("38")))
				.thenReturn(bspayResp("00000000", "成功", "P"));

		assertEquals(CloseOutcome.STILL_UNPAID, client.closeOrQuery(38L, "T-BS"));
	}

	@Test
	void paidQueryAfterFailedCloseIsAlreadyPaid() throws Exception {
		stubRuntime();
		when(bspayChannelSdk.request(any(V2TradePaymentScanpayCloseRequest.class), eq("38")))
				.thenReturn(bspayResp("10000016", "原订单已为终态,请发起查询交易获取", ""));
		when(bspayChannelSdk.request(any(V3TradePaymentScanpayQueryRequest.class), eq("38")))
				.thenReturn(bspayResp("00000000", "成功", "S"));

		assertEquals(CloseOutcome.ALREADY_PAID, client.closeOrQuery(38L, "T-BS"));
	}

	@Test
	void queryTradeNotExistAfterFailedCloseIsTreatedAsClosed() throws Exception {
		stubRuntime();
		when(bspayChannelSdk.request(any(V2TradePaymentScanpayCloseRequest.class), eq("38")))
				.thenReturn(bspayResp("10000018", "关单失败", "F"));
		when(bspayChannelSdk.request(any(V3TradePaymentScanpayQueryRequest.class), eq("38")))
				.thenReturn(bspayResp("20000004", "交易不存在", ""));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-BS"));
	}

	@Test
	void closeSucceededIsTreatedAsClosed() throws Exception {
		stubRuntime();
		when(bspayChannelSdk.request(any(V2TradePaymentScanpayCloseRequest.class), eq("38")))
				.thenReturn(bspayResp("00000000", "成功", "S"));

		assertEquals(CloseOutcome.CLOSED, client.closeOrQuery(38L, "T-BS"));
	}

	private void stubRuntime() {
		when(companysRedisTemplate.opsForValue()).thenReturn(valueOperations);
		when(valueOperations.get(PaymentSettingRedisKeys.bspaySettingKey(38L)))
				.thenReturn(
						"{\"sys_id\":\"HF001\",\"product_id\":\"YYZY\",\"rsa_merch_private_key\":\"priv\",\"rsa_huifu_public_key\":\"pub\"}");
		when(tradeByIdReadPort.getIfAvailable()).thenReturn(tradePort);
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("bspay_req_date", "20251201");
		row.put("transaction_id", "HF-TX-1");
		when(tradePort.getByTradeId("T-BS", 38L)).thenReturn(Optional.of(row));
	}

	private static Map<String, Object> bspayResp(String respCode, String respDesc, String transStat) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("resp_code", respCode);
		data.put("resp_desc", respDesc);
		if (transStat != null && !transStat.isEmpty()) {
			data.put("trans_stat", transStat);
		}
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("data", data);
		return root;
	}
}
