package cn.shopex.ecshopx.orders.service.normal.shopadmin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.OrderCheckoutCartPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateDistributorCheckPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateFormatDataPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateItemCheckPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateNeedParamsPort;
import cn.shopex.ecshopx.orders.service.excard.NormalOrderNumericIdService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShopadminCheckoutSnapshotPayTest {

	@Mock private OrderCreateNeedParamsPort orderCreateNeedParamsPort;
	@Mock private OrderCheckoutCartPort orderCheckoutCartPort;
	@Mock private OrderCreateItemCheckPort orderCreateItemCheckPort;
	@Mock private OrderCreateDistributorCheckPort orderCreateDistributorCheckPort;
	@Mock private OrderCreateFormatDataPort orderCreateFormatDataPort;
	@Mock private ShopadminNormalOrderCreateTransactionalRunner runner;
	@Mock private NormalOrderNumericIdService idService;

	@Test
	void createDoesNotFreezeBeforePay() {
		doNothing().when(runner).preparePricingSnapshot(any());
		when(idService.generate(7L)).thenReturn(1001L);
		ShopadminNormalOrderCreateOrchestrator orchestrator =
				new ShopadminNormalOrderCreateOrchestrator(
						orderCreateNeedParamsPort,
						orderCheckoutCartPort,
						orderCreateItemCheckPort,
						orderCreateDistributorCheckPort,
						orderCreateFormatDataPort,
						runner,
						idService);
		NormalOrderCreateState state = new NormalOrderCreateState();
		state.getParams().put("order_type", "normal_shopadmin");
		state.getParams().put("company_id", 9L);
		state.getParams().put("user_id", 7L);
		state.getOrderData().put("company_id", 9L);
		state.getOrderData().put("user_id", 7L);
		state.getOrderData().put("pay_type", "wxpaypos");
		state.getOrderData().put("total_fee", 100);
		orchestrator.create(state, null);
		verify(runner, never()).persistPreparedSnapshot(any());
	}
}