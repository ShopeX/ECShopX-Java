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

import com.huifu.bspay.sdk.opps.core.request.V2TradePaymentScanpayCloseRequest;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BspayChannelCloseClientTest {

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
}