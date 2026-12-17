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

package cn.shopex.ecshopx.promotions.service;

import cn.shopex.ecshopx.common.goods.MarketingActivityCatalogAccess;
import cn.shopex.ecshopx.promotions.domain.LimitCategoryPromotions;
import cn.shopex.ecshopx.promotions.domain.LimitItemPromotions;
import cn.shopex.ecshopx.promotions.domain.LimitPromotions;
import cn.shopex.ecshopx.promotions.domain.MarketingActivity;
import cn.shopex.ecshopx.promotions.domain.MarketingActivityCategory;
import cn.shopex.ecshopx.promotions.domain.MarketingActivityItems;
import cn.shopex.ecshopx.promotions.domain.PackageItemPromotions;
import cn.shopex.ecshopx.promotions.domain.PackageMainItemPromotions;
import cn.shopex.ecshopx.promotions.domain.PackagePromotions;
import cn.shopex.ecshopx.promotions.domain.SeckillActivity;
import cn.shopex.ecshopx.promotions.domain.SeckillRelGoods;
import cn.shopex.ecshopx.promotions.mapper.LimitCategoryPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityCategoryMapper;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityItemsMapper;
import cn.shopex.ecshopx.promotions.mapper.PackageItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.PackageMainItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillRelGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/** Resolves activity product coverage using the same catalog filters as activity item lists. */
@Service
public class PromotionProductScopeService {

	private static final int PAGE_SIZE = 500;
	private final MarketingActivityCatalogAccess catalog;
	private final MarketingActivityItemsMapper marketingItemsMapper;
	private final MarketingActivityCategoryMapper marketingCategoryMapper;
	private final LimitItemPromotionsMapper limitItemsMapper;
	private final LimitCategoryPromotionsMapper limitCategoryMapper;
	private final SeckillRelGoodsMapper seckillGoodsMapper;
	private final PackageItemPromotionsMapper packageItemsMapper;
	private final PackageMainItemPromotionsMapper packageMainItemsMapper;

	public PromotionProductScopeService(
			MarketingActivityCatalogAccess catalog,
			MarketingActivityItemsMapper marketingItemsMapper,
			MarketingActivityCategoryMapper marketingCategoryMapper,
			LimitItemPromotionsMapper limitItemsMapper,
			LimitCategoryPromotionsMapper limitCategoryMapper,
			SeckillRelGoodsMapper seckillGoodsMapper,
			PackageItemPromotionsMapper packageItemsMapper,
			PackageMainItemPromotionsMapper packageMainItemsMapper) {
		this.catalog = catalog;
		this.marketingItemsMapper = marketingItemsMapper;
		this.marketingCategoryMapper = marketingCategoryMapper;
		this.limitItemsMapper = limitItemsMapper;
		this.limitCategoryMapper = limitCategoryMapper;
		this.seckillGoodsMapper = seckillGoodsMapper;
		this.packageItemsMapper = packageItemsMapper;
		this.packageMainItemsMapper = packageMainItemsMapper;
	}

	public record ProductScope(boolean allItems, Set<Long> itemIds) {
		public boolean intersects(ProductScope other) {
			if (allItems && other.allItems) {
				return true;
			}
			if (allItems) {
				return !other.itemIds.isEmpty();
			}
			if (other.allItems) {
				return !itemIds.isEmpty();
			}
			return itemIds.stream().anyMatch(other.itemIds::contains);
		}
	}

	public ProductScope incoming(long companyId, Map<String, Object> params) {
		int bound = params.get("use_bound") == null ? 0 : Integer.parseInt(params.get("use_bound").toString());
		if (params.containsKey("package_id") || params.containsKey("main_items")) {
			Set<Long> ids = new LinkedHashSet<>(ids(params.get("item_ids")));
			ids.addAll(ids(params.get("main_item_ids")));
			for (String key : List.of("items", "main_items")) {
				if (params.get(key) instanceof List<?> rows) {
					for (Object row : rows) {
						if (row instanceof Map<?, ?> map && map.get("item_id") != null) {
							ids.add(Long.parseLong(map.get("item_id").toString()));
						}
					}
				}
			}
			return new ProductScope(false, ids);
		}
		String key = switch (bound) {
			case 2 -> "item_category";
			case 3 -> "tag_ids";
			case 4 -> "brand_ids";
			default -> "item_ids";
		};
		return resolve(companyId, bound, ids(params.get(key)));
	}

	public ProductScope marketing(long companyId, MarketingActivity activity) {
		int bound = activity.getUseBound() == null ? 0 : activity.getUseBound();
		if (bound == 0) {
			return resolve(companyId, bound, List.of());
		}
		List<Long> selectors = marketingItemsMapper.selectList(new LambdaQueryWrapper<MarketingActivityItems>()
				.eq(MarketingActivityItems::getCompanyId, companyId)
				.eq(MarketingActivityItems::getMarketingId, activity.getMarketingId()))
				.stream().map(MarketingActivityItems::getItemId).toList();
		if (bound == 2) {
			Set<Long> categories = new LinkedHashSet<>(selectors);
			marketingCategoryMapper.selectList(new LambdaQueryWrapper<MarketingActivityCategory>()
					.eq(MarketingActivityCategory::getCompanyId, companyId)
					.eq(MarketingActivityCategory::getMarketingId, activity.getMarketingId()))
					.forEach(row -> categories.add(row.getCategoryId()));
			selectors = new ArrayList<>(categories);
		}
		if (bound == 3) {
			selectors = union(selectors, csvIds(activity.getTagIds()));
		}
		if (bound == 4) {
			selectors = union(selectors, csvIds(activity.getBrandIds()));
		}
		return resolve(companyId, bound, selectors);
	}

	public ProductScope limit(long companyId, LimitPromotions activity) {
		int bound = activity.getUseBound() == null ? 1 : activity.getUseBound();
		List<Long> selectors = switch (bound) {
			case 2 -> limitCategoryMapper.selectList(new LambdaQueryWrapper<LimitCategoryPromotions>()
					.eq(LimitCategoryPromotions::getCompanyId, companyId)
					.eq(LimitCategoryPromotions::getLimitId, activity.getLimitId()))
					.stream().map(LimitCategoryPromotions::getCategoryId).toList();
			case 3 -> csvIds(activity.getTagIds());
			case 4 -> csvIds(activity.getBrandIds());
			default -> limitItemsMapper.selectList(new LambdaQueryWrapper<LimitItemPromotions>()
					.eq(LimitItemPromotions::getCompanyId, companyId)
					.eq(LimitItemPromotions::getLimitId, activity.getLimitId()))
					.stream().map(LimitItemPromotions::getItemId).toList();
		};
		return resolve(companyId, bound, selectors);
	}

	public ProductScope seckill(long companyId, SeckillActivity activity) {
		return new ProductScope(false, new LinkedHashSet<>(seckillGoodsMapper.selectList(
				new LambdaQueryWrapper<SeckillRelGoods>()
						.eq(SeckillRelGoods::getCompanyId, companyId)
						.eq(SeckillRelGoods::getSeckillId, activity.getSeckillId())
						.and(q -> q.eq(SeckillRelGoods::getDisabled, false).or().isNull(SeckillRelGoods::getDisabled)))
				.stream().map(SeckillRelGoods::getItemId).toList()));
	}

	public ProductScope packageScope(long companyId, PackagePromotions activity) {
		Set<Long> ids = new LinkedHashSet<>(packageItemsMapper.selectList(new LambdaQueryWrapper<PackageItemPromotions>()
				.eq(PackageItemPromotions::getCompanyId, companyId)
				.eq(PackageItemPromotions::getPackageId, activity.getPackageId()))
				.stream().map(PackageItemPromotions::getItemId).toList());
		packageMainItemsMapper.selectList(new LambdaQueryWrapper<PackageMainItemPromotions>()
				.eq(PackageMainItemPromotions::getCompanyId, companyId)
				.eq(PackageMainItemPromotions::getPackageId, activity.getPackageId()))
				.forEach(row -> ids.add(row.getMainItemId()));
		return new ProductScope(false, ids);
	}

	private ProductScope resolve(long companyId, int bound, List<Long> selectors) {
		if (bound == 0) {
			return new ProductScope(true, Set.of());
		}
		if (selectors.isEmpty()) {
			return new ProductScope(false, Set.of());
		}
		if (bound == 1) {
			return new ProductScope(false, new LinkedHashSet<>(selectors));
		}
		Set<Long> itemIds = new LinkedHashSet<>();
		if (bound == 3) {
			List<Long> taggedIds = catalog.listItemIdsByCompanyIdAndTagIdsUnpagedOrdered(companyId, selectors);
			itemIds.addAll(taggedIds);
			// Tags belong to default items. Expand to every SKU in the tagged product.
			Set<Long> expandedGoods = new LinkedHashSet<>();
			for (Long itemId : taggedIds) {
				Map<String, Object> item = catalog.loadItemNarrowMapForSkuMarketing(companyId, itemId);
				if (item != null && item.get("goods_id") != null) {
					long goodsId = Long.parseLong(item.get("goods_id").toString());
					if (goodsId > 0 && expandedGoods.add(goodsId)) {
						itemIds.addAll(catalog.listItemIdsByGoodsId(companyId, goodsId));
					}
				}
			}
		} else {
			List<Long> pageIds;
			int page = 1;
			do {
				pageIds = bound == 2
						? catalog.listItemIdsForCategoryFilter(companyId, selectors, page, PAGE_SIZE)
						: catalog.listItemIdsForBrandFilter(companyId, selectors, page, PAGE_SIZE);
				itemIds.addAll(pageIds);
				page++;
			} while (pageIds.size() == PAGE_SIZE);
		}
		return new ProductScope(false, itemIds);
	}

	private static List<Long> union(List<Long> left, List<Long> right) {
		Set<Long> result = new LinkedHashSet<>(left);
		result.addAll(right);
		return new ArrayList<>(result);
	}

	private static List<Long> ids(Object raw) {
		if (!(raw instanceof List<?> values)) {
			return List.of();
		}
		return values.stream().filter(java.util.Objects::nonNull)
				.map(value -> Long.parseLong(value.toString())).filter(value -> value > 0).distinct().toList();
	}

	private static List<Long> csvIds(String raw) {
		if (raw == null || raw.isBlank()) {
			return List.of();
		}
		String csv = raw.replace("[", "").replace("]", "").replace("\"", "");
		return java.util.Arrays.stream(csv.split(",")).map(String::trim).filter(value -> !value.isEmpty())
				.map(Long::parseLong).filter(value -> value > 0).distinct().toList();
	}
}
