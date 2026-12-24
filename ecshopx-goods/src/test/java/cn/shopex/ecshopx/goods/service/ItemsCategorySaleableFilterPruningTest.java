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
import cn.shopex.ecshopx.goods.mapper.ItemsRelCatsMapper;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryProfitRepository;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.repository.dto.SaleableCategoryPathRow;
import cn.shopex.ecshopx.goods.service.popularize.CompanyPopularizeConfigReadService;
import cn.shopex.ecshopx.popularize.service.PromoterGoodsListForShopQueryService;
import cn.shopex.ecshopx.salesperson.service.WxappItemsListSalesmanDistributorResolveService;
import cn.shopex.ecshopx.wechat.repository.WeappCustomizePageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemsCategorySaleableFilterPruningTest {

	private static final long COMPANY_ID = 1L;
	private static final long STORE_ID = 108L;

	@Mock
	private ItemsCategoryRepository itemsCategoryRepository;
	@Mock
	private ItemsCategoryMultiLangApplier itemsCategoryMultiLangApplier;
	@Mock
	private ItemsCategoryProfitRepository itemsCategoryProfitRepository;
	@Mock
	private WeappCustomizePageRepository weappCustomizePageRepository;
	@Mock
	private ItemsCategoryDistributorIdResolver distributorIdResolver;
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
	@Mock
	private ItemsCategorySaleableFilterService itemsCategorySaleableFilterService;
	@Mock
	private ItemsRelCatsMapper itemsRelCatsMapper;

	private ItemsCategoryQueryService service;

	@BeforeEach
	void setUp() {
		service = new ItemsCategoryQueryService(
				itemsCategoryRepository,
				new ItemsCategoryTreeService(),
				itemsCategoryMultiLangApplier,
				itemsCategoryProfitRepository,
				weappCustomizePageRepository,
				distributorIdResolver,
				new ItemsCategoryFrontDisplayResolver(),
				new ObjectMapper(),
				companyPopularizeConfigReadService,
				distributorListQueryService,
				itemsRepository,
				itemsRelCatsRepository,
				wxappItemsListSalesmanDistributorResolveService,
				promoterGoodsListForShopQueryService,
				itemsCategorySaleableFilterService);
	}

	@Test
	@DisplayName("开关关闭时：B2C 主站与 standard 门店均不触发可售商品剪枝")
	void switchDisabled_keepsAllCategoriesForBothHqAndStore() {
		when(distributorIdResolver.resolveProductModel(COMPANY_ID)).thenReturn("standard");
		when(itemsCategorySaleableFilterService.isEnabled(COMPANY_ID)).thenReturn(false);
		when(itemsCategoryRepository.lists(any(), eq(COMPANY_ID), anyLong(), anyInt(), anyInt()))
				.thenReturn(List.of(
						catRow("10", "耳机", "0", "1", "10"),
						catRow("99", "空分类", "0", "1", "99")));

		List<Map<String, Object>> storeResult =
				service.getWxappCategoryList(COMPANY_ID, "0", STORE_ID, "false", "zh-CN", 0L);

		assertThat(storeResult).extracting(m -> m.get("category_id")).containsExactly("10", "99");
		verify(itemsRelCatsRepository, never()).listSaleableCategoryIdsWithAncestors(anyLong(), anyLong());
	}

	@Test
	@DisplayName("纯 B2C 主站（distributor_id=0）+ 开关开启：按 items 在售商品保留分类及父路径，剪除空分类，兼容 only_top")
	void switchEnabled_b2cHq_prunesEmptyCategoriesAndSupportsOnlyTop() {
		when(distributorIdResolver.resolveProductModel(COMPANY_ID)).thenReturn("b2c");
		when(itemsCategorySaleableFilterService.isEnabled(COMPANY_ID)).thenReturn(true);
		when(itemsRelCatsRepository.listSaleableCategoryIdsWithAncestors(COMPANY_ID, 0L))
				.thenReturn(Set.of(10L, 20L, 30L));

		when(itemsCategoryRepository.lists(any(), eq(COMPANY_ID), anyLong(), anyInt(), anyInt()))
				.thenReturn(List.of(
						catRow("10", "运动耳机", "0", "1", "10"),
						catRow("20", "骨传导", "10", "2", "10,20"),
						catRow("30", "OpenRun", "20", "3", "10,20,30"),
						catRow("21", "无货二级", "10", "2", "10,21"),
						catRow("99", "空一级", "0", "1", "99")));

		List<Map<String, Object>> tree =
				service.getWxappCategoryList(COMPANY_ID, "0", 0L, "false", "zh-CN", 0L);

		assertThat(tree).hasSize(1);
		assertThat(tree.get(0).get("category_id")).isEqualTo("10");
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> lvl2 = (List<Map<String, Object>>) tree.get(0).get("children");
		assertThat(lvl2).extracting(m -> m.get("category_id")).containsExactly("20");
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> lvl3 = (List<Map<String, Object>>) lvl2.get(0).get("children");
		assertThat(lvl3).extracting(m -> m.get("category_id")).containsExactly("30");

		// only_top=true 时单层只查一级分类，仍通过三级 path 回溯保留一级 10、剪掉 99
		Map<String, Object> top10 = catRow("10", "运动耳机", "0", "1", "10");
		top10.put("has_children", true);
		Map<String, Object> top99 = catRow("99", "空一级", "0", "1", "99");
		top99.put("has_children", false);
		when(itemsCategoryRepository.getSingleLevelList(any(), eq(COMPANY_ID), anyLong(), anyInt(), anyInt()))
				.thenReturn(List.of(top10, top99));

		List<Map<String, Object>> onlyTopTree =
				service.getWxappCategoryList(COMPANY_ID, "0", 0L, "true", "zh-CN", 0L);

		assertThat(onlyTopTree).extracting(m -> m.get("category_id")).containsExactly("10");
	}

	@Test
	@DisplayName("standard 总部与门店：开关开启时 distributor_id=0 走主站在售，distributor_id>0 走门店可售且对齐 categorylevel")
	void switchEnabled_standardHqAndStore_filtersTreeAndCategoryLevel() {
		when(distributorIdResolver.resolveProductModel(COMPANY_ID)).thenReturn("standard");
		when(itemsCategorySaleableFilterService.isEnabled(COMPANY_ID)).thenReturn(true);
		when(itemsRelCatsRepository.listSaleableCategoryIdsWithAncestors(COMPANY_ID, STORE_ID))
				.thenReturn(Set.of(10L, 20L));
		when(itemsCategoryRepository.lists(any(), eq(COMPANY_ID), anyLong(), anyInt(), anyInt()))
				.thenReturn(List.of(
						catRow("10", "门店在售大类", "0", "1", "10"),
						catRow("20", "门店在售子类", "10", "2", "10,20"),
						catRow("88", "门店未上架大类", "0", "1", "88")));

		List<Map<String, Object>> storeTree =
				service.getWxappCategoryList(COMPANY_ID, "0", STORE_ID, "false", "zh-CN", 0L);
		assertThat(storeTree).extracting(m -> m.get("category_id")).containsExactly("10");

		// categorylevel：门店有可售顶级分类 → 查共享销售分类（不写 distributor_id）
		when(itemsRelCatsRepository.listStoreSaleableTopCategoryIds(COMPANY_ID, STORE_ID))
				.thenReturn(List.of(10L));
		Map<String, Object> levelRaw = new LinkedHashMap<>();
		levelRaw.put("total_count", 1L);
		levelRaw.put("list", List.of(catRow("10", "门店在售大类", "0", "1", "10")));
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> filterCaptor = ArgumentCaptor.forClass(Map.class);
		when(itemsCategoryRepository.listsWxappLevelCategoryWithTotalCount(
				filterCaptor.capture(), eq(COMPANY_ID), anyLong(), anyInt(), anyInt()))
				.thenReturn(levelRaw);

		Map<String, Object> levelRes =
				service.getWxappLevelCategoryList(COMPANY_ID, "0", String.valueOf(STORE_ID), "zh-CN", 0L);
		assertThat(levelRes.get("total_count")).isEqualTo(1L);
		assertThat(filterCaptor.getValue())
				.containsEntry("category_id_in", List.of(10L))
				.doesNotContainKey("distributor_id");

		// categorylevel：门店无可售商品 → 直接返回空，不漏出全量分类
		when(itemsRelCatsRepository.listStoreSaleableTopCategoryIds(COMPANY_ID, 209L))
				.thenReturn(List.of());
		Map<String, Object> emptyLevel = service.getWxappLevelCategoryList(COMPANY_ID, "0", "209", "zh-CN", 0L);
		assertThat(emptyLevel).containsEntry("total_count", 0L).containsEntry("list", List.of());
	}

	@Test
	@DisplayName("管理分类不剪枝；已建销售分类但商品全下架剪空后直接返回 []，不误回退管理分类")
	void mainCategoryUntouched_andPrunedEmptySalesCategoryDoesNotFallbackToMain() {
		// 1) BBC 主站固定查管理分类 → 不触发剪枝
		when(distributorIdResolver.resolveProductModel(COMPANY_ID)).thenReturn("platform");
		when(itemsCategoryRepository.lists(any(), eq(COMPANY_ID), anyLong(), anyInt(), anyInt()))
				.thenReturn(List.of(catRow("500", "管理一级", "0", "1", "500")));

		List<Map<String, Object>> bbcMall =
				service.getWxappCategoryList(COMPANY_ID, "0", 0L, "false", "zh-CN", 0L);
		assertThat(bbcMall).extracting(m -> m.get("category_id")).containsExactly("500");
		verify(itemsRelCatsRepository, never()).listSaleableCategoryIdsWithAncestors(anyLong(), anyLong());

		// 2) B2C 已建销售分类，但开关开启且所有商品均下架（可售集为空）→ 返回 []，绝不二次查询管理分类
		when(distributorIdResolver.resolveProductModel(2L)).thenReturn("b2c");
		when(itemsCategorySaleableFilterService.isEnabled(2L)).thenReturn(true);
		when(itemsRelCatsRepository.listSaleableCategoryIdsWithAncestors(2L, 0L)).thenReturn(Set.of());
		when(itemsCategoryRepository.lists(any(), eq(2L), anyLong(), anyInt(), anyInt()))
				.thenReturn(List.of(catRow("10", "全部下架分类", "0", "1", "10")));

		List<Map<String, Object>> prunedEmpty =
				service.getWxappCategoryList(2L, "0", 0L, "false", "zh-CN", 0L);
		assertThat(prunedEmpty).isEmpty();
		verify(itemsCategoryRepository).lists(any(), eq(2L), anyLong(), anyInt(), anyInt());
	}

	@Test
	@DisplayName("ItemsRelCatsRepository：path 祖先展开与顶级分类提取兼容多级及历史 0 前缀")
	void repository_expandsAncestorsAndTopIdsCleanly() {
		ItemsRelCatsRepository repo = new ItemsRelCatsRepository(itemsRelCatsMapper);
		SaleableCategoryPathRow lvl3 = new SaleableCategoryPathRow();
		lvl3.setCategoryId(30L);
		lvl3.setParentId(20L);
		lvl3.setPath("10,20,30");

		SaleableCategoryPathRow legacyLvl2 = new SaleableCategoryPathRow();
		legacyLvl2.setCategoryId(52L);
		legacyLvl2.setParentId(51L);
		legacyLvl2.setPath("0,51,52");

		SaleableCategoryPathRow topOnly = new SaleableCategoryPathRow();
		topOnly.setCategoryId(70L);
		topOnly.setParentId(0L);
		topOnly.setPath("0");

		when(itemsRelCatsMapper.selectHqSaleableCategoryPaths(COMPANY_ID))
				.thenReturn(List.of(lvl3, legacyLvl2, topOnly));
		when(itemsRelCatsMapper.selectStoreSaleableCategoryPaths(COMPANY_ID, STORE_ID))
				.thenReturn(List.of(lvl3, legacyLvl2, topOnly));

		Set<Long> expanded = repo.listSaleableCategoryIdsWithAncestors(COMPANY_ID, 0L);
		assertThat(expanded).containsExactlyInAnyOrder(10L, 20L, 30L, 51L, 52L, 70L);

		List<Long> topIds = repo.listStoreSaleableTopCategoryIds(COMPANY_ID, STORE_ID);
		assertThat(topIds).containsExactly(10L, 51L, 70L);
	}

	private static Map<String, Object> catRow(
			String catId, String name, String parentId, String level, String path) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("category_id", catId);
		m.put("category_name", name);
		m.put("parent_id", parentId);
		m.put("category_level", level);
		m.put("path", path);
		m.put("is_main_category", "0");
		m.put("image_url", null);
		m.put("customize_page_id", "0");
		return m;
	}
}
