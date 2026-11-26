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

package cn.shopex.ecshopx.members.service;

import cn.shopex.ecshopx.common.goods.PresaleSubscribeGoodsPort;
import cn.shopex.ecshopx.common.port.members.PresaleStartNoticeWxaSubscribeSendPort;
import cn.shopex.ecshopx.members.domain.SubscribeNotice;
import cn.shopex.ecshopx.members.service.wxapp.PresaleStartNoticeSubscribeRedisKeys;
import cn.shopex.ecshopx.wechat.repository.WeappAuthorizerAppidRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 预售开售订阅消息扇出（ECX-11314，模板库 16235）。 */
@Service
public class PresaleStartNoticeWxaTemplateOrchestrator {

	private static final Logger log = LoggerFactory.getLogger(PresaleStartNoticeWxaTemplateOrchestrator.class);

	static final String SCENE = "presaleStartNotice";
	private static final String TEMPLATE_YYKWEISHOP = "yykweishop";
	/** 任务备注原文：开售温馨提示：您预约的商品即将发售～～ */
	static final String NOTICE_TEXT = "您预约的商品即将发售～～";

	private final PresaleStartNoticeMatchService matchService;
	private final PresaleSubscribeGoodsPort presaleSubscribeGoodsPort;
	private final PresaleStartNoticeWxaSubscribeSendPort sendPort;
	private final WeappAuthorizerAppidRepository weappAuthorizerAppidRepository;
	private final StringRedisTemplate sharedStringRedisTemplate;
	private final ObjectMapper objectMapper;

	public PresaleStartNoticeWxaTemplateOrchestrator(
			PresaleStartNoticeMatchService matchService,
			PresaleSubscribeGoodsPort presaleSubscribeGoodsPort,
			PresaleStartNoticeWxaSubscribeSendPort sendPort,
			WeappAuthorizerAppidRepository weappAuthorizerAppidRepository,
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate sharedStringRedisTemplate,
			ObjectMapper objectMapper) {
		this.matchService = matchService;
		this.presaleSubscribeGoodsPort = presaleSubscribeGoodsPort;
		this.sendPort = sendPort;
		this.weappAuthorizerAppidRepository = weappAuthorizerAppidRepository;
		this.sharedStringRedisTemplate = sharedStringRedisTemplate;
		this.objectMapper = objectMapper;
	}

	public void dispatchIfApplicable(long companyId, long goodsId) {
		try {
			if (companyId <= 0L || goodsId <= 0L) {
				return;
			}
			List<SubscribeNotice> pending = matchService.listPending(companyId, goodsId, "wechat");
			if (pending.isEmpty()) {
				return;
			}
			String fallbackAppid =
					weappAuthorizerAppidRepository.findAuthorizerAppid(companyId, TEMPLATE_YYKWEISHOP).orElse("");
			String goodsName = presaleSubscribeGoodsPort.resolveGoodsName(companyId, goodsId, "zh-CN");
			String displayName = truncateByCodePoints(goodsName, 20);
			Map<String, Object> dataFields = new LinkedHashMap<>();
			dataFields.put("item_name", displayName);
			dataFields.put("notice", NOTICE_TEXT);

			for (SubscribeNotice row : pending) {
				if (!PresaleStartNoticeMatchService.hasOpenId(row)) {
					continue;
				}
				String redisKey =
						PresaleStartNoticeSubscribeRedisKeys.hashKey("wechat", companyId, goodsId);
				String appid = resolveAppid(redisKey, row.getUserId(), fallbackAppid);
				if (!StringUtils.hasText(appid)) {
					continue;
				}
				Map<String, Object> send = new LinkedHashMap<>();
				send.put("scenes_name", SCENE);
				send.put("company_id", companyId);
				send.put("appid", appid);
				send.put("openid", row.getOpenId().trim());
				send.put("data", dataFields);
				send.put("page_query_str", "goods_id=" + goodsId);
				sendPort.send(send, true);
			}
			matchService.markSuccess(companyId, goodsId);
		} catch (RuntimeException e) {
			log.debug("presaleStartNotice wxa send skipped: {}", e.toString());
		}
	}

	private String resolveAppid(String redisKey, Long userId, String fallbackAppid) {
		if (userId != null) {
			Object hv = sharedStringRedisTemplate.opsForHash().get(redisKey, String.valueOf(userId));
			if (hv != null) {
				String raw = hv instanceof String s ? s : String.valueOf(hv);
				try {
					JsonNode node = objectMapper.readTree(raw);
					String fromRedis = node.path("wxa_appid").asText("");
					if (StringUtils.hasText(fromRedis)) {
						return fromRedis.trim();
					}
				} catch (Exception ignored) {
					// fall through
				}
			}
		}
		return fallbackAppid == null ? "" : fallbackAppid.trim();
	}

	private static String truncateByCodePoints(String s, int maxCodePoints) {
		if (s == null || s.isEmpty() || maxCodePoints <= 0) {
			return s == null ? "" : s;
		}
		int count = 0;
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < s.length(); ) {
			int cp = s.codePointAt(i);
			if (count >= maxCodePoints) {
				break;
			}
			sb.appendCodePoint(cp);
			count++;
			i += Character.charCount(cp);
		}
		return sb.toString();
	}
}
