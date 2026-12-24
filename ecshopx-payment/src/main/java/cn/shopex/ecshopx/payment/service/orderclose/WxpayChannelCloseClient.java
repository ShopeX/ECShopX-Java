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

import cn.shopex.ecshopx.common.payment.PaymentSubjectDistributorIdPort;
import cn.shopex.ecshopx.payment.integration.alipay.AlipayNotifyOrderSidePort;
import cn.shopex.ecshopx.payment.support.PaymentConfigJsonSupport;
import cn.shopex.ecshopx.payment.support.PaymentSettingRedisKeys;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

/**
 * 微信关单（对位 {@code pay/closeorder}）与查单回退。
 */
@Component
public class WxpayChannelCloseClient {

	private static final String WX_CLOSE_URL = "https://api.mch.weixin.qq.com/pay/closeorder";
	private static final String WX_ORDER_QUERY_URL = "https://api.mch.weixin.qq.com/pay/orderquery";

	private final StringRedisTemplate companysRedisTemplate;
	private final ObjectMapper objectMapper;
	private final PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort;
	private final AlipayNotifyOrderSidePort alipayNotifyOrderSidePort;
	private final WxpayChannelHttp wxpayChannelHttp;

	@Autowired
	public WxpayChannelCloseClient(
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate,
			ObjectMapper objectMapper,
			PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort,
			AlipayNotifyOrderSidePort alipayNotifyOrderSidePort) {
		this(companysRedisTemplate, objectMapper, paymentSubjectDistributorIdPort, alipayNotifyOrderSidePort,
				WxpayChannelCloseClient::postXml);
	}

	WxpayChannelCloseClient(
			StringRedisTemplate companysRedisTemplate,
			ObjectMapper objectMapper,
			PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort,
			AlipayNotifyOrderSidePort alipayNotifyOrderSidePort,
			WxpayChannelHttp wxpayChannelHttp) {
		this.companysRedisTemplate = companysRedisTemplate;
		this.objectMapper = objectMapper;
		this.paymentSubjectDistributorIdPort = paymentSubjectDistributorIdPort;
		this.alipayNotifyOrderSidePort = alipayNotifyOrderSidePort;
		this.wxpayChannelHttp = wxpayChannelHttp;
	}

	public CloseOutcome closeOrQuery(long companyId, String tradeId) {
		if (!StringUtils.hasText(tradeId)) {
			return CloseOutcome.STILL_UNPAID;
		}
		long distributorIdForSetting = resolveDistributorIdForSetting(companyId, tradeId);
		Map<String, Object> cfg = loadWxCfg(companyId, distributorIdForSetting);
		if (cfg.isEmpty()) {
			return CloseOutcome.STILL_UNPAID;
		}
		boolean servicer = isServicer(cfg);
		String apiKey = str(cfg.get("key"));
		String merchantId = str(cfg.get("merchant_id"));
		if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(merchantId)) {
			return CloseOutcome.STILL_UNPAID;
		}

		TreeMap<String, String> closeParams = baseWxParams(cfg, servicer, tradeId);
		if (closeParams.isEmpty()) {
			return CloseOutcome.STILL_UNPAID;
		}
		closeParams.put("nonce_str", randomNonce());
		closeParams.put("sign", signParams(closeParams, apiKey));
		String closeXml = buildXml(closeParams);

		String closeRespXml = wxpayChannelHttp.postXml(WX_CLOSE_URL, closeXml);
		if (StringUtils.hasText(closeRespXml)) {
			String returnCode = xmlText(closeRespXml, "return_code");
			String resultCode = xmlText(closeRespXml, "result_code");
			if ("SUCCESS".equals(returnCode) && "SUCCESS".equals(resultCode)) {
				return CloseOutcome.CLOSED;
			}
			String errCode = xmlText(closeRespXml, "err_code");
			if (isWxTradeGone(errCode, xmlText(closeRespXml, "err_code_des"))) {
				return CloseOutcome.CLOSED;
			}
			if ("ORDERPAID".equals(errCode)) {
				return queryPaidOutcome(cfg, servicer, apiKey, merchantId, tradeId);
			}
		}
		return queryUnpaidOrPaidOutcome(cfg, servicer, apiKey, merchantId, tradeId);
	}

	private CloseOutcome queryPaidOutcome(
			Map<String, Object> cfg, boolean servicer, String apiKey, String merchantId, String tradeId) {
		return queryCloseOutcome(cfg, servicer, apiKey, merchantId, tradeId);
	}

	private CloseOutcome queryUnpaidOrPaidOutcome(
			Map<String, Object> cfg, boolean servicer, String apiKey, String merchantId, String tradeId) {
		return queryCloseOutcome(cfg, servicer, apiKey, merchantId, tradeId);
	}

	private CloseOutcome queryCloseOutcome(
			Map<String, Object> cfg, boolean servicer, String apiKey, String merchantId, String tradeId) {
		WxQuerySnapshot snapshot = queryTrade(cfg, servicer, apiKey, merchantId, tradeId);
		if ("SUCCESS".equals(snapshot.tradeState)) {
			return CloseOutcome.ALREADY_PAID;
		}
		if (isWxTradeGone(snapshot.errCode, snapshot.errDesc) || isWxTradeGone(snapshot.tradeState, "")) {
			return CloseOutcome.CLOSED;
		}
		return CloseOutcome.STILL_UNPAID;
	}

	private WxQuerySnapshot queryTrade(
			Map<String, Object> cfg, boolean servicer, String apiKey, String merchantId, String tradeId) {
		TreeMap<String, String> q = baseWxParams(cfg, servicer, tradeId);
		if (q.isEmpty()) {
			return WxQuerySnapshot.unknown();
		}
		q.put("nonce_str", randomNonce());
		q.put("sign", signParams(q, apiKey));
		String respXml = wxpayChannelHttp.postXml(WX_ORDER_QUERY_URL, buildXml(q));
		if (!StringUtils.hasText(respXml)) {
			return WxQuerySnapshot.unknown();
		}
		if (!"SUCCESS".equals(xmlText(respXml, "return_code"))) {
			return WxQuerySnapshot.unknown();
		}
		if (!"SUCCESS".equals(xmlText(respXml, "result_code"))) {
			return new WxQuerySnapshot("", xmlText(respXml, "err_code"), xmlText(respXml, "err_code_des"));
		}
		return new WxQuerySnapshot(xmlText(respXml, "trade_state"), "", "");
	}

	private static boolean isWxTradeGone(String codeOrState, String message) {
		String code = codeOrState == null ? "" : codeOrState.trim();
		if ("ORDERNOTEXIST".equals(code) || "ORDERCLOSED".equals(code) || "CLOSED".equals(code) || "REVOKED".equals(code)) {
			return true;
		}
		String msg = message == null ? "" : message;
		return msg.contains("订单不存在") || msg.contains("订单已关闭");
	}

	private record WxQuerySnapshot(String tradeState, String errCode, String errDesc) {
		private static WxQuerySnapshot unknown() {
			return new WxQuerySnapshot("", "", "");
		}
	}

	private TreeMap<String, String> baseWxParams(Map<String, Object> cfg, boolean servicer, String tradeId) {
		String merchantId = str(cfg.get("merchant_id"));
		String appId = str(cfg.get("app_id"));
		TreeMap<String, String> p = new TreeMap<>();
		if (servicer) {
			String servicerAppId = str(cfg.get("servicer_app_id"));
			String servicerMchId = str(cfg.get("servicer_merchant_id"));
			if (!StringUtils.hasText(servicerAppId) || !StringUtils.hasText(servicerMchId)) {
				return p;
			}
			p.put("appid", servicerAppId);
			p.put("mch_id", servicerMchId);
			p.put("sub_mch_id", merchantId);
			if (StringUtils.hasText(appId)) {
				p.put("sub_appid", appId);
			}
		} else {
			if (!StringUtils.hasText(appId)) {
				return p;
			}
			p.put("appid", appId);
			p.put("mch_id", merchantId);
		}
		p.put("out_trade_no", tradeId.trim());
		return p;
	}

	private long resolveDistributorIdForSetting(long companyId, String tradeId) {
		long raw =
				alipayNotifyOrderSidePort.resolveDistributorIdForAlipayRedis(companyId, tradeId.trim());
		return paymentSubjectDistributorIdPort.resolveActualDistributorId(companyId, raw);
	}

	private Map<String, Object> loadWxCfg(long companyId, long distributorIdForSetting) {
		String raw =
				companysRedisTemplate
						.opsForValue()
						.get(PaymentSettingRedisKeys.wxpayRedisKey(companyId, distributorIdForSetting));
		return PaymentConfigJsonSupport.parseObjectMap(objectMapper, raw);
	}

	private static boolean isServicer(Map<String, Object> cfg) {
		Object v = cfg.get("is_servicer");
		return v != null && "true".equalsIgnoreCase(v.toString().trim());
	}

	private static String postXml(String url, String xml) {
		HttpClient client = HttpClient.newHttpClient();
		HttpRequest req =
				HttpRequest.newBuilder()
						.uri(URI.create(url))
						.header("Content-Type", "application/xml")
						.POST(HttpRequest.BodyPublishers.ofString(xml, StandardCharsets.UTF_8))
						.build();
		try {
			HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			return resp.body();
		} catch (Exception e) {
			return "";
		}
	}

	private static String signParams(TreeMap<String, String> sorted, String apiKey) {
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<String, String> e : sorted.entrySet()) {
			if ("sign".equals(e.getKey())) {
				continue;
			}
			if (e.getValue() == null || e.getValue().isEmpty()) {
				continue;
			}
			if (sb.length() > 0) {
				sb.append('&');
			}
			sb.append(e.getKey()).append('=').append(e.getValue());
		}
		sb.append("&key=").append(apiKey);
		return DigestUtils.md5DigestAsHex(sb.toString().getBytes(StandardCharsets.UTF_8)).toUpperCase(Locale.ROOT);
	}

	private static String randomNonce() {
		byte[] b = new byte[16];
		new SecureRandom().nextBytes(b);
		StringBuilder sb = new StringBuilder(32);
		for (byte value : b) {
			sb.append(String.format("%02x", value));
		}
		return sb.toString();
	}

	private static String xmlText(String xml, String tag) {
		String open = "<" + tag + ">";
		String close = "</" + tag + ">";
		int a = xml.indexOf(open);
		int b = xml.indexOf(close);
		if (a < 0 || b < 0 || b <= a) {
			return "";
		}
		String raw = xml.substring(a + open.length(), b).trim();
		if (raw.startsWith("<![CDATA[") && raw.endsWith("]]>")) {
			return raw.substring("<![CDATA[".length(), raw.length() - 3).trim();
		}
		return raw;
	}

	private static String buildXml(TreeMap<String, String> params) {
		StringBuilder sb = new StringBuilder();
		sb.append("<xml>");
		for (Map.Entry<String, String> e : params.entrySet()) {
			sb.append('<').append(e.getKey()).append('>');
			sb.append(escapeXml(e.getValue()));
			sb.append("</").append(e.getKey()).append('>');
		}
		sb.append("</xml>");
		return sb.toString();
	}

	private static String escapeXml(String s) {
		if (s == null) {
			return "";
		}
		return s.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;")
				.replace("'", "&apos;");
	}

	private static String str(Object o) {
		return o == null ? "" : o.toString().trim();
	}
}