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

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.detailad.GoodsDetailAd;
import cn.shopex.ecshopx.goods.domain.detailad.GoodsDetailAdRelGoods;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.detailad.GoodsDetailAdMapper;
import cn.shopex.ecshopx.goods.mapper.detailad.GoodsDetailAdRelGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class GoodsDetailAdAdminService {

	public static final int STATUS_UNPUBLISHED = 0;
	public static final int STATUS_PUBLISHED = 1;
	public static final int STATUS_OFFLINE = 2;

	public static final int SCOPE_ALL = 0;
	public static final int SCOPE_SPECIFIED = 1;

	public static final String POSITION_NAVERPAY_TOP = "naverpay_top";
	public static final String POSITION_BUY_BUTTON_TOP = "buy_button_top";
	public static final Set<String> POSITIONS = Set.of(POSITION_NAVERPAY_TOP, POSITION_BUY_BUTTON_TOP);

	private static final int MAX_PAGE_SIZE = 100;
	private static final int MAX_NAME_LENGTH = 100;

	private final GoodsDetailAdMapper adMapper;
	private final GoodsDetailAdRelGoodsMapper relGoodsMapper;
	private final ItemsMapper itemsMapper;

	public GoodsDetailAdAdminService(
			GoodsDetailAdMapper adMapper,
			GoodsDetailAdRelGoodsMapper relGoodsMapper,
			ItemsMapper itemsMapper) {
		this.adMapper = adMapper;
		this.relGoodsMapper = relGoodsMapper;
		this.itemsMapper = itemsMapper;
	}

	/** 指定商品的一条选择：allSpec=true 时忽略 itemIds，存 item_id=0。 */
	public record RelGoodsInput(Long goodsId, List<Long> itemIds, boolean allSpec) {}

	public Map<String, Object> list(
			long companyId, String name, String position, Integer status, int page, int pageSize) {
		int p = Math.max(1, page);
		int ps = boundedPageSize(pageSize);
		if (StringUtils.hasText(position) && !POSITIONS.contains(position.trim())) {
			throw new BadRequestException("广告位参数无效");
		}
		if (status != null && !isValidStatus(status)) {
			throw new BadRequestException("状态参数无效");
		}
		LambdaQueryWrapper<GoodsDetailAd> wrapper =
				new LambdaQueryWrapper<GoodsDetailAd>().eq(GoodsDetailAd::getCompanyId, companyId);
		if (StringUtils.hasText(name)) {
			wrapper.like(GoodsDetailAd::getName, name.trim());
		}
		if (StringUtils.hasText(position)) {
			wrapper.eq(GoodsDetailAd::getPosition, position.trim());
		}
		if (status != null) {
			wrapper.eq(GoodsDetailAd::getStatus, status);
		}
		wrapper.orderByDesc(GoodsDetailAd::getSort).orderByDesc(GoodsDetailAd::getId);

		Page<GoodsDetailAd> result = adMapper.selectPage(new Page<>(p, ps), wrapper);
		Map<Long, Long> goodsCountMap = countGoodsByAdIds(companyId, result.getRecords());
		List<Map<String, Object>> rows = new ArrayList<>(result.getRecords().size());
		for (GoodsDetailAd ad : result.getRecords()) {
			Map<String, Object> row = toRowMap(ad);
			row.put("goods_count", goodsCountMap.getOrDefault(ad.getId(), 0L));
			rows.add(row);
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("list", rows);
		out.put("total", result.getTotal());
		out.put("page", p);
		out.put("pageSize", ps);
		return out;
	}

	public Map<String, Object> detail(long companyId, long id) {
		GoodsDetailAd ad = requireAd(companyId, id);
		List<GoodsDetailAdRelGoods> rels = listRels(companyId, id);
		Map<String, Object> out = toRowMap(ad);
		out.put("goods_list", buildGoodsViewList(companyId, rels));
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> create(
			long companyId,
			String name,
			String position,
			String imageUrl,
			String link,
			Long startTime,
			Long endTime,
			Integer goodsScope,
			Integer sort,
			List<RelGoodsInput> relGoods) {
		ValidatedInput input =
				validateInput(companyId, name, position, imageUrl, link, startTime, endTime, goodsScope, sort, relGoods);
		int now = nowSeconds();
		GoodsDetailAd ad = new GoodsDetailAd();
		ad.setCompanyId(companyId);
		applyInput(ad, input);
		ad.setStatus(STATUS_UNPUBLISHED);
		ad.setCreated(now);
		ad.setUpdated(now);
		adMapper.insert(ad);
		insertRels(companyId, ad.getId(), input.relRows(), now);
		return detail(companyId, ad.getId());
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> update(
			long companyId,
			long id,
			String name,
			String position,
			String imageUrl,
			String link,
			Long startTime,
			Long endTime,
			Integer goodsScope,
			Integer sort,
			List<RelGoodsInput> relGoods) {
		GoodsDetailAd existing = requireAd(companyId, id);
		ValidatedInput input =
				validateInput(companyId, name, position, imageUrl, link, startTime, endTime, goodsScope, sort, relGoods);
		applyInput(existing, input);
		existing.setUpdated(nowSeconds());
		adMapper.updateById(existing);
		relGoodsMapper.delete(
				new LambdaQueryWrapper<GoodsDetailAdRelGoods>()
						.eq(GoodsDetailAdRelGoods::getCompanyId, companyId)
						.eq(GoodsDetailAdRelGoods::getAdId, id));
		insertRels(companyId, id, input.relRows(), nowSeconds());
		return detail(companyId, id);
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> updateStatus(long companyId, long id, Integer targetStatus) {
		GoodsDetailAd existing = requireAd(companyId, id);
		if (targetStatus == null || (targetStatus != STATUS_PUBLISHED && targetStatus != STATUS_OFFLINE)) {
			throw new BadRequestException("目标状态仅支持 1(已发布) 或 2(已下架)");
		}
		if (existing.getStatus() != null
				&& existing.getStatus() == STATUS_UNPUBLISHED
				&& targetStatus == STATUS_OFFLINE) {
			throw new BadRequestException("未发布状态不能下架");
		}
		existing.setStatus(targetStatus);
		existing.setUpdated(nowSeconds());
		adMapper.updateById(existing);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("id", existing.getId());
		out.put("status", existing.getStatus());
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> updateSort(long companyId, long id, Integer sort) {
		GoodsDetailAd existing = requireAd(companyId, id);
		existing.setSort(sort == null ? 0 : sort);
		existing.setUpdated(nowSeconds());
		adMapper.updateById(existing);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("id", existing.getId());
		out.put("sort", existing.getSort());
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> delete(long companyId, long id) {
		requireAd(companyId, id);
		relGoodsMapper.delete(
				new LambdaQueryWrapper<GoodsDetailAdRelGoods>()
						.eq(GoodsDetailAdRelGoods::getCompanyId, companyId)
						.eq(GoodsDetailAdRelGoods::getAdId, id));
		adMapper.delete(
				new LambdaQueryWrapper<GoodsDetailAd>()
						.eq(GoodsDetailAd::getCompanyId, companyId)
						.eq(GoodsDetailAd::getId, id));
		return Map.of("id", id);
	}

	// ---- internal ----

	private record ValidatedInput(
			String name,
			String position,
			String imageUrl,
			String link,
			Long startTime,
			Long endTime,
			int goodsScope,
			int sort,
			List<GoodsDetailAdRelGoods> relRows) {}

	private ValidatedInput validateInput(
			long companyId,
			String name,
			String position,
			String imageUrl,
			String link,
			Long startTime,
			Long endTime,
			Integer goodsScope,
			Integer sort,
			List<RelGoodsInput> relGoods) {
		if (!StringUtils.hasText(name)) {
			throw new BadRequestException("广告名称不能为空");
		}
		String cleanName = name.trim();
		if (cleanName.length() > MAX_NAME_LENGTH) {
			throw new BadRequestException("广告名称长度不能超过100个字符");
		}
		if (!StringUtils.hasText(position) || !POSITIONS.contains(position.trim())) {
			throw new BadRequestException("展示广告位无效");
		}
		if (!StringUtils.hasText(imageUrl)) {
			throw new BadRequestException("广告内容不能为空，请上传图片");
		}
		Long cleanStart = normalizeTime(startTime);
		Long cleanEnd = normalizeTime(endTime);
		if (cleanStart != null && cleanEnd != null && cleanEnd < cleanStart) {
			throw new BadRequestException("有效期结束时间不能早于开始时间");
		}
		int scope = goodsScope == null ? SCOPE_ALL : goodsScope;
		if (scope != SCOPE_ALL && scope != SCOPE_SPECIFIED) {
			throw new BadRequestException("商品范围参数无效");
		}
		List<GoodsDetailAdRelGoods> relRows =
				scope == SCOPE_ALL ? List.of() : validateAndBuildRelRows(companyId, relGoods);
		return new ValidatedInput(
				cleanName,
				position.trim(),
				imageUrl.trim(),
				StringUtils.hasText(link) ? link.trim() : null,
				cleanStart,
				cleanEnd,
				scope,
				sort == null ? 0 : sort,
				relRows);
	}

	private List<GoodsDetailAdRelGoods> validateAndBuildRelRows(
			long companyId, List<RelGoodsInput> relGoods) {
		if (relGoods == null || relGoods.isEmpty()) {
			throw new BadRequestException("请选择指定商品");
		}
		// 按 SPU 归并：任一全规格选择覆盖该 SPU 的 SKU 选择
		Map<Long, Set<Long>> skuIdsByGoods = new LinkedHashMap<>();
		Set<Long> allSpecGoods = new LinkedHashSet<>();
		for (RelGoodsInput input : relGoods) {
			if (input == null || input.goodsId() == null || input.goodsId() <= 0) {
				throw new BadRequestException("关联商品ID无效");
			}
			long goodsId = input.goodsId();
			if (input.allSpec() || input.itemIds() == null || input.itemIds().isEmpty()) {
				allSpecGoods.add(goodsId);
				continue;
			}
			Set<Long> skus = skuIdsByGoods.computeIfAbsent(goodsId, k -> new LinkedHashSet<>());
			for (Long itemId : input.itemIds()) {
				if (itemId == null || itemId <= 0) {
					throw new BadRequestException("关联规格ID无效");
				}
				skus.add(itemId);
			}
		}
		Set<Long> allGoodsIds = new LinkedHashSet<>();
		allGoodsIds.addAll(allSpecGoods);
		allGoodsIds.addAll(skuIdsByGoods.keySet());
		if (allGoodsIds.isEmpty()) {
			throw new BadRequestException("请选择指定商品");
		}
		List<Items> matched =
				itemsMapper.selectList(
						new LambdaQueryWrapper<Items>()
								.select(Items::getGoodsId, Items::getItemId)
								.eq(Items::getCompanyId, companyId)
								.in(Items::getGoodsId, allGoodsIds));
		Set<Long> existingGoodsIds = new HashSet<>();
		Map<Long, Set<Long>> existingSkusByGoods = new HashMap<>();
		for (Items item : matched) {
			if (item.getGoodsId() != null && item.getGoodsId() > 0) {
				existingGoodsIds.add(item.getGoodsId());
				if (item.getItemId() != null && item.getItemId() > 0) {
					existingSkusByGoods
							.computeIfAbsent(item.getGoodsId(), k -> new HashSet<>())
							.add(item.getItemId());
				}
			}
		}
		List<Long> missingGoods = new ArrayList<>();
		for (Long goodsId : allGoodsIds) {
			if (!existingGoodsIds.contains(goodsId)) {
				missingGoods.add(goodsId);
			}
		}
		if (!missingGoods.isEmpty()) {
			throw new BadRequestException("存在无效的商品ID: " + missingGoods);
		}
		List<GoodsDetailAdRelGoods> rows = new ArrayList<>();
		for (Long goodsId : allGoodsIds) {
			if (allSpecGoods.contains(goodsId)) {
				rows.add(relRow(companyId, goodsId, 0L));
				continue;
			}
			Set<Long> validSkus = existingSkusByGoods.getOrDefault(goodsId, Set.of());
			for (Long itemId : skuIdsByGoods.getOrDefault(goodsId, Set.of())) {
				if (!validSkus.contains(itemId)) {
					throw new BadRequestException("规格 " + itemId + " 不属于商品 " + goodsId);
				}
				rows.add(relRow(companyId, goodsId, itemId));
			}
		}
		return rows;
	}

	private static GoodsDetailAdRelGoods relRow(long companyId, long goodsId, long itemId) {
		GoodsDetailAdRelGoods rel = new GoodsDetailAdRelGoods();
		rel.setCompanyId(companyId);
		rel.setGoodsId(goodsId);
		rel.setItemId(itemId);
		return rel;
	}

	private void insertRels(long companyId, long adId, List<GoodsDetailAdRelGoods> relRows, int now) {
		for (GoodsDetailAdRelGoods rel : relRows) {
			rel.setCompanyId(companyId);
			rel.setAdId(adId);
			rel.setCreated(now);
			relGoodsMapper.insert(rel);
		}
	}

	private GoodsDetailAd requireAd(long companyId, long id) {
		if (id <= 0) {
			throw new ResourceException("广告不存在");
		}
		GoodsDetailAd ad =
				adMapper.selectOne(
						new LambdaQueryWrapper<GoodsDetailAd>()
								.eq(GoodsDetailAd::getCompanyId, companyId)
								.eq(GoodsDetailAd::getId, id));
		if (ad == null) {
			throw new ResourceException("广告不存在");
		}
		return ad;
	}

	private List<GoodsDetailAdRelGoods> listRels(long companyId, long adId) {
		return relGoodsMapper.selectList(
				new LambdaQueryWrapper<GoodsDetailAdRelGoods>()
						.eq(GoodsDetailAdRelGoods::getCompanyId, companyId)
						.eq(GoodsDetailAdRelGoods::getAdId, adId)
						.orderByAsc(GoodsDetailAdRelGoods::getId));
	}

	private Map<Long, Long> countGoodsByAdIds(long companyId, List<GoodsDetailAd> ads) {
		if (ads == null || ads.isEmpty()) {
			return Map.of();
		}
		List<Long> adIds = ads.stream().map(GoodsDetailAd::getId).filter(id -> id != null && id > 0).toList();
		if (adIds.isEmpty()) {
			return Map.of();
		}
		List<GoodsDetailAdRelGoods> rels =
				relGoodsMapper.selectList(
						new LambdaQueryWrapper<GoodsDetailAdRelGoods>()
								.select(GoodsDetailAdRelGoods::getAdId, GoodsDetailAdRelGoods::getGoodsId)
								.eq(GoodsDetailAdRelGoods::getCompanyId, companyId)
								.in(GoodsDetailAdRelGoods::getAdId, adIds));
		Map<Long, Set<Long>> goodsByAd = new HashMap<>();
		for (GoodsDetailAdRelGoods rel : rels) {
			if (rel.getAdId() != null && rel.getGoodsId() != null) {
				goodsByAd.computeIfAbsent(rel.getAdId(), k -> new HashSet<>()).add(rel.getGoodsId());
			}
		}
		Map<Long, Long> counts = new HashMap<>();
		goodsByAd.forEach((adId, goodsIds) -> counts.put(adId, (long) goodsIds.size()));
		return counts;
	}

	private List<Map<String, Object>> buildGoodsViewList(long companyId, List<GoodsDetailAdRelGoods> rels) {
		// 按 SPU 归并回显：item_id=0 -> all_spec=true；否则收集 item_ids
		Map<Long, List<Long>> itemIdsByGoods = new LinkedHashMap<>();
		Set<Long> allSpecGoods = new HashSet<>();
		for (GoodsDetailAdRelGoods rel : rels) {
			if (rel.getGoodsId() == null) {
				continue;
			}
			if (rel.getItemId() != null && rel.getItemId() == 0L) {
				allSpecGoods.add(rel.getGoodsId());
				itemIdsByGoods.putIfAbsent(rel.getGoodsId(), new ArrayList<>());
			} else if (rel.getItemId() != null) {
				itemIdsByGoods.computeIfAbsent(rel.getGoodsId(), k -> new ArrayList<>()).add(rel.getItemId());
			}
		}
		Map<Long, Items> displayByGoodsId = loadDisplayItemsByGoodsId(companyId, itemIdsByGoods.keySet());
		List<Map<String, Object>> list = new ArrayList<>(itemIdsByGoods.size());
		for (Map.Entry<Long, List<Long>> entry : itemIdsByGoods.entrySet()) {
			Long goodsId = entry.getKey();
			Items item = displayByGoodsId.get(goodsId);
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("goods_id", goodsId);
			row.put("all_spec", allSpecGoods.contains(goodsId));
			row.put("item_ids", allSpecGoods.contains(goodsId) ? List.of() : entry.getValue());
			if (item != null) {
				row.put("item_id", item.getItemId());
				row.put("item_name", item.getItemName());
				row.put("pics", item.getPics());
				row.put("price", item.getPrice());
				row.put("approve_status", item.getApproveStatus());
			} else {
				row.put("item_id", null);
				row.put("item_name", null);
				row.put("pics", null);
				row.put("price", null);
				row.put("approve_status", null);
			}
			list.add(row);
		}
		return list;
	}

	private Map<Long, Items> loadDisplayItemsByGoodsId(long companyId, Collection<Long> goodsIds) {
		if (goodsIds == null || goodsIds.isEmpty()) {
			return Map.of();
		}
		List<Items> rows =
				itemsMapper.selectList(
						new LambdaQueryWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.in(Items::getGoodsId, goodsIds)
								.orderByDesc(Items::getIsDefault)
								.orderByAsc(Items::getItemId));
		Map<Long, Items> byGoodsId = new LinkedHashMap<>();
		for (Items row : rows) {
			if (row.getGoodsId() != null && row.getGoodsId() > 0) {
				byGoodsId.putIfAbsent(row.getGoodsId(), row);
			}
		}
		return byGoodsId;
	}

	private static void applyInput(GoodsDetailAd ad, ValidatedInput input) {
		ad.setName(input.name());
		ad.setPosition(input.position());
		ad.setImageUrl(input.imageUrl());
		ad.setLink(input.link());
		ad.setStartTime(input.startTime());
		ad.setEndTime(input.endTime());
		ad.setGoodsScope(input.goodsScope());
		ad.setSort(input.sort());
	}

	private Map<String, Object> toRowMap(GoodsDetailAd ad) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("id", ad.getId());
		row.put("name", ad.getName());
		row.put("position", ad.getPosition());
		row.put("image_url", ad.getImageUrl());
		row.put("link", ad.getLink());
		row.put("start_time", ad.getStartTime());
		row.put("end_time", ad.getEndTime());
		row.put("goods_scope", ad.getGoodsScope());
		row.put("sort", ad.getSort());
		row.put("status", ad.getStatus());
		row.put("created", ad.getCreated());
		row.put("updated", ad.getUpdated());
		return row;
	}

	private static Long normalizeTime(Long value) {
		return value == null || value <= 0 ? null : value;
	}

	private static boolean isValidStatus(int status) {
		return status == STATUS_UNPUBLISHED || status == STATUS_PUBLISHED || status == STATUS_OFFLINE;
	}

	private static int boundedPageSize(int pageSize) {
		int size = pageSize <= 0 ? 10 : pageSize;
		return Math.min(MAX_PAGE_SIZE, Math.max(1, size));
	}

	private static int nowSeconds() {
		return (int) Instant.now().getEpochSecond();
	}
}
