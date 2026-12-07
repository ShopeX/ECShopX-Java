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

import cn.shopex.ecshopx.common.goods.PresaleStartNoticeScheduleReadPort;
import cn.shopex.ecshopx.common.goods.PresaleSubscribeGoodsPort;
import cn.shopex.ecshopx.common.goods.PresaleSubscribeWxaDetailLink;
import cn.shopex.ecshopx.common.port.members.PresaleStartNoticeWxaSubscribeSendPort;
import cn.shopex.ecshopx.members.domain.SubscribeNotice;
import cn.shopex.ecshopx.members.service.wxapp.PresaleStartNoticeSubscribeRedisKeys;
import cn.shopex.ecshopx.wechat.repository.WeappAuthorizerAppidRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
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
	private static final ZoneId SALE_TIME_ZONE = ZoneId.of("Asia/Shanghai");
	private static final DateTimeFormatter SALE_START_TIME_FORMAT =
			DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm").withZone(SALE_TIME_ZONE);

	private final PresaleStartNoticeMatchService matchService;
	private final PresaleStartNoticeScheduleReadPort scheduleReadPort;
	private final PresaleSubscribeGoodsPort presaleSubscribeGoodsPort;
	private final PresaleStartNoticeWxaSubscribeSendPort sendPort;
	private final WeappAuthorizerAppidRepository weappAuthorizerAppidRepository;
	private final StringRedisTemplate sharedStringRedisTemplate;
	private final ObjectMapper objectMapper;

	public PresaleStartNoticeWxaTemplateOrchestrator(
			PresaleStartNoticeMatchService matchService,
			PresaleStartNoticeScheduleReadPort scheduleReadPort,
			PresaleSubscribeGoodsPort presaleSubscribeGoodsPort,
			PresaleStartNoticeWxaSubscribeSendPort sendPort,
			WeappAuthorizerAppidRepository weappAuthorizerAppidRepository,
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate sharedStringRedisTemplate,
			ObjectMapper objectMapper) {
		this.matchService = matchService;
		this.scheduleReadPort = scheduleReadPort;
		this.presaleSubscribeGoodsPort = presaleSubscribeGoodsPort;
		this.sendPort = sendPort;
		this.weappAuthorizerAppidRepository = weappAuthorizerAppidRepository;
		this.sharedStringRedisTemplate = sharedStringRedisTemplate;
		this.objectMapper = objectMapper;
	}

	/**
	 * @param targetEpochSeconds 投递延迟任务时的开售秒（payload {@code target_epoch}），须与当前预售配置一致
	 */
	public void dispatchIfApplicable(long companyId, long goodsId, long targetEpochSeconds) {
		try {
			if (companyId <= 0L || goodsId <= 0L) {
				return;
			}
			if (!isScheduleApplicable(companyId, goodsId, targetEpochSeconds)) {
				return;
			}
			List<SubscribeNotice> pending = matchService.listPending(companyId, goodsId, "wechat");
			if (pending.isEmpty()) {
				log.info(
						"[presaleStartNotice] no pending subscribers companyId={} goodsId={} targetEpoch={}",
						companyId,
						goodsId,
						targetEpochSeconds);
				return;
			}
			log.info(
					"[presaleStartNotice] dispatch start companyId={} goodsId={} targetEpoch={} pending={}",
					companyId,
					goodsId,
					targetEpochSeconds,
					pending.size());
			String fallbackAppid =
					weappAuthorizerAppidRepository.findAuthorizerAppid(companyId, TEMPLATE_YYKWEISHOP).orElse("");
			String goodsName = presaleSubscribeGoodsPort.resolveGoodsName(companyId, goodsId, "zh-CN");
			if (!StringUtils.hasText(goodsName)) {
				goodsName = "预售商品";
			}
			PresaleSubscribeWxaDetailLink detailLink =
					presaleSubscribeGoodsPort.resolveWxaDetailLink(companyId, goodsId);
			if (detailLink == null || detailLink.itemId() <= 0L) {
				log.warn(
						"[presaleStartNotice] skipped reason=no_wxa_detail_link companyId={} goodsId={} targetEpoch={}",
						companyId,
						goodsId,
						targetEpochSeconds);
				return;
			}
			String pageQueryStr = "id=" + detailLink.itemId() + "&dtid=" + detailLink.distributorId();
			String displayName = truncateByCodePoints(goodsName, 20);
			Map<String, Object> dataFields = new LinkedHashMap<>();
			dataFields.put("sale_start_time", formatSaleStartTime(targetEpochSeconds));
			dataFields.put("item_name", displayName);
			dataFields.put("notice", NOTICE_TEXT);

			int skippedNoOpenId = 0;
			int skippedNoAppid = 0;
			int sendInvoked = 0;
			int sendDelivered = 0;
			for (SubscribeNotice row : pending) {
				if (!PresaleStartNoticeMatchService.hasOpenId(row)) {
					skippedNoOpenId++;
					continue;
				}
				String redisKey =
						PresaleStartNoticeSubscribeRedisKeys.hashKey("wechat", companyId, goodsId);
				String appid = resolveAppid(redisKey, row.getUserId(), fallbackAppid);
				if (!StringUtils.hasText(appid)) {
					skippedNoAppid++;
					continue;
				}
				Map<String, Object> send = new LinkedHashMap<>();
				send.put("scenes_name", SCENE);
				send.put("company_id", companyId);
				send.put("appid", appid);
				send.put("openid", row.getOpenId().trim());
				send.put("data", dataFields);
				send.put("page_query_str", pageQueryStr);
				sendInvoked++;
				if (sendPort.send(send, true)) {
					sendDelivered++;
				}
			}
			log.info(
					"[presaleStartNotice] dispatch done companyId={} goodsId={} targetEpoch={} pending={} sendInvoked={} sendDelivered={} skippedNoOpenId={} skippedNoAppid={}",
					companyId,
					goodsId,
					targetEpochSeconds,
					pending.size(),
					sendInvoked,
					sendDelivered,
					skippedNoOpenId,
					skippedNoAppid);
			matchService.markSuccess(companyId, goodsId);
		} catch (RuntimeException e) {
			log.warn("[presaleStartNotice] dispatch failed: {}", e.toString(), e);
		}
	}

	private boolean isScheduleApplicable(long companyId, long goodsId, long targetEpochSeconds) {
		if (targetEpochSeconds <= 0L) {
			log.info(
					"[presaleStartNotice] skipped reason=missing_target_epoch companyId={} goodsId={}",
					companyId,
					goodsId);
			return false;
		}
		OptionalInt current = scheduleReadPort.resolveScheduledSaleStartEpoch(companyId, goodsId);
		if (current.isEmpty()) {
			log.info(
					"[presaleStartNotice] skipped reason=presale_disabled_or_not_running companyId={} goodsId={} targetEpoch={}",
					companyId,
					goodsId,
					targetEpochSeconds);
			return false;
		}
		if (current.getAsInt() != targetEpochSeconds) {
			log.info(
					"[presaleStartNotice] skipped reason=stale_schedule companyId={} goodsId={} targetEpoch={} currentSaleStart={}",
					companyId,
					goodsId,
					targetEpochSeconds,
					current.getAsInt());
			return false;
		}
		return true;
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

	static String formatSaleStartTime(long targetEpochSeconds) {
		if (targetEpochSeconds <= 0L) {
			return "";
		}
		return SALE_START_TIME_FORMAT.format(Instant.ofEpochSecond(targetEpochSeconds));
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
