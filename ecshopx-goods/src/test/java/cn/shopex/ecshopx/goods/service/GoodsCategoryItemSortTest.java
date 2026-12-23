package cn.shopex.ecshopx.goods.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCleanupService;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.ItemsCategoryController;
import cn.shopex.ecshopx.goods.dispatch.ItemDeleteEventDispatchPublisher;
import cn.shopex.ecshopx.goods.domain.GoodsCategoryItemSort;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsCategory;
import cn.shopex.ecshopx.goods.domain.ItemsRelCats;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.ItemsRelCatsMapper;
import cn.shopex.ecshopx.goods.repository.GoodsCategoryItemSortRepository;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsBarcodeRepository;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsListQueryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelTypeRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.price.SearchMemberTier;
import cn.shopex.ecshopx.goods.search.query.GoodsSearchListFilter;
import cn.shopex.ecshopx.goods.search.query.GoodsSearchQuery;
import cn.shopex.ecshopx.goods.search.query.GoodsSearchQueryService;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsListFacadeService;
import cn.shopex.ecshopx.goods.service.items.ItemStoreService;
import cn.shopex.ecshopx.goods.service.items.ItemsRelCatsWriteService;
import cn.shopex.ecshopx.goods.service.items.PlatformItemsDeleteService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListQueryOrchestrator;
import cn.shopex.ecshopx.goods.support.ItemLangShardJdbc;
import cn.shopex.ecshopx.merchant.service.MerchantDisabledDistributorIdsQueryService;
import cn.shopex.ecshopx.promotions.repository.MemberPriceBulkDeleteRepository;
import cn.shopex.ecshopx.salesperson.service.WxappItemsListSalesmanDistributorResolveService;
import cn.shopex.ecshopx.salesperson.service.WxappItemsListSalesmanGateResult;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.json.stream.JsonGenerator;
import java.io.StringWriter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

class GoodsCategoryItemSortTest {

	@BeforeAll
	static void initMybatisPlusCache() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, Items.class);
		TableInfoHelper.initTableInfo(assistant, ItemsCategory.class);
		TableInfoHelper.initTableInfo(assistant, GoodsCategoryItemSort.class);
	}

	@Test
	void adminSaveAndGet_enforcesLevel3SalesCategoryUniquenessAndMembership_andHydratesMultiSpecStore() {
		ItemsCategoryRepository categoryRepository = mock(ItemsCategoryRepository.class);
		GoodsCategoryItemSortRepository sortRepository = mock(GoodsCategoryItemSortRepository.class);
		ItemsRepository itemsRepository = mock(ItemsRepository.class);
		ItemsRelCatsRepository relCatsRepository = mock(ItemsRelCatsRepository.class);
		ItemLangShardJdbc shardJdbc = mock(ItemLangShardJdbc.class);
		when(shardJdbc.listFieldRows(anyLong(), any(), any(), any(), anyCollection(), anyCollection()))
				.thenReturn(List.of(Map.of("data_id", 1001L, "attribute_value", "OpenRun Pro 2 EN")));
		ItemsListMultiLangApplier itemsMultiLang = new ItemsListMultiLangApplier(shardJdbc);
		ItemsCategoryMultiLangApplier catMultiLang = new ItemsCategoryMultiLangApplier(shardJdbc);

		GoodsCategoryItemSortService service = new GoodsCategoryItemSortService(
				categoryRepository, sortRepository, itemsRepository, relCatsRepository, itemsMultiLang, catMultiLang);

		// 1. 一级/二级销售分类与主类目均拒绝
		ItemsCategory level2Cat = new ItemsCategory();
		level2Cat.setCategoryId(201L);
		level2Cat.setCompanyId(1L);
		level2Cat.setDistributorId(0L);
		level2Cat.setIsMainCategory(false);
		level2Cat.setCategoryLevel(2);
		when(categoryRepository.findEntityByCompanyAndCategoryId(1L, 201L)).thenReturn(Optional.of(level2Cat));

		assertThatThrownBy(() -> service.saveCategoryItemSort(1L, 0L, 201L, List.of()))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("三级销售分类");

		ItemsCategory mainLevel3 = new ItemsCategory();
		mainLevel3.setCategoryId(202L);
		mainLevel3.setCompanyId(1L);
		mainLevel3.setDistributorId(0L);
		mainLevel3.setIsMainCategory(true);
		mainLevel3.setCategoryLevel(3);
		when(categoryRepository.findEntityByCompanyAndCategoryId(1L, 202L)).thenReturn(Optional.of(mainLevel3));

		assertThatThrownBy(() -> service.getCategoryItemSortList(1L, 0L, 202L, "zh-CN"))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("三级销售分类");

		// 2. 三级销售分类：校验重复排序值 & 未关联当前分类拦截
		ItemsCategory level3 = new ItemsCategory();
		level3.setCategoryId(301L);
		level3.setCompanyId(1L);
		level3.setDistributorId(0L);
		level3.setIsMainCategory(false);
		level3.setCategoryLevel(3);
		level3.setCategoryName("骨传导旗舰");
		when(categoryRepository.findEntityByCompanyAndCategoryId(1L, 301L)).thenReturn(Optional.of(level3));

		assertThatThrownBy(() -> service.saveCategoryItemSort(1L, 0L, 301L, List.of(
				Map.of("goods_id", 2001L, "custom_sort", 1),
				Map.of("goods_id", 2002L, "custom_sort", 1))))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("不能重复");

		Items sku1 = new Items();
		sku1.setItemId(1001L);
		sku1.setDefaultItemId(1001L);
		sku1.setGoodsId(2001L);
		sku1.setCompanyId(1L);
		sku1.setIsDefault(true);
		sku1.setItemName("OpenRun Pro 2");
		sku1.setPrice(129800);
		sku1.setStore(0); // 默认 SKU 库存为 0，副规格有货 5 件 -> SPU 汇总库存 5
		sku1.setApproveStatus("onsale");
		sku1.setPics("[\"https://cdn.example.com/a.jpg\"]");

		Items sku1Sub = new Items();
		sku1Sub.setItemId(1002L);
		sku1Sub.setDefaultItemId(1001L);
		sku1Sub.setGoodsId(2001L);
		sku1Sub.setCompanyId(1L);
		sku1Sub.setIsDefault(false);
		sku1Sub.setStore(5);
		sku1Sub.setApproveStatus("onsale");

		when(itemsRepository.listByCompanyAndGoodsIds(eq(1L), anyCollection())).thenReturn(List.of(sku1, sku1Sub));
		when(relCatsRepository.listByCompanyIdAndItemIdIn(eq(1L), anyCollection())).thenReturn(List.of());

		assertThatThrownBy(() -> service.saveCategoryItemSort(1L, 0L, 301L, List.of(
				Map.of("goods_id", 2001L, "custom_sort", 1))))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("未关联当前分类");

		// 3. 商品已关联当前三级销售分类 -> 保存成功并通过 Controller 回显
		ItemsRelCats rel = new ItemsRelCats();
		rel.setCompanyId(1L);
		rel.setCategoryId(301L);
		rel.setItemId(1001L);
		when(relCatsRepository.listByCompanyIdAndItemIdIn(eq(1L), anyCollection())).thenReturn(List.of(rel));

		GoodsCategoryItemSort savedSort = new GoodsCategoryItemSort();
		savedSort.setId(1L);
		savedSort.setCompanyId(1L);
		savedSort.setCategoryId(301L);
		savedSort.setGoodsId(2001L);
		savedSort.setCustomSort(2);
		when(sortRepository.listByCompanyAndCategoryOrdered(1L, 301L)).thenReturn(List.of(savedSort));

		ItemsCategoryController controller = new ItemsCategoryController(
				mock(ItemsCategorySaveService.class),
				mock(ItemsCategoryQueryService.class),
				mock(ItemsCategoryInfoService.class),
				mock(ItemsCategoryClassificationService.class),
				new ObjectMapper(),
				mock(ItemsCategoryDeleteService.class),
				mock(ItemsCategoryUpdateService.class),
				mock(ItemsCategorySaleableFilterService.class),
				new LangueProperties(),
				service);

		MockHttpServletRequest putReq = new MockHttpServletRequest();
		putReq.setAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA,
				Map.of("company_id", 1L, "distributor_id", 0L));
		ResponseEntity<ApiResult<Map<String, Object>>> putResp = controller.saveCategoryItemSort(
				putReq, "301", Map.of("items", List.of(Map.of("goods_id", 2001L, "custom_sort", 2))));
		assertThat(putResp.getBody()).isNotNull();
		assertThat(putResp.getBody().getData()).containsEntry("status", true);
		verify(sortRepository).deleteByCompanyAndCategory(1L, 301L);
		verify(sortRepository).insert(any(GoodsCategoryItemSort.class));

		MockHttpServletRequest getReq = new MockHttpServletRequest();
		getReq.setAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA,
				Map.of("company_id", 1L, "distributor_id", 0L));
		ResponseEntity<ApiResult<Map<String, Object>>> getResp = controller.getCategoryItemSort(getReq, "301", "en-CN");
		Map<String, Object> data = getResp.getBody().getData();
		assertThat(data).containsEntry("category_id", 301L).containsEntry("total_count", 1);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> rows = (List<Map<String, Object>>) data.get("list");
		assertThat(rows).hasSize(1);
		assertThat(rows.get(0))
				.containsEntry("goods_id", 2001L)
				.containsEntry("item_id", 1001L)
				.containsEntry("item_name", "OpenRun Pro 2 EN")
				.containsEntry("price", 129800L)
				.containsEntry("store", 5)
				.containsEntry("approve_status", "onsale")
				.containsEntry("custom_sort", 2);
	}

	@Test
	void lifecycleCleanup_deletesSortRowsOnItemDeleteAndCategoryUnbindOnlyForRemovedCategories() {
		// 1. 商品改绑分类：从 [301, 302] 改为 [302, 303] -> 仅删 301，保留 302
		ItemsRelCatsRepository relRepo = mock(ItemsRelCatsRepository.class);
		ItemsRelCatsMapper relMapper = mock(ItemsRelCatsMapper.class);
		ItemsRepository itemsRepository = mock(ItemsRepository.class);
		GoodsCategoryItemSortRepository sortRepo = mock(GoodsCategoryItemSortRepository.class);

		ItemsRelCats old301 = new ItemsRelCats();
		old301.setCompanyId(1L);
		old301.setItemId(1001L);
		old301.setCategoryId(301L);
		ItemsRelCats old302 = new ItemsRelCats();
		old302.setCompanyId(1L);
		old302.setItemId(1001L);
		old302.setCategoryId(302L);
		when(relRepo.listByCompanyIdAndItemIdIn(1L, List.of(1001L))).thenReturn(List.of(old301, old302));
		when(relMapper.insert(any(ItemsRelCats.class))).thenReturn(1);

		Items anchor = new Items();
		anchor.setItemId(1001L);
		anchor.setGoodsId(2001L);
		when(itemsRepository.listByCompanyAndItemIds(eq(1L), anyCollection())).thenReturn(List.of(anchor));

		ItemsRelCatsWriteService relWriteService = new ItemsRelCatsWriteService(
				relRepo, relMapper, null, itemsRepository, sortRepo);
		relWriteService.setItemsCategoryBatch(1L, List.of(1001L), List.of(302L, 303L));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Set<Long>> removedCatsCaptor = ArgumentCaptor.forClass(Set.class);
		verify(sortRepo).deleteByCompanyGoodsIdsAndCategoryIds(eq(1L), eq(Set.of(2001L)), removedCatsCaptor.capture());
		assertThat(removedCatsCaptor.getValue()).containsExactly(301L);

		// 2. 删除商品：清理该 goods_id 在所有分类下的自定义排序
		ItemsRepository delItemsRepo = mock(ItemsRepository.class);
		Items delRow = new Items();
		delRow.setItemId(1001L);
		delRow.setDefaultItemId(1001L);
		delRow.setGoodsId(2001L);
		delRow.setCompanyId(1L);
		delRow.setDistributorId(0);
		delRow.setNospec("true");
		when(delItemsRepo.getByItemIdAndCompany(1001L, 1L)).thenReturn(delRow);

		GoodsCategoryItemSortRepository delSortRepo = mock(GoodsCategoryItemSortRepository.class);
		PlatformItemsDeleteService deleteService = new PlatformItemsDeleteService(
				delItemsRepo,
				mock(ItemStoreService.class),
				mock(ItemRelAttributesRepository.class),
				mock(ItemsRelCatsRepository.class),
				mock(ItemsRelTypeRepository.class),
				mock(DistributorItemsRepository.class),
				mock(MemberPriceBulkDeleteRepository.class),
				mock(ItemsBarcodeRepository.class),
				mock(ItemDeleteEventDispatchPublisher.class),
				mock(OperatorCartCleanupService.class),
				mock(GoodsSearchIndexDirtyFanout.class),
				null,
				null,
				delSortRepo);
		deleteService.deletePlatformItems(Map.of("company_id", 1L), 1001L, 0L);
		verify(delSortRepo).deleteByCompanyAndGoodsId(1L, 2001L);
	}

	@Test
	void wxappEsAndMysqlSort_putsCustomGoodsRanksStrictlyBeforeHasStockAndDefaultSort_onlyOnDefaultMode() {
		// 1. ES 路径：默认排序 + 无关键词 + 命中三级分类排序 -> _script 排在 has_stock 之前！
		SearchMemberTier tier = new SearchMemberTier("normal", 1L, 100, "默认");
		LinkedHashMap<Long, Integer> ranks = new LinkedHashMap<>();
		ranks.put(2002L, 1);
		ranks.put(2001L, 2);

		GoodsSearchQuery customDefaultQuery = new GoodsSearchQuery(
				1L, 0L, null, List.of(), List.of(), List.of("onsale"), "approved",
				null, null, "", 1, 10, tier, 0L, GoodsSearchListFilter.none(), ranks);
		SearchRequest.Builder reqBuilder = new SearchRequest.Builder();
		GoodsSearchQueryService.applyEsSort(reqBuilder, customDefaultQuery, false);
		String dsl = searchRequestToJson(reqBuilder.build());
		int scriptIdx = dsl.indexOf("\"_script\"");
		int hasStockIdx = dsl.indexOf("\"has_stock\"");
		assertThat(scriptIdx).isGreaterThanOrEqualTo(0);
		assertThat(hasStockIdx).isGreaterThan(scriptIdx);
		assertThat(dsl).contains("\"2002\":1").contains("\"2001\":2");

		// 显式切销量排序或带搜索关键词时，不注入 _script
		GoodsSearchQuery salesQuery = new GoodsSearchQuery(
				1L, 0L, null, List.of(), List.of(), List.of("onsale"), "approved",
				null, null, "sales", 1, 10, tier, 0L, GoodsSearchListFilter.none(), ranks);
		SearchRequest.Builder salesBuilder = new SearchRequest.Builder();
		GoodsSearchQueryService.applyEsSort(salesBuilder, salesQuery, false);
		assertThat(searchRequestToJson(salesBuilder.build())).doesNotContain("\"_script\"");

		GoodsSearchQuery kwQuery = customDefaultQuery.withKeywords("运动耳机");
		SearchRequest.Builder kwBuilder = new SearchRequest.Builder();
		GoodsSearchQueryService.applyEsSort(kwBuilder, kwQuery, false);
		assertThat(searchRequestToJson(kwBuilder.build())).doesNotContain("\"_script\"");

		// 2. MySQL 回退与编排路径：生成 ORDER BY CASE goods_id WHEN 2002 THEN 1 WHEN 2001 THEN 2 ELSE 2147483647 END ASC, sort DESC, item_id DESC LIMIT 0,10
		ItemsMapper itemsMapper = mock(ItemsMapper.class);
		when(itemsMapper.selectList(any())).thenReturn(List.of());
		ItemsListQueryRepository listQueryRepo = new ItemsListQueryRepository(itemsMapper);

		Map<String, Object> repoParams = new LinkedHashMap<>();
		repoParams.put(ItemsListQueryRepository.KEY_COMPANY_ID, 1L);
		repoParams.put(ItemsListQueryRepository.KEY_CUSTOM_SORTED_GOODS_IDS, List.of(2002L, 2001L));
		listQueryRepo.selectPageByParamsWithWxappGoodsSort(repoParams, 0, 10, "");

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<Items>> wrapperCaptor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(itemsMapper).selectList(wrapperCaptor.capture());
		String sqlSegment = wrapperCaptor.getValue().getSqlSegment();
		assertThat(sqlSegment)
				.contains("ORDER BY CASE goods_id WHEN 2002 THEN 1 WHEN 2001 THEN 2 ELSE 2147483647 END ASC, sort DESC, item_id DESC LIMIT 0,10");

		// 3. Orchestrator 自动把三级分类自定义排序透传给 Facade
		MerchantDisabledDistributorIdsQueryService disabledService = mock(MerchantDisabledDistributorIdsQueryService.class);
		when(disabledService.listDistributorIdsLinkedToDisabledMerchants(1L)).thenReturn(List.of());
		WxappItemsListSalesmanDistributorResolveService salesmanService = mock(WxappItemsListSalesmanDistributorResolveService.class);
		when(salesmanService.resolve(eq(1L), anyLong(), any()))
				.thenReturn(WxappItemsListSalesmanGateResult.proceed(Map.of()));
		GoodsItemsListFacadeService facade = mock(GoodsItemsListFacadeService.class);
		when(facade.wxappQueryDefaultItemList(eq(1L), any(), anyInt(), anyInt(), any(), any()))
				.thenReturn(Map.of("total_count", 0L, "list", List.of()));
		GoodsCategoryItemSortService sortService = mock(GoodsCategoryItemSortService.class);
		when(sortService.resolveActiveCustomGoodsRanks(1L, 301L, null, null)).thenReturn(ranks);

		WxappGoodsItemsListQueryOrchestrator orchestrator = new WxappGoodsItemsListQueryOrchestrator(
				disabledService,
				salesmanService,
				facade,
				null,
				mock(ItemsCategoryDistributorIdResolver.class),
				sortService);
		LinkedHashMap<String, Object> orchParams = new LinkedHashMap<>();
		orchParams.put("category_id", 301L);
		orchParams.put("is_default", Boolean.TRUE);
		orchestrator.queryItemListData(1L, orchParams, List.of());

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> repoMapCaptor = ArgumentCaptor.forClass(Map.class);
		verify(facade).wxappQueryDefaultItemList(eq(1L), repoMapCaptor.capture(), eq(1), eq(10), eq(""), eq("zh-CN"));
		assertThat(repoMapCaptor.getValue().get(ItemsListQueryRepository.KEY_CUSTOM_SORTED_GOODS_IDS))
				.isEqualTo(List.of(2002L, 2001L));
	}

	private static String searchRequestToJson(SearchRequest req) {
		StringWriter w = new StringWriter();
		JacksonJsonpMapper mapper = new JacksonJsonpMapper();
		try (JsonGenerator gen = mapper.jsonProvider().createGenerator(w)) {
			req.serialize(gen, mapper);
		}
		return w.toString();
	}
}
