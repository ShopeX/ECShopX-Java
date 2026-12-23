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

package cn.shopex.ecshopx.goods.search.index;

import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsRelCats;
import cn.shopex.ecshopx.goods.domain.ItemsRelTags;
import cn.shopex.ecshopx.goods.domain.ItemsTags;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.SearchIndexSourceMapper;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsTagsRepository;
import cn.shopex.ecshopx.goods.service.distributor.DistributorSupplierPlatformCommercialPolicy;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.presale.GoodsListHasStockPolicy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** JDBC/MyBatis 物化 {@link SearchIndexSource}（含定制会员价与改价活动行）。 */
@Component
public class MybatisSearchIndexSourceLoader implements SearchIndexSourceLoader {

	private final SearchIndexSourceMapper searchIndexSourceMapper;
	private final ItemsMapper itemsMapper;
	private final DistributorItemsMapper distributorItemsMapper;
	private final SearchIndexMemberActivityRepository memberActivityRepository;
	private final ItemsRelTagsRepository itemsRelTagsRepository;
	private final ItemsTagsRepository itemsTagsRepository;
	private final ItemsRelCatsRepository itemsRelCatsRepository;
	private final GoodsPresaleConfigRepository goodsPresaleConfigRepository;
	private final SearchIndexSkuDisplayStoreResolver searchIndexSkuDisplayStoreResolver;
	private final ItemsCategoryDistributorIdResolver productModelResolver;

	public MybatisSearchIndexSourceLoader(
			SearchIndexSourceMapper searchIndexSourceMapper,
			ItemsMapper itemsMapper,
			DistributorItemsMapper distributorItemsMapper,
			SearchIndexMemberActivityRepository memberActivityRepository,
			ItemsRelTagsRepository itemsRelTagsRepository,
			ItemsTagsRepository itemsTagsRepository,
			ItemsRelCatsRepository itemsRelCatsRepository,
			GoodsPresaleConfigRepository goodsPresaleConfigRepository,
			SearchIndexSkuDisplayStoreResolver searchIndexSkuDisplayStoreResolver,
			ItemsCategoryDistributorIdResolver productModelResolver) {
		this.searchIndexSourceMapper = searchIndexSourceMapper;
		this.itemsMapper = itemsMapper;
		this.distributorItemsMapper = distributorItemsMapper;
		this.memberActivityRepository = memberActivityRepository;
		this.itemsRelTagsRepository = itemsRelTagsRepository;
		this.itemsTagsRepository = itemsTagsRepository;
		this.itemsRelCatsRepository = itemsRelCatsRepository;
		this.goodsPresaleConfigRepository = goodsPresaleConfigRepository;
		this.searchIndexSkuDisplayStoreResolver = searchIndexSkuDisplayStoreResolver;
		this.productModelResolver = productModelResolver;
	}

	@Override
	public List<SearchIndexSource> fetchPage(
			long companyId,
			Long distributorIdOrNull,
			long afterDefaultItemId,
			long afterDistributorId,
			int limit) {
		if (limit <= 0) {
			return List.of();
		}
		Long distributorFilter = distributorIdOrNull != null && distributorIdOrNull > 0 ? distributorIdOrNull : null;
		List<SearchIndexSource> out = new ArrayList<>(limit);
		long cursorDefaultItemId = afterDefaultItemId;
		long cursorDistributorId = afterDistributorId;
		// 店品键可能因 items 已删等无法物化；空物化页不能当作扫描结束，否则会在孤儿键前缀处提前退出（如 company 38）。
		while (out.size() < limit) {
			List<SearchIndexStoreItemKey> keys =
					searchIndexSourceMapper.selectStoreItemKeys(
							companyId, distributorFilter, cursorDefaultItemId, cursorDistributorId, limit);
			if (keys.isEmpty()) {
				break;
			}
			for (SearchIndexStoreItemKey key : keys) {
				loadStoreItem(companyId, key.distributorId(), key.defaultItemId()).ifPresent(out::add);
				if (out.size() >= limit) {
					break;
				}
			}
			SearchIndexStoreItemKey lastKey = keys.get(keys.size() - 1);
			cursorDefaultItemId = lastKey.defaultItemId();
			cursorDistributorId = lastKey.distributorId();
			if (out.size() >= limit || keys.size() < limit) {
				break;
			}
		}
		return out;
	}

	@Override
	public Optional<SearchIndexSource> fetchOne(long companyId, long distributorId, long defaultItemId) {
		return loadStoreItem(companyId, distributorId, defaultItemId);
	}

	private Optional<SearchIndexSource> loadStoreItem(long companyId, long distributorId, long defaultItemId) {
		Items anchor = loadAnchorItem(companyId, defaultItemId);
		if (anchor == null) {
			return Optional.empty();
		}
		List<Items> skuRows =
				itemsMapper.selectList(
						new LambdaQueryWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.and(
										w ->
												w.eq(Items::getItemId, defaultItemId)
														.or()
														.eq(Items::getDefaultItemId, defaultItemId)));
		if (skuRows.isEmpty()) {
			return Optional.empty();
		}
		Map<Long, DistributorItems> distByItemId = loadDistributorRows(companyId, distributorId, skuRows);
		boolean storeOwned = isStoreOwnedAnchor(distributorId, anchor);
		if (distributorId > 0 && !hasGoodsCanSale(distByItemId) && !storeOwned) {
			// 与列表 DB 门店范围对齐：上架表可售或店铺自有；其它不可售店品不入索引
			return Optional.empty();
		}
		long hqPriceFen = priceFen(anchor.getPrice());
		long marketPriceFen = anchor.getMarketPrice() != null ? anchor.getMarketPrice().longValue() : 0L;
		Long distributorPriceFen = resolveDistributorPriceFen(companyId, distributorId, defaultItemId, anchor, distByItemId);
		long sort = anchor.getSort() != null ? anchor.getSort().longValue() : 0L;
		long sales = resolveSales(distributorId, defaultItemId, anchor, distByItemId);
		long listedAt = resolveListedAt(distributorId, defaultItemId, anchor, distByItemId);
			List<SearchIndexSource.Sku> skus = buildSkus(companyId, skuRows, distByItemId, distributorId);
			if (skus.isEmpty()) {
				return Optional.empty();
			}
		List<Long> skuItemIds = skuRows.stream().map(Items::getItemId).filter(id -> id != null && id > 0).toList();
		SearchIndexMemberPriceMaterializer.Buckets memberPrices =
				memberActivityRepository.loadMemberPrices(companyId, defaultItemId, skuItemIds);
		List<SearchIndexSource.Activity> activities =
				memberActivityRepository.loadActivities(companyId, distributorId, skuItemIds);
		List<String> tagNames = resolveTagNames(companyId, defaultItemId);
		SearchIndexSource.ListAttrs attrs = listAttrs(anchor, distributorId, distByItemId);
		PresaleIndexSlice presaleIndex = resolvePresaleIndexSlice(companyId, anchor, skuRows);
		return Optional.of(
				SearchIndexSource.builder()
						.companyId(companyId)
						.distributorId(distributorId)
						.defaultItemId(defaultItemId)
						.itemName(anchor.getItemName())
						.brief(anchor.getBrief())
						.itemBn(anchor.getItemBn())
						.barcode(anchor.getBarcode())
						.tags(tagNames)
						.approveStatus(anchor.getApproveStatus())
						.auditStatus(anchor.getAuditStatus())
						.categoryIds(resolveCategoryIds(companyId, defaultItemId, anchor.getItemCategory()))
						.hqPriceFen(hqPriceFen)
						.distributorPriceFen(distributorPriceFen)
						.marketPriceFen(marketPriceFen)
						.sort(sort)
						.sales(sales)
						.listedAt(listedAt)
						.memberPriceGrade(memberPrices.grade())
						.memberPriceVipGrade(memberPrices.vipGrade())
						.skus(skus)
						.activities(activities)
						.listAttrs(attrs)
						.presalePaymentInProgress(presaleIndex.paymentInProgress())
						.presaleStockTotal(presaleIndex.stockTotal())
						.build());
	}

	private PresaleIndexSlice resolvePresaleIndexSlice(long companyId, Items anchor, List<Items> skuRows) {
		long goodsId = anchor.getGoodsId() != null ? anchor.getGoodsId() : 0L;
		if (goodsId <= 0) {
			return new PresaleIndexSlice(false, 0L);
		}
		GoodsPresaleConfig config = goodsPresaleConfigRepository.findByCompanyAndGoods(companyId, goodsId);
		int now = (int) (System.currentTimeMillis() / 1000L);
		boolean inPaymentWindow = GoodsListHasStockPolicy.presalePaymentInProgress(config, now);
		long stockTotal = skuRows.stream().mapToLong(MybatisSearchIndexSourceLoader::availablePresaleStock).sum();
		return new PresaleIndexSlice(inPaymentWindow, stockTotal);
	}

	private static long availablePresaleStock(Items item) {
		if (item == null) {
			return 0L;
		}
		long book = item.getPresaleStock() == null ? 0L : item.getPresaleStock().longValue();
		long frozen = item.getPresaleStockFrozen() == null ? 0L : item.getPresaleStockFrozen().longValue();
		return Math.max(0L, book - frozen);
	}

	private record PresaleIndexSlice(boolean paymentInProgress, long stockTotal) {}

	private Items loadAnchorItem(long companyId, long defaultItemId) {
		Items direct = itemsMapper.selectOne(
				new LambdaQueryWrapper<Items>()
						.eq(Items::getCompanyId, companyId)
						.eq(Items::getItemId, defaultItemId)
						.last("LIMIT 1"));
		if (direct != null) {
			return direct;
		}
		return itemsMapper.selectOne(
				new LambdaQueryWrapper<Items>()
						.eq(Items::getCompanyId, companyId)
						.eq(Items::getDefaultItemId, defaultItemId)
						.last("LIMIT 1"));
	}

	private Map<Long, DistributorItems> loadDistributorRows(
			long companyId, long distributorId, List<Items> skuRows) {
		if (distributorId <= 0) {
			return Map.of();
		}
		List<Long> itemIds = skuRows.stream().map(Items::getItemId).toList();
		List<DistributorItems> distRows =
				distributorItemsMapper.selectList(
						new LambdaQueryWrapper<DistributorItems>()
								.eq(DistributorItems::getCompanyId, companyId)
								.eq(DistributorItems::getDistributorId, distributorId)
								.in(DistributorItems::getItemId, itemIds));
		Map<Long, DistributorItems> map = new HashMap<>();
		for (DistributorItems row : distRows) {
			map.put(row.getItemId(), row);
		}
		return map;
	}

	private static boolean hasGoodsCanSale(Map<Long, DistributorItems> distByItemId) {
		for (DistributorItems d : distByItemId.values()) {
			if (d != null && Boolean.TRUE.equals(d.getGoodsCanSale())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 与列表 SQL {@code items.distributor_id = 店 OR 该默认商品行 goods_can_sale = 1} 一致。
	 * 不用同组其它 SKU 的可售标记，避免 ES 召回后被数据库默认商品条件丢掉。
	 */
	private static SearchIndexSource.ListAttrs listAttrs(
			Items anchor, long distributorId, Map<Long, DistributorItems> distByItemId) {
		DistributorItems anchorDist = anchor.getItemId() != null ? distByItemId.get(anchor.getItemId()) : null;
		boolean anchorCanSale = anchorDist != null && Boolean.TRUE.equals(anchorDist.getGoodsCanSale());
		boolean storeOwned = isStoreOwnedAnchor(distributorId, anchor);
		boolean storeListable = distributorId <= 0 || storeOwned || anchorCanSale;
		long itemDistributorId = anchor.getDistributorId() != null ? anchor.getDistributorId().longValue() : 0L;
		return new SearchIndexSource.ListAttrs(
				anchor.getItemType() != null ? anchor.getItemType() : "",
				Boolean.TRUE.equals(anchor.getIsGift()),
				Boolean.TRUE.equals(anchor.getIsDefault()),
				anchor.getBrandId() != null ? anchor.getBrandId().longValue() : 0L,
				anchor.getType() != null ? anchor.getType() : 0,
				anchor.getRegionsId() != null ? anchor.getRegionsId() : "",
				anchor.getRebate() != null ? anchor.getRebate() : 0,
				anchor.getRebateType() != null ? anchor.getRebateType() : "",
				anchor.getGoodsId() != null ? anchor.getGoodsId() : 0L,
				storeListable,
				itemDistributorId);
	}

	private static boolean isStoreOwnedAnchor(long distributorId, Items anchor) {
		return distributorId > 0
				&& anchor.getDistributorId() != null
				&& anchor.getDistributorId().longValue() == distributorId;
	}

	private List<SearchIndexSource.Sku> buildSkus(
			long companyId,
			List<Items> skuRows,
			Map<Long, DistributorItems> distByItemId,
			long distributorId) {
		Map<Long, Long> localByItemId = new HashMap<>();
		Map<Long, Long> frozenByItemId = new HashMap<>();
		List<Items> indexedRows = new ArrayList<>(skuRows.size());
		for (Items item : skuRows) {
			if (item.getItemId() == null) {
				continue;
			}
			long localStore;
			long localFrozen;
			if (distributorId > 0) {
				DistributorItems dist = distByItemId.get(item.getItemId());
				if (dist != null) {
					localStore = dist.getStore() != null ? dist.getStore() : 0L;
					localFrozen = dist.getStoreFrozen() != null ? dist.getStoreFrozen() : 0L;
				} else if (item.getDistributorId() != null
						&& item.getDistributorId().longValue() == distributorId) {
					localStore = item.getStore() != null ? item.getStore().longValue() : 0L;
					localFrozen = item.getStoreFrozen() != null ? item.getStoreFrozen().longValue() : 0L;
				} else {
					continue;
				}
			} else {
				localStore = item.getStore() != null ? item.getStore().longValue() : 0L;
				localFrozen = item.getStoreFrozen() != null ? item.getStoreFrozen().longValue() : 0L;
			}
			localByItemId.put(item.getItemId(), localStore);
			frozenByItemId.put(item.getItemId(), localFrozen);
			indexedRows.add(item);
		}
		Map<Long, Long> displayByItemId =
				searchIndexSkuDisplayStoreResolver != null
						? searchIndexSkuDisplayStoreResolver.resolveAll(
								companyId, distributorId, indexedRows, localByItemId, frozenByItemId)
						: Map.of();
		if (displayByItemId == null) {
			displayByItemId = Map.of();
		}
		List<SearchIndexSource.Sku> skus = new ArrayList<>(indexedRows.size());
		for (Items item : indexedRows) {
			String approveStatus = item.getApproveStatus() != null ? item.getApproveStatus() : "instock";
			long store = displayByItemId.getOrDefault(item.getItemId(), localByItemId.getOrDefault(item.getItemId(), 0L));
			skus.add(new SearchIndexSource.Sku(item.getItemId(), store, approveStatus));
		}
		return List.copyOf(skus);
	}

	private Long resolveDistributorPriceFen(
			long companyId,
			long distributorId,
			long defaultItemId,
			Items anchor,
			Map<Long, DistributorItems> distByItemId) {
		if (DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(anchor)
				&& !productModelResolver.isOnlineInventoryRuleConsumerEnabled(companyId)) {
			return null;
		}
		if (distributorId <= 0) {
			return null;
		}
		DistributorItems spuDist = distByItemId.get(defaultItemId);
		if (spuDist != null && spuDist.getPrice() != null && spuDist.getPrice() > 0) {
			return spuDist.getPrice();
		}
		for (Map.Entry<Long, DistributorItems> e : distByItemId.entrySet()) {
			if (e.getValue().getPrice() != null && e.getValue().getPrice() > 0) {
				return e.getValue().getPrice();
			}
		}
		if (anchor.getItemId() != null) {
			DistributorItems anchorDist = distByItemId.get(anchor.getItemId());
			if (anchorDist != null && anchorDist.getPrice() != null && anchorDist.getPrice() > 0) {
				return anchorDist.getPrice();
			}
		}
		return null;
	}

	private static long priceFen(Integer price) {
		return price != null ? price.longValue() : 0L;
	}

	/**
	 * 累计销量：映射 {@code items.sales} / {@code distribution_distributor_items.sales}，写入 ES {@code sales}。
	 */
	private static long resolveSales(
			long distributorId, long defaultItemId, Items anchor, Map<Long, DistributorItems> distByItemId) {
		if (distributorId > 0 && !distByItemId.isEmpty()) {
			DistributorItems spuDist = distByItemId.get(defaultItemId);
			if (spuDist != null && spuDist.getSales() != null && spuDist.getSales() > 0) {
				return spuDist.getSales();
			}
			long max = 0L;
			for (DistributorItems row : distByItemId.values()) {
				if (row.getSales() != null) {
					max = Math.max(max, row.getSales());
				}
			}
			return max;
		}
		return anchor.getSales() != null ? Math.max(0L, anchor.getSales().longValue()) : 0L;
	}

	/** 上架/进店时间：店品 {@code distribution_distributor_items.created}，否则 {@code items.created}（epoch 秒）。 */
	private static long resolveListedAt(
			long distributorId, long defaultItemId, Items anchor, Map<Long, DistributorItems> distByItemId) {
		if (distributorId > 0) {
			DistributorItems spuDist = distByItemId.get(defaultItemId);
			if (spuDist != null && spuDist.getCreated() != null && spuDist.getCreated() > 0) {
				return spuDist.getCreated();
			}
			for (DistributorItems row : distByItemId.values()) {
				if (row.getCreated() != null && row.getCreated() > 0) {
					return row.getCreated();
				}
			}
		}
		return anchor.getCreated() != null ? anchor.getCreated().longValue() : 0L;
	}

	private List<String> resolveTagNames(long companyId, long defaultItemId) {
		List<ItemsRelTags> rels =
				itemsRelTagsRepository.listRowsByCompanyIdAndItemIdIn(companyId, List.of(defaultItemId));
		List<String> names = new ArrayList<>(rels.size());
		for (ItemsRelTags rel : rels) {
			if (rel.getTagId() == null) {
				continue;
			}
			ItemsTags tag = itemsTagsRepository.selectById(rel.getTagId());
			if (tag != null && tag.getTagName() != null && !tag.getTagName().isBlank()) {
				names.add(tag.getTagName().trim());
			}
		}
		return List.copyOf(names);
	}

	/**
	 * 与店铺分类页对齐：优先 {@code items_rel_cats} 销售分类，再并入主类目 {@code items.item_category}。
	 */
	private List<Long> resolveCategoryIds(long companyId, long defaultItemId, String itemCategory) {
		LinkedHashSet<Long> ids = new LinkedHashSet<>();
		List<ItemsRelCats> rels = itemsRelCatsRepository.listByCompanyIdAndItemId(companyId, defaultItemId);
		for (ItemsRelCats rel : rels) {
			if (rel.getCategoryId() != null && rel.getCategoryId() > 0) {
				ids.add(rel.getCategoryId());
			}
		}
		ids.addAll(parseCategoryIds(itemCategory));
		return List.copyOf(ids);
	}

	private static List<Long> parseCategoryIds(String itemCategory) {
		if (itemCategory == null || itemCategory.isBlank()) {
			return List.of();
		}
		try {
			return List.of(Long.parseLong(itemCategory.trim()));
		} catch (NumberFormatException ignored) {
			return List.of();
		}
	}
}
