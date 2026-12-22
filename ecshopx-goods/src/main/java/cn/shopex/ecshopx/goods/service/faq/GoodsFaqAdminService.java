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

package cn.shopex.ecshopx.goods.service.faq;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.faq.GoodsFaq;
import cn.shopex.ecshopx.goods.domain.faq.GoodsFaqRelGoods;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.faq.GoodsFaqMapper;
import cn.shopex.ecshopx.goods.mapper.faq.GoodsFaqRelGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class GoodsFaqAdminService {

	public static final int STATUS_UNPUBLISHED = 0;
	public static final int STATUS_PUBLISHED = 1;
	public static final int STATUS_OFFLINE = 2;

	private static final int DEFAULT_PAGE_SIZE = 10;
	private static final int DEFAULT_GOODS_PAGE_SIZE = 20;
	private static final int MAX_PAGE_SIZE = 100;
	private static final int MAX_QUESTION_LENGTH = 255;

	private final GoodsFaqMapper faqMapper;
	private final GoodsFaqRelGoodsMapper relGoodsMapper;
	private final ItemsMapper itemsMapper;

	public GoodsFaqAdminService(
			GoodsFaqMapper faqMapper,
			GoodsFaqRelGoodsMapper relGoodsMapper,
			ItemsMapper itemsMapper) {
		this.faqMapper = faqMapper;
		this.relGoodsMapper = relGoodsMapper;
		this.itemsMapper = itemsMapper;
	}

	public Map<String, Object> list(
			long companyId,
			String question,
			String answer,
			Long goodsId,
			Integer status,
			int page,
			int pageSize) {
		return list(companyId, question, answer, goodsId, null, status, page, pageSize);
	}

	public Map<String, Object> list(
			long companyId,
			String question,
			String answer,
			Long goodsId,
			List<Long> faqIds,
			Integer status,
			int page,
			int pageSize) {
		int p = Math.max(1, page);
		int ps = boundedPageSize(pageSize, DEFAULT_PAGE_SIZE);

		if (status != null && !isValidStatus(status)) {
			throw new BadRequestException("状态参数无效");
		}
		List<Long> cleanFaqIds = cleanFaqIds(faqIds);

		Set<Long> filterFaqIds = null;
		if (goodsId != null) {
			if (goodsId <= 0) {
				throw new BadRequestException("关联商品ID无效");
			}
			List<GoodsFaqRelGoods> rels =
					relGoodsMapper.selectList(
							new LambdaQueryWrapper<GoodsFaqRelGoods>()
									.select(GoodsFaqRelGoods::getFaqId)
									.eq(GoodsFaqRelGoods::getCompanyId, companyId)
									.eq(GoodsFaqRelGoods::getGoodsId, goodsId));
			filterFaqIds =
					rels.stream()
							.map(GoodsFaqRelGoods::getFaqId)
							.filter(id -> id != null && id > 0)
							.collect(Collectors.toSet());
			if (filterFaqIds.isEmpty()) {
				return emptyPage(p, ps);
			}
		} else if (!cleanFaqIds.isEmpty()) {
			filterFaqIds = new LinkedHashSet<>(cleanFaqIds);
		}

		LambdaQueryWrapper<GoodsFaq> wrapper =
				new LambdaQueryWrapper<GoodsFaq>().eq(GoodsFaq::getCompanyId, companyId);
		if (status != null) {
			wrapper.eq(GoodsFaq::getStatus, status);
		}
		if (filterFaqIds != null) {
			wrapper.in(GoodsFaq::getId, filterFaqIds);
		}
		if (StringUtils.hasText(question)) {
			wrapper.like(GoodsFaq::getQuestion, question.trim());
		}
		if (StringUtils.hasText(answer)) {
			wrapper.like(GoodsFaq::getAnswer, answer.trim());
		}
		if (!cleanFaqIds.isEmpty()) {
			wrapper.last(buildPriorityOrderBySql(cleanFaqIds));
		} else {
			wrapper.orderByDesc(GoodsFaq::getId);
		}

		Page<GoodsFaq> result = faqMapper.selectPage(new Page<>(p, ps), wrapper);
		List<GoodsFaq> records = result.getRecords();
		Map<Long, Long> goodsCountMap = countGoodsByFaqIds(companyId, records);

		List<Map<String, Object>> rows = new ArrayList<>(records.size());
		for (GoodsFaq faq : records) {
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("id", faq.getId());
			row.put("question", faq.getQuestion());
			row.put("answer", faq.getAnswer());
			row.put("status", faq.getStatus());
			row.put("goods_count", goodsCountMap.getOrDefault(faq.getId(), 0L));
			row.put("created", faq.getCreated());
			row.put("updated", faq.getUpdated());
			rows.add(row);
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("list", rows);
		out.put("total", result.getTotal());
		out.put("page", p);
		out.put("pageSize", ps);
		return out;
	}

	public Map<String, Object> detail(long companyId, long id) {
		GoodsFaq faq = requireFaq(companyId, id);
		List<GoodsFaqRelGoods> rels =
				relGoodsMapper.selectList(
						new LambdaQueryWrapper<GoodsFaqRelGoods>()
								.eq(GoodsFaqRelGoods::getCompanyId, companyId)
								.eq(GoodsFaqRelGoods::getFaqId, id)
								.orderByAsc(GoodsFaqRelGoods::getId));
		List<Long> goodsIds =
				rels.stream().map(GoodsFaqRelGoods::getGoodsId).collect(Collectors.toList());
		Map<Long, Items> displayByGoodsId = loadDisplayItemsByGoodsId(companyId, goodsIds);
		List<Map<String, Object>> goodsList = buildGoodsViewList(goodsIds, displayByGoodsId);

		Map<String, Object> out = toSummaryMap(faq, goodsIds);
		out.put("goods_list", goodsList);
		return out;
	}

	public Map<String, Object> listGoods(long companyId, long id, int page, int pageSize) {
		requireFaq(companyId, id);
		int p = Math.max(1, page);
		int ps = boundedPageSize(pageSize, DEFAULT_GOODS_PAGE_SIZE);

		Page<GoodsFaqRelGoods> relPage =
				relGoodsMapper.selectPage(
						new Page<>(p, ps),
						new LambdaQueryWrapper<GoodsFaqRelGoods>()
								.eq(GoodsFaqRelGoods::getCompanyId, companyId)
								.eq(GoodsFaqRelGoods::getFaqId, id)
								.orderByAsc(GoodsFaqRelGoods::getId));
		List<Long> goodsIds =
				relPage.getRecords().stream()
						.map(GoodsFaqRelGoods::getGoodsId)
						.collect(Collectors.toList());
		Map<Long, Items> displayByGoodsId = loadDisplayItemsByGoodsId(companyId, goodsIds);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("list", buildGoodsViewList(goodsIds, displayByGoodsId));
		out.put("total", relPage.getTotal());
		out.put("page", p);
		out.put("pageSize", ps);
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> create(
			long companyId, String question, String answer, List<Long> goodsIds) {
		String cleanQuestion = validateQuestion(question);
		String cleanAnswer = validateAnswer(answer);
		List<Long> cleanGoodsIds = validateAndResolveGoodsIds(companyId, goodsIds);

		int now = nowSeconds();
		GoodsFaq faq = new GoodsFaq();
		faq.setCompanyId(companyId);
		faq.setQuestion(cleanQuestion);
		faq.setAnswer(cleanAnswer);
		faq.setStatus(STATUS_UNPUBLISHED);
		faq.setCreated(now);
		faq.setUpdated(now);
		faqMapper.insert(faq);

		insertRelGoods(companyId, faq.getId(), cleanGoodsIds, now);
		return toSummaryMap(faq, cleanGoodsIds);
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> update(
			long companyId, long id, String question, String answer, List<Long> goodsIds) {
		GoodsFaq existing = requireFaq(companyId, id);
		String cleanQuestion = validateQuestion(question);
		String cleanAnswer = validateAnswer(answer);
		List<Long> cleanGoodsIds = validateAndResolveGoodsIds(companyId, goodsIds);

		int now = nowSeconds();
		existing.setQuestion(cleanQuestion);
		existing.setAnswer(cleanAnswer);
		existing.setUpdated(now);
		faqMapper.updateById(existing);

		relGoodsMapper.delete(
				new LambdaQueryWrapper<GoodsFaqRelGoods>()
						.eq(GoodsFaqRelGoods::getCompanyId, companyId)
						.eq(GoodsFaqRelGoods::getFaqId, id));
		insertRelGoods(companyId, id, cleanGoodsIds, now);
		return toSummaryMap(existing, cleanGoodsIds);
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> updateStatus(long companyId, long id, Integer targetStatus) {
		GoodsFaq existing = requireFaq(companyId, id);
		if (targetStatus == null
				|| (targetStatus != STATUS_PUBLISHED && targetStatus != STATUS_OFFLINE)) {
			throw new BadRequestException("目标状态仅支持 1(已发布) 或 2(已下架)");
		}
		Integer currentStatus = existing.getStatus();
		if (currentStatus != null
				&& currentStatus == STATUS_UNPUBLISHED
				&& targetStatus == STATUS_OFFLINE) {
			throw new BadRequestException("未发布状态不能下架");
		}

		int now = nowSeconds();
		existing.setStatus(targetStatus);
		existing.setUpdated(now);
		faqMapper.updateById(existing);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("id", existing.getId());
		out.put("status", existing.getStatus());
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> delete(long companyId, long id) {
		requireFaq(companyId, id);
		relGoodsMapper.delete(
				new LambdaQueryWrapper<GoodsFaqRelGoods>()
						.eq(GoodsFaqRelGoods::getCompanyId, companyId)
						.eq(GoodsFaqRelGoods::getFaqId, id));
		faqMapper.delete(
				new LambdaQueryWrapper<GoodsFaq>()
						.eq(GoodsFaq::getCompanyId, companyId)
						.eq(GoodsFaq::getId, id));
		return Map.of("id", id);
	}

	private GoodsFaq requireFaq(long companyId, long id) {
		if (id <= 0) {
			throw new ResourceException("FAQ不存在");
		}
		GoodsFaq faq =
				faqMapper.selectOne(
						new LambdaQueryWrapper<GoodsFaq>()
								.eq(GoodsFaq::getCompanyId, companyId)
								.eq(GoodsFaq::getId, id));
		if (faq == null) {
			throw new ResourceException("FAQ不存在");
		}
		return faq;
	}

	private String validateQuestion(String question) {
		if (!StringUtils.hasText(question)) {
			throw new BadRequestException("问题不能为空");
		}
		String trimmed = question.trim();
		if (trimmed.length() > MAX_QUESTION_LENGTH) {
			throw new BadRequestException("问题长度不能超过255个字符");
		}
		return trimmed;
	}

	private String validateAnswer(String answer) {
		if (!StringUtils.hasText(answer)) {
			throw new BadRequestException("回答不能为空");
		}
		return answer.trim();
	}

	private List<Long> validateAndResolveGoodsIds(long companyId, List<Long> rawGoodsIds) {
		if (rawGoodsIds == null || rawGoodsIds.isEmpty()) {
			throw new BadRequestException("请选择关联商品");
		}
		Set<Long> unique = new LinkedHashSet<>();
		for (Long goodsId : rawGoodsIds) {
			if (goodsId == null || goodsId <= 0) {
				throw new BadRequestException("关联商品ID无效");
			}
			unique.add(goodsId);
		}
		List<Items> matched =
				itemsMapper.selectList(
						new LambdaQueryWrapper<Items>()
								.select(Items::getGoodsId)
								.eq(Items::getCompanyId, companyId)
								.in(Items::getGoodsId, unique));
		Set<Long> existingGoodsIds = new HashSet<>();
		for (Items item : matched) {
			if (item.getGoodsId() != null && item.getGoodsId() > 0) {
				existingGoodsIds.add(item.getGoodsId());
			}
		}
		List<Long> missing = new ArrayList<>();
		for (Long goodsId : unique) {
			if (!existingGoodsIds.contains(goodsId)) {
				missing.add(goodsId);
			}
		}
		if (!missing.isEmpty()) {
			throw new BadRequestException("存在无效的商品ID: " + missing);
		}
		return new ArrayList<>(unique);
	}

	private void insertRelGoods(long companyId, long faqId, List<Long> goodsIds, int now) {
		for (Long goodsId : goodsIds) {
			GoodsFaqRelGoods rel = new GoodsFaqRelGoods();
			rel.setCompanyId(companyId);
			rel.setFaqId(faqId);
			rel.setGoodsId(goodsId);
			rel.setCreated(now);
			relGoodsMapper.insert(rel);
		}
	}

	private Map<Long, Long> countGoodsByFaqIds(long companyId, List<GoodsFaq> faqs) {
		if (faqs == null || faqs.isEmpty()) {
			return Map.of();
		}
		List<Long> faqIds =
				faqs.stream().map(GoodsFaq::getId).filter(id -> id != null && id > 0).toList();
		if (faqIds.isEmpty()) {
			return Map.of();
		}
		List<GoodsFaqRelGoods> rels =
				relGoodsMapper.selectList(
						new LambdaQueryWrapper<GoodsFaqRelGoods>()
								.select(GoodsFaqRelGoods::getFaqId)
								.eq(GoodsFaqRelGoods::getCompanyId, companyId)
								.in(GoodsFaqRelGoods::getFaqId, faqIds));
		Map<Long, Long> counts = new HashMap<>();
		for (GoodsFaqRelGoods rel : rels) {
			if (rel.getFaqId() != null) {
				counts.merge(rel.getFaqId(), 1L, Long::sum);
			}
		}
		return counts;
	}

	private Map<Long, Items> loadDisplayItemsByGoodsId(long companyId, Collection<Long> goodsIds) {
		if (goodsIds == null || goodsIds.isEmpty()) {
			return Map.of();
		}
		Set<Long> ids = new HashSet<>();
		for (Long id : goodsIds) {
			if (id != null && id > 0) {
				ids.add(id);
			}
		}
		if (ids.isEmpty()) {
			return Map.of();
		}
		List<Items> rows =
				itemsMapper.selectList(
						new LambdaQueryWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.in(Items::getGoodsId, ids)
								.orderByDesc(Items::getIsDefault)
								.orderByAsc(Items::getItemId));
		Map<Long, Items> byGoodsId = new LinkedHashMap<>();
		for (Items row : rows) {
			Long goodsId = row.getGoodsId();
			if (goodsId != null && goodsId > 0) {
				byGoodsId.putIfAbsent(goodsId, row);
			}
		}
		return byGoodsId;
	}

	private List<Map<String, Object>> buildGoodsViewList(
			List<Long> goodsIds, Map<Long, Items> displayByGoodsId) {
		List<Map<String, Object>> list = new ArrayList<>(goodsIds.size());
		for (Long goodsId : goodsIds) {
			Items item = displayByGoodsId.get(goodsId);
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("goods_id", goodsId);
			if (item != null) {
				row.put("item_id", item.getItemId());
				row.put("item_name", item.getItemName());
				row.put("item_bn", item.getItemBn());
				row.put("goods_bn", item.getGoodsBn());
				row.put("pics", item.getPics());
				row.put("price", item.getPrice());
				row.put("approve_status", item.getApproveStatus());
			} else {
				row.put("item_id", null);
				row.put("item_name", null);
				row.put("item_bn", null);
				row.put("goods_bn", null);
				row.put("pics", null);
				row.put("price", null);
				row.put("approve_status", null);
			}
			list.add(row);
		}
		return list;
	}

	private Map<String, Object> toSummaryMap(GoodsFaq faq, List<Long> goodsIds) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("id", faq.getId());
		out.put("question", faq.getQuestion());
		out.put("answer", faq.getAnswer());
		out.put("status", faq.getStatus());
		out.put("goods_count", (long) goodsIds.size());
		out.put("goods_ids", goodsIds);
		out.put("created", faq.getCreated());
		out.put("updated", faq.getUpdated());
		return out;
	}

	private Map<String, Object> emptyPage(int page, int pageSize) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("list", List.of());
		out.put("total", 0L);
		out.put("page", page);
		out.put("pageSize", pageSize);
		return out;
	}

	private static boolean isValidStatus(int status) {
		return status == STATUS_UNPUBLISHED || status == STATUS_PUBLISHED || status == STATUS_OFFLINE;
	}

	private static int boundedPageSize(int pageSize, int defaultSize) {
		int size = pageSize <= 0 ? defaultSize : pageSize;
		return Math.min(MAX_PAGE_SIZE, Math.max(1, size));
	}

	private static int nowSeconds() {
		return (int) Instant.now().getEpochSecond();
	}

	static List<Long> cleanFaqIds(List<Long> faqIds) {
		if (faqIds == null || faqIds.isEmpty()) {
			return List.of();
		}
		Set<Long> seen = new LinkedHashSet<>();
		for (Long id : faqIds) {
			if (id == null || id <= 0) {
				throw new BadRequestException("faq_ids 参数无效");
			}
			seen.add(id);
		}
		return new ArrayList<>(seen);
	}

	static String buildPriorityOrderBySql(List<Long> orderedFaqIds) {
		StringBuilder sb = new StringBuilder("ORDER BY CASE id");
		for (int i = 0; i < orderedFaqIds.size(); i++) {
			sb.append(" WHEN ").append(orderedFaqIds.get(i)).append(" THEN ").append(i);
		}
		sb.append(" ELSE ").append(orderedFaqIds.size()).append(" END ASC, id DESC");
		return sb.toString();
	}
}
