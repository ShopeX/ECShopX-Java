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

package cn.shopex.ecshopx.goods.service;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeCategories;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeCategoriesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/** 商品参数分类管理：列表 / 新增 / 修改 / 删除（分类下有参数时禁止删除）。 */
@Service
public class ItemsAttributeCategoriesService {

	private final ItemsAttributeCategoriesRepository categoriesRepository;
	private final ItemsAttributesRepository itemsAttributesRepository;

	public ItemsAttributeCategoriesService(ItemsAttributeCategoriesRepository categoriesRepository,
			ItemsAttributesRepository itemsAttributesRepository) {
		this.categoriesRepository = categoriesRepository;
		this.itemsAttributesRepository = itemsAttributesRepository;
	}

	public Map<String, Object> list(long companyId) {
		List<ItemsAttributeCategories> rows = categoriesRepository.listByCompany(companyId);
		List<Map<String, Object>> list = new ArrayList<>();
		for (ItemsAttributeCategories row : rows) {
			list.add(toRowMap(row));
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("total_count", list.size());
		out.put("list", list);
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> create(long companyId, String categoryName) {
		String name = requireName(categoryName);
		if (categoriesRepository.existsByCompanyAndName(companyId, name, null)) {
			throw new ResourceException("参数分类名称不能重复");
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		ItemsAttributeCategories entity = new ItemsAttributeCategories();
		entity.setCompanyId(companyId);
		entity.setCategoryName(name);
		entity.setCreated(now);
		entity.setUpdated(now);
		categoriesRepository.insert(entity);
		if (entity.getAttributeCategoryId() == null) {
			throw new ResourceException("创建参数分类失败");
		}
		return toRowMap(entity);
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> update(long companyId, long attributeCategoryId, String categoryName) {
		ItemsAttributeCategories entity = categoriesRepository.selectByCompanyAndId(companyId, attributeCategoryId);
		if (entity == null) {
			throw new ResourceException("参数分类不存在");
		}
		String name = requireName(categoryName);
		if (categoriesRepository.existsByCompanyAndName(companyId, name, attributeCategoryId)) {
			throw new ResourceException("参数分类名称不能重复");
		}
		entity.setCategoryName(name);
		entity.setUpdated((int) (System.currentTimeMillis() / 1000L));
		categoriesRepository.updateById(entity);
		return toRowMap(entity);
	}

	@Transactional(rollbackFor = Exception.class)
	public void delete(long companyId, long attributeCategoryId) {
		if (categoriesRepository.selectByCompanyAndId(companyId, attributeCategoryId) == null) {
			throw new ResourceException("参数分类不存在");
		}
		if (itemsAttributesRepository.countByCompanyAndAttributeCategoryId(companyId, attributeCategoryId) > 0) {
			throw new ResourceException("该分类下有参数，请先处理关联的参数");
		}
		categoriesRepository.deleteByCompanyAndId(companyId, attributeCategoryId);
	}

	private static String requireName(String categoryName) {
		if (!StringUtils.hasText(categoryName)) {
			throw new BadRequestException("请填写分类名称");
		}
		return categoryName.trim();
	}

	static Map<String, Object> toRowMap(ItemsAttributeCategories row) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("attribute_category_id", row.getAttributeCategoryId());
		m.put("company_id", row.getCompanyId());
		m.put("category_name", row.getCategoryName());
		m.put("created", row.getCreated() != null ? row.getCreated() : 0);
		m.put("updated", row.getUpdated() != null ? row.getUpdated() : 0);
		return m;
	}
}
