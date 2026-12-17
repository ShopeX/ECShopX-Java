package cn.shopex.ecshopx.promotions.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.MarketingActivityCatalogAccess;
import cn.shopex.ecshopx.companys.domain.Companys;
import cn.shopex.ecshopx.companys.mapper.CompanysMapper;
import cn.shopex.ecshopx.promotions.domain.MarketingActivity;
import cn.shopex.ecshopx.promotions.domain.MarketingActivityItems;
import cn.shopex.ecshopx.promotions.domain.SeckillActivity;
import cn.shopex.ecshopx.promotions.domain.SeckillRelGoods;
import cn.shopex.ecshopx.promotions.dto.MarketingActivityConflictRow;
import cn.shopex.ecshopx.promotions.dto.MarketingActivityItemBindingRow;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityMapper;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityItemsMapper;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityCategoryMapper;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityConflictQueryMapper;
import cn.shopex.ecshopx.promotions.mapper.PromotionGroupsActivityMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillActivityMapper;
import cn.shopex.ecshopx.promotions.mapper.BargainPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillRelGoodsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitCategoryPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.PackagePromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.PackageItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.PackageMainItemPromotionsMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MarketingActivityShopProductConflictTest {
	@Mock CompanysMapper companys;
	@Mock MarketingActivityMapper activities;
	@Mock MarketingActivityItemsMapper marketingItems;
	@Mock MarketingActivityCategoryMapper marketingCategories;
	@Mock MarketingActivityCatalogAccess catalog;
	@Mock MarketingActivityConflictQueryMapper queries;
	@Mock PromotionGroupsActivityMapper groups;
	@Mock SeckillActivityMapper seckills;
	@Mock BargainPromotionsMapper bargains;
	@Mock SeckillRelGoodsMapper seckillItems;
	@Mock LimitItemPromotionsMapper limitItems;
	@Mock LimitCategoryPromotionsMapper limitCategories;
	@Mock LimitPromotionsMapper limits;
	@Mock PackagePromotionsMapper packages;
	@Mock PackageItemPromotionsMapper packageItems;
	@Mock PackageMainItemPromotionsMapper packageMainItems;
	private MarketingActivityCrossPromotionGuardService guard;

	@BeforeEach
	void setUp() {
		PromotionProductScopeService scopes = new PromotionProductScopeService(catalog, marketingItems,
				marketingCategories, limitItems, limitCategories, seckillItems, packageItems, packageMainItems);
		StandardPromotionShopMutexService mutex = new StandardPromotionShopMutexService(
				companys, activities, seckills, limits, packages, scopes);
		guard = new MarketingActivityCrossPromotionGuardService(queries, groups, seckills, bargains,
				catalog, seckillItems, limitItems, packages, packageMainItems, packageItems, limits,
				limitCategories, new ObjectMapper(), mutex);
		Companys company = new Companys();
		company.setMenuType(4);
		org.mockito.Mockito.lenient().when(companys.selectById(38L)).thenReturn(company);
		when(catalog.loadSkuItemsList(38, List.of(101L)))
				.thenReturn(Map.of("list", List.of(Map.of("item_id", 101L))));
	}

	@Test
	void platformShoesAndShopMilk_passTheNormalMarketingGuard() {
		MarketingActivity milk = new MarketingActivity();
		milk.setMarketingId(457L);
		milk.setMarketingType("full_minus");
		milk.setSourceId(3368L);
		milk.setUseBound(1);
		MarketingActivityItems binding = new MarketingActivityItems();
		binding.setItemId(8245L);
		when(activities.selectList(any())).thenReturn(List.of(milk));
		when(marketingItems.selectList(any())).thenReturn(List.of(binding));
		assertDoesNotThrow(() -> guard.checkActivityValidByMarketing(params(0)));
	}

	@Test
	void sameShopMatchingMarketingProduct_stillRejects() {
		MarketingActivityItemBindingRow binding = new MarketingActivityItemBindingRow();
		binding.setMarketingId(457L);
		binding.setItemId(101L);
		binding.setItemType("normal");
		when(queries.selectPromotionItemBindings(eq(38L), eq(List.of(101L)), eq("normal"), anyLong()))
				.thenReturn(List.of(binding));
		MarketingActivityConflictRow hit = new MarketingActivityConflictRow();
		hit.setMarketingId(457L);
		hit.setSourceId(3368L);
		when(queries.selectOverlappingMarketingActivities(eq(38L), any(), any(), anyLong(), anyLong()))
				.thenReturn(List.of(hit));
		assertThrows(ResourceException.class, () -> guard.checkActivityValidByMarketing(params(3368)));
	}

	@Test
	void differentShopsSameLimitedTimeSaleProduct_allowsCreation() {
		SeckillActivity existing = limitedTimeSale(3368);
		when(seckills.selectList(any())).thenReturn(List.of(existing));
		assertDoesNotThrow(() -> guard.checkActivityValidByMarketing(params(3369)));
	}

	@Test
	void sameShopSameLimitedTimeSaleProduct_stillRejects() {
		SeckillActivity existing = limitedTimeSale(3368);
		when(seckills.selectList(any())).thenReturn(List.of(existing));
		SeckillRelGoods binding = new SeckillRelGoods();
		binding.setItemId(101L);
		when(seckillItems.selectList(any())).thenReturn(List.of(binding));
		assertThrows(ResourceException.class, () -> guard.checkActivityValidByMarketing(params(3368)));
	}

	private static SeckillActivity limitedTimeSale(long shop) {
		SeckillActivity existing = new SeckillActivity();
		existing.setSeckillId(12L);
		existing.setSeckillType("limited_time_sale");
		existing.setActivityName("特惠");
		existing.setSourceId(shop);
		return existing;
	}

	private static Map<String, Object> params(long source) {
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("company_id", 38L);
		params.put("source_id", source);
		params.put("marketing_type", "full_discount");
		params.put("use_bound", 1);
		params.put("item_ids", List.of(101L));
		params.put("use_shop", 0);
		params.put("shop_ids", List.of(source));
		params.put("start_time", 1_794_499_200L);
		params.put("end_time", 2_000_000_000L);
		return params;
	}
}
