package cn.shopex.ecshopx.promotions.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.goods.MarketingActivityCatalogAccess;
import cn.shopex.ecshopx.promotions.domain.MarketingActivity;
import cn.shopex.ecshopx.promotions.domain.MarketingActivityItems;
import cn.shopex.ecshopx.promotions.domain.MarketingActivityCategory;
import cn.shopex.ecshopx.promotions.domain.LimitPromotions;
import cn.shopex.ecshopx.promotions.domain.LimitItemPromotions;
import cn.shopex.ecshopx.promotions.domain.PackagePromotions;
import cn.shopex.ecshopx.promotions.domain.PackageMainItemPromotions;
import cn.shopex.ecshopx.promotions.domain.PackageItemPromotions;
import cn.shopex.ecshopx.promotions.domain.SeckillActivity;
import cn.shopex.ecshopx.promotions.domain.SeckillRelGoods;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityItemsMapper;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityCategoryMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitCategoryPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillRelGoodsMapper;
import cn.shopex.ecshopx.promotions.mapper.PackageItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.PackageMainItemPromotionsMapper;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.LongStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PromotionProductScopeServiceTest {
	@Mock MarketingActivityCatalogAccess catalog;
	@Mock MarketingActivityItemsMapper marketingItems;
	@Mock MarketingActivityCategoryMapper marketingCategories;
	@Mock LimitItemPromotionsMapper limitItems;
	@Mock LimitCategoryPromotionsMapper limitCategories;
	@Mock SeckillRelGoodsMapper seckillGoods;
	@Mock PackageItemPromotionsMapper packageItems;
	@Mock PackageMainItemPromotionsMapper packageMainItems;
	private PromotionProductScopeService service;

	@BeforeEach
	void setUp() {
		service = new PromotionProductScopeService(catalog, marketingItems, marketingCategories,
				limitItems, limitCategories, seckillGoods, packageItems, packageMainItems);
	}

	@Test
	void shoesAndMilkHaveNoIntersection() {
		MarketingActivity milk = activity(1);
		MarketingActivityItems binding = binding(8245L);
		when(marketingItems.selectList(any())).thenReturn(List.of(binding));
		var shoes = service.incoming(38, Map.of("use_bound", 1, "item_ids", List.of(101L)));
		assertThat(shoes.intersects(service.marketing(38, milk))).isFalse();
	}

	@Test
	void selectedSkuMatchesOnlyItsOwnBinding() {
		when(marketingItems.selectList(any())).thenReturn(List.of(binding(101L)));
		var selected = service.incoming(38, Map.of("use_bound", 1, "item_ids", List.of("101")));
		assertThat(selected.intersects(service.marketing(38, activity(1)))).isTrue();
		var differentSku = service.incoming(38, Map.of("use_bound", 1, "item_ids", List.of(102L)));
		assertThat(selected.intersects(differentSku)).isFalse();
	}

	@Test
	void fullStoreIntersectsSelectedProductsInBothDirections() {
		var full = service.incoming(38, Map.of("use_bound", 0));
		var selected = service.incoming(38, Map.of("use_bound", 1, "item_ids", List.of(101L)));
		assertThat(full.intersects(selected)).isTrue();
		assertThat(selected.intersects(full)).isTrue();
		assertThat(full.intersects(service.marketing(38, activity(0)))).isTrue();
		assertThat(full.intersects(service.incoming(38, Map.of("use_bound", 1, "item_ids", List.of())))).isFalse();
	}

	@Test
	void categoryResolutionIncludesSecondPage() {
		when(catalog.listItemIdsForCategoryFilter(38, List.of(7L), 1, 500))
				.thenReturn(LongStream.rangeClosed(1, 500).boxed().toList());
		when(catalog.listItemIdsForCategoryFilter(38, List.of(7L), 2, 500)).thenReturn(List.of(900L));
		var category = service.incoming(38, Map.of("use_bound", 2, "item_category", List.of(7L)));
		var selected = service.incoming(38, Map.of("use_bound", 1, "item_ids", List.of(900L)));
		assertThat(category.intersects(selected)).isTrue();
	}

	@Test
	void existingCategoryUsesCategoryRelations() {
		MarketingActivityCategory category = new MarketingActivityCategory();
		category.setCategoryId(7L);
		when(marketingCategories.selectList(any())).thenReturn(List.of(category));
		when(catalog.listItemIdsForCategoryFilter(38, List.of(7L), 1, 500)).thenReturn(List.of(101L));
		assertThat(service.marketing(38, activity(2)).itemIds()).containsExactly(101L);
	}

	@Test
	void tagsExpandDefaultItemToOtherSkus() {
		when(catalog.listItemIdsByCompanyIdAndTagIdsUnpagedOrdered(38, List.of(8L))).thenReturn(List.of(100L));
		when(catalog.loadItemNarrowMapForSkuMarketing(38, 100L)).thenReturn(Map.of("goods_id", 9L));
		when(catalog.listItemIdsByGoodsId(38, 9)).thenReturn(List.of(100L, 101L));
		var tagged = service.incoming(38, Map.of("use_bound", 3, "tag_ids", List.of(8L)));
		assertThat(tagged.itemIds()).containsExactlyInAnyOrder(100L, 101L);
	}

	@Test
	void existingBrandUsesStoredSelectorAndCatalogFilter() {
		MarketingActivity brand = activity(4);
		brand.setBrandIds("[\"8\"]");
		when(catalog.listItemIdsForBrandFilter(38, List.of(8L), 1, 500)).thenReturn(List.of(101L));
		assertThat(service.marketing(38, brand).itemIds()).containsExactly(101L);
	}

	@Test
	void limitUsesItsSelectedProductBindings() {
		LimitPromotions limit = new LimitPromotions();
		limit.setLimitId(11L);
		LimitItemPromotions binding = new LimitItemPromotions();
		binding.setItemId(101L);
		when(limitItems.selectList(any())).thenReturn(List.of(binding));
		assertThat(service.limit(38, limit).itemIds()).containsExactly(101L);
	}

	@Test
	void limitedTimeSaleUsesItsProductBindings() {
		SeckillActivity sale = new SeckillActivity();
		sale.setSeckillId(12L);
		SeckillRelGoods binding = new SeckillRelGoods();
		binding.setItemId(101L);
		when(seckillGoods.selectList(any())).thenReturn(List.of(binding));
		assertThat(service.seckill(38, sale).itemIds()).containsExactly(101L);
	}

	@Test
	void packageIncludesMainAndChildProductsInBothRepresentations() {
		var incoming = service.incoming(38, Map.of("package_id", 0L,
				"items", List.of(Map.of("item_id", 102L)),
				"main_items", List.of(Map.of("item_id", 101L))));
		PackagePromotions activity = new PackagePromotions();
		activity.setPackageId(13L);
		PackageItemPromotions child = new PackageItemPromotions();
		child.setItemId(102L);
		PackageMainItemPromotions main = new PackageMainItemPromotions();
		main.setMainItemId(101L);
		when(packageItems.selectList(any())).thenReturn(List.of(child));
		when(packageMainItems.selectList(any())).thenReturn(List.of(main));
		assertThat(incoming.itemIds()).containsExactlyInAnyOrder(101L, 102L);
		assertThat(incoming.intersects(service.packageScope(38, activity))).isTrue();
	}

	private static MarketingActivity activity(int bound) {
		MarketingActivity activity = new MarketingActivity();
		activity.setMarketingId(457L);
		activity.setUseBound(bound);
		return activity;
	}

	private static MarketingActivityItems binding(long id) {
		MarketingActivityItems row = new MarketingActivityItems();
		row.setItemId(id);
		return row;
	}
}
