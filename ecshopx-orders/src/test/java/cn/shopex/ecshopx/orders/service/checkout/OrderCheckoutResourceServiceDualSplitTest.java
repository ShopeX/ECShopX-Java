package cn.shopex.ecshopx.orders.service.checkout;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutResourceServiceDualSplitTest {

	private static final ObjectMapper JSON = new ObjectMapper();

	@Mock private OrderStockResourcePort stockPort;
	@Mock private OrderCouponResourcePort couponPort;
	@Mock private OrderPointResourcePort pointPort;
	@Mock private OrderQuotaResourcePort quotaPort;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;
	@Mock private OrderCheckoutSnapshotService snapshotService;

	private OrderCheckoutResourceService service;

	@BeforeEach
	void setUp() {
		OrderResourceLineFactory factory =
				new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
		lenient().when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of());
		lenient()
				.when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(38L))
				.thenReturn(true);
		service =
				new OrderCheckoutResourceService(
						stockPort, couponPort, pointPort, quotaPort, factory, snapshotService, new ObjectMapper());
	}

	@Test
	void occupyWritesDualSplitBackToSnapshot() throws Exception {
		stubFreezeStorePart(1);
		OrderCheckoutSnapshot snap = dualSnapshot();

		service.occupy(snap);

		Map<String, Object> item = firstItem(snap.getOrderDataJson());
		assertThat(item.get("store_pool_num")).isEqualTo(1);
		assertThat(item.get("store_pool_split_persisted")).isEqualTo(true);
		verify(snapshotService).updateOrderDataJson(eq(11L), eq(snap.getOrderDataJson()));
	}

	@Test
	void occupyWritesZeroStoreSplitWhenWarehouseTakesAll() throws Exception {
		stubFreezeStorePart(0);
		OrderCheckoutSnapshot snap = dualSnapshot();

		service.occupy(snap);

		Map<String, Object> item = firstItem(snap.getOrderDataJson());
		assertThat(item.get("store_pool_num")).isEqualTo(0);
		assertThat(item.get("store_pool_split_persisted")).isEqualTo(true);
	}

	@Test
	void releaseUnconfirmedUsesPersistedDualSplitFromSnapshot() {
		OrderCheckoutSnapshot snap = dualSnapshot();
		snap.setOrderDataJson(
				"{\"company_id\":38,\"user_id\":278,\"receipt_type\":\"logistics\",\"order_class\":\"normal\","
						+ "\"distributor_id\":129,\"items\":[{\"item_id\":6773,\"num\":2,\"distributor_id\":129,"
						+ "\"supplier_id\":0,\"is_total_store\":true,\"order_item_type\":\"normal\","
						+ "\"store_pool_num\":1,\"store_pool_split_persisted\":true}]}");

		service.releaseUnconfirmed(snap);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<List<OrderResourceLine>> lines = ArgumentCaptor.forClass(List.class);
		verify(stockPort).releaseStock(eq(38L), eq(100L), lines.capture());
		OrderResourceLine dual = lines.getValue().get(0);
		assertThat(dual.getPoolType()).isEqualTo("DUAL");
		assertThat(dual.getStorePoolNum()).isEqualTo(1);
		assertThat(dual.isStorePoolSplitPersisted()).isTrue();
	}

	@Test
	void occupyThenReleaseUnconfirmedKeepsFreezeTimeSplit() {
		stubFreezeStorePart(1);
		OrderCheckoutSnapshot snap = dualSnapshot();

		service.occupy(snap);
		service.releaseUnconfirmed(snap);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<List<OrderResourceLine>> lines = ArgumentCaptor.forClass(List.class);
		verify(stockPort).releaseStock(eq(38L), eq(100L), lines.capture());
		OrderResourceLine dual = lines.getValue().get(0);
		assertThat(dual.getPoolType()).isEqualTo("DUAL");
		assertThat(dual.getStorePoolNum()).isEqualTo(1);
		assertThat(dual.isStorePoolSplitPersisted()).isTrue();
	}

	private void stubFreezeStorePart(int storePoolNum) {
		doAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							List<OrderResourceLine> lines = invocation.getArgument(2);
							for (OrderResourceLine line : lines) {
								line.setStorePoolNum(storePoolNum);
								line.setStorePoolSplitPersisted(true);
							}
							return null;
						})
				.when(stockPort)
				.freezeStock(eq(38L), eq(100L), anyList());
	}

	private static OrderCheckoutSnapshot dualSnapshot() {
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(11L);
		snap.setCompanyId(38L);
		snap.setUserId(278L);
		snap.setReservedOrderId(100L);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setParamsJson("{\"company_id\":38,\"user_id\":278,\"distributor_id\":129}");
		snap.setOrderDataJson(
				"{\"company_id\":38,\"user_id\":278,\"receipt_type\":\"logistics\",\"order_class\":\"normal\","
						+ "\"distributor_id\":129,\"items\":[{\"item_id\":6773,\"num\":2,\"distributor_id\":129,"
						+ "\"supplier_id\":0,\"is_total_store\":true,\"order_item_type\":\"normal\"}]}");
		return snap;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> firstItem(String orderDataJson) throws Exception {
		Map<String, Object> orderData =
				JSON.readValue(orderDataJson, new TypeReference<Map<String, Object>>() {});
		return ((List<Map<String, Object>>) orderData.get("items")).get(0);
	}
}
