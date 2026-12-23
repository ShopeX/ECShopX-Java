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

package cn.shopex.ecshopx.orders.service.admin;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.TradeRate;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewStatus;
import cn.shopex.ecshopx.orders.mapper.TradeRateMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 运营端评价审核状态流转：待审核→已发布/已驳回、已发布→已下架、已下架→已发布（直接发布）、
 * 已发布置顶/取消置顶（仅带图片）。已删除（disabled）评价不参与流转。
 */
@Service
public class TradeRateAdminReviewService {

	private final TradeRateMapper tradeRateMapper;

	public TradeRateAdminReviewService(TradeRateMapper tradeRateMapper) {
		this.tradeRateMapper = tradeRateMapper;
	}

	/** 审核通过：PENDING → PUBLISHED */
	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> approve(long companyId, long rateId) {
		TradeRate rate = loadOperable(companyId, rateId);
		requireStatus(rate, TradeRateReviewStatus.PENDING, "仅待审核评价可审核通过");
		return applyStatus(rate, TradeRateReviewStatus.PUBLISHED, "");
	}

	/** 驳回：PENDING → REJECTED，理由必填并展示给用户 */
	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> reject(long companyId, long rateId, String rejectReason) {
		if (!StringUtils.hasText(rejectReason)) {
			throw new BadRequestException("驳回理由必填");
		}
		TradeRate rate = loadOperable(companyId, rateId);
		requireStatus(rate, TradeRateReviewStatus.PENDING, "仅待审核评价可驳回");
		return applyStatus(rate, TradeRateReviewStatus.REJECTED, rejectReason.trim());
	}

	/** 下架：PUBLISHED → OFFLINE，同时取消置顶 */
	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> offline(long companyId, long rateId) {
		TradeRate rate = loadOperable(companyId, rateId);
		requireStatus(rate, TradeRateReviewStatus.PUBLISHED, "仅已发布评价可下架");
		return applyStatus(rate, TradeRateReviewStatus.OFFLINE, rate.getRejectReason());
	}

	/** 重新发布：OFFLINE → PUBLISHED，直接发布不重新审核 */
	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> republish(long companyId, long rateId) {
		TradeRate rate = loadOperable(companyId, rateId);
		requireStatus(rate, TradeRateReviewStatus.OFFLINE, "仅已下架评价可重新发布");
		return applyStatus(rate, TradeRateReviewStatus.PUBLISHED, rate.getRejectReason());
	}

	/** 置顶/取消置顶：仅已发布评价；置顶须带图片 */
	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> setTop(long companyId, long rateId, boolean top) {
		TradeRate rate = loadOperable(companyId, rateId);
		requireStatus(rate, TradeRateReviewStatus.PUBLISHED, "仅已发布评价可置顶");
		if (top && (rate.getRatePicNum() == null || rate.getRatePicNum() <= 0)) {
			throw new BadRequestException("仅带图片的评价可置顶");
		}
		int now = (int) (System.currentTimeMillis() / 1000);
		LambdaUpdateWrapper<TradeRate> uw = baseUpdate(companyId, rateId);
		uw.set(TradeRate::getIsTop, top)
				.set(TradeRate::getTopTime, top ? now : null)
				.set(TradeRate::getUpdated, now);
		if (tradeRateMapper.update(null, uw) != 1) {
			throw new ResourceException("未查询到更新数据");
		}
		rate.setIsTop(top);
		rate.setTopTime(top ? now : null);
		rate.setUpdated(now);
		return reviewRow(rate);
	}

	private Map<String, Object> applyStatus(TradeRate rate, String targetStatus, String rejectReason) {
		int now = (int) (System.currentTimeMillis() / 1000);
		boolean offline = TradeRateReviewStatus.OFFLINE.equals(targetStatus);
		LambdaUpdateWrapper<TradeRate> uw = baseUpdate(rate.getCompanyId(), rate.getRateId());
		uw.set(TradeRate::getReviewStatus, targetStatus)
				.set(TradeRate::getRejectReason, rejectReason)
				.set(TradeRate::getUpdated, now);
		if (offline) {
			uw.set(TradeRate::getIsTop, false).set(TradeRate::getTopTime, null);
		}
		if (tradeRateMapper.update(null, uw) != 1) {
			throw new ResourceException("未查询到更新数据");
		}
		rate.setReviewStatus(targetStatus);
		rate.setRejectReason(rejectReason);
		rate.setUpdated(now);
		if (offline) {
			rate.setIsTop(false);
			rate.setTopTime(null);
		}
		return reviewRow(rate);
	}

	private TradeRate loadOperable(long companyId, long rateId) {
		TradeRate rate =
				tradeRateMapper.selectOne(
						new LambdaQueryWrapper<TradeRate>()
								.eq(TradeRate::getCompanyId, companyId)
								.eq(TradeRate::getRateId, rateId));
		if (rate == null || Boolean.TRUE.equals(rate.getDisabled())) {
			throw new ResourceException("评价不存在或无权限");
		}
		return rate;
	}

	private static void requireStatus(TradeRate rate, String expected, String message) {
		if (!expected.equals(rate.getReviewStatus())) {
			throw new ResourceException(message);
		}
	}

	private static LambdaUpdateWrapper<TradeRate> baseUpdate(long companyId, long rateId) {
		return new LambdaUpdateWrapper<TradeRate>()
				.eq(TradeRate::getCompanyId, companyId)
				.eq(TradeRate::getRateId, rateId);
	}

	public static Map<String, Object> reviewRow(TradeRate rate) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("rate_id", rate.getRateId());
		m.put("company_id", rate.getCompanyId());
		m.put("review_status", rate.getReviewStatus());
		m.put("reject_reason", rate.getRejectReason() == null ? "" : rate.getRejectReason());
		m.put("resubmit_count", rate.getResubmitCount() == null ? 0 : rate.getResubmitCount());
		m.put("resubmit_exhausted", isResubmitExhausted(rate));
		m.put("is_top", Boolean.TRUE.equals(rate.getIsTop()));
		m.put("top_time", rate.getTopTime());
		m.put("updated", rate.getUpdated());
		return m;
	}

	/** 第 3 次重新提交后再次被驳回即终态，不可再提交 */
	public static boolean isResubmitExhausted(TradeRate rate) {
		return TradeRateReviewStatus.REJECTED.equals(rate.getReviewStatus())
				&& rate.getResubmitCount() != null
				&& rate.getResubmitCount() >= TradeRateReviewStatus.MAX_RESUBMIT_COUNT;
	}
}
