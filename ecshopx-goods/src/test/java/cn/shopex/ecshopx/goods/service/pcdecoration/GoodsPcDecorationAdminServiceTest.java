package cn.shopex.ecshopx.goods.service.pcdecoration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.espier.service.upload.IntroHtmlDataImageUploadService;
import cn.shopex.ecshopx.goods.domain.ItemRelAttributes;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeCategories;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeValues;
import cn.shopex.ecshopx.goods.domain.ItemsAttributes;
import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.repository.GoodsPcDecorationRepository;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeCategoriesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeValuesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.items.ItemsRelAttrValuesQueryService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GoodsPcDecorationAdminServiceTest {

	private GoodsPcDecorationRepository decorationRepository;
	private ItemsRepository itemsRepository;
	private GoodsPcDecorationCacheService cacheService;
	private IntroHtmlDataImageUploadService uploadService;
	private ObjectMapper objectMapper;
	private GoodsPcDecorationAdminService adminService;
	private GoodsPcDecorationAdminDetailEnricher detailEnricher;

	@BeforeEach
	void setUp() {
		decorationRepository = mock(GoodsPcDecorationRepository.class);
		itemsRepository = mock(ItemsRepository.class);
		cacheService = mock(GoodsPcDecorationCacheService.class);
		uploadService = mock(IntroHtmlDataImageUploadService.class);
		when(uploadService.replaceDataImageUrlsInIntro(anyString(), anyLong()))
				.thenAnswer(
						inv ->
								inv.getArgument(0, String.class)
										.replace("data:image/png;base64,AAA", "https://cdn.example.com/1.png"));
		objectMapper = new ObjectMapper();

		adminService =
				new GoodsPcDecorationAdminService(
						decorationRepository, itemsRepository, cacheService, uploadService, objectMapper);
		detailEnricher = new GoodsPcDecorationAdminDetailEnricher(decorationRepository);
	}

	@Test
	void saveAndGetDecoration_preservesFrontendJsonStringVerbatimWithoutFilteringFields() {
		Items defaultSku = new Items();
		defaultSku.setItemId(5001L);
		defaultSku.setGoodsId(1001L);
		when(itemsRepository.listByCompanyIdAndGoodsId(1L, 1001L, false)).thenReturn(List.of(defaultSku));

		String frontendJson =
				"[{\"name\":\"slider\",\"base\":{\"outerMargin\":{\"paddedt\":32}},\"config\":{\"interval\":3000,\"dot\":true},\"data\":[{\"imgUrl\":\"https://cdn.example.com/s1.jpg\",\"overlaybuttom\":0,\"meber_tags\":[]}]},{\"name\":\"imgHotzone\",\"base\":{\"imgHeight\":312}}]";

		GoodsPcDecoration savedEntity = new GoodsPcDecoration();
		savedEntity.setIsEnabled(1);
		savedEntity.setVersion(1);
		savedEntity.setWidgetCount(2);
		savedEntity.setUpdated(1766460000);
		savedEntity.setWidgetsJson(frontendJson);
		when(decorationRepository.saveWithOptimisticLock(1L, 1001L, 0L, 1, frontendJson, 2, null))
				.thenReturn(savedEntity);
		when(decorationRepository.findByKey(1L, 1001L, 0L)).thenReturn(savedEntity);

		JsonNode reqBody = objectMapper.valueToTree(Map.of("config", frontendJson));
		Map<String, Object> saveRes = adminService.saveDecoration(1L, 1001L, 0L, reqBody);

		assertThat(saveRes.get("configured")).isEqualTo(true);
		assertThat(saveRes.get("widget_count")).isEqualTo(2);
		assertThat(saveRes.get("config")).isEqualTo(frontendJson);
		verify(cacheService).evictAfterCommit(1L, 1001L, 0L);

		Map<String, Object> getRes = adminService.getDecoration(1L, 1001L, 0L);
		assertThat(getRes.get("config")).isEqualTo(frontendJson);
		assertThat(getRes.get("version")).isEqualTo(1);
	}

	@Test
	void saveDecoration_supportsDirectJsonArrayAndReplacesBase64DataImages() throws Exception {
		Items defaultSku = new Items();
		defaultSku.setItemId(5001L);
		defaultSku.setGoodsId(1001L);
		when(itemsRepository.listByCompanyIdAndGoodsId(1L, 1001L, false)).thenReturn(List.of(defaultSku));

		JsonNode arrayConfigBody =
				objectMapper.readTree(
						"{\"config\":[{\"name\":\"content\",\"data\":{\"html\":\"<img src='data:image/png;base64,AAA'/>\"}}]}");
		String expectedSavedJson =
				"[{\"name\":\"content\",\"data\":{\"html\":\"<img src='https://cdn.example.com/1.png'/>\"}}]";

		GoodsPcDecoration savedEntity = new GoodsPcDecoration();
		savedEntity.setIsEnabled(1);
		savedEntity.setVersion(2);
		savedEntity.setWidgetCount(1);
		savedEntity.setWidgetsJson(expectedSavedJson);
		when(decorationRepository.saveWithOptimisticLock(1L, 1001L, 0L, 1, expectedSavedJson, 1, null))
				.thenReturn(savedEntity);

		Map<String, Object> res = adminService.saveDecoration(1L, 1001L, 0L, arrayConfigBody);
		assertThat(res.get("config")).isEqualTo(expectedSavedJson);
		assertThat(res.get("widget_count")).isEqualTo(1);
	}

	@Test
	void saveDecoration_rejectsWhenConfigFieldMissing() throws Exception {
		Items defaultSku = new Items();
		defaultSku.setItemId(5001L);
		defaultSku.setGoodsId(1001L);
		when(itemsRepository.listByCompanyIdAndGoodsId(1L, 1001L, false)).thenReturn(List.of(defaultSku));

		JsonNode legacyBody = objectMapper.readTree("{\"widgets\":[{\"name\":\"slider\"}]}");
		assertThatThrownBy(() -> adminService.saveDecoration(1L, 1001L, 0L, legacyBody))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("config");
	}

	@Test
	void detailEnricher_mountsLightweightStatusWithoutLoadingLargeJson() {
		GoodsPcDecoration configured = new GoodsPcDecoration();
		configured.setIsEnabled(1);
		configured.setWidgetCount(3);
		configured.setVersion(2);
		configured.setUpdated(1766460100);
		when(decorationRepository.findStatusOnly(1L, 1001L, 0L)).thenReturn(configured);

		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("goods_id", 1001L);
		detail.put("distributor_id", 0L);

		detailEnricher.applyToAdminDetail(1L, detail);
		@SuppressWarnings("unchecked")
		Map<String, Object> status = (Map<String, Object>) detail.get("pc_decoration_status");
		assertThat(status).isNotNull();
		assertThat(status.get("configured")).isEqualTo(true);
		assertThat(status.get("widget_count")).isEqualTo(3);
		verify(decorationRepository, never()).findByKey(anyLong(), anyLong(), anyLong());
	}

	@Test
	void getItemParamsPage_resolvesDefaultSkuFiltersByCategoryAndNameAndPaginates() {
		ItemRelAttributesRepository relRepo = mock(ItemRelAttributesRepository.class);
		ItemsAttributesRepository attrRepo = mock(ItemsAttributesRepository.class);
		ItemsAttributeValuesRepository valRepo = mock(ItemsAttributeValuesRepository.class);
		ItemsAttributeCategoriesRepository catRepo = mock(ItemsAttributeCategoriesRepository.class);

		ItemsRelAttrValuesQueryService relQueryService =
				new ItemsRelAttrValuesQueryService(attrRepo, valRepo, catRepo, null);
		GoodsPcDecorationAdminService svc =
				new GoodsPcDecorationAdminService(
						decorationRepository,
						itemsRepository,
						cacheService,
						uploadService,
						objectMapper,
						relRepo,
						relQueryService);

		Items sku1 = new Items();
		sku1.setItemId(5001L);
		sku1.setGoodsId(1001L);
		sku1.setDefaultItemId(5002L);
		sku1.setIsDefault(false);
		Items sku2 = new Items();
		sku2.setItemId(5002L);
		sku2.setGoodsId(1001L);
		sku2.setDefaultItemId(5002L);
		sku2.setIsDefault(true);
		when(itemsRepository.listByCompanyIdAndGoodsId(1L, 1001L, false))
				.thenReturn(List.of(sku1, sku2));

		ItemRelAttributes r1 = new ItemRelAttributes();
		r1.setItemId(5002L);
		r1.setAttributeId(10L);
		r1.setAttributeType("item_params");
		r1.setAttributeValueId(100L);
		ItemRelAttributes r2 = new ItemRelAttributes();
		r2.setItemId(5002L);
		r2.setAttributeId(11L);
		r2.setAttributeType("item_params");
		r2.setCustomAttributeValue("30.3g");
		ItemRelAttributes r3 = new ItemRelAttributes();
		r3.setItemId(5002L);
		r3.setAttributeId(12L);
		r3.setAttributeType("item_params");
		r3.setCustomAttributeValue("钛合金机身");
		when(relRepo.listByCompanyItemIdsAndAttributeType(1L, List.of(5002L), "item_params"))
				.thenReturn(List.of(r1, r2, r3));

		ItemsAttributes a10 = new ItemsAttributes();
		a10.setAttributeId(10L);
		a10.setAttributeType("item_params");
		a10.setAttributeCategoryId(5L);
		a10.setAttributeName("防水等级");
		ItemsAttributes a11 = new ItemsAttributes();
		a11.setAttributeId(11L);
		a11.setAttributeType("item_params");
		a11.setAttributeCategoryId(6L);
		a11.setAttributeName("机身重量");
		ItemsAttributes a12 = new ItemsAttributes();
		a12.setAttributeId(12L);
		a12.setAttributeType("item_params");
		a12.setAttributeCategoryId(6L);
		a12.setAttributeName("机身材质");
		when(attrRepo.listByCompanyAndAttributeIdsIn(
						org.mockito.ArgumentMatchers.eq(1L), org.mockito.ArgumentMatchers.anyCollection()))
				.thenReturn(List.of(a10, a11, a12));

		ItemsAttributeCategories c5 = new ItemsAttributeCategories();
		c5.setAttributeCategoryId(5L);
		c5.setCategoryName("防护性能");
		ItemsAttributeCategories c6 = new ItemsAttributeCategories();
		c6.setAttributeCategoryId(6L);
		c6.setCategoryName("外观规格");
		when(catRepo.listByCompanyAndIds(
						org.mockito.ArgumentMatchers.eq(1L), org.mockito.ArgumentMatchers.anyCollection()))
				.thenReturn(List.of(c5, c6));

		ItemsAttributeValues v100 = new ItemsAttributeValues();
		v100.setAttributeValueId(100L);
		v100.setAttributeId(10L);
		v100.setAttributeValue("IP68");
		when(valRepo.listByCompanyAndAttributeValueIdsIn(
						org.mockito.ArgumentMatchers.eq(1L), org.mockito.ArgumentMatchers.anyCollection()))
				.thenReturn(List.of(v100));

		// Page 2 with pageSize 2 across all 3 configured params
		Map<String, Object> page2 = svc.getItemParamsPage(1L, 1001L, null, null, 2, 2, "zh-CN");
		assertThat(page2.get("total_count")).isEqualTo(3L);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> page2List = (List<Map<String, Object>>) page2.get("list");
		assertThat(page2List).hasSize(1);
		assertThat(page2List.get(0))
				.containsEntry("attribute_id", 12L)
				.containsEntry("attribute_name", "机身材质")
				.containsEntry("attribute_category_id", 6L)
				.containsEntry("attribute_category_name", "外观规格")
				.containsEntry("attribute_value_name", "钛合金机身");

		// Filter by attribute_category_id=6 and attribute_name="重量"
		Map<String, Object> filtered = svc.getItemParamsPage(1L, 1001L, 6L, "重量", 1, 10, "zh-CN");
		assertThat(filtered.get("total_count")).isEqualTo(1L);

		// Missing goods throws ResourceException("商品不存在")
		assertThatThrownBy(() -> svc.getItemParamsPage(1L, 9999L, null, null, 1, 10, "zh-CN"))
				.isInstanceOf(ResourceException.class)
				.hasMessage("商品不存在");
	}
}
