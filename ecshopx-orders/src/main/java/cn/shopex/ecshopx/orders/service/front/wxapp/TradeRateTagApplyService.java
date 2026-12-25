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

import cn.shopex.ecshopx.orders.domain.TradeRateLexiconGoods;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconKeyword;
import cn.shopex.ecshopx.orders.domain.TradeRateTagRel;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconGoodsMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconKeywordMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateTagRelMapper;
import cn.shopex.ecshopx.orders.service.admin.TradeRateLexiconMatch;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

/** 提交/重提后按标签关键词归类；重提只追加不删除。 */
@Service
public class TradeRateTagApplyService {

	private final TradeRateLexiconGoodsMapper goodsMapper;
	private final TradeRateLexiconKeywordMapper keywordMapper;
	private final TradeRateTagRelMapper tagRelMapper;

	public TradeRateTagApplyService(
			TradeRateLexiconGoodsMapper goodsMapper,
			TradeRateLexiconKeywordMapper keywordMapper,
			TradeRateTagRelMapper tagRelMapper) {
		this.goodsMapper = goodsMapper;
		this.keywordMapper = keywordMapper;
		this.tagRelMapper = tagRelMapper;
	}

	public void apply(long companyId, long rateId, long goodsId, String content) {
		if (rateId < 1L || goodsId < 1L) {
			return;
		}
		List<TradeRateLexiconGoods> binds =
				goodsMapper.selectList(
						new LambdaQueryWrapper<TradeRateLexiconGoods>()
								.eq(TradeRateLexiconGoods::getCompanyId, companyId)
								.eq(TradeRateLexiconGoods::getGoodsId, goodsId));
		if (binds == null || binds.isEmpty()) {
			return;
		}
		Set<Long> existing = existingLexiconIds(companyId, rateId);
		for (TradeRateLexiconGoods bind : binds) {
			if (bind == null || bind.getLexiconId() == null) {
				continue;
			}
			long lexiconId = bind.getLexiconId();
			if (existing.contains(lexiconId) || !matchesKeywords(companyId, lexiconId, content)) {
				continue;
			}
			TradeRateTagRel rel = new TradeRateTagRel();
			rel.setCompanyId(companyId);
			rel.setRateId(rateId);
			rel.setLexiconId(lexiconId);
			tagRelMapper.insert(rel);
			existing.add(lexiconId);
		}
	}

	private Set<Long> existingLexiconIds(long companyId, long rateId) {
		List<TradeRateTagRel> rows =
				tagRelMapper.selectList(
						new LambdaQueryWrapper<TradeRateTagRel>()
								.eq(TradeRateTagRel::getCompanyId, companyId)
								.eq(TradeRateTagRel::getRateId, rateId));
		Set<Long> ids = new HashSet<>();
		if (rows == null) {
			return ids;
		}
		for (TradeRateTagRel row : rows) {
			if (row != null && row.getLexiconId() != null) {
				ids.add(row.getLexiconId());
			}
		}
		return ids;
	}

	private boolean matchesKeywords(long companyId, long lexiconId, String content) {
		List<TradeRateLexiconKeyword> keywords =
				keywordMapper.selectList(
						new LambdaQueryWrapper<TradeRateLexiconKeyword>()
								.eq(TradeRateLexiconKeyword::getCompanyId, companyId)
								.eq(TradeRateLexiconKeyword::getLexiconId, lexiconId));
		if (keywords == null) {
			return false;
		}
		for (TradeRateLexiconKeyword row : keywords) {
			if (row != null && TradeRateLexiconMatch.contains(content, row.getKeyword())) {
				return true;
			}
		}
		return false;
	}
}
