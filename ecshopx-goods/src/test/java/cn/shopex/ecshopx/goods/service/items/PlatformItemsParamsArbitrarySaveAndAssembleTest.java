package cn.shopex.ecshopx.goods.service.items;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import cn.shopex.ecshopx.distribution.service.DistributorListQueryService;
import cn.shopex.ecshopx.espier.service.upload.IntroHtmlDataImageUploadService;
import cn.shopex.ecshopx.goods.dispatch.ItemAddEventDispatchPublisher;
import cn.shopex.ecshopx.goods.dispatch.ItemCreateEventDispatchPublisher;
import cn.shopex.ecshopx.goods.domain.ItemRelAttributes;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeCategories;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeValues;
import cn.shopex.ecshopx.goods.domain.ItemsAttributes;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeCategoriesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeValuesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsBarcodeRepository;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelPointAccessRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import cn.shopex.ecshopx.goods.service.items.ItemsRelAttrValuesQueryService.ItemDetailAttrData;
import cn.shopex.ecshopx.merchant.service.MerchantQueryService;
import cn.shopex.ecshopx.orders.repository.ShippingTemplatesQueryRepository;
import cn.shopex.ecshopx.point.service.PointMemberRuleReadService;
import cn.shopex.ecshopx.promotions.service.ItemCreatePromotionGuardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class PlatformItemsParamsArbitrarySaveAndAssembleTest {

	private static final long COMPANY_ID = 1L;

	@Test
	void validateItemParams_allowsUnboundCategoryParamsCustomTextAndRejectsMismatchedValueId() {
		ItemsCategoryRepository categoryRepo = mock(ItemsCategoryRepository.class);
		ItemsAttributesRepository attrRepo = mock(ItemsAttributesRepository.class);
		ItemsAttributeValuesRepository valRepo = mock(ItemsAttributeValuesRepository.class);
		ShippingTemplatesQueryRepository tplRepo = mock(ShippingTemplatesQueryRepository.class);

		ItemSpecParamsResolver resolver =
				new ItemSpecParamsResolver(categoryRepo, attrRepo, valRepo, tplRepo);

		when(attrRepo.countByCompanyTypeAndAttributeIds(COMPANY_ID, "item_params", Set.of(10L, 11L)))
				.thenReturn(2L);
		ItemsAttributeValues v100 = new ItemsAttributeValues();
		v100.setAttributeValueId(100L);
		v100.setAttributeId(10L);
		v100.setAttributeValue("IP68");
		when(valRepo.listByCompanyAndAttributeValueIdsIn(COMPANY_ID, Set.of(100L)))
				.thenReturn(List.of(v100));

		// Dropdown value + pure custom text + blank unselected row (ignored), without checking category binding
		List<Map<String, Object>> validParams =
				List.of(
						Map.of("attribute_id", 10L, "attribute_value_id", 100L, "attribute_value_name", "IP68"),
						Map.of("attribute_id", 11L, "attribute_value_name", "30.3g"),
						Map.of("attribute_id", 0L, "attribute_value_name", ""));
		resolver.validateItemParams(COMPANY_ID, validParams);
		verify(categoryRepo, never()).findEntityByCompanyAndCategoryId(anyLong(), anyLong());

		// Mismatched attribute_value_id belonging to attribute 10 passed under attribute 11 -> rejected
		when(attrRepo.countByCompanyTypeAndAttributeIds(COMPANY_ID, "item_params", Set.of(11L)))
				.thenReturn(1L);
		List<Map<String, Object>> mismatched =
				List.of(Map.of("attribute_id", 11L, "attribute_value_id", 100L));
		assertThatThrownBy(() -> resolver.validateItemParams(COMPANY_ID, mismatched))
				.isInstanceOf(ResourceException.class)
				.hasMessage("您选中的参数值不存在");
	}

	@Test
	void addItemsTransactional_multiSpecSavesArbitraryParamsDedupsIdenticalAndCleansOldOnUpdate() {
		ItemSpecParamsResolver resolver = mock(ItemSpecParamsResolver.class);
		ItemsRepository itemsRepo = mock(ItemsRepository.class);
		ItemRelAttributesRepository relRepo = mock(ItemRelAttributesRepository.class);
		NormalItemTypeHandler normalHandler = mock(NormalItemTypeHandler.class);
		ItemsMultiLangWriteService multiLangWrite = mock(ItemsMultiLangWriteService.class);
		PointMemberRuleReadService pointRule = mock(PointMemberRuleReadService.class);

		PlatformItemsAddService sut =
				new PlatformItemsAddService(
						mock(IntroHtmlDataImageUploadService.class),
						pointRule,
						mock(MerchantQueryService.class),
						mock(DistributorListQueryService.class),
						mock(ItemsMedicineService.class),
						mock(ItemProcessUpdateItemService.class),
						resolver,
						normalHandler,
						mock(ServicesItemTypeHandler.class),
						itemsRepo,
						mock(ItemsBarcodeRepository.class),
						mock(ItemStoreService.class),
						relRepo,
						mock(ItemsRelPointAccessRepository.class),
						mock(ItemCreatePromotionGuardService.class),
						mock(ItemsRelCatsWriteService.class),
						mock(ItemAddEventDispatchPublisher.class),
						mock(ItemCreateEventDispatchPublisher.class),
						multiLangWrite,
						new ObjectMapper(),
						mock(GoodsSearchIndexDirtyFanout.class));

		when(multiLangWrite.resolveLang(any())).thenReturn("zh-CN");
		when(pointRule.getPointRule(anyLong())).thenReturn(Map.of("access", "order"));
		doAnswer(
						inv -> {
							Map<String, Object> work = inv.getArgument(0);
							Map<String, Object> src = inv.getArgument(1);
							work.put("approve_status", "onsale");
							work.put("price", Integer.parseInt(src.get("price").toString()));
							work.put("item_bn", src.get("item_bn").toString());
							work.put("goods_bn", "G1");
							work.put("barcode", "");
							work.put("weight", 0.0);
							return null;
						})
				.when(resolver)
				.resolve(any(), any(), any());
		when(normalHandler.createRelItem(any(), any(), any())).thenAnswer(inv -> inv.getArgument(0));
		lenient().doNothing().when(itemsRepo).updateByItemId(anyLong(), anyLong(), any());
		lenient().doNothing().when(itemsRepo).updateByItemIds(anyLong(), any(), anyLong(), anyLong());
		lenient().doNothing().when(itemsRepo).clearDefaultFlagExcept(anyLong(), anyLong(), anyLong());
		lenient().doNothing().when(itemsRepo).setDefaultItem(anyLong(), anyLong(), anyBoolean());

		AtomicLong seq = new AtomicLong(500L);
		doAnswer(
						inv -> {
							Items it = inv.getArgument(0);
							it.setItemId(seq.incrementAndGet());
							return null;
						})
				.when(itemsRepo)
				.insert(any(Items.class));

		Map<String, Object> createParams = new LinkedHashMap<>();
		createParams.put("company_id", COMPANY_ID);
		createParams.put("item_type", "normal");
		createParams.put("nospec", "false");
		createParams.put("item_name", "OpenRun Pro 2");
		createParams.put(
				"spec_items",
				List.of(
						Map.of("price", 159800, "item_bn", "SKU-1"),
						Map.of("price", 129800, "item_bn", "SKU-2")));
		createParams.put(
				"item_params",
				List.of(
						Map.of("attribute_id", 10L, "attribute_value_id", 100L, "attribute_value_name", "IP68"),
						// Duplicate of row 1 -> deduplicated
						Map.of("attribute_id", 10L, "attribute_value_id", 100L, "attribute_value_name", "IP68"),
						// Second distinct value under same attribute_id 10L -> allowed
						Map.of("attribute_id", 10L, "attribute_value_id", 101L, "attribute_value_name", "IP55"),
						// Pure custom text value (no attribute_value_id) -> preserved
						Map.of("attribute_id", 11L, "attribute_value_name", "30.3g")));

		long defaultItemId = sut.addItemsTransactional(createParams);
		assertThat(defaultItemId).isEqualTo(502L);
		verify(resolver).validateItemParams(eq(COMPANY_ID), eq(createParams.get("item_params")));

		ArgumentCaptor<ItemRelAttributes> relCaptor = ArgumentCaptor.forClass(ItemRelAttributes.class);
		verify(relRepo, times(3)).insert(relCaptor.capture());
		List<ItemRelAttributes> saved = relCaptor.getAllValues();
		assertThat(saved).extracting(ItemRelAttributes::getItemId).containsOnly(502L);
		assertThat(saved).extracting(ItemRelAttributes::getAttributeSort).containsExactly(0, 1, 2);
		assertThat(saved.get(0).getAttributeValueId()).isEqualTo(100L);
		assertThat(saved.get(1).getAttributeValueId()).isEqualTo(101L);
		assertThat(saved.get(2).getAttributeValueId()).isNull();
		assertThat(saved.get(2).getCustomAttributeValue()).isEqualTo("30.3g");

		// Update with goods_id > 0 and empty item_params clears old item_params on both old & new default SKU
		Items existing = new Items();
		existing.setItemId(501L);
		existing.setDefaultItemId(501L);
		existing.setGoodsId(501L);
		when(itemsRepo.getByItemIdAndCompany(501L, COMPANY_ID)).thenReturn(existing);

		Map<String, Object> updateParams = new LinkedHashMap<>();
		updateParams.put("company_id", COMPANY_ID);
		updateParams.put("item_type", "normal");
		updateParams.put("nospec", "false");
		updateParams.put("goods_id", 501L);
		updateParams.put("item_id", 501L);
		updateParams.put("item_name", "OpenRun Pro 2");
		updateParams.put(
				"spec_items",
				List.of(
						Map.of("item_id", 501L, "price", 159800, "item_bn", "SKU-1"),
						Map.of("item_id", 502L, "price", 129800, "item_bn", "SKU-2")));
		updateParams.put("item_params", List.of());

		sut.addItemsTransactional(updateParams);
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Collection<Long>> cleanCaptor = ArgumentCaptor.forClass(Collection.class);
		verify(relRepo)
				.deleteByCompanyItemIdsAndAttributeType(
						eq(COMPANY_ID), cleanCaptor.capture(), eq("item_params"));
		assertThat(cleanCaptor.getValue()).containsExactlyInAnyOrder(501L, 502L);
	}

	@Test
	void processUpdate_cleansDefaultItemIdAndRemovedSkusRelAttributes() {
		ItemsRepository itemsRepo = mock(ItemsRepository.class);
		ItemRelAttributesRepository relRepo = mock(ItemRelAttributesRepository.class);
		ItemProcessUpdateItemService processService =
				new ItemProcessUpdateItemService(
						itemsRepo,
						mock(ItemsBarcodeRepository.class),
						mock(ItemsRelPointAccessRepository.class),
						relRepo,
						mock(ItemsRelCatsRepository.class),
						mock(DistributorItemsRepository.class),
						mock(ItemStoreService.class),
						mock(ServicesItemTypeHandler.class),
						new ObjectMapper());

		Items oldDefault = new Items();
		oldDefault.setItemId(100L);
		oldDefault.setDefaultItemId(100L);
		oldDefault.setNospec("false");
		oldDefault.setDistributorId(0);
		Items keptSku = new Items();
		keptSku.setItemId(101L);
		keptSku.setDefaultItemId(100L);
		keptSku.setDistributorId(0);

		when(itemsRepo.getByItemIdAndCompany(101L, COMPANY_ID)).thenReturn(keptSku);
		when(itemsRepo.listByDefaultItemIdAndCompany(100L, COMPANY_ID))
				.thenReturn(List.of(oldDefault, keptSku));

		Map<String, Object> params =
				Map.of(
						"company_id",
						COMPANY_ID,
						"item_id",
						101L,
						"nospec",
						"false",
						"spec_items",
						List.of(Map.of("item_id", 101L, "price", 9900)));
		processService.run(params, "normal");

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Collection<Long>> cleanIds = ArgumentCaptor.forClass(Collection.class);
		verify(relRepo).deleteByCompanyIdAndItemIds(eq(COMPANY_ID), cleanIds.capture());
		assertThat(cleanIds.getValue()).containsExactlyInAnyOrder(100L, 101L);
	}

	@Test
	void assemble_enrichesParameterCategoryAndIncludesPureCustomValueRows() {
		ItemsAttributesRepository attrRepo = mock(ItemsAttributesRepository.class);
		ItemsAttributeValuesRepository valRepo = mock(ItemsAttributeValuesRepository.class);
		ItemsAttributeCategoriesRepository catRepo = mock(ItemsAttributeCategoriesRepository.class);

		ItemsRelAttrValuesQueryService queryService =
				new ItemsRelAttrValuesQueryService(attrRepo, valRepo, catRepo, null);

		ItemsAttributes attr1 = new ItemsAttributes();
		attr1.setAttributeId(10L);
		attr1.setAttributeType("item_params");
		attr1.setAttributeCategoryId(5L);
		attr1.setAttributeName("防水等级");

		ItemsAttributes attr2 = new ItemsAttributes();
		attr2.setAttributeId(11L);
		attr2.setAttributeType("item_params");
		attr2.setAttributeCategoryId(6L);
		attr2.setAttributeName("机身重量");

		when(attrRepo.listByCompanyAndAttributeIdsIn(eq(COMPANY_ID), anyCollection()))
				.thenReturn(List.of(attr1, attr2));

		ItemsAttributeCategories cat5 = new ItemsAttributeCategories();
		cat5.setAttributeCategoryId(5L);
		cat5.setCategoryName("防护性能");
		ItemsAttributeCategories cat6 = new ItemsAttributeCategories();
		cat6.setAttributeCategoryId(6L);
		cat6.setCategoryName("规格尺寸");
		when(catRepo.listByCompanyAndIds(eq(COMPANY_ID), anyCollection()))
				.thenReturn(List.of(cat5, cat6));

		ItemsAttributeValues val100 = new ItemsAttributeValues();
		val100.setAttributeValueId(100L);
		val100.setAttributeId(10L);
		val100.setAttributeValue("IP68");
		when(valRepo.listByCompanyAndAttributeValueIdsIn(eq(COMPANY_ID), anyCollection()))
				.thenReturn(List.of(val100));

		ItemRelAttributes rel1 = new ItemRelAttributes();
		rel1.setItemId(502L);
		rel1.setAttributeId(10L);
		rel1.setAttributeType("item_params");
		rel1.setAttributeValueId(100L);

		ItemRelAttributes rel2 = new ItemRelAttributes();
		rel2.setItemId(502L);
		rel2.setAttributeId(11L);
		rel2.setAttributeType("item_params");
		rel2.setAttributeValueId(null);
		rel2.setCustomAttributeValue("30.3g");

		ItemDetailAttrData assembled = queryService.assemble(COMPANY_ID, List.of(rel1, rel2));
		assertThat(assembled.itemParams).hasSize(2);
		assertThat(assembled.itemParams.get(0))
				.containsEntry("attribute_id", 10L)
				.containsEntry("attribute_name", "防水等级")
				.containsEntry("attribute_category_id", 5L)
				.containsEntry("attribute_category_name", "防护性能")
				.containsEntry("attribute_value_id", 100L)
				.containsEntry("attribute_value_name", "IP68");
		assertThat(assembled.itemParams.get(1))
				.containsEntry("attribute_id", 11L)
				.containsEntry("attribute_name", "机身重量")
				.containsEntry("attribute_category_id", 6L)
				.containsEntry("attribute_category_name", "规格尺寸")
				.containsEntry("attribute_value_id", null)
				.containsEntry("attribute_value_name", "30.3g");
	}
}
