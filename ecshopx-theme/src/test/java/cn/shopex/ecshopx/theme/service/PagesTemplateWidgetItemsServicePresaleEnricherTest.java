package cn.shopex.ecshopx.theme.service;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.employeepurchase.mapper.ActivitiesMapper;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemsPriceOverlayService;
import cn.shopex.ecshopx.goods.service.ItemsGroupGetGroupItemsService;
import cn.shopex.ecshopx.goods.service.items.ItemsCategoryItemIdResolver;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListMemberPriceApplyService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListQueryOrchestrator;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsPresaleEnricher;
import cn.shopex.ecshopx.goods.service.wxapp.WxappStandardDistributorSkuListReplaceService;
import cn.shopex.ecshopx.pointsmall.mapper.PointsmallItemsMapper;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsAdminListService;
import cn.shopex.ecshopx.promotions.mapper.SeckillActivityMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillRelGoodsMapper;
import cn.shopex.ecshopx.promotions.service.GoodsItemsListPromotionEnrichmentService;
import cn.shopex.ecshopx.theme.service.dto.PagesTemplateWidgetItemsQuery;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

/** widget/items 与 wxapp/goods/items 对齐：列表末尾挂载预售（F-100）。 */
@ExtendWith(MockitoExtension.class)
class PagesTemplateWidgetItemsServicePresaleEnricherTest {

	@Mock ItemsCategoryItemIdResolver itemsCategoryItemIdResolver;
	@Mock SeckillActivityMapper seckillActivityMapper;
	@Mock SeckillRelGoodsMapper seckillRelGoodsMapper;
	@Mock ItemsGroupGetGroupItemsService itemsGroupGetGroupItemsService;
	@Mock WxappGoodsItemsListQueryOrchestrator wxappGoodsItemsListQueryOrchestrator;
	@Mock GoodsItemsListPromotionEnrichmentService goodsItemsListPromotionEnrichmentService;
	@Mock WxappGoodsItemsListMemberPriceApplyService wxappGoodsItemsListMemberPriceApplyService;
	@Mock PointsmallItemsMapper pointsmallItemsMapper;
	@Mock PointsmallItemsAdminListService pointsmallItemsAdminListService;
	@Mock ActivitiesMapper activitiesMapper;
	@Mock EmployeePurchaseActivityItemsPriceOverlayService overlayService;
	@Mock WxappStandardDistributorSkuListReplaceService wxappStandardDistributorSkuListReplaceService;
	@Mock WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher;

	private PagesTemplateWidgetItemsService service;

	@BeforeEach
	void setUp() {
		service =
				new PagesTemplateWidgetItemsService(
						new ObjectMapper(),
						itemsCategoryItemIdResolver,
						seckillActivityMapper,
						seckillRelGoodsMapper,
						itemsGroupGetGroupItemsService,
						wxappGoodsItemsListQueryOrchestrator,
						goodsItemsListPromotionEnrichmentService,
						wxappGoodsItemsListMemberPriceApplyService,
						pointsmallItemsMapper,
						pointsmallItemsAdminListService,
						activitiesMapper,
						overlayService,
						wxappStandardDistributorSkuListReplaceService,
						wxappGoodsPresaleEnricher);
	}

	@Test
	void itemsWidget_enrichesPresaleAfterPromotion() {
		List<Map<String, Object>> list = new ArrayList<>();
		list.add(new LinkedHashMap<>(Map.of("item_id", 6660L, "goods_id", 10628L)));

		when(wxappGoodsItemsListQueryOrchestrator.queryItemListData(eq(38L), org.mockito.ArgumentMatchers.any(), anyList()))
				.thenReturn(Map.of("list", list));

		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/pagestemplate/widget/items");
		request.setParameter("data_type", "items");
		request.setParameter("data_value", "6660");
		request.setParameter("data_count", "8");
		request.setParameter("distributor_id", "129");
		PagesTemplateWidgetItemsQuery q = PagesTemplateWidgetItemsQuery.fromH5FrontHttpServletRequest(request);

		service.getWidgetItems(38L, "zh-CN", q);

		InOrder order = inOrder(goodsItemsListPromotionEnrichmentService, wxappGoodsPresaleEnricher);
		order.verify(goodsItemsListPromotionEnrichmentService).enrich(org.mockito.ArgumentMatchers.same(list), eq(0L));
		order.verify(wxappGoodsPresaleEnricher).enrichListRows(38L, list);
	}

	@Test
	void pointsmallWidget_skipsPresaleEnricher() {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/pagestemplate/widget/items");
		request.setParameter("data_type", "pointsmall_items");
		request.setParameter("data_value", "301");
		request.setParameter("data_count", "4");
		PagesTemplateWidgetItemsQuery q = PagesTemplateWidgetItemsQuery.fromH5FrontHttpServletRequest(request);

		service.getWidgetItems(38L, "zh-CN", q);

		verify(wxappGoodsPresaleEnricher, org.mockito.Mockito.never()).enrichListRows(org.mockito.ArgumentMatchers.anyLong(),
				org.mockito.ArgumentMatchers.any());
	}
}