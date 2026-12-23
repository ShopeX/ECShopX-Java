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

import cn.shopex.ecshopx.common.port.order.TradeByIdReadPort;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huifu.bspay.sdk.opps.client.BasePayClient;
import com.huifu.bspay.sdk.opps.core.BasePay;
import com.huifu.bspay.sdk.opps.core.config.MerConfig;
import com.huifu.bspay.sdk.opps.core.exception.BasePayException;
import com.huifu.bspay.sdk.opps.core.request.V2TradePaymentScanpayCloseRequest;
import com.huifu.bspay.sdk.opps.core.request.V3TradePaymentScanpayQueryRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class BspayChannelCloseClient {

	private static final Object BSPAY_MUTEX = new Object();

	private final StringRedisTemplate companysRedisTemplate;
	private final ObjectMapper objectMapper;
	private final ObjectProvider<TradeByIdReadPort> tradeByIdReadPort;

	@Value("${ecshopx.bspay.prod-mode:true}")
	private boolean bspayProdMode;

	public BspayChannelCloseClient(
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate,
			ObjectMapper objectMapper,
			ObjectProvider<TradeByIdReadPort> tradeByIdReadPort) {
		this.companysRedisTemplate = companysRedisTemplate;
		this.objectMapper = objectMapper;
		this.tradeByIdReadPort = tradeByIdReadPort;
	}

	public CloseOutcome closeOrQuery(long companyId, String tradeId) {
		if (!StringUtils.hasText(tradeId)) {
			return CloseOutcome.STILL_UNPAID;
		}
		Map<String, Object> tradeRow = loadTradeRow(companyId, tradeId.trim());
		String orgReqDate = str(tradeRow.get("bspay_req_date"));
		if (!StringUtils.hasText(orgReqDate)) {
			return CloseOutcome.STILL_UNPAID;
		}
		String transactionId = str(tradeRow.get("transaction_id"));
		Map<String, Object> cfg = loadBsPaySetting(companyId);
		if (cfg.isEmpty()) {
			return CloseOutcome.STILL_UNPAID;
		}
		String sysId = Objects.toString(cfg.get("sys_id"), "").trim();
		String productId = Objects.toString(cfg.get("product_id"), "").trim();
		String rsaMerchPrivate = Objects.toString(cfg.get("rsa_merch_private_key"), "").trim();
		String rsaHuifuPublic = Objects.toString(cfg.get("rsa_huifu_public_key"), "").trim();
		if (!StringUtils.hasText(sysId)
				|| !StringUtils.hasText(productId)
				|| !StringUtils.hasText(rsaMerchPrivate)
				|| !StringUtils.hasText(rsaHuifuPublic)) {
			return CloseOutcome.STILL_UNPAID;
		}
		String merKey = String.valueOf(companyId);
		synchronized (BSPAY_MUTEX) {
			try {
				configureMer(sysId, productId, rsaMerchPrivate, rsaHuifuPublic, merKey);
				Map<String, Object> queryData =
						queryScanpay(sysId, orgReqDate, tradeId.trim(), transactionId, merKey);
				if (isBsPayPaid(queryData)) {
					return CloseOutcome.ALREADY_PAID;
				}
				if (closeScanpay(sysId, orgReqDate, tradeId.trim(), transactionId, merKey)) {
					return CloseOutcome.CLOSED;
				}
				Map<String, Object> afterQuery =
						queryScanpay(sysId, orgReqDate, tradeId.trim(), transactionId, merKey);
				if (isBsPayPaid(afterQuery)) {
					return CloseOutcome.ALREADY_PAID;
				}
			} catch (BasePayException | IllegalAccessException | RuntimeException ignored) {
				return CloseOutcome.STILL_UNPAID;
			}
		}
		return CloseOutcome.STILL_UNPAID;
	}

	private Map<String, Object> loadTradeRow(long companyId, String tradeId) {
		TradeByIdReadPort port = tradeByIdReadPort.getIfAvailable();
		if (port == null) {
			return Map.of();
		}
		return port.getByTradeId(tradeId, companyId).orElse(Map.of());
	}

	private void configureMer(
			String sysId, String productId, String rsaMerchPrivate, String rsaHuifuPublic, String merKey) {
		BasePay.prodMode = bspayProdMode ? BasePay.MODE_PROD : BasePay.MODE_TEST;
		BasePay.debug = false;
		MerConfig mc = new MerConfig();
		mc.setSysId(sysId);
		mc.setProcutId(productId);
		mc.setRsaPrivateKey(rsaMerchPrivate);
		mc.setRsaPublicKey(rsaHuifuPublic);
		try {
			BasePay.addMerConfig(mc, merKey);
		} catch (Exception e) {
			throw new IllegalStateException("bspay mer config failed", e);
		}
	}

	private static Map<String, Object> queryScanpay(
			String sysId,
			String orgReqDate,
			String tradeId,
			String transactionId,
			String merKey)
			throws BasePayException, IllegalAccessException {
		V3TradePaymentScanpayQueryRequest req = new V3TradePaymentScanpayQueryRequest();
		req.setHuifuId(sysId);
		req.setOrgReqDate(orgReqDate);
		req.setOrgReqSeqId(tradeId);
		if (StringUtils.hasText(transactionId)) {
			req.setOrgHfSeqId(transactionId.trim());
		}
		Map<String, Object> resp = BasePayClient.request(req, merKey, false);
		return extractDataPayload(resp);
	}

	static V2TradePaymentScanpayCloseRequest buildScanpayCloseRequest(
			String sysId, String orgReqDate, String tradeId, String transactionId) {
		V2TradePaymentScanpayCloseRequest req = new V2TradePaymentScanpayCloseRequest();
		req.setHuifuId(sysId);
		req.setOrgReqDate(orgReqDate);
		req.setReqDate(LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE));
		req.setReqSeqId("cls_" + UUID.randomUUID().toString().replace("-", "").substring(0, 20));
		req.addExtendInfo("org_req_seq_id", tradeId);
		if (StringUtils.hasText(transactionId)) {
			req.addExtendInfo("org_hf_seq_id", transactionId.trim());
		}
		return req;
	}

	private static boolean closeScanpay(
			String sysId, String orgReqDate, String tradeId, String transactionId, String merKey)
			throws BasePayException, IllegalAccessException {
		V2TradePaymentScanpayCloseRequest req =
				buildScanpayCloseRequest(sysId, orgReqDate, tradeId, transactionId);
		Map<String, Object> resp = BasePayClient.request(req, merKey, false);
		Map<String, Object> data = extractDataPayload(resp);
		String respCode = Objects.toString(data.get("resp_code"), "");
		return "00000000".equals(respCode);
	}

	private static boolean isBsPayPaid(Map<String, Object> data) {
		if (data == null || data.isEmpty()) {
			return false;
		}
		return "S".equalsIgnoreCase(Objects.toString(data.get("trans_stat"), "").trim());
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> extractDataPayload(Map<String, Object> resp) {
		if (resp == null) {
			return new LinkedHashMap<>();
		}
		Object layer1 = resp.get("data");
		if (!(layer1 instanceof Map<?, ?> m1)) {
			return new LinkedHashMap<>();
		}
		Object inner = m1.get("data");
		if (inner instanceof Map<?, ?> m2) {
			return (Map<String, Object>) m2;
		}
		return (Map<String, Object>) m1;
	}

	private Map<String, Object> loadBsPaySetting(long companyId) {
		String key = "bspaySetting:" + sha1Hex(String.valueOf(companyId));
		String raw = companysRedisTemplate.opsForValue().get(key);
		if (!StringUtils.hasText(raw)) {
			return Map.of();
		}
		try {
			return objectMapper.readValue(raw, new TypeReference<>() {});
		} catch (Exception e) {
			return Map.of();
		}
	}

	private static String sha1Hex(String companyId) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-1");
			byte[] digest = md.digest(companyId.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-1 not available", e);
		}
	}

	private static String str(Object o) {
		return o == null ? "" : o.toString().trim();
	}
}