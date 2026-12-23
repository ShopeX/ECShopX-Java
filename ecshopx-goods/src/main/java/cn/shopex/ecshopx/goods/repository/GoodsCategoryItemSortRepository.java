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

package cn.shopex.ecshopx.goods.repository;

import cn.shopex.ecshopx.goods.domain.GoodsCategoryItemSort;
import cn.shopex.ecshopx.goods.mapper.GoodsCategoryItemSortMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class GoodsCategoryItemSortRepository {

	private final GoodsCategoryItemSortMapper mapper;

	public GoodsCategoryItemSortRepository(GoodsCategoryItemSortMapper mapper) {
		this.mapper = mapper;
	}

	/** 按 {@code custom_sort ASC, id ASC} 查询指定三级分类已配置的商品自定义排序。 */
	public List<GoodsCategoryItemSort> listByCompanyAndCategoryOrdered(long companyId, long categoryId) {
		if (companyId <= 0L || categoryId <= 0L) {
			return List.of();
		}
		LambdaQueryWrapper<GoodsCategoryItemSort> w = new LambdaQueryWrapper<>();
		w.eq(GoodsCategoryItemSort::getCompanyId, companyId)
				.eq(GoodsCategoryItemSort::getCategoryId, categoryId)
				.orderByAsc(GoodsCategoryItemSort::getCustomSort)
				.orderByAsc(GoodsCategoryItemSort::getId);
		return mapper.selectList(w);
	}

	public int deleteByCompanyAndCategory(long companyId, long categoryId) {
		if (companyId <= 0L || categoryId <= 0L) {
			return 0;
		}
		LambdaQueryWrapper<GoodsCategoryItemSort> w = new LambdaQueryWrapper<>();
		w.eq(GoodsCategoryItemSort::getCompanyId, companyId).eq(GoodsCategoryItemSort::getCategoryId, categoryId);
		return mapper.delete(w);
	}

	public int deleteByCompanyAndCategoryIdIn(long companyId, Collection<Long> categoryIds) {
		if (companyId <= 0L || categoryIds == null || categoryIds.isEmpty()) {
			return 0;
		}
		LambdaQueryWrapper<GoodsCategoryItemSort> w = new LambdaQueryWrapper<>();
		w.eq(GoodsCategoryItemSort::getCompanyId, companyId).in(GoodsCategoryItemSort::getCategoryId, categoryIds);
		return mapper.delete(w);
	}

	public int deleteByCompanyAndGoodsId(long companyId, long goodsId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return 0;
		}
		LambdaQueryWrapper<GoodsCategoryItemSort> w = new LambdaQueryWrapper<>();
		w.eq(GoodsCategoryItemSort::getCompanyId, companyId).eq(GoodsCategoryItemSort::getGoodsId, goodsId);
		return mapper.delete(w);
	}

	public int deleteByCompanyGoodsIdsAndCategoryIds(
			long companyId, Collection<Long> goodsIds, Collection<Long> categoryIds) {
		if (companyId <= 0L
				|| goodsIds == null
				|| goodsIds.isEmpty()
				|| categoryIds == null
				|| categoryIds.isEmpty()) {
			return 0;
		}
		LambdaQueryWrapper<GoodsCategoryItemSort> w = new LambdaQueryWrapper<>();
		w.eq(GoodsCategoryItemSort::getCompanyId, companyId)
				.in(GoodsCategoryItemSort::getGoodsId, goodsIds)
				.in(GoodsCategoryItemSort::getCategoryId, categoryIds);
		return mapper.delete(w);
	}

	public void insert(GoodsCategoryItemSort row) {
		mapper.insert(row);
	}
}
