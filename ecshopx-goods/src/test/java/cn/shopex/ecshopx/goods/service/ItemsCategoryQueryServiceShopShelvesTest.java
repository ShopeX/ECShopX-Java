package cn.shopex.ecshopx.goods.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.distribution.service.DistributorListQueryService;
import cn.shopex.ecshopx.goods.domain.ItemsCategory;
import cn.shopex.ecshopx.goods.domain.ItemsRelCats;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryProfitRepository;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.popularize.CompanyPopularizeConfigReadService;
import cn.shopex.ecshopx.popularize.service.PromoterGoodsListForShopQueryService;
import cn.shopex.ecshopx.salesperson.service.WxappItemsListSalesmanDistributorResolveService;
import cn.shopex.ecshopx.wechat.repository.WeappCustomizePageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsCategoryQueryServiceShopShelvesTest {

	private static final long COMPANY_ID = 38L;
	private static final long VIEWER_USER_ID = 99L;
	private static final long SHOP_OWNER_USER_ID = 261L;

	@Mock
	private ItemsCategoryRepository itemsCategoryRepository;
	@Mock
	private ItemsCategoryTreeService itemsCategoryTreeService;
	@Mock
	private ItemsCategoryMultiLangApplier itemsCategoryMultiLangApplier;
	@Mock
	private ItemsCategoryProfitRepository itemsCategoryProfitRepository;
	@Mock
	private WeappCustomizePageRepository weappCustomizePageRepository;
	@Mock
	private ItemsCategoryDistributorIdResolver distributorIdResolver;
	@Mock
	private ItemsCategoryFrontDisplayResolver frontDisplayResolver;
	@Mock
	private CompanyPopularizeConfigReadService companyPopularizeConfigReadService;
	@Mock
	private DistributorListQueryService distributorListQueryService;
	@Mock
	private ItemsRepository itemsRepository;
	@Mock
	private ItemsRelCatsRepository itemsRelCatsRepository;
	@Mock
	private WxappItemsListSalesmanDistributorResolveService wxappItemsListSalesmanDistributorResolveService;
	@Mock
	private PromoterGoodsListForShopQueryService promoterGoodsListForShopQueryService;

	private ItemsCategoryQueryService service;

	@BeforeEach
	void setUp() {
		service = new ItemsCategoryQueryService(itemsCategoryRepository, itemsCategoryTreeService,
				itemsCategoryMultiLangApplier, itemsCategoryProfitRepository, weappCustomizePageRepository,
				distributorIdResolver, frontDisplayResolver, new ObjectMapper(), companyPopularizeConfigReadService,
				distributorListQueryService, itemsRepository, itemsRelCatsRepository,
				wxappItemsListSalesmanDistributorResolveService, promoterGoodsListForShopQueryService);
	}

	@Test
	void getWxappShopShelvesCategoryList_previewShop_resolvesSalespersonShopsByShopUserId() {
		when(companyPopularizeConfigReadService.getGoodsMode(COMPANY_ID)).thenReturn("select");
		when(promoterGoodsListForShopQueryService.listGoodsIdsJoinedItemsForShop(eq(COMPANY_ID),
				eq(SHOP_OWNER_USER_ID), eq(false))).thenReturn(List.of());
		when(itemsRepository.listItemIdsForShopShelvesListing(eq(COMPANY_ID), any(), eq(true))).thenReturn(List.of());
		Map<String, Object> emptyList = new LinkedHashMap<>();
		emptyList.put("total_count", 0L);
		emptyList.put("list", List.of());
		when(itemsCategoryRepository.listsWxappLevelCategoryWithTotalCount(any(), eq(COMPANY_ID), anyLong(), anyInt(),
				anyInt())).thenReturn(emptyList);
		when(wxappItemsListSalesmanDistributorResolveService.listRawSalespersonShopIdsForWxappUser(COMPANY_ID,
				SHOP_OWNER_USER_ID, 500)).thenReturn(List.of(10L));

		Map<String, Object> result = service.getWxappShopShelvesCategoryList(COMPANY_ID, String.valueOf(SHOP_OWNER_USER_ID),
				VIEWER_USER_ID, null, null, "zh-CN", 0L);

		assertThat(result.get("total_count")).isEqualTo(0L);
		verify(wxappItemsListSalesmanDistributorResolveService).listRawSalespersonShopIdsForWxappUser(COMPANY_ID,
				SHOP_OWNER_USER_ID, 500);
		verify(promoterGoodsListForShopQueryService).listGoodsIdsJoinedItemsForShop(COMPANY_ID, SHOP_OWNER_USER_ID, false);
	}

	@Test
	void getWxappShopShelvesCategoryList_derivedTopCategories_skipsSalespersonDistributorFilter() {
		when(companyPopularizeConfigReadService.getGoodsMode(COMPANY_ID)).thenReturn("select");
		when(promoterGoodsListForShopQueryService.listGoodsIdsJoinedItemsForShop(eq(COMPANY_ID), eq(SHOP_OWNER_USER_ID),
				eq(false))).thenReturn(List.of(100L));
		when(itemsRepository.listItemIdsForShopShelvesListing(eq(COMPANY_ID), any(), eq(true))).thenReturn(List.of(6151L));
		ItemsRelCats rel = new ItemsRelCats();
		rel.setCategoryId(6481L);
		when(itemsRelCatsRepository.listByCompanyIdAndItemIdIn(eq(COMPANY_ID), any())).thenReturn(List.of(rel));
		ItemsCategory cat = new ItemsCategory();
		cat.setCategoryId(6481L);
		cat.setParentId(0L);
		when(itemsCategoryRepository.findEntityByCompanyAndCategoryId(COMPANY_ID, 6481L)).thenReturn(Optional.of(cat));
		Map<String, Object> hit = new LinkedHashMap<>();
		hit.put("total_count", 1L);
		hit.put("list", List.of(Map.of("category_id", "6481")));
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> filterCaptor = ArgumentCaptor.forClass(Map.class);
		when(itemsCategoryRepository.listsWxappLevelCategoryWithTotalCount(filterCaptor.capture(), eq(COMPANY_ID), anyLong(),
				anyInt(), anyInt())).thenReturn(hit);

		Map<String, Object> result = service.getWxappShopShelvesCategoryList(COMPANY_ID, String.valueOf(SHOP_OWNER_USER_ID),
				SHOP_OWNER_USER_ID, null, null, "zh-CN", 0L);

		assertThat(result.get("total_count")).isEqualTo(1L);
		Map<String, Object> filter = filterCaptor.getValue();
		assertThat(filter).containsKey("category_id_in");
		assertThat(filter).doesNotContainKey("distributor_id_in");
		verify(wxappItemsListSalesmanDistributorResolveService, never()).listRawSalespersonShopIdsForWxappUser(anyLong(),
				anyLong(), anyInt());
	}
}