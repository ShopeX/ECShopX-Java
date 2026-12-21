package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreateEmployeePurchaseExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateGroupsExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateGroupsInventoryPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateInventoryPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateMemberTaskExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePersistencePort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePostCommitPort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreatePrePersistEnrichmentService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderMarkdownApplyService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderPointDeductFormatter;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.orders.service.resource.OrderRulePoolSplitPersister;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappNormalOrderCreateTransactionalRunnerResourceTest {

	@Mock private NormalOrderPointDeductFormatter normalOrderPointDeductFormatter;
	@Mock private NormalOrderMarkdownApplyService normalOrderMarkdownApplyService;
	@Mock private NormalOrderCreatePrePersistEnrichmentService normalOrderCreatePrePersistEnrichmentService;
	@Mock private OrderCreatePersistencePort persistencePort;
	@Mock private OrderCreateGroupsExtendPort orderCreateGroupsExtendPort;
	@Mock private OrderCreateMemberTaskExtendPort orderCreateMemberTaskExtendPort;
	@Mock private OrderCreateEmployeePurchaseExtendPort orderCreateEmployeePurchaseExtendPort;
	@Mock private OrderCreateInventoryPort inventoryPort;
	@Mock private OrderCreateGroupsInventoryPort orderCreateGroupsInventoryPort;
	@Mock private OrderCreatePostCommitPort orderCreatePostCommitPort;
	@Mock private OrderRulePoolSplitPersister orderRulePoolSplitPersister;
	@Mock private OrderResourceLineFactory orderResourceLineFactory;
	@Mock private OrderStockResourcePort stockPort;
	@Mock private OrderCouponResourcePort couponPort;
	@Mock private OrderPointResourcePort pointPort;
	@Mock private OrderQuotaResourcePort quotaPort;

	@InjectMocks
	private WxappNormalOrderCreateTransactionalRunner runner;

	@Test
	void createOrderFreezesResourcesAfterPersist() {
		NormalOrderCreateParams p = params(100);
		runner.runInTransaction(p, null);
		InOrder order = inOrder(persistencePort, stockPort, couponPort, pointPort, quotaPort);
		order.verify(persistencePort).persistOrder(p);
		order.verify(stockPort).freezeStock(eq(1L), eq(100L), anyList());
		order.verify(couponPort).freezeCoupon(eq(1L), eq(9L), eq(100L), anyList());
		order.verify(pointPort).freezePoint(eq(1L), eq(9L), eq(100L), eq(20));
		order.verify(quotaPort).reserveQuota(eq(1L), eq(9L), eq(100L), anyList());
		verify(inventoryPort, never()).minusStores(any());
		verify(couponPort, never()).confirmCoupon(1L, 9L, 100L);
	}

	@Test
	void zeroFeeOrderConfirmsAssetsInSameTransaction() {
		NormalOrderCreateParams p = params(0);
		runner.runInTransaction(p, null);
		verify(couponPort).confirmCoupon(1L, 9L, 100L);
		verify(pointPort).confirmPoint(1L, 9L, 100L, 20);
		verify(quotaPort).confirmQuota(1L, 100L);
	}

	@Test
	void employeePurchaseSkipsRunnerFreezeAndStillReservesQuota() {
		NormalOrderCreateParams p = params(100);
		p.getParams().put("order_type", "normal_employee_purchase");
		p.getOrderData().put("order_class", "employee_purchase");
		runner.runInTransaction(p, null);
		verify(orderCreateEmployeePurchaseExtendPort).applyAfterOrderInsert(p);
		verify(stockPort, never()).freezeStock(eq(1L), eq(100L), anyList());
		verify(quotaPort).reserveQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	private static NormalOrderCreateParams params(int totalFee) {
		NormalOrderCreateParams p = new NormalOrderCreateParams();
		p.getParams().put("company_id", 1L);
		p.getParams().put("user_id", 9L);
		p.getOrderData().put("company_id", 1L);
		p.getOrderData().put("user_id", 9L);
		p.getOrderData().put("order_id", 100L);
		p.getOrderData().put("total_fee", totalFee);
		p.getOrderData().put("point_use", 20);
		p.getOrdersInsertResult().put("order_id", 100L);
		p.getOrdersInsertResult().put("company_id", 1L);
		p.getOrdersInsertResult().put("user_id", 9L);
		return p;
	}
}
