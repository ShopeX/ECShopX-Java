package cn.shopex.ecshopx.goods.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import cn.shopex.ecshopx.common.port.shuyun.ShuyunOpenPlatformCategorySyncPort;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.distribution.service.DistributorListQueryService;
import cn.shopex.ecshopx.distribution.service.distributor.DistributorCouponListAppendService;
import cn.shopex.ecshopx.goods.api.front.v1.CategoryController;
import cn.shopex.ecshopx.goods.domain.GoodsCategoryItemSort;
import cn.shopex.ecshopx.goods.domain.ItemsCategory;
import cn.shopex.ecshopx.goods.repository.ItemCrossBorderTaxQueryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryProfitRepository;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsListQueryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsQueryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsTagsRepository;
import cn.shopex.ecshopx.goods.search.GoodsSearchFacade;
import cn.shopex.ecshopx.goods.search.SearchEsProperties;
import cn.shopex.ecshopx.goods.search.price.SearchMemberTierResolver;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import cn.shopex.ecshopx.goods.service.items.ItemsCategoryItemIdResolver;
import cn.shopex.ecshopx.goods.service.pointsmall.PointsmallFrontBrandListService;
import cn.shopex.ecshopx.goods.service.popularize.CompanyPopularizeConfigReadService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsKeywordSpecialCharChecker;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListMemberPriceApplyService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListParamBuilder;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListPromoterPriceReplaceService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListQueryOrchestrator;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListServiceImpl;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsPresaleEnricher;
import cn.shopex.ecshopx.goods.service.wxapp.WxappPromoterPointConvertService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappStandardDistributorSkuListReplaceService;
import cn.shopex.ecshopx.goods.support.ItemLangShardJdbc;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardCardIdsByGoodsForListService;
import cn.shopex.ecshopx.members.mapper.MemberItemsFavMapper;
import cn.shopex.ecshopx.orders.mapper.CartMapper;
import cn.shopex.ecshopx.popularize.service.PromoterGoodsListForShopQueryService;
import cn.shopex.ecshopx.popularize.service.PromoterOnsaleGoodsIdsQueryService;
import cn.shopex.ecshopx.promotions.service.GoodsItemsListPromotionEnrichmentService;
import cn.shopex.ecshopx.salesperson.service.WxappItemsListSalesmanDistributorResolveService;
import cn.shopex.ecshopx.salesperson.service.WxappItemsListSalesmanGateResult;
import cn.shopex.ecshopx.tdkset.service.TdkGivenSaveService;
import cn.shopex.ecshopx.wechat.repository.WeappCustomizePageRepository;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;

class CategorySeoAndUrlKeyTest {

	@BeforeAll
	static void initMybatisPlusLambdaCache() {
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), ItemsCategory.class);
	}

	@Test
	void entityMetadata_declaresCategoryUrlKeyUniqueIndexAndItemSortSchema() {
		MpTable catTable = ItemsCategory.class.getAnnotation(MpTable.class);
		assertThat(catTable).isNotNull();
		assertThat(Arrays.stream(catTable.uniqueIndexes()).map(MpIndex::name))
				.contains("uk_cat_company_dist_urlkey");

		MpTable sortTable = GoodsCategoryItemSort.class.getAnnotation(MpTable.class);
		assertThat(sortTable).isNotNull();
		assertThat(sortTable.value()).isEqualTo("goods_category_item_sort");
		assertThat(Arrays.stream(sortTable.uniqueIndexes()).map(MpIndex::name))
				.contains("uk_cat_item_sort_cat_goods");
	}

	@Test
	void validator_enforcesSlugPatternReservedWordsAndTriState() {
		assertThat(CategorySeoAndUrlKeySupport.normalizeSlugForLookupOrNull("  Open-Ear-Headphones "))
				.isEqualTo("open-ear-headphones");
		assertThat(CategorySeoAndUrlKeySupport.normalizeSlugForLookupOrNull("12345")).isNull();
		assertThat(CategorySeoAndUrlKeySupport.normalizeSlugForLookupOrNull("-bad")).isNull();
		assertThat(CategorySeoAndUrlKeySupport.normalizeSlugForLookupOrNull("bad--slug")).isNull();
		assertThat(CategorySeoAndUrlKeySupport.normalizeSlugForLookupOrNull("categoryinfo")).isNull();
		assertThat(CategorySeoAndUrlKeySupport.normalizeSlugForLookupOrNull("saleable-filter")).isNull();

		assertThatThrownBy(() -> CategorySeoAndUrlKeySupport.validateUrlKeyOrThrow("Open-Ear"))
				.isInstanceOf(ResourceException.class);
		assertThatThrownBy(() -> CategorySeoAndUrlKeySupport.validateUrlKeyOrThrow("123456"))
				.isInstanceOf(ResourceException.class);
		assertThatThrownBy(() -> CategorySeoAndUrlKeySupport.validateUrlKeyOrThrow("categoryinfo"))
				.isInstanceOf(ResourceException.class);

		CategorySeoAndUrlKeySupport.CategoryExtPatch mainCatPatch =
				CategorySeoAndUrlKeySupport.resolvePatch(
						Map.of("seo_title", "T", "url_key", "open-ear"), true);
		assertThat(mainCatPatch.urlKey().mode()).isEqualTo(CategorySeoAndUrlKeySupport.SaveMode.UNCHANGED);
		assertThat(mainCatPatch.seoTitle().mode()).isEqualTo(CategorySeoAndUrlKeySupport.SaveMode.UNCHANGED);

		Map<String, Object> clearMap = new LinkedHashMap<>();
		clearMap.put("url_key", "   ");
		clearMap.put("seo_title", "");
		CategorySeoAndUrlKeySupport.CategoryExtPatch clearPatch =
				CategorySeoAndUrlKeySupport.resolvePatch(clearMap, false);
		assertThat(clearPatch.urlKey().mode()).isEqualTo(CategorySeoAndUrlKeySupport.SaveMode.CLEAR);
		assertThat(clearPatch.urlKey().value()).isNull();
		assertThat(clearPatch.seoTitle().mode()).isEqualTo(CategorySeoAndUrlKeySupport.SaveMode.CLEAR);
		assertThat(clearPatch.seoDescription().mode()).isEqualTo(CategorySeoAndUrlKeySupport.SaveMode.UNCHANGED);
	}

	@Test
	void multiLangApplier_appliesCategoryNameAndSeoFieldsByLocale() {
		ItemLangShardJdbc jdbc = mock(ItemLangShardJdbc.class);
		when(jdbc.listFieldRows(eq(10L), eq("ko-KR"), eq("items_category"), eq("items_category"), anyCollection(), anyCollection()))
				.thenReturn(List.of(
						Map.of("data_id", 101L, "field", "category_name", "attribute_value", "오픈형 이어폰"),
						Map.of("data_id", 101L, "field", "seo_title", "attribute_value", "오픈형 이어폰 타이틀"),
						Map.of("data_id", 101L, "field", "seo_description", "attribute_value", "오픈형 설명")));

		ItemsCategoryMultiLangApplier applier = new ItemsCategoryMultiLangApplier(jdbc);
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("category_id", "101");
		row.put("category_name", "开放式耳机");
		row.put("seo_title", "默认标题");
		row.put("seo_description", "默认描述");
		row.put("seo_keywords", "运动,蓝牙");

		applier.apply(10L, "ko-KR", List.of(row));

		assertThat(row.get("category_name")).isEqualTo("오픈형 이어폰");
		assertThat(row.get("seo_title")).isEqualTo("오픈형 이어폰 타이틀");
		assertThat(row.get("seo_description")).isEqualTo("오픈형 설명");
		assertThat(row.get("seo_keywords")).isEqualTo("运动,蓝牙");
	}

	@Test
	void createAndPartialUpdate_preservesSeoAndUrlKeyOnPartialToggleAndChecksDuplicate() {
		ItemsCategoryRepository repo = mock(ItemsCategoryRepository.class);
		ItemsCategoryDistributorIdResolver distResolver = mock(ItemsCategoryDistributorIdResolver.class);
		ItemsCategoryMultiLangApplier langApplier = mock(ItemsCategoryMultiLangApplier.class);
		when(distResolver.resolveForClassification(false, 1L, 0L)).thenReturn(0L);
		when(repo.findDuplicateForClassification(1L, "开放式耳机", 0L, false, 0L)).thenReturn(Optional.empty());
		when(repo.findDuplicateUrlKey(1L, 0L, "open-ear-headphones", null)).thenReturn(Optional.empty());
		doAnswer(inv -> {
			ItemsCategory e = inv.getArgument(0);
			e.setCategoryId(501L);
			return null;
		}).when(repo).insert(any(ItemsCategory.class));

		ItemsCategoryClassificationService createSvc =
				new ItemsCategoryClassificationService(repo, distResolver, langApplier, new ObjectMapper());

		Map<String, Object> createParams = new LinkedHashMap<>();
		createParams.put("category_name", "开放式耳机");
		createParams.put("seo_title", "Shokz 开放式耳机");
		createParams.put("seo_description", "不入耳运动耳机");
		createParams.put("seo_keywords", "骨传导,开放式");
		createParams.put("url_key", "open-ear-headphones");

		createSvc.createClassification(1L, 0L, createParams, "ko-KR");

		ArgumentCaptor<ItemsCategory> inserted = ArgumentCaptor.forClass(ItemsCategory.class);
		verify(repo).insert(inserted.capture());
		assertThat(inserted.getValue().getUrlKey()).isEqualTo("open-ear-headphones");
		assertThat(inserted.getValue().getSeoTitle()).isEqualTo("Shokz 开放式耳机");
		verify(langApplier).upsertSeoFieldsLang(eq(1L), eq(501L), any(), eq("ko-KR"));

		// Duplicate url_key should fail with ResourceException
		ItemsCategory occupied = new ItemsCategory();
		occupied.setCategoryId(999L);
		when(repo.findDuplicateUrlKey(1L, 0L, "open-ear-headphones", null)).thenReturn(Optional.of(occupied));
		createParams.put("category_name", "开放式耳机2");
		assertThatThrownBy(() -> createSvc.createClassification(1L, 0L, createParams, "zh-CN"))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("URL");

		// Partial update {is_show_front: 0} must NOT overwrite url_key or seo_*
		ItemsCategory existing = inserted.getValue();
		when(repo.findEntityByCompanyAndCategoryId(1L, 501L)).thenReturn(Optional.of(existing));
		ItemsCategoryInfoService infoSvc = mock(ItemsCategoryInfoService.class);
		when(infoSvc.getCategoryInfo(eq(1L), eq(501L), any(), eq(0), anyString()))
				.thenReturn(new LinkedHashMap<>(Map.of("category_id", "501")));
		ItemsCategoryUpdateService updateSvc = new ItemsCategoryUpdateService(
				repo,
				mock(ItemsQueryRepository.class),
				langApplier,
				infoSvc,
				new ObjectMapper(),
				mock(ShuyunOpenPlatformCategorySyncPort.class));

		List<LambdaUpdateWrapper<ItemsCategory>> wrappers = new ArrayList<>();
		doAnswer(inv -> {
			@SuppressWarnings("unchecked")
			Consumer<LambdaUpdateWrapper<ItemsCategory>> consumer = inv.getArgument(2);
			LambdaUpdateWrapper<ItemsCategory> w = new LambdaUpdateWrapper<>();
			consumer.accept(w);
			wrappers.add(w);
			return null;
		}).when(repo).updateAdminCategoryPartial(eq(1L), eq(501L), any());

		updateSvc.updateCategory(1L, 501L, Map.of("is_show_front", 0), "zh-CN");
		assertThat(wrappers).hasSize(1);
		assertThat(wrappers.get(0).getSqlSet()).contains("is_show_front");
		assertThat(wrappers.get(0).getSqlSet()).doesNotContain("url_key");
		assertThat(wrappers.get(0).getSqlSet()).doesNotContain("seo_title");
	}

	@Test
	void wxappCategoryAndItemsList_resolvesSlugAndOverridesTdk() {
		ItemsCategoryRepository catRepo = mock(ItemsCategoryRepository.class);
		ItemsCategoryTreeService treeSvc = new ItemsCategoryTreeService();
		ItemsCategoryMultiLangApplier langApplier = mock(ItemsCategoryMultiLangApplier.class);
		doAnswer(inv -> null).when(langApplier).apply(anyLong(), anyString(), any());

		ItemsCategory cat = new ItemsCategory();
		cat.setCategoryId(301L);
		cat.setCompanyId(1L);
		cat.setCategoryName("오픈형 이어폰");
		cat.setCategoryLevel(3);
		cat.setParentId(201L);
		cat.setPath("101,201,301");
		cat.setDistributorId(0L);
		cat.setIsMainCategory(false);
		cat.setIsShowFront(1);
		cat.setSeoTitle("Open-Ear SEO Title");
		cat.setSeoDescription("Open-Ear SEO Desc");
		cat.setSeoKeywords("");
		cat.setUrlKey("open-ear-headphones");

		when(catRepo.findSalesCategoryByUrlKey(1L, "open-ear-headphones", null, true))
				.thenReturn(Optional.of(cat));
		when(catRepo.findEntityByCompanyAndCategoryId(1L, 301L)).thenReturn(Optional.of(cat));
		when(catRepo.listCategoryIdsByParentId(1L, 301L)).thenReturn(List.of());

		ItemsCategoryQueryService querySvc = new ItemsCategoryQueryService(
				catRepo,
				treeSvc,
				langApplier,
				mock(ItemsCategoryProfitRepository.class),
				mock(WeappCustomizePageRepository.class),
				mock(ItemsCategoryDistributorIdResolver.class),
				new ItemsCategoryFrontDisplayResolver(),
				new ObjectMapper(),
				mock(CompanyPopularizeConfigReadService.class),
				mock(DistributorListQueryService.class),
				mock(ItemsRepository.class),
				mock(ItemsRelCatsRepository.class),
				mock(WxappItemsListSalesmanDistributorResolveService.class),
				mock(PromoterGoodsListForShopQueryService.class));

		CategoryController controller = new CategoryController(querySvc);
		MockHttpServletRequest infoReq = new MockHttpServletRequest();
		infoReq.setAttribute(H5FrontAuthAttributes.H5_COMPANY_ID, 1L);
		var resp = controller.getCategoryInfo(infoReq, "open-ear-headphones", null, "ko-KR");
		Map<String, Object> infoData = resp.getBody().getData();
		assertThat(infoData.get("category_id")).isEqualTo("301");
		assertThat(infoData.get("url_key")).isEqualTo("open-ear-headphones");
		assertThat(infoData.get("seo_title")).isEqualTo("Open-Ear SEO Title");
		assertThat(infoData.get("seo_description")).isEqualTo("Open-Ear SEO Desc");

		assertThatThrownBy(() -> controller.getCategoryInfo(infoReq, "INVALID_SLUG!", null, "ko-KR"))
				.isInstanceOf(BadRequestException.class);

		// WxappGoodsItemsListParamBuilder resolves category=open-ear-headphones -> 301
		ItemsCategoryItemIdResolver itemIdResolver = mock(ItemsCategoryItemIdResolver.class);
		when(itemIdResolver.getItemIdsByCategoryTree(1L, 301L)).thenReturn(List.of(8001L, 8002L));
		when(catRepo.findSalesCategoryByUrlKey(1L, "open-ear-headphones", 0L, true)).thenReturn(Optional.of(cat));

		WxappGoodsItemsListParamBuilder paramBuilder = new WxappGoodsItemsListParamBuilder(
				itemIdResolver,
				mock(ItemsListQueryRepository.class),
				mock(ItemsTagsQueryService.class),
				mock(DiscountCardCardIdsByGoodsForListService.class),
				catRepo);

		MockHttpServletRequest listReq = new MockHttpServletRequest();
		listReq.setParameter("page", "1");
		listReq.setParameter("pageSize", "10");
		listReq.setParameter("category", "open-ear-headphones");
		listReq.setParameter("is_tdk", "1");
		listReq.setParameter("country_code", "ko-KR");

		LinkedHashMap<String, Object> builtParams = paramBuilder.build(listReq, 1L, 0L);
		assertThat(builtParams.get("category_id")).isEqualTo("301");
		assertThat(builtParams.get("category_resolved_item_ids")).isEqualTo(List.of(8001L, 8002L));

		// WxappGoodsItemsListServiceImpl overrides tdk_data with non-blank category SEO fields
		WxappGoodsItemsListQueryOrchestrator orchestrator = mock(WxappGoodsItemsListQueryOrchestrator.class);
		when(orchestrator.effectiveBusinessParamsForWxappItemList(eq(1L), any()))
				.thenAnswer(inv -> new LinkedHashMap<String, Object>(inv.getArgument(1)));
		var gate = mock(WxappItemsListSalesmanGateResult.class);
		when(gate.isReturnEmpty()).thenReturn(false);
		when(orchestrator.resolveSalesmanGateForWxappItemList(eq(1L), any())).thenReturn(gate);
		when(orchestrator.queryItemListData(eq(1L), any(), any()))
				.thenReturn(new LinkedHashMap<>(Map.of("total_count", 0, "list", List.of())));

		TdkGivenSaveService tdkGivenSaveService = mock(TdkGivenSaveService.class);
		when(tdkGivenSaveService.getGivenSetInfo("list", 1L, "ko-KR"))
				.thenReturn(Map.of(
						"title", "Global Title",
						"mate_description", "Global Desc",
						"mate_keywords", "Global Keywords"));

		PointsmallFrontBrandListService brandListService = mock(PointsmallFrontBrandListService.class);
		when(brandListService.getBrandList(any())).thenReturn(Map.of("brand_list", Map.of("total_count", 0L, "list", List.of())));

		CompanyPopularizeConfigReadService popSvc = mock(CompanyPopularizeConfigReadService.class);
		when(popSvc.readWxappPromoterConfigSlice(1L)).thenReturn(Map.of());

		CompanyDefaultCurrencyService curSvc = mock(CompanyDefaultCurrencyService.class);
		CurrencyExchangeRate rateRow = new CurrencyExchangeRate();
		rateRow.setCurrency("KRW");
		rateRow.setTitle("韩元");
		rateRow.setSymbol("₩");
		rateRow.setRate(1.0);
		rateRow.setIsDefault(true);
		when(curSvc.getCur(1L)).thenReturn(rateRow);

		SearchEsProperties esProps = new SearchEsProperties();
		esProps.setEnabled(false);

		WxappGoodsItemsListServiceImpl listSvc = new WxappGoodsItemsListServiceImpl(
				new WxappGoodsItemsKeywordSpecialCharChecker(),
				paramBuilder,
				mock(PromoterOnsaleGoodsIdsQueryService.class),
				orchestrator,
				popSvc,
				mock(WxappGoodsItemsListPromoterPriceReplaceService.class),
				mock(WxappPromoterPointConvertService.class),
				mock(WxappGoodsItemsListMemberPriceApplyService.class),
				mock(GoodsItemsListPromotionEnrichmentService.class),
				mock(MemberItemsFavMapper.class),
				mock(CartMapper.class),
				mock(ItemCrossBorderTaxQueryRepository.class),
				mock(ItemsRepository.class),
				curSvc,
				tdkGivenSaveService,
				brandListService,
				mock(ItemsRelTagsRepository.class),
				mock(ItemsTagsRepository.class),
				mock(DistributorCouponListAppendService.class),
				mock(DistributorListQueryService.class),
				mock(WxappStandardDistributorSkuListReplaceService.class),
				new LangueProperties(),
				mock(ItemLogisticsStoreEnricher.class),
				mock(WxappGoodsPresaleEnricher.class),
				esProps,
				mock(GoodsSearchFacade.class),
				mock(SearchMemberTierResolver.class),
				querySvc);

		Map<String, Object> listBody = listSvc.execute(1L, 0L, listReq);
		@SuppressWarnings("unchecked")
		Map<String, Object> tdkData = (Map<String, Object>) listBody.get("tdk_data");
		assertThat(tdkData).isNotNull();
		assertThat(tdkData.get("title")).isEqualTo("Open-Ear SEO Title");
		assertThat(tdkData.get("mate_description")).isEqualTo("Open-Ear SEO Desc");
		assertThat(tdkData.get("mate_keywords")).isEqualTo("Global Keywords");
	}

	@Test
	@SuppressWarnings("unchecked")
	void wxappCategoryTreeAndInfo_alwaysReturnsUrlKeyFieldEvenWhenUnconfigured() {
		ItemsCategoryRepository catRepo = mock(ItemsCategoryRepository.class);
		ItemsCategoryTreeService treeSvc = new ItemsCategoryTreeService();
		ItemsCategoryMultiLangApplier langApplier = mock(ItemsCategoryMultiLangApplier.class);
		doAnswer(inv -> null).when(langApplier).apply(anyLong(), anyString(), any());
		ItemsCategoryDistributorIdResolver distResolver = mock(ItemsCategoryDistributorIdResolver.class);
		when(distResolver.resolveProductModel(1L)).thenReturn("b2c");
		WeappCustomizePageRepository pageRepo = mock(WeappCustomizePageRepository.class);
		when(pageRepo.listValidCategoryPageIds(eq(1L), any())).thenReturn(java.util.Set.of());

		ItemsCategory topWithSlug = new ItemsCategory();
		topWithSlug.setCategoryId(10L);
		topWithSlug.setCompanyId(1L);
		topWithSlug.setCategoryName("运动耳机");
		topWithSlug.setCategoryLevel(1);
		topWithSlug.setParentId(0L);
		topWithSlug.setPath("10");
		topWithSlug.setDistributorId(0L);
		topWithSlug.setIsMainCategory(false);
		topWithSlug.setIsShowFront(1);
		topWithSlug.setUrlKey("  sports-headphones  ");

		ItemsCategory childWithoutSlug = new ItemsCategory();
		childWithoutSlug.setCategoryId(20L);
		childWithoutSlug.setCompanyId(1L);
		childWithoutSlug.setCategoryName("标准款");
		childWithoutSlug.setCategoryLevel(2);
		childWithoutSlug.setParentId(10L);
		childWithoutSlug.setPath("10,20");
		childWithoutSlug.setDistributorId(0L);
		childWithoutSlug.setIsMainCategory(false);
		childWithoutSlug.setIsShowFront(1);
		childWithoutSlug.setUrlKey(null);

		when(catRepo.lists(any(), eq(1L), eq(0L), eq(1), eq(-1)))
				.thenReturn(new ArrayList<>(List.of(
						ItemsCategoryRowMaps.fromListEntity(topWithSlug),
						ItemsCategoryRowMaps.fromListEntity(childWithoutSlug))));

		ItemsCategory topWithoutSlug = new ItemsCategory();
		topWithoutSlug.setCategoryId(30L);
		topWithoutSlug.setCompanyId(1L);
		topWithoutSlug.setCategoryName("配件");
		topWithoutSlug.setCategoryLevel(1);
		topWithoutSlug.setParentId(0L);
		topWithoutSlug.setPath("30");
		topWithoutSlug.setDistributorId(0L);
		topWithoutSlug.setIsMainCategory(false);
		topWithoutSlug.setIsShowFront(1);
		topWithoutSlug.setUrlKey(null);

		when(catRepo.getSingleLevelList(any(), eq(1L), eq(0L), eq(1), eq(-1)))
				.thenReturn(new ArrayList<>(List.of(ItemsCategoryRowMaps.fromListEntity(topWithoutSlug))));
		when(catRepo.findEntityByCompanyAndCategoryId(1L, 30L)).thenReturn(Optional.of(topWithoutSlug));
		when(catRepo.listCategoryIdsByParentId(1L, 30L)).thenReturn(List.of());

		ItemsCategoryQueryService querySvc = new ItemsCategoryQueryService(
				catRepo,
				treeSvc,
				langApplier,
				mock(ItemsCategoryProfitRepository.class),
				pageRepo,
				distResolver,
				new ItemsCategoryFrontDisplayResolver(),
				new ObjectMapper(),
				mock(CompanyPopularizeConfigReadService.class),
				mock(DistributorListQueryService.class),
				mock(ItemsRepository.class),
				mock(ItemsRelCatsRepository.class),
				mock(WxappItemsListSalesmanDistributorResolveService.class),
				mock(PromoterGoodsListForShopQueryService.class));

		List<Map<String, Object>> tree = querySvc.getWxappCategoryList(1L, "0", 0L, "false", "zh-CN", 0L);
		assertThat(tree).hasSize(1);
		assertThat(tree.get(0)).containsEntry("url_key", "sports-headphones");
		List<Map<String, Object>> children = (List<Map<String, Object>>) tree.get(0).get("children");
		assertThat(children).hasSize(1);
		assertThat(children.get(0)).containsKey("url_key").containsEntry("url_key", "");

		List<Map<String, Object>> onlyTopTree = querySvc.getWxappCategoryList(1L, "0", 0L, "true", "zh-CN", 0L);
		assertThat(onlyTopTree).hasSize(1);
		assertThat(onlyTopTree.get(0)).containsKey("url_key").containsEntry("url_key", "");

		Map<String, Object> info = querySvc.getWxappCategoryInfo(1L, 30L, null, "zh-CN", 0L);
		assertThat(info).containsKey("url_key").containsEntry("url_key", "");
	}
}
