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

package cn.shopex.ecshopx.goods.service.items;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsRelCats;
import cn.shopex.ecshopx.goods.mapper.ItemsRelCatsMapper;
import cn.shopex.ecshopx.goods.repository.GoodsCategoryItemSortRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ItemsRelCatsWriteService {

	private final ItemsRelCatsRepository itemsRelCatsRepository;
	private final ItemsRelCatsMapper itemsRelCatsMapper;
	private final ItemsRelCatsWriteService self;
	private final ItemsRepository itemsRepository;
	private final GoodsCategoryItemSortRepository goodsCategoryItemSortRepository;

	public ItemsRelCatsWriteService(
			ItemsRelCatsRepository itemsRelCatsRepository,
			ItemsRelCatsMapper itemsRelCatsMapper,
			@Lazy ItemsRelCatsWriteService self) {
		this(itemsRelCatsRepository, itemsRelCatsMapper, self, null, null);
	}

	@Autowired
	public ItemsRelCatsWriteService(
			ItemsRelCatsRepository itemsRelCatsRepository,
			ItemsRelCatsMapper itemsRelCatsMapper,
			@Lazy ItemsRelCatsWriteService self,
			@Autowired(required = false) ItemsRepository itemsRepository,
			@Autowired(required = false) GoodsCategoryItemSortRepository goodsCategoryItemSortRepository) {
		this.itemsRelCatsRepository = itemsRelCatsRepository;
		this.itemsRelCatsMapper = itemsRelCatsMapper;
		this.self = self;
		this.itemsRepository = itemsRepository;
		this.goodsCategoryItemSortRepository = goodsCategoryItemSortRepository;
	}

	public void setItemsCategory(long companyId, long defaultItemId, List<Long> categoryIds) {
		if (categoryIds == null || categoryIds.isEmpty()) {
			return;
		}
		if (self != null) {
			self.setItemsCategoryBatch(companyId, List.of(defaultItemId), categoryIds);
		} else {
			setItemsCategoryBatch(companyId, List.of(defaultItemId), categoryIds);
		}
	}

	@Transactional(rollbackFor = Exception.class)
	public void setItemsCategoryBatch(long companyId, List<Long> itemIds, List<Long> categoryIds) {
		if (categoryIds == null || categoryIds.isEmpty()) {
			return;
		}
		if (itemIds == null || itemIds.isEmpty()) {
			return;
		}
		try {
			Set<Long> targetCatIds = new LinkedHashSet<>();
			for (Long catId : categoryIds) {
				if (catId != null && catId > 0L) {
					targetCatIds.add(catId);
				}
			}
			List<ItemsRelCats> existing = itemsRelCatsRepository.listByCompanyIdAndItemIdIn(companyId, itemIds);
			if (!existing.isEmpty()) {
				cleanupDetachedCategoryCustomSorts(companyId, existing, targetCatIds);
				itemsRelCatsRepository.deleteByCompanyIdAndItemIdIn(companyId, itemIds);
			}
			int now = (int) (System.currentTimeMillis() / 1000L);
			for (Long itemId : itemIds) {
				for (Long catId : targetCatIds) {
					ItemsRelCats row = new ItemsRelCats();
					row.setCompanyId(companyId);
					row.setItemId(itemId);
					row.setCategoryId(catId);
					row.setCreated(now);
					row.setUpdated(now);
					int n = itemsRelCatsMapper.insert(row);
					if (n <= 0) {
						throw new ResourceException("商品关联分类出错，请检查后重试");
					}
				}
			}
		} catch (DataAccessException | PersistenceException e) {
			log.warn("setItemsCategoryBatch persistence error", e);
			throw new ResourceException("商品关联分类出错，请检查后重试");
		}
	}

	private void cleanupDetachedCategoryCustomSorts(
			long companyId, List<ItemsRelCats> existing, Set<Long> targetCatIds) {
		if (itemsRepository == null || goodsCategoryItemSortRepository == null) {
			return;
		}
		Map<Long, Set<Long>> removedCatsByItemId = new HashMap<>();
		for (ItemsRelCats rel : existing) {
			if (rel == null || rel.getItemId() == null || rel.getCategoryId() == null) {
				continue;
			}
			if (!targetCatIds.contains(rel.getCategoryId())) {
				removedCatsByItemId
						.computeIfAbsent(rel.getItemId(), k -> new LinkedHashSet<>())
						.add(rel.getCategoryId());
			}
		}
		if (removedCatsByItemId.isEmpty()) {
			return;
		}
		List<Items> items = itemsRepository.listByCompanyAndItemIds(companyId, removedCatsByItemId.keySet());
		Map<Long, Long> goodsIdByItemId = new HashMap<>();
		for (Items it : items) {
			if (it != null && it.getItemId() != null) {
				long gid = it.getGoodsId() != null && it.getGoodsId() > 0L ? it.getGoodsId() : it.getItemId();
				goodsIdByItemId.put(it.getItemId(), gid);
			}
		}
		for (Map.Entry<Long, Set<Long>> e : removedCatsByItemId.entrySet()) {
			long gid = goodsIdByItemId.getOrDefault(e.getKey(), e.getKey());
			if (gid > 0L && !e.getValue().isEmpty()) {
				goodsCategoryItemSortRepository.deleteByCompanyGoodsIdsAndCategoryIds(
						companyId, Set.of(gid), e.getValue());
			}
		}
	}
}
