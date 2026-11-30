package cn.shopex.ecshopx.goods.service.order.normal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.inventory.ItemInventoryLineContext;
import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.port.order.PointsmallPartialCancelItemStorePort;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.items.ItemInventoryOrchestratorService;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.promotions.service.LimitPersonBuyService;
import cn.shopex.ecshopx.promotions.service.SeckillUserBuysStoreService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCreateInventoryPortImplPlatformLegacyTest {

	private static final long COMPANY = 38L;

	@Mock ItemInventoryOrchestratorService itemInventoryOrchestratorService;
	@Mock PointsmallPartialCancelItemStorePort pointsmallPartialCancelItemStorePort;
	@Mock LimitPersonBuyService limitPersonBuyService;
	@Mock SeckillUserBuysStoreService seckillUserBuysStoreService;
	@Mock OnlineRuleInventoryService onlineRuleInventoryService;
	@Mock ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	@InjectMocks OrderCreateInventoryPortImpl port;

	@BeforeEach
	void stubPlatform() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(COMPANY)).thenReturn(false);
		when(itemInventoryOrchestratorService.minusItemStore(any(ItemInventoryLineContext.class), anyInt()))
				.thenReturn(true);
	}

	@Test
	void platform_logistics_usesLegacyOrchestrator_notRuleDeduct() {
		Map<String, Object> item = new LinkedHashMap<>();
		item.put("item_id", 100L);
		item.put("num", 2);
		item.put("distributor_id", 10004L);
		item.put("is_total_store", true);

		Map<String, Object> od = new LinkedHashMap<>();
		od.put("company_id", COMPANY);
		od.put("receipt_type", "logistics");
		od.put("order_class", "normal");
		od.put("items", List.of(item));

		NormalOrderCreateParams p = new NormalOrderCreateParams();
		p.setOrderData(od);
		port.minusStores(p);

		verify(itemInventoryOrchestratorService)
				.minusItemStore(
						eq(ItemInventoryLineContext.of(COMPANY, 100L, 0L, 10004L, true, "logistics", 0L)),
						eq(2));
		verify(onlineRuleInventoryService, never()).deductByRule(anyLong(), anyLong(), anyLong(), anyInt());
	}

	@Test
	void platform_shopadmin_usesLegacyOrchestrator_notOfflineRule() {
		Map<String, Object> item = new LinkedHashMap<>();
		item.put("item_id", 1L);
		item.put("num", 1);
		item.put("distributor_id", 10004L);
		item.put("is_total_store", true);

		Map<String, Object> od = new LinkedHashMap<>();
		od.put("company_id", COMPANY);
		od.put("order_class", "shopadmin");
		od.put("receipt_type", "ziti");
		od.put("items", List.of(item));

		NormalOrderCreateParams p = new NormalOrderCreateParams();
		p.getParams().put("order_type", "normal_shopadmin");
		p.setOrderData(od);
		port.minusStores(p);

		verify(itemInventoryOrchestratorService).minusItemStore(any(ItemInventoryLineContext.class), eq(1));
		verify(onlineRuleInventoryService, never()).deductByOfflineRule(anyLong(), anyLong(), anyLong(), anyInt());
	}
}