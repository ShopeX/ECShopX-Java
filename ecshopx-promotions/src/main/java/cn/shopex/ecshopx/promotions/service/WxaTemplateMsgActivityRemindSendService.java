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

package cn.shopex.ecshopx.promotions.service;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.promotions.port.WxopenTemplateSendDispatchPublisher;
import cn.shopex.ecshopx.promotions.domain.WxaNoticeTemplate;
import cn.shopex.ecshopx.promotions.mapper.WxaNoticeTemplateMapper;
import cn.shopex.ecshopx.promotions.service.wxatemplate.WxaTemplateSceneDefinitions;
import cn.shopex.ecshopx.promotions.service.wxatemplate.WxaTemplateSceneDefinitions.WxaTemplateSceneDefinition;
import cn.shopex.ecshopx.wechat.domain.Weapp;
import cn.shopex.ecshopx.wechat.mapper.WeappMapper;
import cn.shopex.ecshopx.wechat.wxjava.WxJavaMaRuntime;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class WxaTemplateMsgActivityRemindSendService {

	private static final Logger log = LoggerFactory.getLogger(WxaTemplateMsgActivityRemindSendService.class);

	private static final String PAGE_REGISTRATION_ACTIVITY_DETAIL = "marketing/pages/member/activity-detail";

	private static final String PAGE_AFTERSALES_DETAIL = "order/pages/aftersales/detail";

	private static final String PAGE_MEMBER_SIGNIN = "subpages/member/sign-in/index";

	/** 商品详情（订阅消息 / 商品码导出与 vshop 子包路径一致，ECX-11314 开售通知）。 */
	private static final String PAGE_ITEM_ESPIER_DETAIL = "subpages/item/espier-detail";

	/** 订单详情（vshop subpages/trade/detail，query order_id，ECX-11691 预售尾款通知）。 */
	private static final String PAGE_TRADE_DETAIL = "subpages/trade/detail";

	private final WxaNoticeTemplateMapper wxaNoticeTemplateMapper;
	private final WeappMapper weappMapper;
	private final WxJavaMaRuntime wxJavaMaRuntime;
	private final ObjectMapper objectMapper;
	private final WxopenTemplateSendDispatchPublisher wxopenTemplateSendDispatchPublisher;

	public WxaTemplateMsgActivityRemindSendService(
			WxaNoticeTemplateMapper wxaNoticeTemplateMapper,
			WeappMapper weappMapper,
			WxJavaMaRuntime wxJavaMaRuntime,
			ObjectMapper objectMapper,
			WxopenTemplateSendDispatchPublisher wxopenTemplateSendDispatchPublisher) {
		this.wxaNoticeTemplateMapper = wxaNoticeTemplateMapper;
		this.weappMapper = weappMapper;
		this.wxJavaMaRuntime = wxJavaMaRuntime;
		this.objectMapper = objectMapper;
		this.wxopenTemplateSendDispatchPublisher = wxopenTemplateSendDispatchPublisher;
	}

	/**
	 * Sends a subscribe message when template metadata allows immediate delivery.
	 *
	 * @return {@code true} when finished without throwing (including validation skips and downstream failures),
	 *         mirroring tolerant behaviour of the legacy notifier.
	 */
	/** 预售开售通知专用：返回是否成功送达微信（errcode=0）。 */
	public boolean sendPresaleStartNotice(Map<String, Object> wxopenTemplatePayload, boolean forceFire) {
		return deliverSubscribeMessage(wxopenTemplatePayload, forceFire, true);
	}

	public boolean send(Map<String, Object> wxopenTemplatePayload, boolean forceFire) {
		deliverSubscribeMessage(wxopenTemplatePayload, forceFire, false);
		return true;
	}

	/**
	 * @param auditPresaleStartNotice 为 true 时写 {@code [presaleStartNotice]} WARN，并按送达结果返回 boolean
	 */
	private boolean deliverSubscribeMessage(
			Map<String, Object> wxopenTemplatePayload, boolean forceFire, boolean auditPresaleStartNotice) {
		try {
			if (!validateRequired(wxopenTemplatePayload)) {
				if (auditPresaleStartNotice) {
					logPresaleStartNoticeSkip(wxopenTemplatePayload, "invalid_payload");
				}
				return false;
			}
			long companyId = extractLong(wxopenTemplatePayload.get("company_id"));
			String scenesName = String.valueOf(wxopenTemplatePayload.get("scenes_name")).trim();
			String authorizerAppid = String.valueOf(wxopenTemplatePayload.get("appid")).trim();
			String openid = String.valueOf(wxopenTemplatePayload.get("openid")).trim();

			Weapp weapp = weappMapper.selectOne(new LambdaQueryWrapper<Weapp>()
					.eq(Weapp::getCompanyId, companyId)
					.eq(Weapp::getAuthorizerAppid, authorizerAppid)
					.last("LIMIT 1"));
			if (weapp == null || !StringUtils.hasText(weapp.getTemplateName())) {
				if (auditPresaleStartNotice) {
					logPresaleStartNoticeSkip(wxopenTemplatePayload, "weapp_or_template_name_missing");
				}
				return auditPresaleStartNotice ? false : true;
			}
			String templateName = weapp.getTemplateName().trim();

			WxaNoticeTemplate notice =
					wxaNoticeTemplateMapper.selectOne(new LambdaQueryWrapper<WxaNoticeTemplate>()
							.eq(WxaNoticeTemplate::getCompanyId, companyId)
							.eq(WxaNoticeTemplate::getScenesName, scenesName)
							.eq(WxaNoticeTemplate::getTemplateName, templateName)
							.last("LIMIT 1"));
			if (notice == null
					|| !Boolean.TRUE.equals(notice.getIsOpen())
					|| !StringUtils.hasText(notice.getTemplateId())) {
				if (auditPresaleStartNotice) {
					logPresaleStartNoticeSkip(wxopenTemplatePayload, "notice_template_unavailable");
				}
				return auditPresaleStartNotice ? false : true;
			}

			int delayMinutes = delayMinutesFromSendTimeDesc(notice.getSendTimeDesc());
			if (!forceFire && delayMinutes > 0) {
				Map<String, Object> biz = new LinkedHashMap<>(wxopenTemplatePayload);
				wxopenTemplateSendDispatchPublisher.publish(biz, true, Duration.ofMinutes(delayMinutes));
				return auditPresaleStartNotice ? false : true;
			}

			if (!checkSendAllowed(wxopenTemplatePayload, scenesName)) {
				if (auditPresaleStartNotice) {
					logPresaleStartNoticeSkip(wxopenTemplatePayload, "send_not_allowed");
				}
				return auditPresaleStartNotice ? false : true;
			}

			List<Map<String, String>> contentRows = resolveContentRows(notice, scenesName);
			if (contentRows.isEmpty()) {
				if (auditPresaleStartNotice) {
					logPresaleStartNoticeSkip(wxopenTemplatePayload, "content_rows_empty");
				}
				return auditPresaleStartNotice ? false : true;
			}

			@SuppressWarnings("unchecked")
			Map<String, Object> dataRoot =
					(Map<String, Object>) wxopenTemplatePayload.get("data");
			if ("presaleStartNotice".equals(scenesName) && dataRoot != null) {
				normalizePresaleStartNoticeData(dataRoot);
			}
			Map<String, Map<String, String>> subscribeData = buildSubscribeData(contentRows, dataRoot);

			String pageBase = resolvePagePath(scenesName);
			String page = pageBase;
			Object pageQueryStr = wxopenTemplatePayload.get("page_query_str");
			if (pageQueryStr != null && StringUtils.hasText(String.valueOf(pageQueryStr))) {
				page = pageBase + "?" + String.valueOf(pageQueryStr).trim();
			}

			boolean delivered =
					postSubscribeSend(
							authorizerAppid,
							openid,
							notice.getTemplateId().trim(),
							page,
							subscribeData,
							auditPresaleStartNotice);
			return auditPresaleStartNotice ? delivered : true;
		} catch (RuntimeException e) {
			if (auditPresaleStartNotice) {
				log.warn(
						"[presaleStartNotice] send failed companyId={} goodsId={} openidPrefix={} error={}",
						wxopenTemplatePayload.get("company_id"),
						goodsIdFromPageQuery(wxopenTemplatePayload.get("page_query_str")),
						openIdPrefix(stringVal(wxopenTemplatePayload.get("openid"))),
						e.toString());
				return false;
			}
			log.debug("wxa activity remind subscribe send skipped: {}", e.toString());
			return true;
		}
	}

	private static void logPresaleStartNoticeSkip(Map<String, Object> payload, String reason) {
		log.warn(
				"[presaleStartNotice] send skipped reason={} companyId={} goodsId={} openidPrefix={}",
				reason,
				payload.get("company_id"),
				goodsIdFromPageQuery(payload.get("page_query_str")),
				openIdPrefix(stringVal(payload.get("openid"))));
	}

	private static String goodsIdFromPageQuery(Object pageQueryStr) {
		if (pageQueryStr == null) {
			return "";
		}
		String raw = String.valueOf(pageQueryStr).trim();
		if (raw.startsWith("goods_id=")) {
			return raw.substring("goods_id=".length());
		}
		return raw;
	}

	private static String openIdPrefix(String openid) {
		if (!StringUtils.hasText(openid)) {
			return "";
		}
		String trimmed = openid.trim();
		return trimmed.length() <= 8 ? trimmed : trimmed.substring(0, 8);
	}

	private static boolean validateRequired(Map<String, Object> payload) {
		if (!StringUtils.hasText(stringVal(payload.get("company_id")))) {
			return false;
		}
		if (!StringUtils.hasText(stringVal(payload.get("scenes_name")))) {
			return false;
		}
		if (!StringUtils.hasText(stringVal(payload.get("appid")))) {
			return false;
		}
		if (!StringUtils.hasText(stringVal(payload.get("openid")))) {
			return false;
		}
		Object data = payload.get("data");
		if (!(data instanceof Map<?, ?> m) || m.isEmpty()) {
			return false;
		}
		return true;
	}

	private static boolean checkSendAllowed(Map<String, Object> payload, String scenesName) {
		if (!"payOrdersRemind".equals(scenesName)) {
			return true;
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> data = (Map<String, Object>) payload.get("data");
		return data != null && StringUtils.hasText(stringVal(data.get("order_id")));
	}

	private List<Map<String, String>> resolveContentRows(WxaNoticeTemplate notice, String scenesName) {
		// 16235 固定 time6/thing4/thing3；库内旧 content（thing1/thing2）会导致 47003
		if ("presaleStartNotice".equals(scenesName)) {
			return contentRowsFromSceneDefinition(scenesName);
		}
		if ("presaleTailPayNotice".equals(scenesName)) {
			return contentRowsFromSceneDefinition(scenesName);
		}
		List<Map<String, String>> parsed = parseContentRows(notice.getContent());
		if (!parsed.isEmpty() && rowLooksModern(parsed)) {
			return parsed;
		}
		Optional<WxaTemplateSceneDefinition> def = WxaTemplateSceneDefinitions.findByScenesName(scenesName);
		if (def.isEmpty()) {
			return List.of();
		}
		List<Map<String, String>> fallback = new ArrayList<>();
		for (Map<String, String> row : def.get().getValueAsMaps()) {
			fallback.add(Map.copyOf(row));
		}
		return fallback;
	}

	private static List<Map<String, String>> contentRowsFromSceneDefinition(String scenesName) {
		Optional<WxaTemplateSceneDefinition> def = WxaTemplateSceneDefinitions.findByScenesName(scenesName);
		if (def.isEmpty()) {
			return List.of();
		}
		List<Map<String, String>> out = new ArrayList<>();
		for (Map<String, String> row : def.get().getValueAsMaps()) {
			out.add(Map.copyOf(row));
		}
		return out;
	}

	/** 补齐发模板所需 data 键；商品名为空时 thing 类关键词不能传空串。 */
	private static void normalizePresaleStartNoticeData(Map<String, Object> data) {
		String item = stringVal(data.get("item_name"));
		if (!StringUtils.hasText(item)) {
			item = coalesceNonBlank(data, "goods_name", "title", "name");
			if (StringUtils.hasText(item)) {
				data.put("item_name", item);
			}
		}
		if (!StringUtils.hasText(stringVal(data.get("item_name")))) {
			data.put("item_name", "预售商品");
		}
		if (!StringUtils.hasText(stringVal(data.get("notice")))) {
			data.put("notice", "您预约的商品即将发售");
		}
		String saleStart = stringVal(data.get("sale_start_time"));
		if (!StringUtils.hasText(saleStart)) {
			saleStart = coalesceNonBlank(data, "date", "activity_start_time");
			if (StringUtils.hasText(saleStart)) {
				data.put("sale_start_time", saleStart);
			}
		}
	}

	private static String coalesceNonBlank(Map<String, Object> data, String... keys) {
		for (String key : keys) {
			String v = stringVal(data.get(key));
			if (StringUtils.hasText(v)) {
				return v;
			}
		}
		return "";
	}

	private static boolean rowLooksModern(List<Map<String, String>> rows) {
		for (Map<String, String> row : rows) {
			if (row.containsKey("keyword")) {
				return true;
			}
		}
		return false;
	}

	private List<Map<String, String>> parseContentRows(String raw) {
		try {
			if (raw == null || raw.isBlank()) {
				return List.of();
			}
			JsonNode node = objectMapper.readTree(raw);
			if (!node.isArray()) {
				return List.of();
			}
			return objectMapper.convertValue(node, new TypeReference<List<Map<String, String>>>() {});
		} catch (Exception e) {
			return List.of();
		}
	}

	private Map<String, Map<String, String>> buildSubscribeData(
			List<Map<String, String>> contentRows, Map<String, Object> dataValues) {
		Map<String, Map<String, String>> out = new LinkedHashMap<>();
		for (Map<String, String> row : contentRows) {
			String keyword = row.get("keyword");
			if (!StringUtils.hasText(keyword)) {
				continue;
			}
			String column = row.get("column");
			String resolved = resolveCellValue(row, column, dataValues);
			String formatted = formatKeywordValue(keyword, resolved);
			out.put(keyword.trim(), Map.of("value", formatted));
		}
		return out;
	}

	private static String resolveCellValue(
			Map<String, String> row, String column, Map<String, Object> dataValues) {
		String preset = row.get("value");
		if (StringUtils.hasText(preset)) {
			if (StringUtils.hasText(column) && dataValues != null && dataValues.containsKey(column)) {
				String cell = stringVal(dataValues.get(column));
				return preset.replace("{" + column + "}", cell);
			}
			return preset;
		}
		if (dataValues != null && StringUtils.hasText(column)) {
			return stringVal(dataValues.get(column));
		}
		return "";
	}

	private static String formatKeywordValue(String keyword, String value) {
		String v = value == null ? "" : value;
		if (keyword != null && keyword.startsWith("thing")) {
			return truncateThing(v);
		}
		return v;
	}

	private static String truncateThing(String value) {
		if (codePointLength(value) <= 20) {
			return value;
		}
		return substringByCodePoints(value, 17) + "...";
	}

	private static int codePointLength(String s) {
		int n = 0;
		for (int i = 0; i < s.length(); ) {
			int cp = s.codePointAt(i);
			n++;
			i += Character.charCount(cp);
		}
		return n;
	}

	private static String substringByCodePoints(String s, int maxCp) {
		StringBuilder sb = new StringBuilder();
		int seen = 0;
		for (int i = 0; i < s.length(); ) {
			if (seen >= maxCp) {
				break;
			}
			int cp = s.codePointAt(i);
			sb.appendCodePoint(cp);
			seen++;
			i += Character.charCount(cp);
		}
		return sb.toString();
	}

		private static String resolvePagePath(String scenesName) {
			return switch (scenesName) {
				case "registrationActivityNotice" -> PAGE_REGISTRATION_ACTIVITY_DETAIL;
				case "aftersalesSuccess" -> PAGE_AFTERSALES_DETAIL;
				case "member_signin_reminder" -> PAGE_MEMBER_SIGNIN;
				case "presaleStartNotice" -> PAGE_ITEM_ESPIER_DETAIL;
				case "presaleTailPayNotice" -> PAGE_TRADE_DETAIL;
				default -> "pages/index";
			};
		}

	private int delayMinutesFromSendTimeDesc(String raw) {
		try {
			if (raw == null || raw.isBlank()) {
				return 0;
			}
			JsonNode node = objectMapper.readTree(raw);
			JsonNode valueNode = node.get("value");
			if (valueNode == null || valueNode.isNull()) {
				return 0;
			}
			if (valueNode.isNumber()) {
				return Math.max(0, valueNode.intValue());
			}
			if (valueNode.isTextual()) {
				return Integer.parseInt(valueNode.asText().trim());
			}
		} catch (Exception ignored) {
			return 0;
		}
		return 0;
	}

	/**
	 * @return {@code true} 当微信返回 errcode=0
	 */
	private boolean postSubscribeSend(
			String authorizerAppid,
			String touser,
			String priTemplateId,
			String page,
			Map<String, Map<String, String>> data,
			boolean auditPresaleStartNotice) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("touser", touser);
		body.put("template_id", priTemplateId);
		body.put("page", page);
		body.put("data", data);
		String json;
		try {
			json = objectMapper.writeValueAsString(body);
		} catch (Exception e) {
			ResourceException rex = new ResourceException("subscribe send body serialize failed");
			rex.initCause(e);
			throw rex;
		}
		try {
			String raw =
					wxJavaMaRuntime
							.ma(authorizerAppid)
							.post(cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Subscribe.SUBSCRIBE_MSG_SEND_URL, json);
			if (raw == null || raw.isEmpty()) {
				return false;
			}
			JsonNode root = objectMapper.readTree(raw);
			int code = root.path("errcode").asInt(0);
			if (code != 0) {
				String errmsg = root.path("errmsg").asText("");
				if (auditPresaleStartNotice) {
					log.warn(
							"[presaleStartNotice] wxa errcode={} errmsg={} appid={} openidPrefix={}",
							code,
							errmsg,
							authorizerAppid,
							openIdPrefix(touser));
				} else {
					log.debug("wxa subscribe send returned errcode={} errmsg={}", code, errmsg);
				}
				return false;
			}
			return true;
		} catch (Exception e) {
			if (auditPresaleStartNotice) {
				log.warn(
						"[presaleStartNotice] wxa call failed appid={} openidPrefix={} error={}",
						authorizerAppid,
						openIdPrefix(touser),
						e.toString());
			} else {
				log.debug("wxa subscribe send failed: {}", e.toString());
			}
			return false;
		}
	}

	private static long extractLong(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(raw).trim());
	}

	private static String stringVal(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
	}
}
