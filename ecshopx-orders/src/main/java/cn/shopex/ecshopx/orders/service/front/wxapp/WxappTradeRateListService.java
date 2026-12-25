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

import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.orders.domain.TradeRate;
import cn.shopex.ecshopx.orders.domain.TradeRateLexicon;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconGoods;
import cn.shopex.ecshopx.orders.domain.TradeRateReply;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewStatus;
import cn.shopex.ecshopx.orders.domain.TradeRateTagRel;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconGoodsMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateReplyMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateTagRelMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class WxappTradeRateListService {

	private final TradeRateMapper tradeRateMapper;
	private final TradeRateReplyMapper tradeRateReplyMapper;
	private final MemberAccountService memberAccountService;
	private final StringRedisTemplate sharedStringRedisTemplate;
	private final TradeRateLexiconGoodsMapper lexiconGoodsMapper;
	private final TradeRateLexiconMapper lexiconMapper;
	private final TradeRateTagRelMapper tagRelMapper;

	public WxappTradeRateListService(
			TradeRateMapper tradeRateMapper,
			TradeRateReplyMapper tradeRateReplyMapper,
			MemberAccountService memberAccountService,
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate sharedStringRedisTemplate,
			TradeRateLexiconGoodsMapper lexiconGoodsMapper,
			TradeRateLexiconMapper lexiconMapper,
			TradeRateTagRelMapper tagRelMapper) {
		this.tradeRateMapper = tradeRateMapper;
		this.tradeRateReplyMapper = tradeRateReplyMapper;
		this.memberAccountService = memberAccountService;
		this.sharedStringRedisTemplate = sharedStringRedisTemplate;
		this.lexiconGoodsMapper = lexiconGoodsMapper;
		this.lexiconMapper = lexiconMapper;
		this.tagRelMapper = tagRelMapper;
	}

	public Object getRateList(long companyId, long itemId, int page, int pageSize, String orderType) {
		return getRateList(companyId, itemId, page, pageSize, orderType, null, null, null);
	}

	public Object getRateList(
			long companyId,
			long itemId,
			int page,
			int pageSize,
			String orderType,
			String sort,
			String hasPicRaw,
			String lexiconIdRaw) {
		Long goodsId = resolveGoodsId(companyId, itemId, orderType);
		if (goodsId == null) {
			return Collections.emptyList();
		}

		LambdaQueryWrapper<TradeRate> w = publishedGoodsQuery(companyId, goodsId);
		if (wantHasPic(hasPicRaw)) {
			w.gt(TradeRate::getRatePicNum, 0);
		}
		Long lexiconId = parsePositiveLongOrNull(lexiconIdRaw);
		if (lexiconId != null) {
			w.inSql(
					TradeRate::getRateId,
					"SELECT rate_id FROM trade_rate_tag_rel WHERE company_id = "
							+ companyId
							+ " AND lexicon_id = "
							+ lexiconId);
		}
		applySort(w, sort);

		long totalCount = tradeRateMapper.selectCount(w);
		Page<TradeRate> p = new Page<>(page, pageSize, false);
		tradeRateMapper.selectPage(p, w);
		List<TradeRate> records = p.getRecords();

		List<Map<String, Object>> listMaps = new ArrayList<>();
		for (TradeRate rate : records) {
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			row.put("rate_id", rate.getRateId());
			row.put("company_id", rate.getCompanyId());
			row.put("item_id", rate.getItemId());
			row.put("goods_id", rate.getGoodsId());
			row.put("order_id", rate.getOrderId());
			row.put("user_id", rate.getUserId());
			String rawPic = rate.getRatePic();
			row.put("rate_pic", rawPic == null ? "" : rawPic);
			row.put("rate_pic_num", rate.getRatePicNum());
			row.put("content", rate.getContent());
			row.put("content_len", rate.getContentLen());
			row.put("is_reply", Boolean.TRUE.equals(rate.getIsReply()));
			row.put("disabled", Boolean.TRUE.equals(rate.getDisabled()));
			row.put("anonymous", Boolean.TRUE.equals(rate.getAnonymous()));
			row.put("star", rate.getStar());
			row.put("created", rate.getCreated());
			row.put("updated", rate.getUpdated());
			row.put("unionid", rate.getUnionid());
			row.put("item_spec_desc", Optional.ofNullable(rate.getItemSpecDesc()).orElse(""));
			row.put("order_type", rate.getOrderType());
			row.put("is_top", Boolean.TRUE.equals(rate.getIsTop()));

			Long uid = rate.getUserId();
			String username;
			String avatar;
			if (uid == null || uid <= 0) {
				username = "匿名用户";
				avatar = "";
			} else {
				Map<String, Object> mem = memberAccountService.getMemberInfo(uid, companyId);
				Object av = mem.get("avatar");
				avatar = av == null ? "" : String.valueOf(av).trim();
				if (!StringUtils.hasText(avatar)) {
					avatar = "";
				}
				Object un = mem.get("username");
				String trimmedUn = un == null ? "" : String.valueOf(un).trim();
				if (!StringUtils.hasText(trimmedUn)) {
					username = "匿名用户";
				} else {
					username = DataMasking.maskTruenameIfBlocked(trimmedUn, 1);
				}
			}
			row.put("avatar", avatar);
			row.put("username", username);

			Object rawPraise =
					sharedStringRedisTemplate
							.opsForHash()
							.get("ratePraise", String.valueOf(rate.getRateId()));
			int praiseNum = 0;
			if (rawPraise != null && StringUtils.hasText(String.valueOf(rawPraise).trim())) {
				try {
					praiseNum = Integer.parseInt(String.valueOf(rawPraise).trim());
				} catch (NumberFormatException ignored) {
					praiseNum = 0;
				}
			}
			row.put("praise_num", praiseNum);

			long c =
					tradeRateReplyMapper.selectCount(
							new LambdaQueryWrapper<TradeRateReply>()
									.eq(TradeRateReply::getRateId, rate.getRateId()));
			LinkedHashMap<String, Object> nested = new LinkedHashMap<>();
			nested.put("total_count", (int) Math.min(c, Integer.MAX_VALUE));
			row.put("reply", nested);

			listMaps.add(row);
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("total_count", totalCount);
		out.put("list", listMaps);
		return out;
	}

	public Object getRateSummary(long companyId, long itemId, String orderType) {
		Long goodsId = resolveGoodsId(companyId, itemId, orderType);
		if (goodsId == null) {
			return emptySummary();
		}

		List<TradeRate> rates = tradeRateMapper.selectList(publishedGoodsQuery(companyId, goodsId));
		if (rates == null) {
			rates = List.of();
		}

		int[] starCounts = new int[6];
		int scored = 0;
		int starSum = 0;
		Set<Long> publishedIds = new HashSet<>();
		for (TradeRate rate : rates) {
			if (rate == null) {
				continue;
			}
			if (rate.getRateId() != null) {
				publishedIds.add(rate.getRateId());
			}
			Integer star = rate.getStar();
			if (star != null && star >= 1 && star <= 5) {
				starCounts[star]++;
				scored++;
				starSum += star;
			}
		}

		List<Map<String, Object>> stars = new ArrayList<>();
		for (int star = 5; star >= 1; star--) {
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			row.put("star", star);
			row.put("count", starCounts[star]);
			int percent =
					scored <= 0
							? 0
							: BigDecimal.valueOf(starCounts[star] * 100.0 / scored)
									.setScale(0, RoundingMode.HALF_UP)
									.intValue();
			row.put("percent", percent);
			stars.add(row);
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put(
				"avg_star",
				scored <= 0
						? 0.0
						: BigDecimal.valueOf(starSum)
								.divide(BigDecimal.valueOf(scored), 1, RoundingMode.HALF_UP)
								.doubleValue());
		out.put("total_count", rates.size());
		out.put("stars", stars);
		out.put("tags", buildTags(companyId, goodsId, publishedIds));
		return out;
	}

	private List<Map<String, Object>> buildTags(long companyId, long goodsId, Set<Long> publishedIds) {
		List<TradeRateLexiconGoods> binds =
				lexiconGoodsMapper.selectList(
						new LambdaQueryWrapper<TradeRateLexiconGoods>()
								.eq(TradeRateLexiconGoods::getCompanyId, companyId)
								.eq(TradeRateLexiconGoods::getGoodsId, goodsId));
		if (binds == null || binds.isEmpty()) {
			return List.of();
		}
		List<Long> lexiconIds = new ArrayList<>();
		for (TradeRateLexiconGoods bind : binds) {
			if (bind != null && bind.getLexiconId() != null && bind.getLexiconId() > 0L) {
				lexiconIds.add(bind.getLexiconId());
			}
		}
		if (lexiconIds.isEmpty()) {
			return List.of();
		}

		List<TradeRateLexicon> lexicons =
				lexiconMapper.selectList(
						new LambdaQueryWrapper<TradeRateLexicon>()
								.eq(TradeRateLexicon::getCompanyId, companyId)
								.in(TradeRateLexicon::getLexiconId, lexiconIds)
								.eq(TradeRateLexicon::getWordType, "TAG"));
		if (lexicons == null || lexicons.isEmpty()) {
			return List.of();
		}

		Map<Long, Integer> counts = new HashMap<>();
		if (!publishedIds.isEmpty()) {
			List<TradeRateTagRel> rels =
					tagRelMapper.selectList(
							new LambdaQueryWrapper<TradeRateTagRel>()
									.eq(TradeRateTagRel::getCompanyId, companyId)
									.in(TradeRateTagRel::getLexiconId, lexiconIds));
			if (rels != null) {
				for (TradeRateTagRel rel : rels) {
					if (rel == null
							|| rel.getLexiconId() == null
							|| rel.getRateId() == null
							|| !publishedIds.contains(rel.getRateId())) {
						continue;
					}
					counts.merge(rel.getLexiconId(), 1, Integer::sum);
				}
			}
		}

		List<Map<String, Object>> tags = new ArrayList<>();
		for (TradeRateLexicon lexicon : lexicons) {
			if (lexicon == null || lexicon.getLexiconId() == null) {
				continue;
			}
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			row.put("lexicon_id", lexicon.getLexiconId());
			row.put("word_name", lexicon.getWordName() == null ? "" : lexicon.getWordName());
			row.put("count", counts.getOrDefault(lexicon.getLexiconId(), 0));
			tags.add(row);
		}
		tags.sort(
				Comparator.<Map<String, Object>>comparingInt(m -> ((Number) m.get("count")).intValue())
						.reversed()
						.thenComparing(
								m -> ((Number) m.get("lexicon_id")).longValue(), Comparator.reverseOrder()));
		return tags;
	}

	private static Map<String, Object> emptySummary() {
		List<Map<String, Object>> stars = new ArrayList<>();
		for (int star = 5; star >= 1; star--) {
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			row.put("star", star);
			row.put("count", 0);
			row.put("percent", 0);
			stars.add(row);
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("avg_star", 0.0);
		out.put("total_count", 0);
		out.put("stars", stars);
		out.put("tags", List.of());
		return out;
	}

	private Long resolveGoodsId(long companyId, long itemId, String orderType) {
		Map<String, Object> itemRow;
		if (StringUtils.hasText(orderType) && "pointsmall".equals(orderType)) {
			itemRow = tradeRateMapper.selectPointsmallItemsRowMapByItemIdAndCompanyId(itemId, companyId);
		} else {
			itemRow = tradeRateMapper.selectItemsRowMapByItemIdAndCompanyId(itemId, companyId);
		}
		if (itemRow == null || itemRow.get("goods_id") == null) {
			return null;
		}
		Object g = itemRow.get("goods_id");
		try {
			if (g instanceof Number) {
				return ((Number) g).longValue();
			}
			return Long.parseLong(String.valueOf(g).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static LambdaQueryWrapper<TradeRate> publishedGoodsQuery(long companyId, long goodsId) {
		LambdaQueryWrapper<TradeRate> w = new LambdaQueryWrapper<>();
		w.eq(TradeRate::getGoodsId, goodsId)
				.eq(TradeRate::getCompanyId, companyId)
				.eq(TradeRate::getDisabled, false)
				.eq(TradeRate::getReviewStatus, TradeRateReviewStatus.PUBLISHED);
		return w;
	}

	private static void applySort(LambdaQueryWrapper<TradeRate> w, String sortRaw) {
		String sort = sortRaw == null ? "" : sortRaw.trim();
		w.orderByDesc(TradeRate::getIsTop).orderByDesc(TradeRate::getTopTime);
		if ("latest".equals(sort)) {
			w.orderByDesc(TradeRate::getCreated);
			return;
		}
		if ("star_desc".equals(sort)) {
			w.orderByDesc(TradeRate::getStar).orderByDesc(TradeRate::getCreated);
			return;
		}
		if ("star_asc".equals(sort)) {
			w.orderByAsc(TradeRate::getStar).orderByDesc(TradeRate::getCreated);
			return;
		}
		w.orderByDesc(TradeRate::getCreated)
				.orderByDesc(TradeRate::getStar)
				.orderByDesc(TradeRate::getRatePicNum)
				.orderByDesc(TradeRate::getContentLen);
	}

	private static boolean wantHasPic(String raw) {
		if (!StringUtils.hasText(raw)) {
			return false;
		}
		String v = raw.trim();
		return "1".equals(v) || "true".equalsIgnoreCase(v) || "yes".equalsIgnoreCase(v);
	}

	private static Long parsePositiveLongOrNull(String raw) {
		if (!StringUtils.hasText(raw)) {
			return null;
		}
		try {
			long v = Long.parseLong(raw.trim());
			return v > 0L ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
