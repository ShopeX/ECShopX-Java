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
import com.huifu.adapay.Adapay;
import com.huifu.adapay.core.exception.BaseAdaPayException;
import com.huifu.adapay.model.MerConfig;
import com.huifu.adapay.model.Payment;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class AdapayChannelCloseClient {

	private static final Object ADAPAY_MUTEX = new Object();

	private final StringRedisTemplate companysRedisTemplate;
	private final ObjectMapper objectMapper;
	private final ObjectProvider<TradeByIdReadPort> tradeByIdReadPort;

	@Value("${ecshopx.adapay.prod-mode:true}")
	private boolean prodMode;

	public AdapayChannelCloseClient(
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
		String paymentId = resolvePaymentId(companyId, tradeId.trim());
		if (!StringUtils.hasText(paymentId)) {
			return CloseOutcome.STILL_UNPAID;
		}
		Map<String, Object> cfg = loadAdapaySetting(companyId);
		if (cfg.isEmpty()) {
			return CloseOutcome.STILL_UNPAID;
		}
		String merKey = String.valueOf(companyId);
		synchronized (ADAPAY_MUTEX) {
			try {
				configureMer(cfg, merKey);
				Map<String, Object> queryRoot = Payment.query(paymentId, merKey);
				if (isAdapayPaid(queryRoot)) {
					return CloseOutcome.ALREADY_PAID;
				}
				Map<String, Object> closeParams = new LinkedHashMap<>();
				closeParams.put("payment_id", paymentId);
				Map<String, Object> closeRoot = Payment.close(closeParams, merKey);
				if (isAdapayCloseSucceeded(closeRoot)) {
					return CloseOutcome.CLOSED;
				}
				Map<String, Object> afterQuery = Payment.query(paymentId, merKey);
				if (isAdapayPaid(afterQuery)) {
					return CloseOutcome.ALREADY_PAID;
				}
			} catch (BaseAdaPayException | RuntimeException ignored) {
				return CloseOutcome.STILL_UNPAID;
			}
		}
		return CloseOutcome.STILL_UNPAID;
	}

	private String resolvePaymentId(long companyId, String tradeId) {
		TradeByIdReadPort port = tradeByIdReadPort.getIfAvailable();
		if (port == null) {
			return "";
		}
		return port.getByTradeId(tradeId, companyId)
				.map(row -> str(row.get("transaction_id")))
				.filter(StringUtils::hasText)
				.orElse("");
	}

	private void configureMer(Map<String, Object> cfg, String merKey) throws BaseAdaPayException {
		String liveKey = str(cfg.get("live_api_key"));
		String testKey = str(cfg.get("test_api_key"));
		String rsaPrivate = str(cfg.get("rsa_private_key"));
		if (!StringUtils.hasText(rsaPrivate) || (!StringUtils.hasText(liveKey) && !StringUtils.hasText(testKey))) {
			throw new IllegalStateException("missing adapay config");
		}
		Adapay.prodMode = prodMode;
		MerConfig mc = new MerConfig();
		mc.setApiKey(prodMode ? firstNonBlank(liveKey, testKey) : firstNonBlank(testKey, liveKey));
		mc.setApiMockKey(testKey);
		mc.setRSAPrivateKey(rsaPrivate);
		try {
			Adapay.addMerConfig(mc, merKey);
		} catch (Exception e) {
			throw new IllegalStateException("adapay mer config failed", e);
		}
	}

	private static boolean isAdapayPaid(Map<String, Object> root) {
		Map<String, Object> data = adapayData(root);
		String status = str(data.get("status")).toLowerCase(Locale.ROOT);
		return "succeeded".equals(status);
	}

	private static boolean isAdapayCloseSucceeded(Map<String, Object> root) {
		if (root == null) {
			return false;
		}
		String topStatus = str(root.get("status")).toLowerCase(Locale.ROOT);
		if ("succeeded".equals(topStatus) || "success".equals(topStatus)) {
			return true;
		}
		Map<String, Object> data = adapayData(root);
		String dataStatus = str(data.get("status")).toLowerCase(Locale.ROOT);
		return "succeeded".equals(dataStatus);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> adapayData(Map<String, Object> root) {
		if (root == null) {
			return Map.of();
		}
		Object data = root.get("data");
		if (data instanceof Map<?, ?> map) {
			return (Map<String, Object>) map;
		}
		return Map.of();
	}

	private Map<String, Object> loadAdapaySetting(long companyId) {
		String key = "adaPaySetting:" + sha1Hex(String.valueOf(companyId));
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

	private static String firstNonBlank(String a, String b) {
		if (StringUtils.hasText(a)) {
			return a;
		}
		return b == null ? "" : b;
	}
}