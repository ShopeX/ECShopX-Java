package cn.shopex.ecshopx.employeepurchase.service;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.employeepurchase.domain.Activities;
import cn.shopex.ecshopx.employeepurchase.service.passphrase.EmployeePurchasePassphraseOrderService;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutMaterializeFlags;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeePurchaseOrderMinusItemStoreServiceTest {

	@Mock private EmployeePurchasePassphraseOrderService employeePurchasePassphraseOrderService;
	@Mock private EmployeePurchaseActivityDataService employeePurchaseActivityDataService;
	@Mock private MemberActivityAggregateService memberActivityAggregateService;
	@Mock private MemberActivityItemsAggregateService memberActivityItemsAggregateService;
	@Mock private OrderStockResourcePort orderStockResourcePort;
	@Mock private OrderResourceLineFactory orderResourceLineFactory;

	@InjectMocks private EmployeePurchaseOrderMinusItemStoreService service;

	@Test
	void checkoutSnapshotStockFrozenSkipsSecondFreeze() {
		NormalOrderCreateParams p = employeeParams();
		p.getParams().put(OrderCheckoutMaterializeFlags.CHECKOUT_SNAPSHOT_STOCK_FROZEN, Boolean.TRUE);
		Activities activity = new Activities();
		activity.setIfShareStore(false);
		when(employeePurchaseActivityDataService.requireActivityWithEnterpriseOrThrow(1L, 10L, 2L))
				.thenReturn(activity);
		when(orderResourceLineFactory.fromCreateParams(p)).thenReturn(List.of(mock(OrderResourceLine.class)));
		service.applyAfterOrderInsert(p);
		verify(orderStockResourcePort, never()).freezeStock(eq(1L), eq(100L), anyList());
		verify(employeePurchasePassphraseOrderService).persistRelAndScheduleQuotaConsume(p);
	}

	@Test
	void normalCreateStillFreezesStock() {
		NormalOrderCreateParams p = employeeParams();
		Activities activity = new Activities();
		activity.setIfShareStore(false);
		when(employeePurchaseActivityDataService.requireActivityWithEnterpriseOrThrow(1L, 10L, 2L))
				.thenReturn(activity);
		when(orderResourceLineFactory.fromCreateParams(p)).thenReturn(List.of(mock(OrderResourceLine.class)));
		service.applyAfterOrderInsert(p);
		verify(orderStockResourcePort).freezeStock(eq(1L), eq(100L), anyList());
	}

	private static NormalOrderCreateParams employeeParams() {
		NormalOrderCreateParams p = new NormalOrderCreateParams();
		p.getParams().put("order_type", "normal_employee_purchase");
		p.getParams().put("company_id", 1L);
		p.getParams().put("enterprise_id", 2L);
		p.getParams().put("activity_id", 10L);
		p.getParams().put("user_id", 9L);
		p.getOrderData().put("order_class", "employee_purchase");
		p.getOrderData().put("company_id", 1L);
		p.getOrderData().put("user_id", 9L);
		p.getOrderData().put("order_id", 100L);
		p.getOrderData().put("item_fee", 50);
		p.getOrdersInsertResult().put("order_id", 100L);
		p.getOrderData()
				.put("items", List.of(Map.of("item_id", 1L, "num", 1, "item_fee", 50)));
		return p;
	}
}