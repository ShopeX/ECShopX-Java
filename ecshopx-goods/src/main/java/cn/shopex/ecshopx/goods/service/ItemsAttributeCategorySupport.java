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
import cn.shopex.ecshopx.goods.repository.ItemsAttributeCategoriesRepository;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 商品参数（item_params）分类解析与校验：新建/编辑必填，且分类须属于当前公司。
 * 存量参数分类为空时，编辑保存同样在此被要求补齐（由调用方传入原值决定是否已满足）。
 */
@Component
public class ItemsAttributeCategorySupport {

	private final ItemsAttributeCategoriesRepository categoriesRepository;

	public ItemsAttributeCategorySupport(ItemsAttributeCategoriesRepository categoriesRepository) {
		this.categoriesRepository = categoriesRepository;
	}

	/** 从入参解析分类 id：优先 attribute_category_id，兼容 category_id；未传返回 null。 */
	public static Long parseCategoryId(Map<String, Object> input) {
		if (input == null) {
			return null;
		}
		Object raw = input.containsKey("attribute_category_id") ? input.get("attribute_category_id") : input.get("category_id");
		if (raw == null || !StringUtils.hasText(raw.toString())) {
			return null;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数分类无效");
		}
	}

	public static boolean hasCategoryKey(Map<String, Object> input) {
		return input != null && (input.containsKey("attribute_category_id") || input.containsKey("category_id"));
	}

	/**
	 * 校验并返回可落库的分类 id。
	 *
	 * @param inputCategoryId 本次入参分类（可空）
	 * @param existingCategoryId 原记录分类（更新时可空；新建传 null）
	 */
	public long requireCategory(long companyId, Long inputCategoryId, Long existingCategoryId) {
		Long categoryId = inputCategoryId != null ? inputCategoryId : existingCategoryId;
		if (categoryId == null || categoryId < 1) {
			throw new BadRequestException("请选择参数分类");
		}
		if (categoriesRepository.selectByCompanyAndId(companyId, categoryId) == null) {
			throw new BadRequestException("参数分类不存在");
		}
		return categoryId;
	}
}
