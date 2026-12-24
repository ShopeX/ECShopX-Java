package cn.shopex.ecshopx.goods.service.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.companys.service.OperatorsQueryService;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCompanyProductModelReader;
import cn.shopex.ecshopx.distribution.service.DistributorListQueryService;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsRelTags;
import cn.shopex.ecshopx.goods.domain.ItemsTags;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsCategoryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsCommissionQueryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsTagsRepository;
import cn.shopex.ecshopx.goods.service.ItemsTagsMultiLangApplier;
import cn.shopex.ecshopx.goods.service.items.DistributorItemsDetailMergeService;
import cn.shopex.ecshopx.goods.service.items.GoodsItemsListEnrichmentService;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.items.PlatformItemsDetailCoreService;
import cn.shopex.ecshopx.goods.service.items.SupplierItemsDetailCoreService;
import cn.shopex.ecshopx.goods.support.ItemLangShardJdbc;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.promotions.service.GoodsItemsListPromotionEnrichmentService;
import cn.shopex.ecshopx.promotions.service.SkuValidMarketingActivityService;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import cn.shopex.ecshopx.supplier.repository.SupplierOperatorQueryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class WxappFrontItemTagListEnrichmentTest {

	private static GoodsItemsListEnrichmentService createEnrichmentService(
			ItemsRelTagsRepository relRepo,
			ItemsTagsRepository tagsRepo,
			ItemsTagsMultiLangApplier langApplier) {
		return new GoodsItemsListEnrichmentService(
				relRepo,
				tagsRepo,
				mock(OperatorsQueryService.class),
				mock(SupplierOperatorQueryRepository.class),
				mock(ItemsCommissionQueryRepository.class),
				mock(DistributorListQueryService.class),
				mock(ItemsCategoryRepository.class),
				mock(ItemsRelCatsRepository.class),
				mock(ItemsAttributesRepository.class),
				mock(GoodsItemsListPromotionEnrichmentService.class),
				new ObjectMapper(),
				langApplier);
	}

	private static ItemsRelTags rel(long companyId, long itemId, long tagId) {
		ItemsRelTags r = new ItemsRelTags();
		r.setCompanyId(companyId);
		r.setItemId(itemId);
		r.setTagId(tagId);
		return r;
	}

	private static ItemsTags tag(long tagId, long companyId, String name, int frontShow, int sort, int created) {
		ItemsTags t = new ItemsTags();
		t.setTagId(tagId);
		t.setCompanyId(companyId);
		t.setTagName(name);
		t.setTagColor("#ff1939");
		t.setFontColor("#ffffff");
		t.setDescription("默认描述-" + name);
		t.setFrontShow(frontShow);
		t.setSort(sort);
		t.setCreated(created);
		t.setUpdated(created);
		return t;
	}

	@Test
	@SuppressWarnings("unchecked")
	void enrichFrontTagListForRows_filtersFrontShowSortsBySortDescAndAppliesMultiLang() {
		long companyId = 38L;
		ItemsRelTagsRepository relRepo = mock(ItemsRelTagsRepository.class);
		ItemsTagsRepository tagsRepo = mock(ItemsTagsRepository.class);
		ItemLangShardJdbc langJdbc = mock(ItemLangShardJdbc.class);

		when(relRepo.listRowsByCompanyIdAndItemIdIn(eq(companyId), anyCollection()))
				.thenReturn(List.of(
						rel(companyId, 1001L, 11L),
						rel(companyId, 1001L, 12L),
						rel(companyId, 1001L, 13L),
						rel(companyId, 1001L, 14L),
						rel(companyId, 1002L, 12L)));

		ItemsTags lowSortTag = tag(11L, companyId, "热销", 1, 5, 1700000100);
		ItemsTags highSortTag = tag(12L, companyId, "新品", 1, 20, 1700000050);
		ItemsTags hiddenTag = tag(13L, companyId, "内部打标", 0, 99, 1700000200);
		ItemsTags otherCompanyTag = tag(14L, 99L, "他司标签", 1, 88, 1700000300);

		when(tagsRepo.listByIds(anyCollection()))
				.thenReturn(List.of(lowSortTag, highSortTag, hiddenTag, otherCompanyTag));

		when(langJdbc.listFieldRows(eq(companyId), eq("ko-KR"), eq("items_tags"), eq("items_tags"), anyCollection(), eq(List.of("tag_name"))))
				.thenReturn(List.of(Map.of("data_id", 12L, "attribute_value", "신상품")));
		when(langJdbc.listFieldRows(eq(companyId), eq("ko-KR"), eq("items_tags"), eq("items_tags"), anyCollection(), eq(List.of("description"))))
				.thenReturn(List.of());

		GoodsItemsListEnrichmentService enrichmentSvc =
				createEnrichmentService(relRepo, tagsRepo, new ItemsTagsMultiLangApplier(langJdbc));

		Map<String, Object> row1 = new LinkedHashMap<>();
		row1.put("item_id", 1001L);
		row1.put("default_item_id", 1001L);
		row1.put("tagList", List.of());

		Map<String, Object> row2 = new LinkedHashMap<>();
		row2.put("item_id", 1002L);
		row2.put("default_item_id", 1002L);
		row2.put("tagList", List.of());

		Map<String, Object> rowNoTag = new LinkedHashMap<>();
		rowNoTag.put("item_id", 1003L);
		rowNoTag.put("default_item_id", 1003L);
		rowNoTag.put("tagList", List.of());

		List<Map<String, Object>> rows = List.of(row1, row2, rowNoTag);
		enrichmentSvc.enrichFrontTagListForRows(companyId, rows, "ko-KR");

		List<Map<String, Object>> row1Tags = (List<Map<String, Object>>) row1.get("tagList");
		assertThat(row1Tags).hasSize(2);
		assertThat(row1Tags.get(0))
				.containsEntry("item_id", 1001L)
				.containsEntry("tag_id", 12L)
				.containsEntry("tag_name", "신상품")
				.containsEntry("front_show", 1)
				.containsEntry("sort", 20);
		assertThat(row1Tags.get(1))
				.containsEntry("item_id", 1001L)
				.containsEntry("tag_id", 11L)
				.containsEntry("tag_name", "热销")
				.containsEntry("sort", 5);

		List<Map<String, Object>> rowNoTagList = (List<Map<String, Object>>) rowNoTag.get("tagList");
		assertThat(rowNoTagList).isEmpty();

		List<Map<String, Object>> selectTagsList =
				GoodsItemsListEnrichmentService.extractDistinctSortedFrontTagsFromRows(rows);
		assertThat(selectTagsList).hasSize(2);
		assertThat(selectTagsList).extracting(m -> m.get("tag_id")).containsExactly(12L, 11L);
	}

	@Test
	@SuppressWarnings("unchecked")
	void detailOrchestrator_enrichesChildSkuWithDefaultItemTagsAndSkipsPreview() {
		long companyId = 38L;
		long defaultItemId = 2001L;
		long childSkuId = 2002L;

		ItemsRelTagsRepository relRepo = mock(ItemsRelTagsRepository.class);
		ItemsTagsRepository tagsRepo = mock(ItemsTagsRepository.class);
		when(relRepo.listRowsByCompanyIdAndItemIdIn(eq(companyId), anyCollection()))
				.thenReturn(List.of(rel(companyId, defaultItemId, 21L), rel(companyId, defaultItemId, 22L)));
		when(tagsRepo.listByIds(anyCollection()))
				.thenReturn(List.of(
						tag(21L, companyId, "保税直发", 1, 10, 1700000100),
						tag(22L, companyId, "旗舰爆款", 1, 50, 1700000200)));

		GoodsItemsListEnrichmentService enrichmentSvc = createEnrichmentService(relRepo, tagsRepo, null);

		ItemsRepository itemsRepo = mock(ItemsRepository.class);
		Items childSku = new Items();
		childSku.setItemId(childSkuId);
		childSku.setDefaultItemId(defaultItemId);
		childSku.setGoodsId(500L);
		childSku.setAuditStatus("approved");
		when(itemsRepo.getByItemIdAndCompany(childSkuId, companyId)).thenReturn(childSku);

		SupplierItemsRepository supplierItemsRepo = mock(SupplierItemsRepository.class);
		SupplierItems previewItem = new SupplierItems();
		previewItem.setItemId(9001L);
		previewItem.setAuditStatus("approved");
		when(supplierItemsRepo.getByItemIdAndCompany(9001L, companyId)).thenReturn(previewItem);

		PlatformItemsDetailCoreService platformCore = mock(PlatformItemsDetailCoreService.class);
		Map<String, Object> baseDetail = new LinkedHashMap<>();
		baseDetail.put("item_id", childSkuId);
		baseDetail.put("default_item_id", defaultItemId);
		baseDetail.put("goods_id", 500L);
		baseDetail.put("store", 30);
		baseDetail.put("tagList", List.of());
		when(platformCore.build(eq(companyId), eq(childSkuId), eq(""), eq(List.of()))).thenReturn(baseDetail);

		SupplierItemsDetailCoreService supplierCore = mock(SupplierItemsDetailCoreService.class);
		Map<String, Object> previewDetail = new LinkedHashMap<>();
		previewDetail.put("item_id", 9001L);
		previewDetail.put("store", 10);
		previewDetail.put("tagList", List.of());
		when(supplierCore.build(eq(companyId), eq(9001L), eq(""), eq(List.of()))).thenReturn(previewDetail);

		OperatorCartCompanyProductModelReader modelReader = mock(OperatorCartCompanyProductModelReader.class);
		when(modelReader.getProductModel(companyId)).thenReturn("b2c");
		WxappGoodsItemsDetailPromotionActivityService promoSvc =
				mock(WxappGoodsItemsDetailPromotionActivityService.class);
		when(promoSvc.getCurrentActivityByItemId(anyLong(), anyLong(), anyLong(), anyLong())).thenReturn(null);

		WxappGoodsItemsDetailOrchestratorService orchestrator =
				new WxappGoodsItemsDetailOrchestratorService(
						mock(MemberAccountService.class),
						itemsRepo,
						supplierItemsRepo,
						promoSvc,
						platformCore,
						supplierCore,
						mock(DistributorItemsDetailMergeService.class),
						modelReader,
						mock(WxappGoodsItemsDetailActivityMergeService.class),
						mock(WxappGoodsItemsDetailNormalBranchService.class),
						mock(WxappGoodsItemsDetailPostEnrichmentService.class),
						mock(SkuValidMarketingActivityService.class),
						new ObjectMapper(),
						mock(ItemLogisticsStoreEnricher.class),
						mock(OnlineRuleInventoryService.class),
						new LangueProperties(),
						mock(WxappGoodsPresaleEnricher.class),
						null,
						null,
						enrichmentSvc);

		MockHttpServletRequest req = new MockHttpServletRequest();
		req.setParameter("country_code", "zh-CN");
		Map<String, Object> result =
				orchestrator.execute(req, childSkuId, companyId, 0L, "", null, null, 0L, false);

		List<Map<String, Object>> detailTags = (List<Map<String, Object>>) result.get("tagList");
		assertThat(detailTags).hasSize(2);
		assertThat(detailTags.get(0))
				.containsEntry("item_id", childSkuId)
				.containsEntry("tag_id", 22L)
				.containsEntry("tag_name", "旗舰爆款")
				.containsEntry("sort", 50);
		assertThat(detailTags.get(1))
				.containsEntry("item_id", childSkuId)
				.containsEntry("tag_id", 21L)
				.containsEntry("tag_name", "保税直发")
				.containsEntry("sort", 10);

		// preview 模式不回查平台商品标签
		ItemsRelTagsRepository previewRelRepo = mock(ItemsRelTagsRepository.class);
		WxappGoodsItemsDetailOrchestratorService previewOrchestrator =
				new WxappGoodsItemsDetailOrchestratorService(
						mock(MemberAccountService.class),
						itemsRepo,
						supplierItemsRepo,
						promoSvc,
						platformCore,
						supplierCore,
						mock(DistributorItemsDetailMergeService.class),
						modelReader,
						mock(WxappGoodsItemsDetailActivityMergeService.class),
						mock(WxappGoodsItemsDetailNormalBranchService.class),
						mock(WxappGoodsItemsDetailPostEnrichmentService.class),
						mock(SkuValidMarketingActivityService.class),
						new ObjectMapper(),
						mock(ItemLogisticsStoreEnricher.class),
						mock(OnlineRuleInventoryService.class),
						new LangueProperties(),
						mock(WxappGoodsPresaleEnricher.class),
						null,
						null,
						createEnrichmentService(previewRelRepo, tagsRepo, null));

		Map<String, Object> previewOut =
				previewOrchestrator.execute(req, 9001L, companyId, 0L, "", "preview", null, 0L, false);
		assertThat((List<?>) previewOut.get("tagList")).isEmpty();
		verify(previewRelRepo, never()).listRowsByCompanyIdAndItemIdIn(anyLong(), anyCollection());
	}
}
