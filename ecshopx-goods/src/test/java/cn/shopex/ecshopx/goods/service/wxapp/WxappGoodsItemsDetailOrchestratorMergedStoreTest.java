package cn.shopex.ecshopx.goods.service.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCompanyProductModelReader;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.items.DistributorItemsDetailMergeService;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.items.PlatformItemsDetailCoreService;
import cn.shopex.ecshopx.goods.service.items.SupplierItemsDetailCoreService;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.promotions.service.SkuValidMarketingActivityService;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-11482：C 端详情编排接入线上规则合并可售并剥离 is_total_store。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WxappGoodsItemsDetailOrchestratorMergedStoreTest {

	private static final long COMPANY = 1L;
	private static final long ITEM = 6763L;
	private static final long DISTRIBUTOR = 42L;

	@Mock MemberAccountService memberAccountService;
	@Mock ItemsRepository itemsRepository;
	@Mock SupplierItemsRepository supplierItemsRepository;
	@Mock WxappGoodsItemsDetailPromotionActivityService promotionActivityService;
	@Mock PlatformItemsDetailCoreService platformItemsDetailCoreService;
	@Mock SupplierItemsDetailCoreService supplierItemsDetailCoreService;
	@Mock DistributorItemsDetailMergeService distributorItemsDetailMergeService;
	@Mock OperatorCartCompanyProductModelReader productModelReader;
	@Mock WxappGoodsItemsDetailActivityMergeService activityMergeService;
	@Mock WxappGoodsItemsDetailNormalBranchService normalBranchService;
	@Mock WxappGoodsItemsDetailPostEnrichmentService postEnrichmentService;
	@Mock SkuValidMarketingActivityService skuValidMarketingActivityService;
	@Mock ItemLogisticsStoreEnricher itemLogisticsStoreEnricher;
	@Mock OnlineRuleInventoryService onlineRuleInventoryService;
	@Mock LangueProperties langueProperties;
	@Mock WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher;
	@Mock HttpServletRequest request;

	private WxappGoodsItemsDetailOrchestratorService service;

	@BeforeEach
	void setUp() {
		service = new WxappGoodsItemsDetailOrchestratorService(
				memberAccountService,
				itemsRepository,
				supplierItemsRepository,
				promotionActivityService,
				platformItemsDetailCoreService,
				supplierItemsDetailCoreService,
				distributorItemsDetailMergeService,
				productModelReader,
				activityMergeService,
				normalBranchService,
				postEnrichmentService,
				skuValidMarketingActivityService,
				new ObjectMapper(),
				itemLogisticsStoreEnricher,
				onlineRuleInventoryService,
				langueProperties,
				wxappGoodsPresaleEnricher);
		Items item = new Items();
		item.setItemId(ITEM);
		item.setAuditStatus("approved");
		when(itemsRepository.getByItemIdAndCompany(ITEM, COMPANY)).thenReturn(item);
		when(productModelReader.getProductModel(COMPANY)).thenReturn("standard");
		when(promotionActivityService.getCurrentActivityByItemId(anyLong(), anyLong(), anyLong(), anyLong()))
				.thenReturn(null);
		when(request.getParameter("isShopScreen")).thenReturn(null);
	}

	@Test
	@DisplayName("门店详情：规则合并可售 + 去掉 is_total_store")
	void execute_appliesMergedSellableAndStripsIsTotalStore() {
		Map<String, Object> detail = baseDetail();
		detail.put("is_total_store", true);
		Map<String, Object> spec = new HashMap<>();
		spec.put("item_id", ITEM);
		spec.put("store", 9);
		spec.put("is_total_store", false);
		detail.put("spec_items", new ArrayList<>(List.of(spec)));
		when(distributorItemsDetailMergeService.merge(
						eq(COMPANY), eq(ITEM), eq(DISTRIBUTOR), any(), eq("standard"), any()))
				.thenReturn(detail);
		org.mockito.Mockito.doAnswer(inv -> {
					Map<String, Object> d = inv.getArgument(0);
					d.put("store", 42);
					d.put("item_total_store", 42);
					@SuppressWarnings("unchecked")
					List<Map<String, Object>> specs = (List<Map<String, Object>>) d.get("spec_items");
					specs.get(0).put("store", 42);
					return null;
				})
				.when(onlineRuleInventoryService)
				.applyMergedSellableToDetail(eq(detail), eq(COMPANY), eq(DISTRIBUTOR), eq(ITEM));

		Map<String, Object> out =
				service.execute(request, ITEM, COMPANY, 0L, "app", null, null, DISTRIBUTOR, false);

		verify(onlineRuleInventoryService)
				.applyMergedSellableToDetail(eq(detail), eq(COMPANY), eq(DISTRIBUTOR), eq(ITEM));
		assertThat(out.get("store")).isEqualTo(42);
		assertThat(out.containsKey("is_total_store")).isFalse();
		@SuppressWarnings("unchecked")
		Map<String, Object> outSpec = ((List<Map<String, Object>>) out.get("spec_items")).get(0);
		assertThat(outSpec.containsKey("is_total_store")).isFalse();
	}

	@Test
	@DisplayName("店务大屏：不走规则合并，仍去掉 is_total_store")
	void execute_shopScreen_skipsMergeButStripsFlag() {
		when(request.getParameter("isShopScreen")).thenReturn("1");
		Map<String, Object> detail = baseDetail();
		detail.put("is_total_store", true);
		when(distributorItemsDetailMergeService.merge(
						eq(COMPANY), eq(ITEM), eq(DISTRIBUTOR), any(), eq("standard"), any()))
				.thenReturn(detail);

		Map<String, Object> out =
				service.execute(request, ITEM, COMPANY, 0L, "app", null, null, DISTRIBUTOR, false);

		verify(onlineRuleInventoryService, never())
				.applyMergedSellableToDetail(any(), anyLong(), anyLong(), anyLong());
		verify(itemLogisticsStoreEnricher)
				.enrichDetailForWxapp(eq(COMPANY), eq(DISTRIBUTOR), eq(detail), eq(true));
		assertThat(out.containsKey("is_total_store")).isFalse();
	}

	@Test
	@DisplayName("供应商商品：跳过规则合并")
	void execute_supplier_skipsMerge() {
		Map<String, Object> detail = baseDetail();
		detail.put("supplier_id", 9L);
		when(distributorItemsDetailMergeService.merge(
						eq(COMPANY), eq(ITEM), eq(DISTRIBUTOR), any(), eq("standard"), any()))
				.thenReturn(detail);

		service.execute(request, ITEM, COMPANY, 0L, "app", null, null, DISTRIBUTOR, false);

		verify(onlineRuleInventoryService, never())
				.applyMergedSellableToDetail(any(), anyLong(), anyLong(), anyLong());
	}

	private static Map<String, Object> baseDetail() {
		Map<String, Object> detail = new HashMap<>();
		detail.put("item_id", ITEM);
		detail.put("store", 210088);
		detail.put("item_total_store", 210088);
		return detail;
	}
}
