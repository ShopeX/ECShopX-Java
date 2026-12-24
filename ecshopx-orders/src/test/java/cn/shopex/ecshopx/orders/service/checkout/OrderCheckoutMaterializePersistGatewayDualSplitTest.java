package cn.shopex.ecshopx.orders.service.checkout;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.OrderCreateEmployeePurchaseExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateGroupsExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateMemberTaskExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePersistencePort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePostCommitPort;
import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreatePrePersistEnrichmentService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderMarkdownApplyService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderPointDeductFormatter;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.orders.service.resource.OrderRulePoolSplitPersister;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutMaterializePersistGatewayDualSplitTest {

	@Mock private NormalOrderPointDeductFormatter normalOrderPointDeductFormatter;
	@Mock private NormalOrderMarkdownApplyService normalOrderMarkdownApplyService;
	@Mock private NormalOrderCreatePrePersistEnrichmentService normalOrderCreatePrePersistEnrichmentService;
	@Mock private OrderCreateMemberTaskExtendPort orderCreateMemberTaskExtendPort;
	@Mock private OrderCreatePersistencePort orderCreatePersistencePort;
	@Mock private OrderCreateGroupsExtendPort orderCreateGroupsExtendPort;
	@Mock private OrderCreateEmployeePurchaseExtendPort orderCreateEmployeePurchaseExtendPort;
	@Mock private OrderCreatePostCommitPort orderCreatePostCommitPort;
	@Mock private OrderRulePoolSplitPersister orderRulePoolSplitPersister;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;

	private OrderCheckoutMaterializePersistGateway gateway;

	@BeforeEach
	void setUp() {
		lenient().when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of());
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(38L)).thenReturn(true);
		OrderResourceLineFactory factory =
				new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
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
						factory,
						orderRulePoolSplitPersister,
						new ObjectMapper(),
						normalOrdersMapper);
	}

	@Test
	@SuppressWarnings("unchecked")
	void persistReservedOrderKeepsSnapshotDualSplit() {
		when(normalOrdersMapper.selectOne(any(Wrapper.class))).thenReturn(null);
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setCompanyId(38L);
		snap.setUserId(278L);
		snap.setReservedOrderId(100L);
		snap.setParamsJson("{\"company_id\":38,\"user_id\":278,\"distributor_id\":129}");
		snap.setOrderDataJson(
				"{\"company_id\":38,\"user_id\":278,\"receipt_type\":\"logistics\",\"order_class\":\"normal\","
						+ "\"distributor_id\":129,\"items\":[{\"item_id\":6773,\"num\":2,\"distributor_id\":129,"
						+ "\"supplier_id\":0,\"is_total_store\":true,\"order_item_type\":\"normal\","
						+ "\"store_pool_num\":1,\"store_pool_split_persisted\":true}]}");

		gateway.persistReservedOrder(snap);

		ArgumentCaptor<List<OrderResourceLine>> lines = ArgumentCaptor.forClass(List.class);
		verify(orderRulePoolSplitPersister).persist(eq(38L), eq(100L), lines.capture());
		OrderResourceLine dual = lines.getValue().get(0);
		assertThat(dual.getPoolType()).isEqualTo("DUAL");
		assertThat(dual.getStorePoolNum()).isEqualTo(1);
		assertThat(dual.isStorePoolSplitPersisted()).isTrue();
	}
}
