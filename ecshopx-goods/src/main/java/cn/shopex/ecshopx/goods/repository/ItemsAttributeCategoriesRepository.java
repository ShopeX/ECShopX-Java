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

import cn.shopex.ecshopx.goods.domain.ItemsAttributeCategories;
import cn.shopex.ecshopx.goods.mapper.ItemsAttributeCategoriesMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
public class ItemsAttributeCategoriesRepository {

	private final ItemsAttributeCategoriesMapper mapper;

	public ItemsAttributeCategoriesRepository(ItemsAttributeCategoriesMapper mapper) {
		this.mapper = mapper;
	}

	public List<ItemsAttributeCategories> listByCompany(long companyId) {
		LambdaQueryWrapper<ItemsAttributeCategories> w = new LambdaQueryWrapper<>();
		w.eq(ItemsAttributeCategories::getCompanyId, companyId).orderByAsc(ItemsAttributeCategories::getCreated)
				.orderByAsc(ItemsAttributeCategories::getAttributeCategoryId);
		return mapper.selectList(w);
	}

	public List<ItemsAttributeCategories> listByCompanyAndIds(long companyId, Collection<Long> categoryIds) {
		if (categoryIds == null || categoryIds.isEmpty()) {
			return Collections.emptyList();
		}
		LambdaQueryWrapper<ItemsAttributeCategories> w = new LambdaQueryWrapper<>();
		w.eq(ItemsAttributeCategories::getCompanyId, companyId).in(ItemsAttributeCategories::getAttributeCategoryId, categoryIds);
		return mapper.selectList(w);
	}

	public ItemsAttributeCategories selectByCompanyAndId(long companyId, long attributeCategoryId) {
		LambdaQueryWrapper<ItemsAttributeCategories> w = new LambdaQueryWrapper<>();
		w.eq(ItemsAttributeCategories::getCompanyId, companyId)
				.eq(ItemsAttributeCategories::getAttributeCategoryId, attributeCategoryId);
		return mapper.selectOne(w);
	}

	public boolean existsByCompanyAndName(long companyId, String categoryName, Long excludeId) {
		if (!StringUtils.hasText(categoryName)) {
			return false;
		}
		LambdaQueryWrapper<ItemsAttributeCategories> w = new LambdaQueryWrapper<>();
		w.eq(ItemsAttributeCategories::getCompanyId, companyId).eq(ItemsAttributeCategories::getCategoryName, categoryName.trim());
		if (excludeId != null) {
			w.ne(ItemsAttributeCategories::getAttributeCategoryId, excludeId);
		}
		return mapper.selectCount(w) > 0;
	}

	public void insert(ItemsAttributeCategories entity) {
		mapper.insert(entity);
	}

	public void updateById(ItemsAttributeCategories entity) {
		mapper.updateById(entity);
	}

	public int deleteByCompanyAndId(long companyId, long attributeCategoryId) {
		LambdaQueryWrapper<ItemsAttributeCategories> w = new LambdaQueryWrapper<>();
		w.eq(ItemsAttributeCategories::getCompanyId, companyId)
				.eq(ItemsAttributeCategories::getAttributeCategoryId, attributeCategoryId);
		return mapper.delete(w);
	}
}
