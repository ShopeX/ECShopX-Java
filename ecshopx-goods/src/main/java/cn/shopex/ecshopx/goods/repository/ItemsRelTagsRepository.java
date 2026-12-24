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

import cn.shopex.ecshopx.goods.domain.ItemsRelTags;
import cn.shopex.ecshopx.goods.mapper.ItemsRelTagsMapper;
import cn.shopex.ecshopx.goods.repository.dto.RelItemTagNameRow;
import cn.shopex.ecshopx.goods.repository.dto.RelTagGoodsCountRow;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Repository;

@Repository
public class ItemsRelTagsRepository {

	private final ItemsRelTagsMapper mapper;

	public ItemsRelTagsRepository(ItemsRelTagsMapper mapper) {
		this.mapper = mapper;
	}

	/** 标签关联商品分页：按关联记录 id 升序（与关联写入顺序一致），total 即列表页「关联商品 N 件」。 */
	public IPage<ItemsRelTags> pageByCompanyIdAndTagId(long companyId, long tagId, int page, int pageSize) {
		Page<ItemsRelTags> pageReq = new Page<>(page, pageSize);
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId)
				.eq(ItemsRelTags::getTagId, tagId)
				.orderByAsc(ItemsRelTags::getId)
				.select(ItemsRelTags::getId, ItemsRelTags::getItemId);
		return mapper.selectPage(pageReq, w);
	}

	/** 按商户与商品列表（OR：命中任一 item_id）查关联的去重 tag_id。 */
	public List<Long> listTagIdsByCompanyIdAndItemIds(long companyId, Collection<Long> itemIds) {
		if (itemIds == null || itemIds.isEmpty()) {
			return List.of();
		}
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId);
		if (itemIds.size() == 1) {
			w.eq(ItemsRelTags::getItemId, itemIds.iterator().next());
		} else {
			w.in(ItemsRelTags::getItemId, itemIds);
		}
		w.select(ItemsRelTags::getTagId);
		List<ItemsRelTags> rows = mapper.selectList(w);
		if (rows == null || rows.isEmpty()) {
			return List.of();
		}
		Set<Long> seen = new LinkedHashSet<>();
		for (ItemsRelTags row : rows) {
			if (row != null && row.getTagId() != null) {
				seen.add(row.getTagId());
			}
		}
		return new ArrayList<>(seen);
	}

	/**
	 * 商品编辑切换 default_item_id 时，将旧默认 SKU 上的标签关联迁移到新默认 SKU；
	 * 若新默认 SKU 已存在同 tag_id，先删冲突旧行再更新剩余行，避免唯一键 (tag_id, company_id, item_id) 冲突。
	 */
	public void migrateItemId(long companyId, long oldItemId, long newItemId) {
		if (oldItemId <= 0L || newItemId <= 0L || oldItemId == newItemId) {
			return;
		}
		List<ItemsRelTags> oldRows = listRowsByCompanyIdAndItemIdIn(companyId, List.of(oldItemId));
		if (oldRows == null || oldRows.isEmpty()) {
			return;
		}
		List<ItemsRelTags> newRows = listRowsByCompanyIdAndItemIdIn(companyId, List.of(newItemId));
		Set<Long> existingNewTagIds = new LinkedHashSet<>();
		if (newRows != null) {
			for (ItemsRelTags r : newRows) {
				if (r != null && r.getTagId() != null) {
					existingNewTagIds.add(r.getTagId());
				}
			}
		}
		List<Long> duplicateRowIds = new ArrayList<>();
		for (ItemsRelTags r : oldRows) {
			if (r != null && r.getId() != null && r.getTagId() != null && existingNewTagIds.contains(r.getTagId())) {
				duplicateRowIds.add(r.getId());
			}
		}
		if (!duplicateRowIds.isEmpty()) {
			mapper.deleteByIds(duplicateRowIds);
		}
		LambdaUpdateWrapper<ItemsRelTags> uw = new LambdaUpdateWrapper<>();
		uw.eq(ItemsRelTags::getCompanyId, companyId)
				.eq(ItemsRelTags::getItemId, oldItemId)
				.set(ItemsRelTags::getItemId, newItemId);
		mapper.update(null, uw);
	}

	/** 批量按标签统计已关联商品数（与 {@link #pageByCompanyIdAndTagId} total 口径一致）。 */
	public Map<Long, Long> countGoodsByCompanyIdAndTagIds(long companyId, Collection<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return Map.of();
		}
		List<RelTagGoodsCountRow> rows = mapper.selectGoodsCountsByCompanyIdAndTagIds(companyId, tagIds);
		if (rows == null || rows.isEmpty()) {
			return Map.of();
		}
		Map<Long, Long> out = new LinkedHashMap<>();
		for (RelTagGoodsCountRow row : rows) {
			if (row != null && row.getTagId() != null) {
				out.put(row.getTagId(), row.getGoodsCount() != null ? row.getGoodsCount() : 0L);
			}
		}
		return out;
	}

	public long countByCompanyIdAndTagId(long companyId, long tagId) {
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId).eq(ItemsRelTags::getTagId, tagId);
		return mapper.selectCount(w);
	}

	public int deleteByCompanyIdAndTagId(long companyId, long tagId) {
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId).eq(ItemsRelTags::getTagId, tagId);
		return mapper.delete(w);
	}

	/** 商品列表 enrichment：需完整关联行，不加行数上限。 */
	public List<ItemsRelTags> listRowsByCompanyIdAndItemIdIn(long companyId, Collection<Long> itemIds) {
		if (itemIds == null || itemIds.isEmpty()) {
			return List.of();
		}
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId).in(ItemsRelTags::getItemId, itemIds);
		return mapper.selectList(w);
	}

	/** 标签关联批量查询（有上限，与历史实现一致）。 */
	public List<ItemsRelTags> getLists(long companyId, Collection<Long> itemIds) {
		if (itemIds == null || itemIds.isEmpty()) {
			return List.of();
		}
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId).in(ItemsRelTags::getItemId, itemIds).last("LIMIT 1000");
		return mapper.selectList(w);
	}

	public ItemsRelTags getInfo(long companyId, long itemId) {
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId).eq(ItemsRelTags::getItemId, itemId).last("LIMIT 1");
		return mapper.selectOne(w);
	}

	public void create(ItemsRelTags row) {
		mapper.insert(row);
	}

	public void deleteBy(long companyId, long itemId) {
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId).eq(ItemsRelTags::getItemId, itemId);
		mapper.delete(w);
	}

	public void deleteBy(long companyId, long itemId, List<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return;
		}
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId).eq(ItemsRelTags::getItemId, itemId).in(ItemsRelTags::getTagId, tagIds);
		mapper.delete(w);
	}

	/**
	 * 按商户与标签（单值或 IN）查询关联行的 item_id，按 item_id 升序；去重并保持顺序。
	 */
	/** rel.item_id 为 SPU（default_item_id）侧关联键，与标签导出一致。 */
	public List<RelItemTagNameRow> listRelItemIdTagNameRows(long companyId, Collection<Long> relItemIds) {
		if (relItemIds == null || relItemIds.isEmpty()) {
			return List.of();
		}
		return mapper.selectRelItemIdTagNames(companyId, relItemIds);
	}

	public List<Long> listItemIdsByCompanyIdAndTagIds(long companyId, Collection<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return List.of();
		}
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId);
		if (tagIds.size() == 1) {
			w.eq(ItemsRelTags::getTagId, tagIds.iterator().next());
		} else {
			w.in(ItemsRelTags::getTagId, tagIds);
		}
		w.select(ItemsRelTags::getItemId).orderByAsc(ItemsRelTags::getItemId);
		List<ItemsRelTags> rows = mapper.selectList(w);
		Set<Long> seen = new LinkedHashSet<>();
		for (ItemsRelTags row : rows) {
			if (row.getItemId() != null) {
				seen.add(row.getItemId());
			}
		}
		return new ArrayList<>(seen);
	}

	public long countByCompanyIdAndTagIdsIn(long companyId, Collection<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return 0L;
		}
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId);
		if (tagIds.size() == 1) {
			w.eq(ItemsRelTags::getTagId, tagIds.iterator().next());
		} else {
			w.in(ItemsRelTags::getTagId, tagIds);
		}
		Long c = mapper.selectCount(w);
		return c == null ? 0L : c;
	}

	public List<Long> listItemIdsByCompanyIdAndTagIdsUnpagedOrdered(long companyId, Collection<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return List.of();
		}
		LambdaQueryWrapper<ItemsRelTags> w = new LambdaQueryWrapper<>();
		w.eq(ItemsRelTags::getCompanyId, companyId);
		if (tagIds.size() == 1) {
			w.eq(ItemsRelTags::getTagId, tagIds.iterator().next());
		} else {
			w.in(ItemsRelTags::getTagId, tagIds);
		}
		w.last("ORDER BY id ASC");
		List<ItemsRelTags> rows = mapper.selectList(w);
		if (rows == null || rows.isEmpty()) {
			return List.of();
		}
		List<Long> out = new ArrayList<>(rows.size());
		for (ItemsRelTags row : rows) {
			if (row.getItemId() != null) {
				out.add(row.getItemId());
			}
		}
		return out;
	}
}
