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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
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
	private final AdapayChannelSdk adapayChannelSdk;

	@Value("${ecshopx.adapay.prod-mode:true}")
	private boolean prodMode;

	@Autowired
	public AdapayChannelCloseClient(
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate,
			ObjectMapper objectMapper,
			ObjectProvider<TradeByIdReadPort> tradeByIdReadPort) {
		this(companysRedisTemplate, objectMapper, tradeByIdReadPort, new DefaultAdapayChannelSdk());
	}

	AdapayChannelCloseClient(
			StringRedisTemplate companysRedisTemplate,
			ObjectMapper objectMapper,
			ObjectProvider<TradeByIdReadPort> tradeByIdReadPort,
			AdapayChannelSdk adapayChannelSdk) {
		this.companysRedisTemplate = companysRedisTemplate;
		this.objectMapper = objectMapper;
		this.tradeByIdReadPort = tradeByIdReadPort;
		this.adapayChannelSdk = adapayChannelSdk;
	}

	public CloseOutcome closeOrQuery(long companyId, String tradeId) {
		if (!StringUtils.hasText(tradeId)) {
			return CloseOutcome.STILL_UNPAID;
		}
		String normalizedTradeId = tradeId.trim();
		String paymentId = resolvePaymentId(companyId, normalizedTradeId);
		Map<String, Object> cfg = loadAdapaySetting(companyId);
		if (cfg.isEmpty()) {
			return CloseOutcome.STILL_UNPAID;
		}
		String merKey = String.valueOf(companyId);
		synchronized (ADAPAY_MUTEX) {
			try {
				adapayChannelSdk.configure(cfg, merKey, prodMode);
				if (!StringUtils.hasText(paymentId)) {
					return closeOrQueryByOrderNo(cfg, merKey, normalizedTradeId);
				}
				return closeThenQuery(paymentId, merKey);
			} catch (Exception ignored) {
				return CloseOutcome.STILL_UNPAID;
			}
		}
	}

	private CloseOutcome closeOrQueryByOrderNo(Map<String, Object> cfg, String merKey, String tradeId)
			throws Exception {
		String appId = str(cfg.get("app_id"));
		if (!StringUtils.hasText(appId)) {
			return CloseOutcome.STILL_UNPAID;
		}
		Map<String, Object> queryParams = new LinkedHashMap<>();
		queryParams.put("app_id", appId);
		queryParams.put("order_no", tradeId);
		Map<String, Object> listRoot = adapayChannelSdk.queryList(queryParams, merKey);
		Map<String, Object> payment = firstPayment(listRoot, tradeId);
		if (payment.isEmpty()) {
			if (isAdapayTradeGone(listRoot)) {
				return CloseOutcome.CLOSED;
			}
			if (hasAdapayError(listRoot)) {
				return CloseOutcome.STILL_UNPAID;
			}
			return CloseOutcome.CLOSED;
		}
		if (isAdapayPaid(payment)) {
			return CloseOutcome.ALREADY_PAID;
		}
		if (isAdapayTradeGone(payment) || isAdapayFailed(payment)) {
			return CloseOutcome.CLOSED;
		}
		String foundId = firstNonBlank(str(payment.get("id")), str(payment.get("payment_id")));
		if (!StringUtils.hasText(foundId)) {
			return CloseOutcome.STILL_UNPAID;
		}
		return closeThenQuery(foundId, merKey);
	}

	private CloseOutcome closeThenQuery(String paymentId, String merKey) throws Exception {
		Map<String, Object> closeParams = new LinkedHashMap<>();
		closeParams.put("payment_id", paymentId);
		Map<String, Object> closeRoot = adapayChannelSdk.close(closeParams, merKey);
		if (isAdapayCloseSucceeded(closeRoot)) {
			return CloseOutcome.CLOSED;
		}
		if (isAdapayTradeGone(closeRoot)) {
			return CloseOutcome.CLOSED;
		}
		return queryCloseOutcome(paymentId, merKey);
	}

	private CloseOutcome queryCloseOutcome(String paymentId, String merKey) throws Exception {
		Map<String, Object> queryRoot = adapayChannelSdk.query(paymentId, merKey);
		if (isAdapayPaid(queryRoot)) {
			return CloseOutcome.ALREADY_PAID;
		}
		if (isAdapayTradeGone(queryRoot) || isAdapayFailed(queryRoot)) {
			return CloseOutcome.CLOSED;
		}
		if (isAdapayPending(queryRoot)) {
			return CloseOutcome.STILL_UNPAID;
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

	private static boolean isAdapayPaid(Map<String, Object> root) {
		return "succeeded".equals(adapayStatus(root));
	}

	private static boolean isAdapayPending(Map<String, Object> root) {
		return "pending".equals(adapayStatus(root));
	}

	private static boolean isAdapayFailed(Map<String, Object> root) {
		return "failed".equals(adapayStatus(root)) && !hasAdapayError(root);
	}

	private static boolean isAdapayCloseSucceeded(Map<String, Object> root) {
		if (root == null || hasAdapayError(root) || isAdapayTradeGone(root)) {
			return false;
		}
		String status = adapayStatus(root);
		return "succeeded".equals(status) || "success".equals(status);
	}

	private static boolean isAdapayTradeGone(Map<String, Object> root) {
		String code = adapayField(root, "error_code");
		if ("payment_id_not_exists".equals(code)
				|| "payment_order_not_exist".equals(code)
				|| "payment_order_is_not_created".equals(code)
				|| "payment_order_is_failed".equals(code)
				|| "order_id_not_exists".equals(code)) {
			return true;
		}
		String msg = adapayField(root, "error_msg");
		return msg.contains("不存在") || msg.contains("未创建成功") || msg.contains("交易已失败");
	}

	private static boolean hasAdapayError(Map<String, Object> root) {
		return StringUtils.hasText(adapayField(root, "error_code"))
				|| StringUtils.hasText(adapayField(root, "error_msg"));
	}

	private static String adapayStatus(Map<String, Object> root) {
		return adapayField(root, "status").toLowerCase(Locale.ROOT);
	}

	private static String adapayField(Map<String, Object> root, String key) {
		if (root == null) {
			return "";
		}
		String top = str(root.get(key));
		if (StringUtils.hasText(top)) {
			return top;
		}
		return str(adapayData(root).get(key));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> firstPayment(Map<String, Object> root, String tradeId) {
		Object payments = root == null ? null : root.get("payments");
		if (payments == null) {
			payments = adapayData(root).get("payments");
		}
		if (!(payments instanceof List<?> list) || list.isEmpty()) {
			return Map.of();
		}
		for (Object item : list) {
			if (item instanceof Map<?, ?> map) {
				Map<String, Object> payment = (Map<String, Object>) map;
				String orderNo = str(payment.get("order_no"));
				if (!StringUtils.hasText(orderNo) || tradeId.equals(orderNo)) {
					return payment;
				}
			}
		}
		return Map.of();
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