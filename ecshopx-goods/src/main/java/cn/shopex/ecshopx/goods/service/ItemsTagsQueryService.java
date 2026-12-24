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
import cn.shopex.ecshopx.distribution.domain.Distributor;
import cn.shopex.ecshopx.distribution.mapper.DistributorMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsRelTags;
import cn.shopex.ecshopx.goods.domain.ItemsTags;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsTagsListFilter;
import cn.shopex.ecshopx.goods.repository.ItemsTagsRepository;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsListRowMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ItemsTagsQueryService {

	private final ItemsTagsRepository itemsTagsRepository;
	private final ItemsRelTagsRepository itemsRelTagsRepository;
	private final ItemsTagsMultiLangApplier itemsTagsMultiLangApplier;
	private final DistributorMapper distributorMapper;
	private final ItemsMapper itemsMapper;

	public ItemsTagsQueryService(ItemsTagsRepository itemsTagsRepository, ItemsRelTagsRepository itemsRelTagsRepository,
			ItemsTagsMultiLangApplier itemsTagsMultiLangApplier, DistributorMapper distributorMapper, ItemsMapper itemsMapper) {
		this.itemsTagsRepository = itemsTagsRepository;
		this.itemsRelTagsRepository = itemsRelTagsRepository;
		this.itemsTagsMultiLangApplier = itemsTagsMultiLangApplier;
		this.distributorMapper = distributorMapper;
		this.itemsMapper = itemsMapper;
	}

	public List<String> getItemIdsByTagIds(long companyId, List<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return List.of();
		}
		List<Long> itemIds = itemsRelTagsRepository.listItemIdsByCompanyIdAndTagIds(companyId, tagIds);
		return itemIds.stream().map(String::valueOf).toList();
	}

	public Object getTagInfoByTagId(long companyId, long tagId) {
		ItemsTags entity = itemsTagsRepository.selectById(tagId);
		// ECX-10948：他公司或公司为空与记录不存在相同
		if (entity == null || entity.getCompanyId() == null || !entity.getCompanyId().equals(companyId)) {
			return Collections.emptyList();
		}
		return ItemsTagsRowMaps.toTagRowMap(entity);
	}

	/**
	 * 标签关联商品分页（标签列表页「关联商品 N 件 → 查看」）。
	 * 口径与计数一致：items_rel_tags 按 company_id+tag_id 分页（关联 id 升序），total_count 即关联商品数；
	 * 行按关联顺序回商品展示字段，商品已删除/他司时保留 item_id 占位（名称等为 null、pics=[]）。
	 */
	public Map<String, Object> getTagItems(long companyId, long tagId, int page, int pageSize) {
		validatePaging(page, pageSize);
		ItemsTags tag = itemsTagsRepository.selectById(tagId);
		if (tag == null || tag.getCompanyId() == null || !tag.getCompanyId().equals(companyId)) {
			throw new ResourceException("标签不存在");
		}
		IPage<ItemsRelTags> relPage = itemsRelTagsRepository.pageByCompanyIdAndTagId(companyId, tagId, page, pageSize);
		List<Long> itemIds = new ArrayList<>();
		for (ItemsRelTags rel : relPage.getRecords()) {
			if (rel.getItemId() != null) {
				itemIds.add(rel.getItemId());
			}
		}
		Map<Long, Items> itemById = new LinkedHashMap<>();
		if (!itemIds.isEmpty()) {
			LambdaQueryWrapper<Items> w = new LambdaQueryWrapper<>();
			w.eq(Items::getCompanyId, companyId).in(Items::getItemId, itemIds);
			for (Items item : itemsMapper.selectList(w)) {
				if (item.getItemId() != null) {
					itemById.put(item.getItemId(), item);
				}
			}
		}
		List<Map<String, Object>> list = new ArrayList<>();
		for (Long itemId : itemIds) {
			list.add(toTagItemRow(itemId, itemById.get(itemId)));
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("tag_id", tag.getTagId());
		out.put("tag_name", tag.getTagName());
		out.put("total_count", relPage.getTotal());
		out.put("list", list);
		return out;
	}

	private static Map<String, Object> toTagItemRow(long itemId, Items item) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("item_id", itemId);
		if (item == null) {
			m.put("goods_id", null);
			m.put("item_name", null);
			m.put("item_bn", null);
			m.put("goods_bn", null);
			m.put("pics", List.of());
			m.put("price", null);
			m.put("market_price", null);
			m.put("store", null);
			m.put("approve_status", null);
			m.put("distributor_id", null);
			m.put("created", null);
			return m;
		}
		m.put("goods_id", item.getGoodsId());
		m.put("item_name", item.getItemName());
		m.put("item_bn", item.getItemBn());
		m.put("goods_bn", item.getGoodsBn());
		m.put("pics", GoodsItemsListRowMapper.resolvePicsForListRow(item.getPics()));
		m.put("price", item.getPrice());
		m.put("market_price", item.getMarketPrice());
		m.put("store", item.getStore());
		m.put("approve_status", item.getApproveStatus());
		m.put("distributor_id", item.getDistributorId());
		m.put("created", item.getCreated());
		return m;
	}

	public Map<String, Object> getTagsList(long companyId, long jwtDistributorId, int page, int pageSize, String tagName,
			boolean frontShowSpecified, Integer frontShowValue, String countryCode, String tagSource, Boolean isPlatform,
			String distributorIdQueryStr) {
		return getTagsList(
				companyId,
				jwtDistributorId,
				page,
				pageSize,
				tagName,
				frontShowSpecified,
				frontShowValue,
				countryCode,
				tagSource,
				isPlatform,
				distributorIdQueryStr,
				null);
	}

	public Map<String, Object> getTagsList(long companyId, long jwtDistributorId, int page, int pageSize, String tagName,
			boolean frontShowSpecified, Integer frontShowValue, String countryCode, String tagSource, Boolean isPlatform,
			String distributorIdQueryStr, List<Long> goodsIds) {
		validatePaging(page, pageSize);

		String countryCodeResolved = StringUtils.hasText(countryCode) ? countryCode.trim() : "zh-CN";

		ItemsTagsListFilter filter = new ItemsTagsListFilter();
		filter.setCompanyId(companyId);
		if (frontShowSpecified && frontShowValue != null) {
			filter.setFrontShowSpecified(true);
			filter.setFrontShowValue(frontShowValue);
		} else {
			filter.setFrontShowSpecified(false);
		}

		if (goodsIds != null && !goodsIds.isEmpty()) {
			List<Long> defaultItemIds = resolveDefaultItemIdsByGoodsIds(companyId, goodsIds);
			if (defaultItemIds.isEmpty()) {
				return emptyTagsListResult();
			}
			List<Long> goodsMatchedTagIds = itemsRelTagsRepository.listTagIdsByCompanyIdAndItemIds(companyId, defaultItemIds);
			if (goodsMatchedTagIds.isEmpty()) {
				return emptyTagsListResult();
			}
			filter.setTagIdsIn(goodsMatchedTagIds);
		}

		if (StringUtils.hasText(tagName) && StringUtils.hasText(tagName.trim())) {
			String keyword = tagName.trim();
			List<Long> merged = itemsTagsRepository.selectTagIdsByKeywordForCompany(companyId, keyword, countryCodeResolved);
			if (filter.getTagIdsIn() != null) {
				Set<Long> keywordSet = new LinkedHashSet<>(merged);
				List<Long> intersected = filter.getTagIdsIn().stream().filter(keywordSet::contains).toList();
				if (intersected.isEmpty()) {
					return emptyTagsListResult();
				}
				filter.setTagIdsIn(intersected);
			} else if (!merged.isEmpty()) {
				filter.setTagIdsIn(merged);
			} else {
				filter.setTagNameContains(keyword);
			}
		}

		boolean tagSourceHandled = false;
		if (StringUtils.hasText(tagSource)) {
			String ts = tagSource.trim();
			if ("distributor".equalsIgnoreCase(ts)) {
				filter.setDistributorMode(ItemsTagsListFilter.DistributorMode.GT_ZERO);
				tagSourceHandled = true;
			} else if ("platform".equalsIgnoreCase(ts)) {
				filter.setDistributorMode(ItemsTagsListFilter.DistributorMode.EQ);
				filter.setDistributorEq(0L);
				tagSourceHandled = true;
			}
		}
		if (!tagSourceHandled) {
			long q = resolveDistributorQ(jwtDistributorId, distributorIdQueryStr);
			boolean platformFlag = Boolean.TRUE.equals(isPlatform);
			if (platformFlag) {
				filter.setDistributorMode(ItemsTagsListFilter.DistributorMode.IN);
				filter.setDistributorIn(List.of(0L, q));
			} else {
				filter.setDistributorMode(ItemsTagsListFilter.DistributorMode.EQ);
				filter.setDistributorEq(q);
			}
		}

		if (StringUtils.hasText(distributorIdQueryStr) && jwtDistributorId == 0L
				&& filter.getDistributorMode() != ItemsTagsListFilter.DistributorMode.IN) {
			long parsed = parseRequiredDistributorId(distributorIdQueryStr);
			filter.setDistributorMode(ItemsTagsListFilter.DistributorMode.EQ);
			filter.setDistributorEq(parsed);
		}

		if (pageSize == 500) {
			if (filter.getDistributorMode() == ItemsTagsListFilter.DistributorMode.EQ && filter.getDistributorEq() != null
					&& filter.getDistributorEq() != 0L) {
				filter.setDistributorMode(ItemsTagsListFilter.DistributorMode.IN);
				filter.setDistributorIn(List.of(0L, filter.getDistributorEq()));
				filter.setDistributorEq(null);
			} else if (filter.getDistributorMode() == ItemsTagsListFilter.DistributorMode.IN && filter.getDistributorIn() != null
					&& !filter.getDistributorIn().isEmpty()) {
				LinkedHashSet<Long> set = new LinkedHashSet<>(filter.getDistributorIn());
				set.add(0L);
				filter.setDistributorIn(new ArrayList<>(set));
			}
		}

		Page<ItemsTags> pageReq = new Page<>(page, pageSize);
		IPage<ItemsTags> pageResult = itemsTagsRepository.selectPageByFilter(pageReq, filter);
		long total = pageResult.getTotal();
		List<ItemsTags> records = pageResult.getRecords();

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("total_count", total);
		List<Map<String, Object>> rowMaps = new ArrayList<>();
		for (ItemsTags rec : records) {
			rowMaps.add(ItemsTagsRowMaps.toTagRowMap(rec));
		}
		itemsTagsMultiLangApplier.applyListLangForTags(companyId, countryCodeResolved, rowMaps);

		if (total > 0) {
			Set<Long> distIds = new LinkedHashSet<>();
			Set<Long> tagIds = new LinkedHashSet<>();
			for (Map<String, Object> row : rowMaps) {
				Object tidObj = row.get("tag_id");
				if (tidObj instanceof Number tn) {
					tagIds.add(tn.longValue());
				} else if (tidObj != null) {
					try {
						tagIds.add(Long.parseLong(tidObj.toString()));
					} catch (NumberFormatException ignored) {
					}
				}
				Object d = row.get("distributor_id");
				long did = 0L;
				if (d instanceof Number n) {
					did = n.longValue();
				} else if (d != null) {
					try {
						did = Long.parseLong(d.toString());
					} catch (NumberFormatException ignored) {
						did = 0L;
					}
				}
				if (did > 0L) {
					distIds.add(did);
				}
			}
			Map<Long, Long> tagGoodsCounts = tagIds.isEmpty()
					? Map.of()
					: itemsRelTagsRepository.countGoodsByCompanyIdAndTagIds(companyId, tagIds);
			Map<Long, String> idToName = new LinkedHashMap<>();
			if (!distIds.isEmpty()) {
				LambdaQueryWrapper<Distributor> dw = new LambdaQueryWrapper<>();
				dw.eq(Distributor::getCompanyId, companyId).in(Distributor::getDistributorId, distIds).select(Distributor::getDistributorId,
						Distributor::getName);
				List<Distributor> dists = distributorMapper.selectList(dw);
				for (Distributor dist : dists) {
					if (dist.getDistributorId() != null && StringUtils.hasText(dist.getName())) {
						idToName.put(dist.getDistributorId(), dist.getName());
					}
				}
			}
			for (Map<String, Object> row : rowMaps) {
				Object tidObj = row.get("tag_id");
				Long tid = null;
				if (tidObj instanceof Number tn) {
					tid = tn.longValue();
				} else if (tidObj != null) {
					try {
						tid = Long.parseLong(tidObj.toString());
					} catch (NumberFormatException ignored) {
					}
				}
				row.put("goods_count", tid != null ? tagGoodsCounts.getOrDefault(tid, 0L) : 0L);
				Object d = row.get("distributor_id");
				long did = 0L;
				if (d instanceof Number n) {
					did = n.longValue();
				} else if (d != null) {
					try {
						did = Long.parseLong(d.toString());
					} catch (NumberFormatException ignored) {
						did = 0L;
					}
				}
				row.put("distributor_name", "平台");
				row.put("is_platform", true);
				if (did > 0L) {
					String name = idToName.get(did);
					if (StringUtils.hasText(name)) {
						row.put("distributor_name", name);
						row.put("is_platform", false);
					}
				}
			}
		}

		out.put("list", rowMaps);
		return out;
	}

	private List<Long> resolveDefaultItemIdsByGoodsIds(long companyId, List<Long> goodsIds) {
		LambdaQueryWrapper<Items> w = new LambdaQueryWrapper<>();
		w.eq(Items::getCompanyId, companyId)
				.in(Items::getGoodsId, goodsIds)
				.eq(Items::getIsDefault, true)
				.select(Items::getDefaultItemId, Items::getItemId);
		List<Items> rows = itemsMapper.selectList(w);
		if (rows == null || rows.isEmpty()) {
			return List.of();
		}
		Set<Long> out = new LinkedHashSet<>();
		for (Items row : rows) {
			if (row == null) {
				continue;
			}
			Long defId = row.getDefaultItemId() != null && row.getDefaultItemId() > 0L
					? row.getDefaultItemId()
					: row.getItemId();
			if (defId != null && defId > 0L) {
				out.add(defId);
			}
		}
		return new ArrayList<>(out);
	}

	private static Map<String, Object> emptyTagsListResult() {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("total_count", 0L);
		out.put("list", List.of());
		return out;
	}

	private static long resolveDistributorQ(long jwtDistributorId, String distributorIdQueryStr) {
		if (StringUtils.hasText(distributorIdQueryStr)) {
			return parseRequiredDistributorId(distributorIdQueryStr);
		}
		return jwtDistributorId;
	}

	private static long parseRequiredDistributorId(String distributorIdQueryStr) {
		try {
			return Long.parseLong(distributorIdQueryStr.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id 无效");
		}
	}

	private static void validatePaging(int page, int pageSize) {
		if (page < 1) {
			throw new BadRequestException("分页参数错误");
		}
		if (pageSize < 1 || pageSize > 1000) {
			throw new BadRequestException("每页最多查询1000条数据");
		}
	}
}
