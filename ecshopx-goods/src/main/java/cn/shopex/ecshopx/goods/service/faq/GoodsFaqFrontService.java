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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * C 端商品 FAQ：方式 B（纯白名单）。
 *
 * <p>只返回商品组件勾选的 faq_ids，且必须同时满足：已关联该 goods_id（goods_faq_rel_goods）
 * 且 status=1（已发布）。FAQ 页新关联但商品未勾选的，不自动展示；下架/未发布/已解绑/已删除
 * 的自动过滤。返回顺序严格按传入 faq_ids 顺序。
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
		long resolvedGoodsId = resolveGoodsId(companyId, goodsId, itemId);
		List<Long> cleanFaqIds = cleanFaqIds(faqIds);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", resolvedGoodsId);
		if (cleanFaqIds.isEmpty()) {
			out.put("list", List.of());
			out.put("total", 0);
			return out;
		}

		// 1) 关联池过滤：faq 必须仍关联该 goods_id
		List<GoodsFaqRelGoods> rels =
				relGoodsMapper.selectList(
						new LambdaQueryWrapper<GoodsFaqRelGoods>()
								.select(GoodsFaqRelGoods::getFaqId)
								.eq(GoodsFaqRelGoods::getCompanyId, companyId)
								.eq(GoodsFaqRelGoods::getGoodsId, resolvedGoodsId)
								.in(GoodsFaqRelGoods::getFaqId, cleanFaqIds));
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

		// 2) 状态过滤：仅已发布
		List<GoodsFaq> faqs =
				faqMapper.selectList(
						new LambdaQueryWrapper<GoodsFaq>()
								.eq(GoodsFaq::getCompanyId, companyId)
								.eq(GoodsFaq::getStatus, GoodsFaqAdminService.STATUS_PUBLISHED)
								.in(GoodsFaq::getId, relatedFaqIds));
		Map<Long, GoodsFaq> byId = new HashMap<>();
		for (GoodsFaq faq : faqs) {
			if (faq.getId() != null) {
				byId.put(faq.getId(), faq);
			}
		}

		// 3) 按组件 faq_ids 顺序保序输出
		List<Map<String, Object>> list = new ArrayList<>();
		for (Long faqId : cleanFaqIds) {
			GoodsFaq faq = byId.get(faqId);
			if (faq == null) {
				continue;
			}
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

	private long resolveGoodsId(long companyId, Long goodsId, Long itemId) {
		if (goodsId != null && goodsId > 0) {
			return goodsId;
		}
		if (itemId != null && itemId > 0) {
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
		throw new BadRequestException("商品ID无效");
	}

	private static List<Long> cleanFaqIds(List<Long> faqIds) {
		if (faqIds == null || faqIds.isEmpty()) {
			return List.of();
		}
		Set<Long> seen = new LinkedHashSet<>();
		for (Long id : faqIds) {
			if (id != null && id > 0) {
				seen.add(id);
			}
		}
		return new ArrayList<>(seen);
	}
}
