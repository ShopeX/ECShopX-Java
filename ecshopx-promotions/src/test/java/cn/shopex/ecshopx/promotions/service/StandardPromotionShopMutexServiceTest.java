package cn.shopex.ecshopx.promotions.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.promotions.service.PromotionProductScopeService.ProductScope;
import cn.shopex.ecshopx.companys.domain.Companys;
import cn.shopex.ecshopx.companys.mapper.CompanysMapper;
import cn.shopex.ecshopx.promotions.domain.LimitPromotions;
import cn.shopex.ecshopx.promotions.domain.MarketingActivity;
import cn.shopex.ecshopx.promotions.mapper.LimitPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityMapper;
import cn.shopex.ecshopx.promotions.mapper.PackagePromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillActivityMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StandardPromotionShopMutexServiceTest {

	private static final long COMPANY_ID = 90L;
	private static final long SHOP_B = 3100L;
	private static final long SHOP_C = 3200L;

	@Mock private CompanysMapper companysMapper;
	@Mock private MarketingActivityMapper marketingActivityMapper;
	@Mock private SeckillActivityMapper seckillActivityMapper;
	@Mock private LimitPromotionsMapper limitPromotionsMapper;
	@Mock private PackagePromotionsMapper packagePromotionsMapper;
	@Mock private PromotionProductScopeService productScopeService;

	private StandardPromotionShopMutexService service;

	@BeforeEach
	void setUp() {
		lenient().when(productScopeService.incoming(anyLong(), any())).thenReturn(new ProductScope(true, Set.of()));
		lenient().when(productScopeService.marketing(anyLong(), any())).thenReturn(new ProductScope(true, Set.of()));
		lenient().when(productScopeService.limit(anyLong(), any())).thenReturn(new ProductScope(false, Set.of(101L)));
		service =
				new StandardPromotionShopMutexService(
						companysMapper,
						marketingActivityMapper,
						seckillActivityMapper,
						limitPromotionsMapper,
						packagePromotionsMapper,
						productScopeService);
	}

	@Test
	void platformMarketing_allShops_rejectsWhenShopBHasLimitActivity() {
		stubStandardCompany();
		LimitPromotions shopLimit = new LimitPromotions();
		shopLimit.setLimitId(11L);
		shopLimit.setLimitName("店B限购");
		shopLimit.setSourceId(SHOP_B);
		shopLimit.setStartTime(1);
		shopLimit.setEndTime(9_999_999);
		when(limitPromotionsMapper.selectList(any())).thenReturn(List.of(shopLimit));
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of());
		when(seckillActivityMapper.selectList(any())).thenReturn(List.of());
		when(packagePromotionsMapper.selectList(any())).thenReturn(List.of());

		Map<String, Object> params = platformMarketingParams();
		ResourceException ex =
				assertThrows(ResourceException.class, () -> service.assertStandardShopMutexIfApplicable(params));
		org.assertj.core.api.Assertions.assertThat(ex.getMessage()).contains("店铺[" + SHOP_B + "]已有活动");
	}

	@Test
	void shopBMarketing_rejectsWhenPlatformFullMinusCoversShop() {
		stubStandardCompany();
		MarketingActivity platform = new MarketingActivity();
		platform.setMarketingId(22L);
		platform.setMarketingName("平台满减");
		platform.setMarketingType("full_minus");
		platform.setSourceId(0L);
		platform.setUseShop(0);
		platform.setShopIds("all");
		platform.setStartTime(1);
		platform.setEndTime(9_999_999);
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of(platform));
		when(limitPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(seckillActivityMapper.selectList(any())).thenReturn(List.of());
		when(packagePromotionsMapper.selectList(any())).thenReturn(List.of());

		Map<String, Object> params = shopMarketingParams(SHOP_B);
		assertThrows(ResourceException.class, () -> service.assertStandardShopMutexIfApplicable(params));
	}

	@Test
	void platformFullDiscount_rejectsWhenShopMarketingUsesListSeckillType() {
		stubStandardCompany();
		MarketingActivity shopActivity = new MarketingActivity();
		shopActivity.setMarketingId(23L);
		shopActivity.setMarketingName("店铺满折");
		shopActivity.setMarketingType("full_discount");
		shopActivity.setSourceId(SHOP_B);
		shopActivity.setStartTime(1);
		shopActivity.setEndTime(9_999_999);
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of(shopActivity));
		when(limitPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(seckillActivityMapper.selectList(any())).thenReturn(List.of());
		when(packagePromotionsMapper.selectList(any())).thenReturn(List.of());

		Map<String, Object> params = platformMarketingParams();
		params.put("marketing_type", "full_discount");
		params.put("seckill_type", List.of("normal", "limited_time_sale"));
		assertThrows(ResourceException.class, () -> service.assertStandardShopMutexIfApplicable(params));
	}

	@Test
	void shopBAndShopC_doNotMutex() {
		stubStandardCompany();
		LimitPromotions shopB = new LimitPromotions();
		shopB.setLimitId(1L);
		shopB.setLimitName("B");
		shopB.setSourceId(SHOP_B);
		shopB.setStartTime(1);
		shopB.setEndTime(9_999_999);
		when(limitPromotionsMapper.selectList(any())).thenReturn(List.of(shopB));
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of());
		when(seckillActivityMapper.selectList(any())).thenReturn(List.of());
		when(packagePromotionsMapper.selectList(any())).thenReturn(List.of());

		Map<String, Object> params = shopMarketingParams(SHOP_C);
		assertDoesNotThrow(() -> service.assertStandardShopMutexIfApplicable(params));
	}

	@Test
	void nonStandardCompany_skipsMutex() {
		Companys c = new Companys();
		c.setMenuType(2);
		when(companysMapper.selectById(COMPANY_ID)).thenReturn(c);

		Map<String, Object> params = platformMarketingParams();
		assertDoesNotThrow(() -> service.assertStandardShopMutexIfApplicable(params));
	}

	@Test
	void platformSelectedShoes_allowsShopSelectedMilk() {
		stubStandardCompany();
		MarketingActivity milk = new MarketingActivity();
		milk.setMarketingId(457L);
		milk.setMarketingType("full_minus");
		milk.setMarketingName("满300减50");
		milk.setSourceId(SHOP_B);
		milk.setUseBound(1);
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of(milk));
		Map<String, Object> params = platformMarketingParams();
		params.put("use_bound", 1);
		params.put("item_ids", List.of(101L));
		when(productScopeService.incoming(COMPANY_ID, params)).thenReturn(new ProductScope(false, Set.of(101L)));
		when(productScopeService.marketing(COMPANY_ID, milk)).thenReturn(new ProductScope(false, Set.of(8245L)));
		assertDoesNotThrow(() -> service.assertStandardShopMutexIfApplicable(params));
	}

	@Test
	void shopSelectedShoes_allowsPlatformSelectedMilk() {
		stubStandardCompany();
		MarketingActivity platform = new MarketingActivity();
		platform.setSourceId(0L);
		platform.setUseShop(0);
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of(platform));
		Map<String, Object> params = shopMarketingParams(SHOP_B);
		when(productScopeService.incoming(COMPANY_ID, params)).thenReturn(new ProductScope(false, Set.of(101L)));
		when(productScopeService.marketing(COMPANY_ID, platform)).thenReturn(new ProductScope(false, Set.of(8245L)));
		assertDoesNotThrow(() -> service.assertStandardShopMutexIfApplicable(params));
	}

	@Test
	void matchingProduct_rejectsInBothCreationDirections() {
		stubStandardCompany();
		MarketingActivity existing = new MarketingActivity();
		existing.setSourceId(SHOP_B);
		existing.setUseShop(0);
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of(existing));
		when(productScopeService.incoming(anyLong(), any()))
				.thenReturn(new ProductScope(false, Set.of(101L)));
		when(productScopeService.marketing(COMPANY_ID, existing)).thenReturn(new ProductScope(false, Set.of(101L)));
		assertThrows(ResourceException.class,
				() -> service.assertStandardShopMutexIfApplicable(platformMarketingParams()));
		existing.setSourceId(0L);
		assertThrows(ResourceException.class,
				() -> service.assertStandardShopMutexIfApplicable(shopMarketingParams(SHOP_B)));
	}

	@Test
	void platformSelectedShops_allowsActivityFromOtherShop() {
		stubStandardCompany();
		MarketingActivity existing = new MarketingActivity();
		existing.setSourceId(SHOP_B);
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of(existing));
		Map<String, Object> params = platformMarketingParams();
		params.put("use_shop", "1");
		params.put("shop_ids", List.of(SHOP_C));
		assertDoesNotThrow(() -> service.assertStandardShopMutexIfApplicable(params));
	}

	@Test
	void shopOutsidePlatformSelection_allowsCreation() {
		stubStandardCompany();
		MarketingActivity existing = new MarketingActivity();
		existing.setSourceId(0L);
		existing.setUseShop(1);
		existing.setShopIds("," + SHOP_B + ",");
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of(existing));
		assertDoesNotThrow(() -> service.assertStandardShopMutexIfApplicable(shopMarketingParams(SHOP_C)));
	}

	@Test
	void sameShopActivities_deferToExistingProductAndTypeRules() {
		stubStandardCompany();
		MarketingActivity existing = new MarketingActivity();
		existing.setSourceId(SHOP_B);
		when(marketingActivityMapper.selectList(any())).thenReturn(List.of(existing));
		assertDoesNotThrow(() -> service.assertStandardShopMutexIfApplicable(shopMarketingParams(SHOP_B)));
	}

	@Test
	void limitedTimeSaleFromDifferentShop_isExcludedBeforeLegacyProductChecks() {
		stubStandardCompany();
		cn.shopex.ecshopx.promotions.domain.SeckillActivity activity =
				new cn.shopex.ecshopx.promotions.domain.SeckillActivity();
		activity.setSeckillType("limited_time_sale");
		activity.setSourceId(SHOP_B);
		org.assertj.core.api.Assertions.assertThat(
				service.shouldCheckLimitedTimeSale(shopMarketingParams(SHOP_C), activity)).isFalse();
		org.assertj.core.api.Assertions.assertThat(
				service.shouldCheckLimitedTimeSale(shopMarketingParams(SHOP_B), activity)).isTrue();
	}

	private void stubStandardCompany() {
		Companys c = new Companys();
		c.setMenuType(4);
		when(companysMapper.selectById(COMPANY_ID)).thenReturn(c);
	}

	private static Map<String, Object> platformMarketingParams() {
		Map<String, Object> p = new LinkedHashMap<>();
		p.put("company_id", COMPANY_ID);
		p.put("source_id", 0L);
		p.put("marketing_type", "full_minus");
		p.put("use_shop", 0);
		p.put("start_time", 100);
		p.put("end_time", 2_000_000_000);
		p.put("shop_ids", List.of(0L));
		return p;
	}

	private static Map<String, Object> shopMarketingParams(long shopId) {
		Map<String, Object> p = new LinkedHashMap<>();
		p.put("company_id", COMPANY_ID);
		p.put("source_id", shopId);
		p.put("marketing_type", "full_minus");
		p.put("use_shop", 1);
		p.put("start_time", 100);
		p.put("end_time", 2_000_000_000);
		p.put("shop_ids", List.of(shopId));
		return p;
	}
}
