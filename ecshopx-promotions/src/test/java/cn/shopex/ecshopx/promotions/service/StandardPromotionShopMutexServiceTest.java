package cn.shopex.ecshopx.promotions.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.MarketingActivityCatalogAccess;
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
	@Mock private MarketingActivityCatalogAccess marketingActivityCatalogAccess;

	private StandardPromotionShopMutexService service;

	@BeforeEach
	void setUp() {
		service =
				new StandardPromotionShopMutexService(
						companysMapper,
						marketingActivityMapper,
						seckillActivityMapper,
						limitPromotionsMapper,
						packagePromotionsMapper,
						marketingActivityCatalogAccess);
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
	void includesItemNameInMessageWhenCatalogAvailable() {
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
		when(marketingActivityCatalogAccess.loadSkuItemsList(eq(COMPANY_ID), eq(List.of(101L))))
				.thenReturn(Map.of("list", List.of(Map.of("item_name", "测试口罩"))));

		Map<String, Object> params = platformMarketingParams();
		params.put("item_ids", List.of(101L));
		ResourceException ex =
				assertThrows(ResourceException.class, () -> service.assertStandardShopMutexIfApplicable(params));
		org.assertj.core.api.Assertions.assertThat(ex.getMessage()).contains("商品[测试口罩]");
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
		p.put("end_time", 2000);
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
		p.put("end_time", 2000);
		p.put("shop_ids", List.of(shopId));
		return p;
	}
}
