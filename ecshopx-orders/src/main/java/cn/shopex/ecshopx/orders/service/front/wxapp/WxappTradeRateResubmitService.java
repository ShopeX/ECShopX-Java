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

package cn.shopex.ecshopx.orders.service.front.wxapp;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.TradeRate;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewStatus;
import cn.shopex.ecshopx.orders.mapper.TradeRateMapper;
import cn.shopex.ecshopx.orders.service.admin.TradeRateAdminReviewService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 用户前台修改已驳回评价并重新提交：按审核设置重跑规则，最多重新提交 3 次；
 * 第 3 次重新提交后再次被驳回为终态，不可再提交。
 */
@Service
public class WxappTradeRateResubmitService {

	private final TradeRateMapper tradeRateMapper;
	private final TradeRateReviewJudge reviewJudge;
	private final TradeRateTagApplyService tagApplyService;

	public WxappTradeRateResubmitService(
			TradeRateMapper tradeRateMapper,
			TradeRateReviewJudge reviewJudge,
			TradeRateTagApplyService tagApplyService) {
		this.tradeRateMapper = tradeRateMapper;
		this.reviewJudge = reviewJudge;
		this.tagApplyService = tagApplyService;
	}

	/** 本人评价详情（含审核状态/驳回理由，供重提页使用） */
	public Map<String, Object> getMyRate(long companyId, long userId, long rateId) {
		TradeRate rate =
				tradeRateMapper.selectOne(
						new LambdaQueryWrapper<TradeRate>()
								.eq(TradeRate::getCompanyId, companyId)
								.eq(TradeRate::getRateId, rateId)
								.eq(TradeRate::getUserId, userId));
		if (rate == null || Boolean.TRUE.equals(rate.getDisabled())) {
			throw new ResourceException("评价不存在或无权限");
		}
		Map<String, Object> m = TradeRateAdminReviewService.reviewRow(rate);
		m.put("item_id", rate.getItemId());
		m.put("goods_id", rate.getGoodsId());
		m.put("order_id", rate.getOrderId());
		m.put("content", rate.getContent());
		m.put("rate_pic", rate.getRatePic() == null ? "" : rate.getRatePic());
		m.put("rate_pic_num", rate.getRatePicNum());
		m.put("star", rate.getStar());
		m.put("created", rate.getCreated());
		return m;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> resubmit(long companyId, long userId, Map<String, Object> merged) {
		long rateId = parseRateId(merged.get("rate_id"));
		Object contentRaw = merged.get("content");
		if (contentRaw == null || !StringUtils.hasText(String.valueOf(contentRaw).trim())) {
			throw new BadRequestException("content 不能为空");
		}
		String content = String.valueOf(contentRaw).trim();
		List<String> pics = merged.containsKey("pics") ? parsePics(merged.get("pics")) : null;
		Integer star = merged.get("star") == null ? null : parseStar(merged.get("star"));

		TradeRate rate =
				tradeRateMapper.selectOne(
						new LambdaQueryWrapper<TradeRate>()
								.eq(TradeRate::getCompanyId, companyId)
								.eq(TradeRate::getRateId, rateId)
								.eq(TradeRate::getUserId, userId));
		if (rate == null || Boolean.TRUE.equals(rate.getDisabled())) {
			throw new ResourceException("评价不存在或无权限");
		}
		if (!TradeRateReviewStatus.REJECTED.equals(rate.getReviewStatus())) {
			throw new ResourceException("仅已驳回评价可重新提交");
		}
		int resubmitCount = rate.getResubmitCount() == null ? 0 : rate.getResubmitCount();
		if (resubmitCount >= TradeRateReviewStatus.MAX_RESUBMIT_COUNT) {
			throw new ResourceException("已超过最大重新提交次数");
		}

		reviewJudge.assertSubmitAllowed(companyId, List.of(content));
		int effectiveStar = star != null ? star : (rate.getStar() == null ? 0 : rate.getStar());
		boolean hasImage =
				pics != null
						? TradeRateReviewJudge.hasValidImage(pics)
						: TradeRateReviewJudge.hasValidImage(rate.getRatePic(), rate.getRatePicNum());
		String reviewStatus = reviewJudge.decideStatus(companyId, content, effectiveStar, hasImage);

		int now = (int) (System.currentTimeMillis() / 1000);
		LambdaUpdateWrapper<TradeRate> uw =
				new LambdaUpdateWrapper<TradeRate>()
						.eq(TradeRate::getCompanyId, companyId)
						.eq(TradeRate::getRateId, rateId)
						.eq(TradeRate::getReviewStatus, TradeRateReviewStatus.REJECTED);
		uw.set(TradeRate::getContent, content)
				.set(TradeRate::getContentLen, content.getBytes(StandardCharsets.UTF_8).length)
				.set(TradeRate::getReviewStatus, reviewStatus)
				.set(TradeRate::getRejectReason, "")
				.set(TradeRate::getResubmitCount, resubmitCount + 1)
				.set(TradeRate::getUpdated, now);
		if (pics != null) {
			uw.set(TradeRate::getRatePic, String.join(",", pics))
					.set(TradeRate::getRatePicNum, pics.size());
			rate.setRatePic(String.join(",", pics));
			rate.setRatePicNum(pics.size());
		}
		if (star != null) {
			uw.set(TradeRate::getStar, star);
			rate.setStar(star);
		}
		if (tradeRateMapper.update(null, uw) != 1) {
			throw new ResourceException("未查询到更新数据");
		}

		rate.setContent(content);
		rate.setContentLen(content.getBytes(StandardCharsets.UTF_8).length);
		rate.setReviewStatus(reviewStatus);
		rate.setRejectReason("");
		rate.setResubmitCount(resubmitCount + 1);
		rate.setUpdated(now);
		long goodsId = rate.getGoodsId() == null ? 0L : rate.getGoodsId();
		tagApplyService.apply(companyId, rateId, goodsId, content);
		return TradeRateAdminReviewService.reviewRow(rate);
	}

	private static long parseRateId(Object raw) {
		if (raw == null || !StringUtils.hasText(String.valueOf(raw).trim())) {
			throw new BadRequestException("rate_id 无效");
		}
		try {
			long rateId = Long.parseLong(String.valueOf(raw).trim());
			if (rateId < 1L) {
				throw new BadRequestException("rate_id 无效");
			}
			return rateId;
		} catch (NumberFormatException e) {
			throw new BadRequestException("rate_id 无效");
		}
	}

	private static int parseStar(Object raw) {
		try {
			int star =
					new BigDecimal(raw.toString().trim())
							.setScale(0, RoundingMode.UNNECESSARY)
							.intValueExact();
			if (star < 1 || star > 5) {
				throw new BadRequestException("star 无效");
			}
			return star;
		} catch (ArithmeticException | NumberFormatException e) {
			throw new BadRequestException("star 无效");
		}
	}

	private static List<String> parsePics(Object raw) {
		if (raw == null) {
			return Collections.emptyList();
		}
		if (raw instanceof String s) {
			return s.isBlank() ? Collections.emptyList() : List.of(s);
		}
		if (raw instanceof List<?> list) {
			List<String> out = new ArrayList<>();
			for (Object o : list) {
				if (o != null && StringUtils.hasText(String.valueOf(o))) {
					out.add(String.valueOf(o));
				}
			}
			return out;
		}
		throw new BadRequestException("pics 格式错误");
	}
}
