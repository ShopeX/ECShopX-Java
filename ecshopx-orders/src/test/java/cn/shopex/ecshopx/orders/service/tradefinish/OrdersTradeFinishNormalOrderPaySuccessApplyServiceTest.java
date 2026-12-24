package cn.shopex.ecshopx.orders.service.tradefinish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeUpdateDispatchPublisher;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceServiceTestSupport;

@ExtendWith(MockitoExtension.class)
class OrdersTradeFinishNormalOrderPaySuccessApplyServiceTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(assistant, OrderAssociations.class);
		TableInfoHelper.initTableInfo(assistant, SupplierOrder.class);
	}

	@Mock
	private NormalOrdersMapper normalOrdersMapper;

	@Mock
	private NormalOrdersItemsMapper normalOrdersItemsMapper;

	@Mock
	private OrderAssociationsMapper orderAssociationsMapper;

	@Mock
	private OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;

	@Mock
	private OrderPresalePaymentStateService presalePaymentStateService;

	@Test
	void markPayedIfNeeded_employeePurchaseTradeSource_updatesNotpayToPayed() {
		NormalOrders existing = new NormalOrders();
		existing.setOrderStatus("NOTPAY");
		existing.setPayStatus("NOTPAY");
		when(normalOrdersMapper.selectOne(any())).thenReturn(existing);
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		when(supplierOrderMapper.update(any(), any())).thenReturn(1);

		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher =
				mock(ThirdPartyTradeUpdateDispatchPublisher.class);
		existing.setOrderClass("employee_purchase");
		existing.setUserId(42L);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						tradeUpdatePublisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("trade_state", "SUCCESS");
		payload.put("company_id", 1L);
		payload.put("order_id", 5331426000090002L);
		payload.put("trade_source_type", "normal_employee_purchase");
		payload.put("pay_type", "deposit");

		Optional<Map<String, Object>> out = service.markPayedIfNeeded(payload);

		assertTrue(out.isPresent());
		assertEquals(1L, out.get().get("company_id"));
		assertEquals(5331426000090002L, out.get().get("order_id"));
		verify(normalOrdersMapper).update(any(), any());
		verify(orderAssociationsMapper).update(any(), any());
		assertSupplierPaymentUpdate(supplierOrderMapper, "PAYED", "PAYED");
		verify(tradeUpdatePublisher)
				.publish(
						argThat(
								m ->
										m != null
												&& Long.valueOf(1L).equals(m.get("company_id"))
												&& Long.valueOf(5331426000090002L).equals(m.get("order_id"))
												&& Long.valueOf(42L).equals(m.get("user_id"))
												&& "employee_purchase".equals(m.get("order_class"))));
	}

	@Test
	void markPayedIfNeeded_partPaymentOrderStatus_advancesToPayed() {
		NormalOrders existing = new NormalOrders();
		existing.setOrderStatus("PART_PAYMENT");
		existing.setPayStatus("NOTPAY");
		existing.setOrderClass("normal");
		existing.setUserId(9L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(existing);
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		when(supplierOrderMapper.update(any(), any())).thenReturn(1);
		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher =
				mock(ThirdPartyTradeUpdateDispatchPublisher.class);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						tradeUpdatePublisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		Map<String, Object> payload = successPayload(1L, 600L, "normal_normal");

		Optional<Map<String, Object>> out = service.markPayedIfNeeded(payload);

		assertTrue(out.isPresent());
		assertEquals(1L, out.get().get("company_id"));
		assertEquals(600L, out.get().get("order_id"));
		verify(normalOrdersMapper).update(any(), any());
		verify(orderAssociationsMapper).update(any(), any());
		assertSupplierPaymentUpdate(supplierOrderMapper, "PAYED", "PAYED");
	}

	@Test
	void markPayedIfNeeded_alreadyPayedOrderStatus_returnsEmpty() {
		NormalOrders existing = new NormalOrders();
		existing.setOrderStatus("PAYED");
		existing.setPayStatus("PAYED");
		when(normalOrdersMapper.selectOne(any())).thenReturn(existing);
		when(normalOrdersMapper.update(any(), any())).thenReturn(0);
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher =
				mock(ThirdPartyTradeUpdateDispatchPublisher.class);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						tradeUpdatePublisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		assertTrue(service.markPayedIfNeeded(successPayload(1L, 700L, "normal_normal")).isEmpty());
		verify(normalOrdersMapper).update(any(), any());
		verify(orderAssociationsMapper, never()).update(any(), any());
		verify(supplierOrderMapper, never()).update(any(), any());
		verify(tradeUpdatePublisher, never()).publish(any());
	}

	@Test
	void markPayedIfNeeded_readsCommittedCheckoutOrderAfterMaterialize() throws Exception {
		Transactional tx =
				OrdersTradeFinishNormalOrderPaySuccessApplyService.class
						.getMethod("markPayedIfNeeded", Map.class)
						.getAnnotation(Transactional.class);
		assertEquals(Isolation.READ_COMMITTED, tx.isolation());
	}

	@Test
	void markPayedIfNeeded_checkoutOrderPayTradeSource_updatesExistingNormalOrder() {
		NormalOrders existing = new NormalOrders();
		existing.setOrderStatus("NOTPAY");
		existing.setPayStatus("NOTPAY");
		existing.setOrderType("normal");
		existing.setOrderClass("normal");
		when(normalOrdersMapper.selectOne(any())).thenReturn(existing);
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		when(supplierOrderMapper.update(any(), any())).thenReturn(1);
		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher =
				mock(ThirdPartyTradeUpdateDispatchPublisher.class);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						tradeUpdatePublisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("trade_state", "SUCCESS");
		payload.put("company_id", 1L);
		payload.put("order_id", 5471741000080278L);
		payload.put("trade_source_type", "order_pay");
		payload.put("snapshot_id", 5471741000010278L);
		payload.put("pay_type", "deposit");

		Optional<Map<String, Object>> out = service.markPayedIfNeeded(payload);

		assertTrue(out.isPresent());
		verify(normalOrdersMapper).update(any(), any());
	}

	@Test
	void markPayedIfNeeded_unknownTradeSource_skipsUpdate() {
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher =
				mock(ThirdPartyTradeUpdateDispatchPublisher.class);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						tradeUpdatePublisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("trade_state", "SUCCESS");
		payload.put("company_id", 1L);
		payload.put("order_id", 100L);
		payload.put("trade_source_type", "membercard");

		assertTrue(service.markPayedIfNeeded(payload).isEmpty());
		verify(normalOrdersMapper, never()).update(any(), any());
		verify(tradeUpdatePublisher, never()).publish(any());
	}

	@Test
	void markPayedIfNeeded_presaleTailAdvancePay_completesTailAndAdvancesAssociation() {
		NormalOrders before = new NormalOrders();
		before.setIsPresale(true);
		before.setPayStatus("ADVANCE_PAY");
		before.setOrderStatus("NOTPAY");
		before.setPresaleSnapshot("{\"presale_type\":\"deposit\"}");
		before.setOrderClass("normal");
		NormalOrders after = new NormalOrders();
		after.setIsPresale(true);
		after.setPayStatus("PAYED");
		after.setOrderStatus("PAYED");
		after.setOrderClass("normal");
		when(normalOrdersMapper.selectOne(any())).thenReturn(before, after);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		when(supplierOrderMapper.update(any(), any())).thenReturn(1);
		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher =
				mock(ThirdPartyTradeUpdateDispatchPublisher.class);

		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						tradeUpdatePublisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("trade_state", "SUCCESS");
		payload.put("company_id", 1L);
		payload.put("order_id", 5457692000063850L);
		payload.put("trade_source_type", "normal_normal");
		payload.put("trade_id", "97855457710000083850");
		payload.put("pay_fee", 120);

		when(presalePaymentStateService.cashPayableOf(eq(1L), eq(5457692000063850L), eq("deposit")))
				.thenReturn(50);
		when(presalePaymentStateService.cashPayableOf(eq(1L), eq(5457692000063850L), eq("tail")))
				.thenReturn(120);

		assertTrue(service.markPayedIfNeeded(payload).isPresent());
		verify(presalePaymentStateService)
				.completeTailAfterChannelSuccess(eq(1L), eq(5457692000063850L), eq("97855457710000083850"));
		verify(presalePaymentStateService)
				.syncOrderPayedIfTailAlreadyPaid(eq(1L), eq(5457692000063850L));
		verify(orderAssociationsMapper).update(any(), any());
		assertSupplierPaymentUpdate(supplierOrderMapper, "PAYED", "PAYED");
	}

	@Test
	void markPayedIfNeeded_presaleAdvancePayWithDepositPayFeeSkipsTailCompletion() {
		NormalOrders existing = new NormalOrders();
		existing.setIsPresale(true);
		existing.setPayStatus("ADVANCE_PAY");
		existing.setOrderStatus("NOTPAY");
		existing.setPresaleSnapshot("{\"presale_type\":\"deposit\"}");
		when(normalOrdersMapper.selectOne(any())).thenReturn(existing);
		when(presalePaymentStateService.cashPayableOf(eq(1L), eq(5458545000083850L), eq("deposit")))
				.thenReturn(1);
		when(presalePaymentStateService.cashPayableOf(eq(1L), eq(5458545000083850L), eq("tail")))
				.thenReturn(349);

		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						mock(SupplierOrderMapper.class),
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						mock(ThirdPartyTradeUpdateDispatchPublisher.class),
					mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("trade_state", "SUCCESS");
		payload.put("company_id", 1L);
		payload.put("order_id", 5458545000083850L);
		payload.put("trade_source_type", "normal_normal");
		payload.put("pay_fee", 1);

		assertTrue(service.markPayedIfNeeded(payload).isEmpty());
		verify(presalePaymentStateService, never()).completeTailAfterChannelSuccess(anyLong(), anyLong(), any());
		verify(presalePaymentStateService, never()).completeDeposit(anyLong(), anyLong(), any());
	}

	@Test
	void markPayedIfNeeded_equalDepositAndTailCash_tailTradeCompletesOnAdvancePay() {
		NormalOrders before = new NormalOrders();
		before.setIsPresale(true);
		before.setPayStatus("ADVANCE_PAY");
		before.setOrderStatus("NOTPAY");
		before.setPresaleSnapshot("{\"presale_type\":\"deposit\"}");
		NormalOrders after = new NormalOrders();
		after.setIsPresale(true);
		after.setPayStatus("PAYED");
		after.setOrderStatus("PAYED");
		when(normalOrdersMapper.selectOne(any())).thenReturn(before, after);
		when(presalePaymentStateService.cashPayableOf(eq(1L), eq(9001L), eq("deposit")))
				.thenReturn(5000);
		when(presalePaymentStateService.cashPayableOf(eq(1L), eq(9001L), eq("tail")))
				.thenReturn(5000);
		when(presalePaymentStateService.depositChannelTradeId(eq(1L), eq(9001L)))
				.thenReturn("trade-deposit");

		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						mock(SupplierOrderMapper.class),
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						mock(ThirdPartyTradeUpdateDispatchPublisher.class),
					mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("trade_state", "SUCCESS");
		payload.put("company_id", 1L);
		payload.put("order_id", 9001L);
		payload.put("trade_source_type", "normal_normal");
		payload.put("trade_id", "trade-tail");
		payload.put("pay_fee", 5000);

		assertTrue(service.markPayedIfNeeded(payload).isPresent());
		verify(presalePaymentStateService)
				.completeTailAfterChannelSuccess(eq(1L), eq(9001L), eq("trade-tail"));
	}

	@Test
	void markPayedIfNeeded_equalCash_depositTradeReplaySkipsTail() {
		NormalOrders existing = new NormalOrders();
		existing.setIsPresale(true);
		existing.setPayStatus("ADVANCE_PAY");
		existing.setPresaleSnapshot("{\"presale_type\":\"deposit\"}");
		when(normalOrdersMapper.selectOne(any())).thenReturn(existing);
		when(presalePaymentStateService.cashPayableOf(eq(1L), eq(9002L), eq("deposit")))
				.thenReturn(5000);
		when(presalePaymentStateService.cashPayableOf(eq(1L), eq(9002L), eq("tail")))
				.thenReturn(5000);
		when(presalePaymentStateService.depositChannelTradeId(eq(1L), eq(9002L)))
				.thenReturn("trade-deposit");

		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						mock(SupplierOrderMapper.class),
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						mock(ThirdPartyTradeUpdateDispatchPublisher.class),
					mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("trade_state", "SUCCESS");
		payload.put("company_id", 1L);
		payload.put("order_id", 9002L);
		payload.put("trade_source_type", "normal_normal");
		payload.put("trade_id", "trade-deposit");
		payload.put("pay_fee", 5000);

		assertTrue(service.markPayedIfNeeded(payload).isEmpty());
		verify(presalePaymentStateService, never()).completeTailAfterChannelSuccess(anyLong(), anyLong(), any());
	}

	@Test
	void markPayedIfNeeded_presaleDepositTrade_completesDepositWithoutMarkingOrderPayed() {
		NormalOrders existing = new NormalOrders();
		existing.setIsPresale(true);
		existing.setPayStatus("NOTPAY");
		existing.setOrderStatus("NOTPAY");
		existing.setPresaleSnapshot("{\"presale_type\":\"deposit\"}");
		when(normalOrdersMapper.selectOne(any())).thenReturn(existing, existing);

		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher =
				mock(ThirdPartyTradeUpdateDispatchPublisher.class);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						tradeUpdatePublisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("trade_state", "SUCCESS");
		payload.put("company_id", 1L);
		payload.put("order_id", 5435620000250002L);
		payload.put("trade_source_type", "normal_normal");

		assertTrue(service.markPayedIfNeeded(payload).isEmpty());
		verify(presalePaymentStateService).completeDeposit(eq(1L), eq(5435620000250002L), any());
		verify(presalePaymentStateService, never()).completeTailAfterChannelSuccess(anyLong(), anyLong(), any());
		verify(normalOrdersMapper, never()).update(any(), any());
		verifyNoInteractions(orderAssociationsMapper, supplierOrderMapper, tradeUpdatePublisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
	}

	@Test
	void markPayedIfNeeded_presaleDepositCompleted_syncsActiveSupplierPaymentStage() {
		NormalOrders before = new NormalOrders();
		before.setIsPresale(true);
		before.setOrderStatus("NOTPAY");
		before.setPayStatus("NOTPAY");
		NormalOrders after = new NormalOrders();
		after.setOrderStatus("NOTPAY");
		after.setPayStatus("ADVANCE_PAY");
		when(normalOrdersMapper.selectOne(any())).thenReturn(before, after);
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		ThirdPartyTradeUpdateDispatchPublisher publisher = mock(ThirdPartyTradeUpdateDispatchPublisher.class);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						publisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());
		Map<String, Object> payload = successPayload(1L, 9010L, "normal_normal");
		payload.put("trade_id", "trade-deposit");

		assertTrue(service.markPayedIfNeeded(payload).isEmpty());

		verify(presalePaymentStateService).completeDeposit(1L, 9010L, "trade-deposit");
		verify(presalePaymentStateService, never()).completeTailAfterChannelSuccess(anyLong(), anyLong(), any());
		verify(normalOrdersMapper, never()).update(any(), any());
		verifyNoInteractions(orderAssociationsMapper, normalOrdersItemsMapper, publisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		LambdaUpdateWrapper<SupplierOrder> update =
				assertSupplierPaymentUpdate(supplierOrderMapper, "ADVANCE_PAY", null);
		assertThat(update.getSqlSegment()).contains("order_status =", "pay_status IN");
		assertThat(update.getParamNameValuePairs().values())
				.containsExactlyInAnyOrder("ADVANCE_PAY", supplierUpdateTime(update), 1L, 9010L,
						"NOTPAY", "NOTPAY", "ADVANCE_PAY", "TAIL_PAY");
	}

	@Test
	void markPayedIfNeeded_presaleFullCompleted_syncsSupplierPayedWithTimestamp() {
		NormalOrders before = new NormalOrders();
		before.setIsPresale(true);
		before.setPayStatus("NOTPAY");
		before.setOrderStatus("NOTPAY");
		before.setPresaleSnapshot("{\"presale_type\":\"full\"}");
		NormalOrders after = new NormalOrders();
		after.setPayStatus("PAYED");
		after.setOrderStatus("PAYED");
		when(normalOrdersMapper.selectOne(any())).thenReturn(before, after);
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						mock(ThirdPartyTradeUpdateDispatchPublisher.class),
					mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());
		Map<String, Object> payload = successPayload(1L, 9011L, "normal_normal");
		payload.put("trade_id", "trade-full");

		assertTrue(service.markPayedIfNeeded(payload).isPresent());

		verify(presalePaymentStateService).completeFull(1L, 9011L, "trade-full");
		verify(presalePaymentStateService, never()).completeDeposit(anyLong(), anyLong(), any());
		assertSupplierPaymentUpdate(supplierOrderMapper, "PAYED", "PAYED");
		verify(orderAssociationsMapper).update(any(), any());
	}

	/**
	 * Fallback: synchronizations active but no actual TX — publish TradeUpdate immediately.
	 */
	@Test
	void markPayedIfNeeded_syncActiveWithoutActualTx_publishesTradeUpdateImmediately() {
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				newServiceForPayedUpdate(tradeUpdateFixture(38L, 5437476000090278L, "normal", 278L));
		Map<String, Object> payload = successPayload(38L, 5437476000090278L, "normal_normal");
		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher = lastTradeUpdatePublisher;

		TransactionSynchronizationManager.initSynchronization();
		try {
			assertTrue(TransactionSynchronizationManager.isSynchronizationActive());
			assertTrue(service.markPayedIfNeeded(payload).isPresent());
			verify(tradeUpdatePublisher)
					.publish(
							argThat(
									m ->
											m != null
													&& Long.valueOf(38L).equals(m.get("company_id"))
													&& Long.valueOf(5437476000090278L).equals(m.get("order_id"))
													&& "normal".equals(m.get("order_class"))));
		} finally {
			TransactionSynchronizationManager.clearSynchronization();
		}
	}

	/**
	 * Happy path for {@code REQUIRES_NEW}: real TX still open → defer to afterCommit, then publish.
	 */
	@Test
	void markPayedIfNeeded_actualTxActive_publishesTradeUpdateOnAfterCommit() {
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				newServiceForPayedUpdate(tradeUpdateFixture(38L, 5437544000200278L, "normal", 278L));
		Map<String, Object> payload = successPayload(38L, 5437544000200278L, "normal_normal");
		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher = lastTradeUpdatePublisher;

		TransactionSynchronizationManager.initSynchronization();
		TransactionSynchronizationManager.setActualTransactionActive(true);
		try {
			assertTrue(service.markPayedIfNeeded(payload).isPresent());
			verify(tradeUpdatePublisher, never()).publish(any());

			List<TransactionSynchronization> synchs =
					new ArrayList<>(TransactionSynchronizationManager.getSynchronizations());
			assertTrue(synchs.size() >= 1);
			for (TransactionSynchronization sync : synchs) {
				sync.afterCommit();
			}
			verify(tradeUpdatePublisher)
					.publish(
							argThat(
									m ->
											m != null
													&& Long.valueOf(38L).equals(m.get("company_id"))
													&& Long.valueOf(5437544000200278L).equals(m.get("order_id"))
													&& "normal".equals(m.get("order_class"))));
		} finally {
			TransactionSynchronizationManager.clear();
		}
	}

	/**
	 * Documents the pre-{@code REQUIRES_NEW} failure: registering afterCommit while already inside an
	 * outer afterCommit snapshot never runs. Production relies on REQUIRES_NEW so markPayed runs in a
	 * fresh TX whose afterCommit is invoked by Spring after that TX commits.
	 */
	@Test
	void markPayedIfNeeded_nestedInsideAfterCommitSnapshot_missesUntilNewSyncFired() {
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				newServiceForPayedUpdate(tradeUpdateFixture(38L, 5437544000200278L, "normal", 278L));
		Map<String, Object> payload = successPayload(38L, 5437544000200278L, "normal_normal");
		ThirdPartyTradeUpdateDispatchPublisher tradeUpdatePublisher = lastTradeUpdatePublisher;

		TransactionSynchronizationManager.initSynchronization();
		TransactionSynchronizationManager.setActualTransactionActive(true);
		AtomicBoolean outerRan = new AtomicBoolean(false);
		TransactionSynchronizationManager.registerSynchronization(
				new TransactionSynchronization() {
					@Override
					public void afterCommit() {
						outerRan.set(true);
						assertTrue(service.markPayedIfNeeded(payload).isPresent());
					}
				});
		try {
			List<TransactionSynchronization> snapshot =
					List.copyOf(TransactionSynchronizationManager.getSynchronizations());
			Set<TransactionSynchronization> snapshotSet = new HashSet<>(snapshot);
			for (TransactionSynchronization sync : snapshot) {
				sync.afterCommit();
			}
			assertTrue(outerRan.get());
			// Spring-style snapshot miss: nested registration did not run.
			verify(tradeUpdatePublisher, never()).publish(any());

			for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
				if (!snapshotSet.contains(sync)) {
					sync.afterCommit();
				}
			}
			verify(tradeUpdatePublisher)
					.publish(
							argThat(
									m ->
											m != null
													&& Long.valueOf(38L).equals(m.get("company_id"))
													&& Long.valueOf(5437544000200278L).equals(m.get("order_id"))));
		} finally {
			TransactionSynchronizationManager.clear();
		}
	}

	@ParameterizedTest
	@CsvSource({"120, trade-tail, true", "119, trade-tail, false", "120, trade-deposit, false"})
	void markedTailUsesNodeAmountAndRejectsDepositTradeId(int fee, String tradeId, boolean accepted) {
		NormalOrders before = new NormalOrders();
		before.setIsPresale(true);
		before.setOrderStatus("NOTPAY");
		before.setPayStatus("ADVANCE_PAY");
		NormalOrders after = new NormalOrders();
		after.setPayStatus("PAYED");
		when(normalOrdersMapper.selectOne(any())).thenReturn(before, after);
		when(presalePaymentStateService.cashPayableOf(1L, 9012L, "tail")).thenReturn(120);
		if (fee == 120) {
			when(presalePaymentStateService.depositChannelTradeId(1L, 9012L)).thenReturn("trade-deposit");
		}
		var service = new OrdersTradeFinishNormalOrderPaySuccessApplyService(normalOrdersMapper,
				normalOrdersItemsMapper, orderAssociationsMapper, mock(SupplierOrderMapper.class),
				orderValiditySettingRedisReadService, presalePaymentStateService,
				mock(ThirdPartyTradeUpdateDispatchPublisher.class),
					mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());
		Map<String, Object> payload = successPayload(1L, 9012L, "normal_normal");
		payload.put("presale_node_type", "tail");
		payload.put("trade_id", tradeId);
		payload.put("pay_fee", 300);
		payload.put("cur_pay_fee", fee);

		assertEquals(accepted, service.markPayedIfNeeded(payload).isPresent());
		verify(presalePaymentStateService, never()).cashPayableOf(1L, 9012L, "deposit");
		if (accepted) {
			verify(presalePaymentStateService).completeTailAfterChannelSuccess(1L, 9012L, tradeId);
		} else {
			verify(presalePaymentStateService, never()).completeTailAfterChannelSuccess(anyLong(), anyLong(), any());
		}
	}

	@ParameterizedTest
	@CsvSource({
		"TAIL_PAY, 50, 120, 120, trade-deposit, false",
		"TAIL_PAY, 120, 120, 120, trade-deposit, false",
		"TAIL_PAY, 50, 120, 50, trade-tail, false",
		"TAIL_PAY, 50, 120, 120, trade-tail, true",
		"TAIL_PAY, 120, 120, 120, trade-tail, true",
		"TAIL_PAY, 50, 120, 120, ' ', false",
		"ADVANCE_PAY, 50, 120, 120, trade-deposit, false",
		"ADVANCE_PAY, 50, 120, 120, ' ', false",
		"ADVANCE_PAY, 50, 120, 120, trade-tail, true"
	})
	void markPayedIfNeeded_tailTradeValidatesCashAndChannelIdentity(
			String payStatus, int depositCash, int tailCash, int payFee, String tradeId, boolean accepted) {
		NormalOrders before = new NormalOrders();
		before.setIsPresale(true);
		before.setOrderStatus("NOTPAY");
		before.setPayStatus(payStatus);
		NormalOrders after = new NormalOrders();
		after.setPayStatus("PAYED");
		after.setOrderStatus("PAYED");
		when(normalOrdersMapper.selectOne(any())).thenReturn(before, after);
		when(presalePaymentStateService.cashPayableOf(1L, 9012L, "deposit")).thenReturn(depositCash);
		when(presalePaymentStateService.cashPayableOf(1L, 9012L, "tail")).thenReturn(tailCash);
		if (payFee == tailCash && !tradeId.isBlank()) {
			when(presalePaymentStateService.depositChannelTradeId(1L, 9012L)).thenReturn("trade-deposit");
		}
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						mock(ThirdPartyTradeUpdateDispatchPublisher.class),
					mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
					mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());
		Map<String, Object> payload = successPayload(1L, 9012L, "normal_normal");
		payload.put("pay_fee", payFee);
		payload.put("trade_id", tradeId);

		assertEquals(accepted, service.markPayedIfNeeded(payload).isPresent());

		if (accepted) {
			verify(presalePaymentStateService).completeTailAfterChannelSuccess(1L, 9012L, tradeId);
			assertSupplierPaymentUpdate(supplierOrderMapper, "PAYED", "PAYED");
		} else {
			verify(presalePaymentStateService, never()).completeTailAfterChannelSuccess(anyLong(), anyLong(), any());
			verifyNoInteractions(supplierOrderMapper, orderAssociationsMapper);
		}
	}

	private static LambdaUpdateWrapper<SupplierOrder> assertSupplierPaymentUpdate(
			SupplierOrderMapper mapper, String payStatus, String orderStatus) {
		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<SupplierOrder>> captor =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(mapper).update(any(), captor.capture());
		LambdaUpdateWrapper<SupplierOrder> update = captor.getValue();
		String assignments = update.getSqlSet();
		for (Map.Entry<String, Object> parameter : update.getParamNameValuePairs().entrySet()) {
			assignments = assignments.replace(
					"#{ew.paramNameValuePairs." + parameter.getKey() + "}", String.valueOf(parameter.getValue()));
		}
		assertThat(assignments).contains("pay_status=" + payStatus, "update_time=");
		if (orderStatus == null) {
			assertThat(assignments).doesNotContain("order_status=");
		} else {
			assertThat(assignments).contains("order_status=" + orderStatus);
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		assertThat(supplierUpdateTime(update)).isBetween(now - 10, now);
		assertThat(update.getSqlSegment()).contains("company_id =", "order_id =", "order_status");
		return update;
	}

	private static int supplierUpdateTime(LambdaUpdateWrapper<SupplierOrder> update) {
		String timestampParameter = update.getSqlSet().split("update_time=", 2)[1]
				.split("[},]", 2)[0].replace("#{ew.paramNameValuePairs.", "");
		return (Integer) update.getParamNameValuePairs().get(timestampParameter);
	}

	private ThirdPartyTradeUpdateDispatchPublisher lastTradeUpdatePublisher;

	private record OrderFixture(long companyId, long orderId, String orderClass, long userId) {}

	private static OrderFixture tradeUpdateFixture(
			long companyId, long orderId, String orderClass, long userId) {
		return new OrderFixture(companyId, orderId, orderClass, userId);
	}

	private static Map<String, Object> successPayload(long companyId, long orderId, String tradeSource) {
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("trade_state", "SUCCESS");
		payload.put("company_id", companyId);
		payload.put("order_id", orderId);
		payload.put("trade_source_type", tradeSource);
		return payload;
	}

	private OrdersTradeFinishNormalOrderPaySuccessApplyService newServiceForPayedUpdate(
			OrderFixture fixture) {
		NormalOrders existing = new NormalOrders();
		existing.setOrderStatus("NOTPAY");
		existing.setPayStatus("NOTPAY");
		existing.setOrderClass(fixture.orderClass());
		existing.setUserId(fixture.userId());
		when(normalOrdersMapper.selectOne(any())).thenReturn(existing);
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		when(supplierOrderMapper.update(any(), any())).thenReturn(1);
		lastTradeUpdatePublisher = mock(ThirdPartyTradeUpdateDispatchPublisher.class);
		OrdersTradeFinishNormalOrderPaySuccessApplyService service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						lastTradeUpdatePublisher,
						mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
						mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());
		return service;
	}
}
