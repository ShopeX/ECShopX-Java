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

package cn.shopex.ecshopx.goods.service.detailad;

import cn.shopex.ecshopx.goods.domain.detailad.GoodsDetailAd;
import cn.shopex.ecshopx.goods.domain.detailad.GoodsDetailAdRelGoods;
import cn.shopex.ecshopx.goods.mapper.detailad.GoodsDetailAdMapper;
import cn.shopex.ecshopx.goods.mapper.detailad.GoodsDetailAdRelGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * C 端商品详情广告查询：允许多条命中，按 sort DESC、id DESC 返回全部。
 *
 * <p>命中条件：本公司、已发布、当前时间在有效期内（空界不限），且
 * 全部商品广告，或指定商品广告关联了当前 SPU 且（全规格 item_id=0 或指定了当前 SKU）。
 */
@Service
public class GoodsDetailAdFrontService {

	private final GoodsDetailAdMapper adMapper;
	private final GoodsDetailAdRelGoodsMapper relGoodsMapper;

	public GoodsDetailAdFrontService(
			GoodsDetailAdMapper adMapper, GoodsDetailAdRelGoodsMapper relGoodsMapper) {
		this.adMapper = adMapper;
		this.relGoodsMapper = relGoodsMapper;
	}

	public List<Map<String, Object>> listForDetail(long companyId, Long goodsId, Long itemId) {
		if (goodsId == null || goodsId <= 0) {
			return List.of();
		}
		long now = Instant.now().getEpochSecond();
		List<GoodsDetailAd> published =
				adMapper.selectList(
						new LambdaQueryWrapper<GoodsDetailAd>()
								.eq(GoodsDetailAd::getCompanyId, companyId)
								.eq(GoodsDetailAd::getStatus, GoodsDetailAdAdminService.STATUS_PUBLISHED)
								.and(
										w ->
												w.isNull(GoodsDetailAd::getStartTime)
														.or()
														.le(GoodsDetailAd::getStartTime, now))
								.and(
										w ->
												w.isNull(GoodsDetailAd::getEndTime)
														.or()
														.ge(GoodsDetailAd::getEndTime, now))
								.orderByDesc(GoodsDetailAd::getSort)
								.orderByDesc(GoodsDetailAd::getId));
		if (published.isEmpty()) {
			return List.of();
		}
		Set<Long> specifiedAdIds = specifiedAdIdsFor(companyId, goodsId, itemId);
		List<Map<String, Object>> out = new ArrayList<>(published.size());
		for (GoodsDetailAd ad : published) {
			boolean allGoods =
					ad.getGoodsScope() == null || ad.getGoodsScope() == GoodsDetailAdAdminService.SCOPE_ALL;
			if (!allGoods && !specifiedAdIds.contains(ad.getId())) {
				continue;
			}
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("id", ad.getId());
			row.put("name", ad.getName());
			row.put("position", ad.getPosition());
			row.put("image_url", ad.getImageUrl());
			row.put("link", ad.getLink());
			row.put("sort", ad.getSort());
			out.add(row);
		}
		return out;
	}

	private Set<Long> specifiedAdIdsFor(long companyId, Long goodsId, Long itemId) {
		LambdaQueryWrapper<GoodsDetailAdRelGoods> wrapper =
				new LambdaQueryWrapper<GoodsDetailAdRelGoods>()
						.select(GoodsDetailAdRelGoods::getAdId)
						.eq(GoodsDetailAdRelGoods::getCompanyId, companyId)
						.eq(GoodsDetailAdRelGoods::getGoodsId, goodsId);
		if (itemId != null && itemId > 0) {
			wrapper.in(GoodsDetailAdRelGoods::getItemId, List.of(0L, itemId));
		} else {
			wrapper.eq(GoodsDetailAdRelGoods::getItemId, 0L);
		}
		Set<Long> adIds = new HashSet<>();
		for (GoodsDetailAdRelGoods rel : relGoodsMapper.selectList(wrapper)) {
			if (rel.getAdId() != null && rel.getAdId() > 0) {
				adIds.add(rel.getAdId());
			}
		}
		return adIds;
	}
}
