package cn.shopex.ecshopx.orders.service.checkout;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.ArgumentCaptor;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreateEmployeePurchaseExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateGroupsExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateMemberTaskExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePersistencePort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePostCommitPort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreatePrePersistEnrichmentService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderMarkdownApplyService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderPointDeductFormatter;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.orders.service.resource.OrderRulePoolSplitPersister;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutMaterializePersistGatewayTest {

	@Mock private NormalOrderPointDeductFormatter normalOrderPointDeductFormatter;
	@Mock private NormalOrderMarkdownApplyService normalOrderMarkdownApplyService;
	@Mock private NormalOrderCreatePrePersistEnrichmentService normalOrderCreatePrePersistEnrichmentService;
	@Mock private OrderCreateMemberTaskExtendPort orderCreateMemberTaskExtendPort;
	@Mock private OrderCreatePersistencePort orderCreatePersistencePort;
	@Mock private OrderCreateGroupsExtendPort orderCreateGroupsExtendPort;
	@Mock private OrderCreateEmployeePurchaseExtendPort orderCreateEmployeePurchaseExtendPort;
	@Mock private OrderCreatePostCommitPort orderCreatePostCommitPort;
	@Mock private OrderResourceLineFactory orderResourceLineFactory;
	@Mock private OrderRulePoolSplitPersister orderRulePoolSplitPersister;
	@Mock private NormalOrdersMapper normalOrdersMapper;

	private OrderCheckoutMaterializePersistGateway gateway;

	@BeforeEach
	void setUp() {
		gateway =
				new OrderCheckoutMaterializePersistGateway(
						normalOrderPointDeductFormatter,
						normalOrderMarkdownApplyService,
						normalOrderCreatePrePersistEnrichmentService,
						orderCreateMemberTaskExtendPort,
						orderCreatePersistencePort,
						orderCreateGroupsExtendPort,
						orderCreateEmployeePurchaseExtendPort,
						orderCreatePostCommitPort,
						orderResourceLineFactory,
						orderRulePoolSplitPersister,
						new ObjectMapper(),
						normalOrdersMapper);
	}

	@Test
	@SuppressWarnings("unchecked")
	void skipsPersistWhenReservedOrderAlreadyExists() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setCompanyId(1L);
		snap.setReservedOrderId(100L);
		snap.setParamsJson("{}");
		snap.setOrderDataJson("{\"company_id\":1,\"user_id\":9}");
		when(normalOrdersMapper.selectOne(any(Wrapper.class))).thenReturn(new NormalOrders());
		gateway.persistReservedOrder(snap);
		verify(orderCreatePersistencePort, never()).persistOrder(any());
	}

	@Test
	@SuppressWarnings("unchecked")
	void persistReservedOrderUsesReservedOrderIdAsFormalOrderId() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setCompanyId(38L);
		snap.setUserId(278L);
		snap.setReservedOrderId(5471741000080278L);
		snap.setParamsJson("{\"company_id\":38,\"user_id\":278}");
		snap.setOrderDataJson("{\"company_id\":38,\"user_id\":278,\"pay_type\":\"deposit\"}");
		when(normalOrdersMapper.selectOne(any(Wrapper.class))).thenReturn(null);
		when(orderResourceLineFactory.fromCreateParams(any())).thenReturn(java.util.List.of());

		gateway.persistReservedOrder(snap);

		ArgumentCaptor<NormalOrderCreateParams> captor = ArgumentCaptor.forClass(NormalOrderCreateParams.class);
		verify(orderCreatePersistencePort).persistOrder(captor.capture());
		assertThat(captor.getValue().getOrderData().get("order_id")).isEqualTo(5471741000080278L);
	}
}