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
import cn.shopex.ecshopx.orders.domain.TradeRateLexicon;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconGoods;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconKeyword;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconType;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconGoodsMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconKeywordMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/** 管理端评价词库：列表、详情、新增、编辑、删除。 */
@Service
public class TradeRateLexiconAdminService {

	private static final int NAME_MAX = 50;
	private static final int REMARK_MAX = 255;
	private static final int KEYWORD_MAX = 50;

	private final TradeRateLexiconMapper lexiconMapper;
	private final TradeRateLexiconGoodsMapper goodsMapper;
	private final TradeRateLexiconKeywordMapper keywordMapper;

	public TradeRateLexiconAdminService(
			TradeRateLexiconMapper lexiconMapper,
			TradeRateLexiconGoodsMapper goodsMapper,
			TradeRateLexiconKeywordMapper keywordMapper) {
		this.lexiconMapper = lexiconMapper;
		this.goodsMapper = goodsMapper;
		this.keywordMapper = keywordMapper;
	}

	public Map<String, Object> list(
			long companyId, String wordName, String wordType, int page, int pageSize) {
		int p = page < 1 ? 1 : page;
		int size = pageSize < 1 ? 20 : pageSize;
		LambdaQueryWrapper<TradeRateLexicon> w =
				new LambdaQueryWrapper<TradeRateLexicon>().eq(TradeRateLexicon::getCompanyId, companyId);
		if (StringUtils.hasText(wordName)) {
			w.like(TradeRateLexicon::getWordName, wordName.trim());
		}
		if (StringUtils.hasText(wordType)) {
			if (!TradeRateLexiconType.isValid(wordType.trim())) {
				throw new BadRequestException("词条类型无效");
			}
			w.eq(TradeRateLexicon::getWordType, wordType.trim());
		}
		w.orderByDesc(TradeRateLexicon::getUpdated).orderByDesc(TradeRateLexicon::getLexiconId);
		Page<TradeRateLexicon> pg = new Page<>(p, size);
		lexiconMapper.selectPage(pg, w);
		List<Map<String, Object>> list = new ArrayList<>();
		for (TradeRateLexicon row : pg.getRecords()) {
			list.add(toRow(companyId, row));
		}
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("total_count", pg.getTotal());
		data.put("list", list);
		return data;
	}

	public Map<String, Object> detail(long companyId, long lexiconId) {
		return toRow(companyId, load(companyId, lexiconId));
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> create(long companyId, Map<String, Object> body) {
		String type = requireType(body.get("word_type"));
		String name = requireName(body.get("word_name"));
		String remark = parseRemark(body.get("remark"));
		List<Long> goodsIds = parseGoodsIds(body.get("goods_ids"));
		List<String> keywords = parseKeywords(body.get("keywords"));
		assertTypePayload(type, goodsIds, keywords);
		assertNameUnique(companyId, type, name, null);
		assertGoodsExist(companyId, goodsIds);

		int now = now();
		TradeRateLexicon row = new TradeRateLexicon();
		row.setCompanyId(companyId);
		row.setWordType(type);
		row.setWordName(name);
		row.setRemark(remark);
		row.setCreated(now);
		row.setUpdated(now);
		lexiconMapper.insert(row);
		replaceRelations(companyId, row.getLexiconId(), type, goodsIds, keywords);
		return toRow(companyId, load(companyId, row.getLexiconId()));
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> update(long companyId, long lexiconId, Map<String, Object> body) {
		TradeRateLexicon existing = load(companyId, lexiconId);
		if (body.containsKey("word_type") && body.get("word_type") != null) {
			String incoming = String.valueOf(body.get("word_type")).trim();
			if (StringUtils.hasText(incoming) && !incoming.equals(existing.getWordType())) {
				throw new BadRequestException("词条类型不可修改");
			}
		}
		String name = requireName(body.get("word_name"));
		String remark = parseRemark(body.get("remark"));
		List<Long> goodsIds = parseGoodsIds(body.get("goods_ids"));
		List<String> keywords = parseKeywords(body.get("keywords"));
		assertTypePayload(existing.getWordType(), goodsIds, keywords);
		assertNameUnique(companyId, existing.getWordType(), name, lexiconId);
		assertGoodsExist(companyId, goodsIds);

		int now = now();
		existing.setWordName(name);
		existing.setRemark(remark);
		existing.setUpdated(now);
		lexiconMapper.updateById(existing);
		replaceRelations(companyId, lexiconId, existing.getWordType(), goodsIds, keywords);
		return toRow(companyId, load(companyId, lexiconId));
	}

	@Transactional(rollbackFor = Exception.class)
	public void delete(long companyId, long lexiconId) {
		load(companyId, lexiconId);
		goodsMapper.delete(
				new LambdaQueryWrapper<TradeRateLexiconGoods>()
						.eq(TradeRateLexiconGoods::getCompanyId, companyId)
						.eq(TradeRateLexiconGoods::getLexiconId, lexiconId));
		keywordMapper.delete(
				new LambdaQueryWrapper<TradeRateLexiconKeyword>()
						.eq(TradeRateLexiconKeyword::getCompanyId, companyId)
						.eq(TradeRateLexiconKeyword::getLexiconId, lexiconId));
		int deleted =
				lexiconMapper.delete(
						new LambdaQueryWrapper<TradeRateLexicon>()
								.eq(TradeRateLexicon::getCompanyId, companyId)
								.eq(TradeRateLexicon::getLexiconId, lexiconId));
		if (deleted != 1) {
			throw new ResourceException("词条不存在");
		}
	}

	private void replaceRelations(
			long companyId, long lexiconId, String type, List<Long> goodsIds, List<String> keywords) {
		goodsMapper.delete(
				new LambdaQueryWrapper<TradeRateLexiconGoods>()
						.eq(TradeRateLexiconGoods::getCompanyId, companyId)
						.eq(TradeRateLexiconGoods::getLexiconId, lexiconId));
		keywordMapper.delete(
				new LambdaQueryWrapper<TradeRateLexiconKeyword>()
						.eq(TradeRateLexiconKeyword::getCompanyId, companyId)
						.eq(TradeRateLexiconKeyword::getLexiconId, lexiconId));
		if (!TradeRateLexiconType.isTag(type)) {
			return;
		}
		for (Long goodsId : goodsIds) {
			TradeRateLexiconGoods rel = new TradeRateLexiconGoods();
			rel.setCompanyId(companyId);
			rel.setLexiconId(lexiconId);
			rel.setGoodsId(goodsId);
			goodsMapper.insert(rel);
		}
		for (String keyword : keywords) {
			TradeRateLexiconKeyword rel = new TradeRateLexiconKeyword();
			rel.setCompanyId(companyId);
			rel.setLexiconId(lexiconId);
			rel.setKeyword(keyword);
			keywordMapper.insert(rel);
		}
	}

	private Map<String, Object> toRow(long companyId, TradeRateLexicon row) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("lexicon_id", row.getLexiconId());
		m.put("word_name", row.getWordName());
		m.put("word_type", row.getWordType());
		m.put("remark", row.getRemark() == null ? "" : row.getRemark());
		m.put("created", row.getCreated());
		m.put("updated", row.getUpdated());
		List<Map<String, Object>> goods = new ArrayList<>();
		List<String> keywords = new ArrayList<>();
		if (TradeRateLexiconType.isTag(row.getWordType())) {
			List<TradeRateLexiconGoods> goodsRows =
					goodsMapper.selectList(
							new LambdaQueryWrapper<TradeRateLexiconGoods>()
									.eq(TradeRateLexiconGoods::getCompanyId, companyId)
									.eq(TradeRateLexiconGoods::getLexiconId, row.getLexiconId())
									.orderByAsc(TradeRateLexiconGoods::getId));
			for (TradeRateLexiconGoods g : goodsRows) {
				Map<String, Object> item = new LinkedHashMap<>();
				item.put("goods_id", g.getGoodsId());
				String name = lexiconMapper.selectGoodsName(companyId, g.getGoodsId());
				item.put("item_name", name == null ? "" : name);
				goods.add(item);
			}
			List<TradeRateLexiconKeyword> keywordRows =
					keywordMapper.selectList(
							new LambdaQueryWrapper<TradeRateLexiconKeyword>()
									.eq(TradeRateLexiconKeyword::getCompanyId, companyId)
									.eq(TradeRateLexiconKeyword::getLexiconId, row.getLexiconId())
									.orderByAsc(TradeRateLexiconKeyword::getId));
			for (TradeRateLexiconKeyword k : keywordRows) {
				keywords.add(k.getKeyword());
			}
		}
		m.put("goods", goods);
		m.put("keywords", keywords);
		return m;
	}

	private TradeRateLexicon load(long companyId, long lexiconId) {
		TradeRateLexicon row =
				lexiconMapper.selectOne(
						new LambdaQueryWrapper<TradeRateLexicon>()
								.eq(TradeRateLexicon::getCompanyId, companyId)
								.eq(TradeRateLexicon::getLexiconId, lexiconId));
		if (row == null) {
			throw new ResourceException("词条不存在");
		}
		return row;
	}

	private void assertNameUnique(long companyId, String type, String name, Long excludeId) {
		LambdaQueryWrapper<TradeRateLexicon> w =
				new LambdaQueryWrapper<TradeRateLexicon>()
						.eq(TradeRateLexicon::getCompanyId, companyId)
						.eq(TradeRateLexicon::getWordType, type)
						.eq(TradeRateLexicon::getWordName, name);
		if (excludeId != null) {
			w.ne(TradeRateLexicon::getLexiconId, excludeId);
		}
		if (lexiconMapper.selectCount(w) > 0) {
			throw new BadRequestException("词条名称已存在");
		}
	}

	private void assertGoodsExist(long companyId, List<Long> goodsIds) {
		for (Long goodsId : goodsIds) {
			if (lexiconMapper.countGoodsByCompany(companyId, goodsId) <= 0) {
				throw new BadRequestException("关联产品不存在");
			}
		}
	}

	private static void assertTypePayload(String type, List<Long> goodsIds, List<String> keywords) {
		if (!TradeRateLexiconType.isTag(type) && (!goodsIds.isEmpty() || !keywords.isEmpty())) {
			throw new BadRequestException("禁用词或敏感词不能关联产品或关键词");
		}
	}

	private static String requireType(Object raw) {
		if (raw == null || !StringUtils.hasText(String.valueOf(raw).trim())) {
			throw new BadRequestException("词条类型无效");
		}
		String type = String.valueOf(raw).trim();
		if (!TradeRateLexiconType.isValid(type)) {
			throw new BadRequestException("词条类型无效");
		}
		return type;
	}

	private static String requireName(Object raw) {
		if (raw == null || !StringUtils.hasText(String.valueOf(raw).trim())) {
			throw new BadRequestException("词条名称不能为空");
		}
		String name = String.valueOf(raw).trim();
		if (name.length() > NAME_MAX) {
			throw new BadRequestException("词条名称过长");
		}
		return name;
	}

	private static String parseRemark(Object raw) {
		if (raw == null) {
			return "";
		}
		String remark = String.valueOf(raw).trim();
		if (remark.length() > REMARK_MAX) {
			throw new BadRequestException("备注过长");
		}
		return remark;
	}

	private static List<Long> parseGoodsIds(Object raw) {
		if (raw == null) {
			return List.of();
		}
		if (!(raw instanceof List<?> list)) {
			throw new BadRequestException("关联产品格式错误");
		}
		Set<Long> ids = new LinkedHashSet<>();
		for (Object o : list) {
			if (o == null || !StringUtils.hasText(String.valueOf(o).trim())) {
				throw new BadRequestException("关联产品不存在");
			}
			try {
				long id = Long.parseLong(String.valueOf(o).trim());
				if (id < 1L) {
					throw new BadRequestException("关联产品不存在");
				}
				ids.add(id);
			} catch (NumberFormatException e) {
				throw new BadRequestException("关联产品不存在");
			}
		}
		return new ArrayList<>(ids);
	}

	private static List<String> parseKeywords(Object raw) {
		if (raw == null) {
			return List.of();
		}
		if (!(raw instanceof List<?> list)) {
			throw new BadRequestException("关键词格式错误");
		}
		List<String> out = new ArrayList<>();
		Set<String> normalized = new LinkedHashSet<>();
		for (Object o : list) {
			if (o == null || !StringUtils.hasText(String.valueOf(o).trim())) {
				throw new BadRequestException("关键词不能为空");
			}
			String keyword = String.valueOf(o).trim();
			if (keyword.length() > KEYWORD_MAX) {
				throw new BadRequestException("关键词过长");
			}
			String key = TradeRateLexiconMatch.normalize(keyword);
			if (!normalized.add(key)) {
				throw new BadRequestException("关键词重复");
			}
			out.add(keyword);
		}
		return out;
	}

	private static int now() {
		return (int) (System.currentTimeMillis() / 1000);
	}
}
