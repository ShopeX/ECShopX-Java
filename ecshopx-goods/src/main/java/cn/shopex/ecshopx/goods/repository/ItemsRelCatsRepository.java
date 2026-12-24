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

import cn.shopex.ecshopx.goods.domain.ItemsRelCats;
import cn.shopex.ecshopx.goods.mapper.ItemsRelCatsMapper;
import cn.shopex.ecshopx.goods.repository.dto.SaleableCategoryPathRow;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsRelCatsRepository {

	private final ItemsRelCatsMapper mapper;

	public ItemsRelCatsRepository(ItemsRelCatsMapper mapper) {
		this.mapper = mapper;
	}

	/** category_id IN categoryIds 且 company_id 匹配；用于收集 item_id。 */
	public List<ItemsRelCats> listByCompanyIdAndCategoryIdIn(long companyId, Collection<Long> categoryIds) {
		if (categoryIds == null || categoryIds.isEmpty()) {
			return List.of();
		}
		LambdaQueryWrapper<ItemsRelCats> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelCats::getCompanyId, companyId).in(ItemsRelCats::getCategoryId, categoryIds);
		return mapper.selectList(w);
	}

	public List<ItemsRelCats> listByCompanyIdAndItemIdIn(long companyId, Collection<Long> itemIds) {
		if (itemIds == null || itemIds.isEmpty()) {
			return List.of();
		}
		LambdaQueryWrapper<ItemsRelCats> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelCats::getCompanyId, companyId).in(ItemsRelCats::getItemId, itemIds);
		return mapper.selectList(w);
	}

	/** company_id + category_id（单值，根待删类目）+ item_id IN itemIds；itemIds 为空时 no-op，返回 0。 */
	public int deleteByCompanyIdAndCategoryIdAndItemIdIn(long companyId, long categoryId, Collection<Long> itemIds) {
		if (itemIds == null || itemIds.isEmpty()) {
			return 0;
		}
		LambdaQueryWrapper<ItemsRelCats> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelCats::getCompanyId, companyId).eq(ItemsRelCats::getCategoryId, categoryId)
				.in(ItemsRelCats::getItemId, itemIds);
		return mapper.delete(w);
	}

	public int deleteByCompanyIdAndItemIdIn(long companyId, Collection<Long> itemIds) {
		if (itemIds == null || itemIds.isEmpty()) {
			return 0;
		}
		LambdaQueryWrapper<ItemsRelCats> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelCats::getCompanyId, companyId).in(ItemsRelCats::getItemId, itemIds);
		return mapper.delete(w);
	}

	public List<ItemsRelCats> listByCompanyIdAndItemId(long companyId, long itemId) {
		LambdaQueryWrapper<ItemsRelCats> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelCats::getCompanyId, companyId).eq(ItemsRelCats::getItemId, itemId);
		return mapper.selectList(w);
	}

	public void insert(ItemsRelCats row) {
		mapper.insert(row);
	}

	public int deleteByCompanyIdAndItemIdAndCategoryIdIn(long companyId, long itemId, Collection<Long> categoryIds) {
		if (categoryIds == null || categoryIds.isEmpty()) {
			return 0;
		}
		LambdaQueryWrapper<ItemsRelCats> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelCats::getCompanyId, companyId).eq(ItemsRelCats::getItemId, itemId).in(ItemsRelCats::getCategoryId, categoryIds);
		return mapper.delete(w);
	}

	/**
	 * 查询存在可售商品的销售分类 ID 集合（含 {@code path} 中的全部上级父分类 ID）。
	 * {@code distributorId > 0} 时按门店可售（门店上架表或门店自有商品）统计；否则按主站（{@code items.distributor_id = 0}）在售商品统计。
	 */
	public Set<Long> listSaleableCategoryIdsWithAncestors(long companyId, long distributorId) {
		if (companyId <= 0L) {
			return Set.of();
		}
		List<SaleableCategoryPathRow> rows = distributorId > 0L
				? mapper.selectStoreSaleableCategoryPaths(companyId, distributorId)
				: mapper.selectHqSaleableCategoryPaths(companyId);
		return expandCategoryIdsWithPathAncestors(rows);
	}

	/**
	 * 查询门店可售商品所属的一级销售分类 ID 列表（供 {@code categorylevel} 扁平接口使用）。
	 */
	public List<Long> listStoreSaleableTopCategoryIds(long companyId, long distributorId) {
		if (companyId <= 0L || distributorId <= 0L) {
			return List.of();
		}
		List<SaleableCategoryPathRow> rows = mapper.selectStoreSaleableCategoryPaths(companyId, distributorId);
		if (rows == null || rows.isEmpty()) {
			return List.of();
		}
		Set<Long> topIds = new LinkedHashSet<>();
		for (SaleableCategoryPathRow row : rows) {
			if (row == null) {
				continue;
			}
			Long topId = extractTopCategoryId(row);
			if (topId != null && topId > 0L) {
				topIds.add(topId);
			}
		}
		return List.copyOf(topIds);
	}

	static Set<Long> expandCategoryIdsWithPathAncestors(List<SaleableCategoryPathRow> rows) {
		if (rows == null || rows.isEmpty()) {
			return Set.of();
		}
		Set<Long> ids = new LinkedHashSet<>();
		for (SaleableCategoryPathRow row : rows) {
			if (row == null) {
				continue;
			}
			if (row.getCategoryId() != null && row.getCategoryId() > 0L) {
				ids.add(row.getCategoryId());
			}
			String path = row.getPath();
			if (path != null && !path.isBlank()) {
				for (String seg : path.split(",")) {
					String trimmed = seg.trim();
					if (trimmed.isEmpty()) {
						continue;
					}
					try {
						long pid = Long.parseLong(trimmed);
						if (pid > 0L) {
							ids.add(pid);
						}
					} catch (NumberFormatException ignored) {
						// 忽略非法段
					}
				}
			}
		}
		return ids.isEmpty() ? Set.of() : Set.copyOf(ids);
	}

	private static Long extractTopCategoryId(SaleableCategoryPathRow row) {
		Long catId = row.getCategoryId();
		Long parentId = row.getParentId();
		if (parentId != null && parentId == 0L) {
			return catId != null && catId > 0L ? catId : null;
		}
		String path = row.getPath();
		if (path != null && !path.isBlank()) {
			for (String seg : path.split(",")) {
				String trimmed = seg.trim();
				if (trimmed.isEmpty()) {
					continue;
				}
				try {
					long pid = Long.parseLong(trimmed);
					if (pid > 0L) {
						return pid;
					}
				} catch (NumberFormatException ignored) {
					// 继续尝试后续段
				}
			}
		}
		if (parentId == null && catId != null && catId > 0L) {
			return catId;
		}
		return null;
	}
}
