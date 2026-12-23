package cn.shopex.ecshopx.goods.api.front.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.orders.port.AdminOrderDetailDistributionSupportPort;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCompanyProductModelReader;
import cn.shopex.ecshopx.crossborder.mapper.OriginCountryMapper;
import cn.shopex.ecshopx.goods.domain.GoodsExtConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsExtConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelPointAccessRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.GoodsKeywordsQueryService;
import cn.shopex.ecshopx.goods.service.items.CrossBorderItemTaxDetailService;
import cn.shopex.ecshopx.goods.service.items.DistributorItemsDetailMergeService;
import cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsListRowMapper;
import cn.shopex.ecshopx.goods.service.items.ItemDetailScalarHelper;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import cn.shopex.ecshopx.goods.service.items.ItemsCategoryPathByItemService;
import cn.shopex.ecshopx.goods.service.items.ItemsDetailIntroArticleService;
import cn.shopex.ecshopx.goods.service.items.ItemsDetailVideoPicService;
import cn.shopex.ecshopx.goods.service.items.ItemsMedicineService;
import cn.shopex.ecshopx.goods.service.items.ItemsRelAttrValuesQueryService;
import cn.shopex.ecshopx.goods.service.items.ItemsUserItemShareCheckService;
import cn.shopex.ecshopx.goods.service.items.MemberPriceListQueryService;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.items.PlatformItemsDetailCoreService;
import cn.shopex.ecshopx.goods.service.items.SupplierItemsDetailCoreService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemShareInfoService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsBatchService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsDetailActivityMergeService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsDetailNormalBranchService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsDetailOrchestratorService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsDetailPostEnrichmentService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsDetailPromotionActivityService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsFilterRequestParser;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsFilterService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsPriceAndStoreService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsPresaleEnricher;
import cn.shopex.ecshopx.goods.service.wxapp.WxappItemIntroService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappItemsFavStatusService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappScanCodeAddCartService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappShopItemsListService;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.orders.repository.ShippingTemplatesQueryRepository;
import cn.shopex.ecshopx.point.service.PointMemberRuleReadService;
import cn.shopex.ecshopx.promotions.service.SkuValidMarketingActivityService;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

@ExtendWith(MockitoExtension.class)
class ItemsControllerUrlKeyDetailTest {

	private static final long COMPANY_ID = 1L;

	@Mock private ItemsRepository itemsRepository;
	@Mock private GoodsExtConfigRepository goodsExtConfigRepository;
	@Mock private WxappGoodsItemsDetailOrchestratorService orchestratorMock;

	private ItemsController controllerWithMockOrchestrator;
	private GoodsExtConfigService goodsExtConfigService;

	@BeforeEach
	void setUp() {
		goodsExtConfigService = new GoodsExtConfigService(goodsExtConfigRepository, new ObjectMapper());
		controllerWithMockOrchestrator =
				new ItemsController(
						mock(WxappScanCodeAddCartService.class),
						mock(ItemsUserItemShareCheckService.class),
						mock(WxappItemIntroService.class),
						mock(WxappGoodsItemsListService.class),
						mock(WxappShopItemsListService.class),
						mock(WxappGoodsItemsFilterRequestParser.class),
						mock(WxappGoodsItemsFilterService.class),
						mock(GoodsKeywordsQueryService.class),
						mock(WxappGoodsItemsBatchService.class),
						orchestratorMock,
						mock(WxappGoodsItemsPriceAndStoreService.class),
						mock(WxappItemsFavStatusService.class),
						mock(MemberPriceListQueryService.class),
						mock(WxappGoodsItemShareInfoService.class),
						new LangueProperties());
	}

	@Test
	void getItemsDetail_numericPath_skipsUrlKeyLookup() {
		MockHttpServletRequest request = requestWithCompany(COMPANY_ID);
		when(orchestratorMock.execute(
						eq(request), eq(6763L), eq(COMPANY_ID), eq(0L), eq(""), eq(null), eq(null), eq(129L), eq(false)))
				.thenReturn(Map.of("item_id", 6763L, "url_key", "openmove"));

		ResponseEntity<ApiResult<Map<String, Object>>> resp =
				controllerWithMockOrchestrator.getItemsDetail("6763", request, null, null, "129", null, null);

		assertEquals(6763L, resp.getBody().getData().get("item_id"));
		verify(orchestratorMock, never()).resolveItemIdByUrlKeyOrThrow(anyLong(), anyString(), org.mockito.ArgumentMatchers.any());
	}

	@Test
	void getItemsDetail_slugPathWithDistributorId_resolvesFixedPlatformItemAndPassesDtid() {
		MockHttpServletRequest request = requestWithCompany(COMPANY_ID);
		when(orchestratorMock.resolveItemIdByUrlKeyOrThrow(COMPANY_ID, "openmove", null)).thenReturn(6763L);
		when(orchestratorMock.execute(
						eq(request), eq(6763L), eq(COMPANY_ID), eq(0L), eq(""), eq(null), eq(null), eq(129L), eq(false)))
				.thenReturn(Map.of("item_id", 6763L, "distributor_id", 129L, "url_key", "openmove"));

		ResponseEntity<ApiResult<Map<String, Object>>> resp =
				controllerWithMockOrchestrator.getItemsDetail("openmove", request, null, null, "129", null, null);

		assertEquals(6763L, resp.getBody().getData().get("item_id"));
		assertEquals(129L, resp.getBody().getData().get("distributor_id"));
	}

	@Test
	void getItemsDetail_zeroOrNegativeNumericPath_throwsNotFoundWithoutUrlKeyLookup() {
		MockHttpServletRequest request = requestWithCompany(COMPANY_ID);
		assertThrows(
				ResourceException.class,
				() -> controllerWithMockOrchestrator.getItemsDetail("0", request, null, null, null, null, null));
		verify(orchestratorMock, never()).resolveItemIdByUrlKeyOrThrow(anyLong(), anyString(), anyString());
	}

	@Test
	void orchestratorResolveItemIdByUrlKeyOrThrow_coversHitMissInvalidAndPreview() {
		WxappGoodsItemsDetailOrchestratorService realOrchestrator =
				new WxappGoodsItemsDetailOrchestratorService(
						mock(MemberAccountService.class),
						itemsRepository,
						mock(SupplierItemsRepository.class),
						mock(WxappGoodsItemsDetailPromotionActivityService.class),
						mock(PlatformItemsDetailCoreService.class),
						mock(SupplierItemsDetailCoreService.class),
						mock(DistributorItemsDetailMergeService.class),
						mock(OperatorCartCompanyProductModelReader.class),
						mock(WxappGoodsItemsDetailActivityMergeService.class),
						mock(WxappGoodsItemsDetailNormalBranchService.class),
						mock(WxappGoodsItemsDetailPostEnrichmentService.class),
						mock(SkuValidMarketingActivityService.class),
						new ObjectMapper(),
						mock(ItemLogisticsStoreEnricher.class),
						mock(OnlineRuleInventoryService.class),
						new LangueProperties(),
						mock(WxappGoodsPresaleEnricher.class),
						goodsExtConfigService);

		Items approvedDefault = new Items();
		approvedDefault.setItemId(6763L);
		approvedDefault.setGoodsId(6700L);
		when(goodsExtConfigRepository.findGoodsIdByCompanyAndUrlKey(COMPANY_ID, "openmove"))
				.thenReturn(6700L);
		when(itemsRepository.findApprovedDefaultSkuByGoodsIdAndCompany(6700L, COMPANY_ID))
				.thenReturn(approvedDefault);
		assertEquals(6763L, realOrchestrator.resolveItemIdByUrlKeyOrThrow(COMPANY_ID, " OpenMove ", null));

		// Preview mode does not support url_key
		assertThrows(
				ResourceException.class,
				() -> realOrchestrator.resolveItemIdByUrlKeyOrThrow(COMPANY_ID, "openmove", "preview"));

		// Invalid format / reserved word does not hit DB
		assertThrows(
				ResourceException.class,
				() -> realOrchestrator.resolveItemIdByUrlKeyOrThrow(COMPANY_ID, "filter", null));
		verify(goodsExtConfigRepository, never()).findGoodsIdByCompanyAndUrlKey(COMPANY_ID, "filter");

		// Unknown slug throws 422 ResourceException
		when(goodsExtConfigRepository.findGoodsIdByCompanyAndUrlKey(COMPANY_ID, "unknown-slug"))
				.thenReturn(null);
		assertThrows(
				ResourceException.class,
				() -> realOrchestrator.resolveItemIdByUrlKeyOrThrow(COMPANY_ID, "unknown-slug", null));
	}

	@Test
	void detailCoreAndShareInfo_enrichFromGoodsExtConfig() {
		Items noSlug = new Items();
		noSlug.setItemId(101L);
		Map<String, Object> rowWithoutSlug = GoodsItemsListRowMapper.toRow(noSlug);
		assertFalse(rowWithoutSlug.containsKey("url_key"));

		Items childSku = new Items();
		childSku.setItemId(102L);
		childSku.setDefaultItemId(101L);
		childSku.setGoodsId(101L);
		childSku.setItemType("normal");
		childSku.setNospec("false");

		Items defaultSku = new Items();
		defaultSku.setItemId(101L);
		defaultSku.setDefaultItemId(101L);
		defaultSku.setGoodsId(101L);
		defaultSku.setIsDefault(true);

		GoodsExtConfig ext = new GoodsExtConfig();
		ext.setCompanyId(COMPANY_ID);
		ext.setGoodsId(101L);
		ext.setUrlKey("openmove");
		ext.setItemDescriptions("[{\"pic\":\"https://img/d1.jpg\",\"desc\":\"卖点1\"}]");
		ext.setSharePic("https://img/share.jpg");
		ext.setShareTitle("OpenMove");
		ext.setShareDesc("开放双耳");
		when(goodsExtConfigRepository.getByCompanyAndGoodsId(COMPANY_ID, 101L)).thenReturn(ext);

		ItemRelAttributesRepository relAttrRepo = mock(ItemRelAttributesRepository.class);
		ItemsRelAttrValuesQueryService relAttrQuery = mock(ItemsRelAttrValuesQueryService.class);
		when(itemsRepository.getByItemIdAndCompany(102L, COMPANY_ID)).thenReturn(childSku);
		when(itemsRepository.trySelectDataSource(102L, COMPANY_ID)).thenReturn(Optional.empty());
		when(itemsRepository.listByDefaultItemIdAndCompany(101L, COMPANY_ID))
				.thenReturn(List.of(defaultSku, childSku));
		when(relAttrRepo.listByCompanyAndItemId(COMPANY_ID, 101L)).thenReturn(List.of());
		when(relAttrRepo.listByCompanyItemIdsAndAttributeType(COMPANY_ID, List.of(102L), "item_spec"))
				.thenReturn(List.of());
		when(relAttrQuery.assemble(eq(COMPANY_ID), org.mockito.ArgumentMatchers.anyList()))
				.thenReturn(
						new ItemsRelAttrValuesQueryService.ItemDetailAttrData(
								Map.of(), List.of(), Map.of(), List.of(), List.of(), List.of(), Map.of()));
		PointMemberRuleReadService pointRule = mock(PointMemberRuleReadService.class);
		when(pointRule.getPointRule(COMPANY_ID)).thenReturn(Map.of("access", "order"));

		PlatformItemsDetailCoreService detailCore =
				new PlatformItemsDetailCoreService(
						itemsRepository,
						relAttrRepo,
						relAttrQuery,
						mock(ItemsRelCatsRepository.class),
						mock(ItemsRelPointAccessRepository.class),
						pointRule,
						mock(ItemsCategoryPathByItemService.class),
						mock(ItemsDetailIntroArticleService.class),
						mock(ItemsDetailVideoPicService.class),
						mock(AdminOrderDetailDistributionSupportPort.class),
						mock(OriginCountryMapper.class),
						mock(CrossBorderItemTaxDetailService.class),
						mock(ShippingTemplatesQueryRepository.class),
						mock(ItemsMedicineService.class),
						new ItemDetailScalarHelper(),
						goodsExtConfigService);

		Map<String, Object> detail = detailCore.build(COMPANY_ID, 102L, "", List.of(102L));
		assertEquals("openmove", detail.get("url_key"));
		assertEquals(
				List.of(Map.of("pic", "https://img/d1.jpg", "desc", "卖点1")),
				detail.get("item_descriptions"));
		assertEquals("https://img/share.jpg", detail.get("share_pic"));
		assertEquals("OpenMove", detail.get("share_title"));
		assertEquals("开放双耳", detail.get("share_desc"));

		// WxappGoodsItemShareInfoService enriches share_pic/share_title/share_desc/url_key
		Items shareRow = new Items();
		shareRow.setItemId(101L);
		shareRow.setGoodsId(101L);
		shareRow.setItemName("OpenMove 耳机");
		shareRow.setPrice(59800);
		shareRow.setPics("[\"https://img/main.jpg\"]");
		when(itemsRepository.getSimpleInfoForWxappShare(COMPANY_ID, 101L)).thenReturn(shareRow);

		WxappGoodsItemShareInfoService shareInfoService =
				new WxappGoodsItemShareInfoService(
						itemsRepository, new ObjectMapper(), goodsExtConfigService);
		Map<String, Object> sharePayload = shareInfoService.buildSharePayload(COMPANY_ID, 101L);
		assertEquals("https://img/share.jpg", sharePayload.get("share_pic"));
		assertEquals("OpenMove", sharePayload.get("share_title"));
		assertEquals("开放双耳", sharePayload.get("share_desc"));
		assertEquals("openmove", sharePayload.get("url_key"));
	}

	private static MockHttpServletRequest requestWithCompany(long companyId) {
		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setAttribute(H5FrontAuthAttributes.H5_COMPANY_ID, companyId);
		return req;
	}
}
