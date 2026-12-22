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
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.faq.GoodsFaq;
import cn.shopex.ecshopx.goods.domain.faq.GoodsFaqRelGoods;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.faq.GoodsFaqMapper;
import cn.shopex.ecshopx.goods.mapper.faq.GoodsFaqRelGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * C 端商品 FAQ 查询服务（仅返回 status=1 已发布）。
 *
 * <p>与管理端列表保持一致的四类传参规则：
 * 1) goods_id + faq_ids：查该商品关联的全部已发布 FAQ，命中 faq_ids 的按其顺序排前，其余按 id 倒序排后；
 * 2) goods_id（faq_ids 为空）：查该商品关联的全部已发布 FAQ，按 id 倒序排；
 * 3) 仅 faq_ids（未传 goods_id/item_id）：仅查 faq_ids 命中的已发布 FAQ，按 faq_ids 顺序排；
 * 4) 均未传：查当前公司全部已发布 FAQ，按 id 倒序排。
 */
@Service
public class GoodsFaqFrontService {

	private final GoodsFaqMapper faqMapper;
	private final GoodsFaqRelGoodsMapper relGoodsMapper;
	private final ItemsMapper itemsMapper;

	public GoodsFaqFrontService(
			GoodsFaqMapper faqMapper,
			GoodsFaqRelGoodsMapper relGoodsMapper,
			ItemsMapper itemsMapper) {
		this.faqMapper = faqMapper;
		this.relGoodsMapper = relGoodsMapper;
		this.itemsMapper = itemsMapper;
	}

	public Map<String, Object> listForFront(
			long companyId, Long goodsId, Long itemId, List<Long> faqIds) {
		Long resolvedGoodsId = resolveOptionalGoodsId(companyId, goodsId, itemId);
		List<Long> cleanFaqIds = GoodsFaqAdminService.cleanFaqIds(faqIds);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", resolvedGoodsId);

		LambdaQueryWrapper<GoodsFaq> wrapper =
				new LambdaQueryWrapper<GoodsFaq>()
						.eq(GoodsFaq::getCompanyId, companyId)
						.eq(GoodsFaq::getStatus, GoodsFaqAdminService.STATUS_PUBLISHED)
						.orderByDesc(GoodsFaq::getId);

		if (resolvedGoodsId != null) {
			List<GoodsFaqRelGoods> rels =
					relGoodsMapper.selectList(
							new LambdaQueryWrapper<GoodsFaqRelGoods>()
									.select(GoodsFaqRelGoods::getFaqId)
									.eq(GoodsFaqRelGoods::getCompanyId, companyId)
									.eq(GoodsFaqRelGoods::getGoodsId, resolvedGoodsId));
			Set<Long> relatedFaqIds = new HashSet<>();
			for (GoodsFaqRelGoods rel : rels) {
				if (rel.getFaqId() != null && rel.getFaqId() > 0) {
					relatedFaqIds.add(rel.getFaqId());
				}
			}
			if (relatedFaqIds.isEmpty()) {
				out.put("list", List.of());
				out.put("total", 0);
				return out;
			}
			wrapper.in(GoodsFaq::getId, relatedFaqIds);
		} else if (!cleanFaqIds.isEmpty()) {
			wrapper.in(GoodsFaq::getId, cleanFaqIds);
		}

		List<GoodsFaq> faqs = faqMapper.selectList(wrapper);
		List<GoodsFaq> sorted = sortFaqs(faqs, cleanFaqIds);

		List<Map<String, Object>> list = new ArrayList<>(sorted.size());
		for (GoodsFaq faq : sorted) {
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("id", faq.getId());
			row.put("question", faq.getQuestion());
			row.put("answer", faq.getAnswer());
			list.add(row);
		}
		out.put("list", list);
		out.put("total", list.size());
		return out;
	}

	private Long resolveOptionalGoodsId(long companyId, Long goodsId, Long itemId) {
		if (goodsId != null) {
			if (goodsId <= 0) {
				throw new BadRequestException("商品ID无效");
			}
			return goodsId;
		}
		if (itemId != null) {
			if (itemId <= 0) {
				throw new BadRequestException("商品ID无效");
			}
			Items item =
					itemsMapper.selectOne(
							new LambdaQueryWrapper<Items>()
									.eq(Items::getCompanyId, companyId)
									.eq(Items::getItemId, itemId)
									.last("LIMIT 1"));
			if (item == null) {
				throw new BadRequestException("商品不存在");
			}
			if (item.getGoodsId() != null && item.getGoodsId() > 0) {
				return item.getGoodsId();
			}
			return itemId;
		}
		return null;
	}

	private static List<GoodsFaq> sortFaqs(List<GoodsFaq> faqs, List<Long> orderedFaqIds) {
		if (faqs == null || faqs.isEmpty()) {
			return List.of();
		}
		Map<Long, Integer> orderIndex = new HashMap<>(orderedFaqIds.size() * 2);
		for (int i = 0; i < orderedFaqIds.size(); i++) {
			orderIndex.put(orderedFaqIds.get(i), i);
		}
		List<GoodsFaq> copy = new ArrayList<>(faqs);
		copy.sort(
				(a, b) -> {
					Long idA = a.getId() != null ? a.getId() : 0L;
					Long idB = b.getId() != null ? b.getId() : 0L;
					Integer idxA = orderIndex.get(idA);
					Integer idxB = orderIndex.get(idB);
					if (idxA != null && idxB != null) {
						return Integer.compare(idxA, idxB);
					}
					if (idxA != null) {
						return -1;
					}
					if (idxB != null) {
						return 1;
					}
					return Long.compare(idB, idA);
				});
		return copy;
	}
}
