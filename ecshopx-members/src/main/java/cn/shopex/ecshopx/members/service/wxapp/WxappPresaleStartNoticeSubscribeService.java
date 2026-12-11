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

package cn.shopex.ecshopx.members.service.wxapp;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.PresaleStartNoticeSchedulePort;
import cn.shopex.ecshopx.common.goods.PresaleStartNoticeScheduleReadPort;
import cn.shopex.ecshopx.common.goods.PresaleSubscribeGoodsPort;
import cn.shopex.ecshopx.members.domain.SubscribeNotice;
import cn.shopex.ecshopx.members.mapper.SubscribeNoticeMapper;
import cn.shopex.ecshopx.members.service.PresaleStartNoticeWxaTemplateOrchestrator;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.regex.Pattern;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/** C 端预售开售通知订阅/取消（ECX-11314），对齐缺货订阅模式。 */
@Service
public class WxappPresaleStartNoticeSubscribeService {

	private static final Pattern POSITIVE_GOODS_ID = Pattern.compile("^[1-9]\\d*$");

	private final SubscribeNoticeMapper subscribeNoticeMapper;
	private final PresaleSubscribeGoodsPort presaleSubscribeGoodsPort;
	private final PresaleStartNoticeScheduleReadPort scheduleReadPort;
	private final ObjectProvider<PresaleStartNoticeWxaTemplateOrchestrator> startNoticeOrchestrator;
	private final StringRedisTemplate sharedStringRedisTemplate;
	private final ObjectMapper subscribeJsonMapper = new ObjectMapper();

	public WxappPresaleStartNoticeSubscribeService(
			SubscribeNoticeMapper subscribeNoticeMapper,
			PresaleSubscribeGoodsPort presaleSubscribeGoodsPort,
			PresaleStartNoticeScheduleReadPort scheduleReadPort,
			ObjectProvider<PresaleStartNoticeWxaTemplateOrchestrator> startNoticeOrchestrator,
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate sharedStringRedisTemplate) {
		this.subscribeNoticeMapper = subscribeNoticeMapper;
		this.presaleSubscribeGoodsPort = presaleSubscribeGoodsPort;
		this.scheduleReadPort = scheduleReadPort;
		this.startNoticeOrchestrator = startNoticeOrchestrator;
		this.sharedStringRedisTemplate = sharedStringRedisTemplate;
	}

	public Object goodsSubscribe(
			long companyId,
			long userId,
			String openId,
			Object wxaAppid,
			String source,
			long goodsId,
			String acceptLanguageHeader) {
		SubscribeNotice existing =
				subscribeNoticeMapper.selectOne(buildRowFilter(userId, companyId, goodsId, source));
		boolean newlySubscribed = false;
		if (existing != null) {
			subscribeNoticeMapper.delete(buildRowFilter(userId, companyId, goodsId, source));
		} else {
			newlySubscribed = true;
			if (!presaleSubscribeGoodsPort.goodsExists(companyId, goodsId)) {
				throw new ResourceException("商品不存在");
			}
			String remarks =
					presaleSubscribeGoodsPort.resolveGoodsName(companyId, goodsId, acceptLanguageHeader);
			long now = Instant.now().getEpochSecond();
			SubscribeNotice row = new SubscribeNotice();
			row.setCompanyId(companyId);
			row.setUserId(userId);
			row.setOpenId(openId);
			row.setSource(source);
			row.setRelId(goodsId);
			row.setSubType(PresaleStartNoticeSubscribeRedisKeys.SUB_TYPE);
			row.setRemarks(remarks);
			row.setSubStatus("NO");
			row.setDistributorId(0);
			row.setCreated(now);
			row.setUpdated(now);
			subscribeNoticeMapper.insert(row);
		}

		String redisKey = PresaleStartNoticeSubscribeRedisKeys.hashKey(source, companyId, goodsId);
		String userField = String.valueOf(userId);
		boolean inRedis = Boolean.TRUE.equals(sharedStringRedisTemplate.opsForHash().hasKey(redisKey, userField));
		if (inRedis) {
			sharedStringRedisTemplate.opsForHash().delete(redisKey, userField);
		} else {
			sharedStringRedisTemplate.opsForHash().put(redisKey, userField, buildSubscribeJson(openId, wxaAppid));
		}
		if (newlySubscribed) {
			dispatchCatchUpIfInRemindWindow(companyId, goodsId);
		}

		SubscribeNotice info =
				subscribeNoticeMapper.selectOne(buildRowFilter(userId, companyId, goodsId, source));
		if (info == null) {
			return Collections.emptyList();
		}
		LinkedHashMap<String, String> out = new LinkedHashMap<>(3);
		out.put("user_id", String.valueOf(info.getUserId()));
		out.put("goods_id", String.valueOf(info.getRelId()));
		out.put("goods_name", info.getRemarks() == null ? "" : info.getRemarks());
		return out;
	}

	public Object isSubscribe(
			long companyId,
			long userId,
			String source,
			String goodsIdPathRaw,
			String acceptLanguageHeader) {
		String redisKey = PresaleStartNoticeSubscribeRedisKeys.hashKey(source, companyId, goodsIdPathRaw);
		Object hv = sharedStringRedisTemplate.opsForHash().get(redisKey, String.valueOf(userId));
		if (hv == null) {
			return Collections.emptyList();
		}
		String raw = hv instanceof String s ? s : String.valueOf(hv);
		if (raw.isEmpty()) {
			return Collections.emptyList();
		}
		LinkedHashMap<String, String> out = new LinkedHashMap<>(3);
		out.put("user_id", String.valueOf(userId));
		out.put("goods_id", goodsIdPathRaw == null ? "" : goodsIdPathRaw);
		String goodsName = "";
		if (goodsIdPathRaw != null && POSITIVE_GOODS_ID.matcher(goodsIdPathRaw).matches()) {
			try {
				long parsed = Long.parseLong(goodsIdPathRaw);
				String resolved =
						presaleSubscribeGoodsPort.resolveGoodsName(companyId, parsed, acceptLanguageHeader);
				goodsName = resolved == null ? "" : resolved;
			} catch (NumberFormatException e) {
				goodsName = "";
			}
		}
		out.put("goods_name", goodsName);
		return out;
	}

	private static LambdaQueryWrapper<SubscribeNotice> buildRowFilter(
			long userId, long companyId, long goodsId, String source) {
		return new LambdaQueryWrapper<SubscribeNotice>()
				.eq(SubscribeNotice::getUserId, userId)
				.eq(SubscribeNotice::getCompanyId, companyId)
				.eq(SubscribeNotice::getRelId, goodsId)
				.eq(SubscribeNotice::getSubType, PresaleStartNoticeSubscribeRedisKeys.SUB_TYPE)
				.eq(SubscribeNotice::getSubStatus, "NO")
				.eq(SubscribeNotice::getSource, source);
	}

	/** 早批任务已过后、开售前的迟订阅：立即补发（仅当前仍为 NO 的订阅者）。 */
	private void dispatchCatchUpIfInRemindWindow(long companyId, long goodsId) {
		scheduleReadPort
				.resolveScheduledSaleStartEpoch(companyId, goodsId)
				.ifPresent(
						saleStart -> {
							long now = Instant.now().getEpochSecond();
							long windowStart =
									(long) saleStart - PresaleStartNoticeSchedulePort.REMIND_SECONDS_BEFORE_SALE;
							if (now < windowStart || now >= saleStart) {
								return;
							}
							PresaleStartNoticeWxaTemplateOrchestrator orchestrator =
									startNoticeOrchestrator.getIfAvailable();
							if (orchestrator != null) {
								orchestrator.dispatchIfApplicable(companyId, goodsId, saleStart);
							}
						});
	}

	private String buildSubscribeJson(String openId, Object wxaAppidRaw) {
		LinkedHashMap<String, Object> payload = new LinkedHashMap<>(2);
		payload.put("open_id", openId);
		payload.put("wxa_appid", wxaAppidRaw);
		try {
			return subscribeJsonMapper.writeValueAsString(payload);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException(e);
		}
	}
}
