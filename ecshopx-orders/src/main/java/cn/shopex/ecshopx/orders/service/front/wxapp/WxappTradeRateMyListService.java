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

import cn.shopex.ecshopx.orders.domain.TradeRate;
import cn.shopex.ecshopx.orders.domain.TradeRateReply;
import cn.shopex.ecshopx.orders.mapper.TradeRateMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateReplyMapper;
import cn.shopex.ecshopx.orders.service.admin.TradeRateAdminReviewService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/** 当前登录用户的评价列表（含待审核/已发布/已驳回/已下架，排除已删除）。 */
@Service
public class WxappTradeRateMyListService {

	private final TradeRateMapper tradeRateMapper;
	private final TradeRateReplyMapper tradeRateReplyMapper;

	public WxappTradeRateMyListService(
			TradeRateMapper tradeRateMapper, TradeRateReplyMapper tradeRateReplyMapper) {
		this.tradeRateMapper = tradeRateMapper;
		this.tradeRateReplyMapper = tradeRateReplyMapper;
	}

	public Map<String, Object> listMyRates(long companyId, long userId, int page, int pageSize) {
		LambdaQueryWrapper<TradeRate> w = new LambdaQueryWrapper<>();
		w.eq(TradeRate::getCompanyId, companyId)
				.eq(TradeRate::getUserId, userId)
				.eq(TradeRate::getDisabled, false)
				.orderByDesc(TradeRate::getCreated)
				.orderByDesc(TradeRate::getRateId);

		long totalCount = tradeRateMapper.selectCount(w);
		Page<TradeRate> p = new Page<>(page, pageSize, false);
		tradeRateMapper.selectPage(p, w);
		List<TradeRate> records = p.getRecords();

		Map<Long, Integer> replyCounts = new LinkedHashMap<>();
		Map<Long, TradeRateReply> latestSeller = new LinkedHashMap<>();
		if (!records.isEmpty()) {
			List<Long> rateIds = new ArrayList<>();
			for (TradeRate rate : records) {
				rateIds.add(rate.getRateId());
			}
			List<TradeRateReply> replies =
					tradeRateReplyMapper.selectList(
							new LambdaQueryWrapper<TradeRateReply>()
									.eq(TradeRateReply::getCompanyId, companyId)
									.in(TradeRateReply::getRateId, rateIds));
			for (TradeRateReply reply : replies) {
				Long rateId = reply.getRateId();
				replyCounts.merge(rateId, 1, Integer::sum);
				if ("seller".equals(reply.getRole()) && isNewerSellerReply(reply, latestSeller.get(rateId))) {
					latestSeller.put(rateId, reply);
				}
			}
		}

		List<Map<String, Object>> list = new ArrayList<>();
		for (TradeRate rate : records) {
			list.add(toRow(rate, companyId, replyCounts, latestSeller));
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("total_count", totalCount);
		out.put("list", list);
		return out;
	}

	private Map<String, Object> toRow(
			TradeRate rate,
			long companyId,
			Map<Long, Integer> replyCounts,
			Map<Long, TradeRateReply> latestSeller) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("rate_id", rate.getRateId());
		row.put("order_id", rate.getOrderId());
		row.put("item_id", rate.getItemId());
		row.put("item_name", resolveItemName(rate, companyId));
		row.put("item_spec_desc", rate.getItemSpecDesc() == null ? "" : rate.getItemSpecDesc());
		row.put("order_type", rate.getOrderType());
		row.put("star", rate.getStar());
		row.put("content", rate.getContent());
		row.put("rate_pic", rate.getRatePic() == null ? "" : rate.getRatePic());
		row.put("rate_pic_num", rate.getRatePicNum());
		row.put("anonymous", Boolean.TRUE.equals(rate.getAnonymous()));
		row.put("created", rate.getCreated());
		row.put("review_status", rate.getReviewStatus());
		row.put("reject_reason", rate.getRejectReason() == null ? "" : rate.getRejectReason());
		row.put("resubmit_count", rate.getResubmitCount() == null ? 0 : rate.getResubmitCount());
		row.put("resubmit_exhausted", TradeRateAdminReviewService.isResubmitExhausted(rate));
		row.put("is_reply", Boolean.TRUE.equals(rate.getIsReply()));
		LinkedHashMap<String, Object> nested = new LinkedHashMap<>();
		nested.put("total_count", replyCounts.getOrDefault(rate.getRateId(), 0));
		row.put("reply", nested);
		row.put("latest_seller_reply", toSellerReply(latestSeller.get(rate.getRateId())));
		return row;
	}

	private String resolveItemName(TradeRate rate, long companyId) {
		if (rate.getItemId() == null || rate.getItemId() <= 0L) {
			return "";
		}
		String name;
		if ("pointsmall".equals(rate.getOrderType())) {
			name = tradeRateMapper.selectPointsmallItemNameByItemIdAndCompanyId(rate.getItemId(), companyId);
		} else {
			name = tradeRateMapper.selectGoodsItemNameByItemIdAndCompanyId(rate.getItemId(), companyId);
		}
		return name != null ? name : "";
	}

	private static Map<String, Object> toSellerReply(TradeRateReply reply) {
		if (reply == null) {
			return null;
		}
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("reply_id", reply.getReplyId());
		m.put("content", reply.getContent() == null ? "" : reply.getContent());
		m.put("created", reply.getCreated());
		m.put("role", "seller");
		m.put("username", "管理员回复");
		return m;
	}

	private static boolean isNewerSellerReply(TradeRateReply candidate, TradeRateReply current) {
		if (current == null) {
			return true;
		}
		int candidateCreated = candidate.getCreated() == null ? 0 : candidate.getCreated();
		int currentCreated = current.getCreated() == null ? 0 : current.getCreated();
		if (candidateCreated != currentCreated) {
			return candidateCreated > currentCreated;
		}
		long candidateId = candidate.getReplyId() == null ? 0L : candidate.getReplyId();
		long currentId = current.getReplyId() == null ? 0L : current.getReplyId();
		return candidateId > currentId;
	}
}
