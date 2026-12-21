package cn.shopex.ecshopx.orders.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.ConsumptionOrderJobDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.FinishOrderJobDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.JushuitanTradeCancelDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.NormalOrderCancelDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeUpdateDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.TradeRefundDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WdtErpTradeCancelDispatchPublisher;
import cn.shopex.ecshopx.common.port.localdelivery.DadaLocalDeliveryFormalCancelOrderPort;
import cn.shopex.ecshopx.common.port.order.OrderCancelMarketingJoinCountPort;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.common.port.order.OrderSuccessTradeReadPort;
import cn.shopex.ecshopx.companys.service.setting.TradeCancelSettingRedisService;
import cn.shopex.ecshopx.orders.domain.CancelOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.CancelOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersRelDadaMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderFullCancelService;
import cn.shopex.ecshopx.orders.service.admin.NormalOrderCancelDiscountRestoreService;
import cn.shopex.ecshopx.orders.service.admin.NormalOrderFullCancelItemStoreRestoreService;
import cn.shopex.ecshopx.orders.service.admin.NormalOrderStatusUpdateService;
import cn.shopex.ecshopx.orders.service.admin.PlatformSelfSubCancelSupport;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceCancelOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleTailTimeoutService;
import cn.shopex.ecshopx.orders.service.offline.OfflinePaymentMarkCanceledOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleCancelRefundService;
import cn.shopex.ecshopx.orders.service.presale.OrdersPresaleRefundExecutor;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelUnpaidSideEffectService;
import cn.shopex.ecshopx.point.service.PointMemberCancelOrderReturnPointsService;
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

class OrderCancelUnpaidRedisSideEffectTest {

	private RecordingTxManager txManager;
	private OrderCancelMarketingJoinCountPort joinCountPort;
	private PointMemberMinusOrderUppointsService uppointsService;
	private OrderProcessLogPublishPort processLogPublishPort;
	private OrderCancelResourceReleaseService releaseService;
	private NormalOrdersMapper ordersMapper;
	private OrderAssociationsMapper associationsMapper;
	private OrderPromotionsMapper promotionsMapper;
	private SupplierOrderMapper supplierOrderMapper;
	private NormalOrdersItemsMapper itemsMapper;
	private OrderCancelUnpaidSideEffectService sideEffectService;
	private StringRedisTemplate redisTemplate;
	private ValueOperations<String, String> valueOps;
	private final Map<String, String> redisStore = new java.util.concurrent.ConcurrentHashMap<>();

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, OrderAssociations.class);
		TableInfoHelper.initTableInfo(assistant, OrderPromotions.class);
		TableInfoHelper.initTableInfo(assistant, SupplierOrder.class);
		TableInfoHelper.initTableInfo(assistant, CancelOrders.class);
		TableInfoHelper.initTableInfo(assistant, OrderPresalePaymentNode.class);
		TableInfoHelper.initTableInfo(
				assistant, cn.shopex.ecshopx.orders.domain.NormalOrdersItems.class);
	}

	@BeforeEach
	void setUp() {
		txManager = new RecordingTxManager();
		joinCountPort = mock(OrderCancelMarketingJoinCountPort.class);
		uppointsService = mock(PointMemberMinusOrderUppointsService.class);
		processLogPublishPort = mock(OrderProcessLogPublishPort.class);
		releaseService = mock(OrderCancelResourceReleaseService.class);
		ordersMapper = mock(NormalOrdersMapper.class);
		associationsMapper = mock(OrderAssociationsMapper.class);
		promotionsMapper = mock(OrderPromotionsMapper.class);
		supplierOrderMapper = mock(SupplierOrderMapper.class);
		itemsMapper = mock(NormalOrdersItemsMapper.class);
		when(ordersMapper.update(any(), any())).thenReturn(1);
		when(associationsMapper.update(any(), any())).thenReturn(1);
		when(supplierOrderMapper.selectCount(any())).thenReturn(0L);
		when(itemsMapper.selectList(any())).thenReturn(List.of());
		redisStore.clear();
		redisTemplate = mock(StringRedisTemplate.class);
		valueOps = mock(ValueOperations.class);
		when(redisTemplate.opsForValue()).thenReturn(valueOps);
		when(valueOps.setIfAbsent(any(), any()))
				.thenAnswer(
						inv -> redisStore.putIfAbsent(inv.getArgument(0), inv.getArgument(1)) == null);
		when(valueOps.get(any())).thenAnswer(inv -> redisStore.get(inv.getArgument(0)));
		org.mockito.Mockito.doAnswer(
						inv -> {
							redisStore.put(inv.getArgument(0), inv.getArgument(1));
							return null;
						})
				.when(valueOps)
				.set(any(), any());
		when(redisTemplate.hasKey(any())).thenAnswer(inv -> redisStore.containsKey(inv.getArgument(0)));
		when(redisTemplate.delete(org.mockito.ArgumentMatchers.<String>any()))
				.thenAnswer(inv -> redisStore.remove(inv.getArgument(0)) != null);
		sideEffectService =
				new OrderCancelUnpaidSideEffectService(
						joinCountPort, uppointsService, promotionsMapper, ordersMapper);
		sideEffectService.setCompanysRedisTemplate(redisTemplate);
	}

	@Test
	void cronUnpaidLaterTransactionFailureDoesNotDecrementJoinCountOrUppoints() {
		NormalOrderCronService cron = cronService();
		NormalOrders order = unpaidOrder(100L, 50);
		stubCronUnpaid(order, marketingPromo(100L, 10L, 999L));
		doThrow(new RuntimeException("process log failed")).when(processLogPublishPort).publish(any());

		assertThrows(RuntimeException.class, cron::scheduleCancelOrders);

		verify(joinCountPort, never()).lessJoinCount(anyLong(), anyLong(), anyLong());
		verify(uppointsService, never()).minusOrderUppoints(any());
	}

	@Test
	void cronUnpaidSuccessAppliesJoinCountAndUppointsAfterCommit() {
		NormalOrderCronService cron = cronService();
		NormalOrders order = unpaidOrder(100L, 50);
		stubCronUnpaid(order, marketingPromo(100L, 10L, 999L));

		cron.scheduleCancelOrders();

		verify(joinCountPort).lessJoinCount(1L, 10L, 999L);
		verify(uppointsService).minusOrderUppoints(any());
	}

	@Test
	void offlineUnpaidLaterTransactionFailureDoesNotDecrementJoinCountOrUppoints() {
		NormalOrderCronService cron = cronService();
		NormalOrders order = unpaidOrder(100L, 50);
		order.setPayType("offline_pay");
		when(ordersMapper.countOfflinePayCancelable(anyLong())).thenReturn(1L);
		when(ordersMapper.selectOfflinePayCancelable(anyLong(), eq(20))).thenReturn(List.of(order));
		when(ordersMapper.selectCount(any())).thenReturn(0L);
		when(promotionsMapper.selectList(any())).thenReturn(List.of(marketingPromo(100L, 10L, 999L)));
		doThrow(new RuntimeException("process log failed")).when(processLogPublishPort).publish(any());

		assertThrows(RuntimeException.class, cron::scheduleOfflinePayCancelOrders);

		verify(joinCountPort, never()).lessJoinCount(anyLong(), anyLong(), anyLong());
		verify(uppointsService, never()).minusOrderUppoints(any());
	}

	@Test
	void groupsUnpaidLaterTransactionFailureDoesNotDecrementUppoints() {
		GroupsOrderService groups = groupsService();
		NormalOrders order = unpaidOrder(100L, 50);
		order.setOrderClass("groups");
		when(ordersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(ordersMapper.selectList(any())).thenReturn(List.of(order));
		doThrow(new RuntimeException("process log failed")).when(processLogPublishPort).publish(any());

		assertThrows(RuntimeException.class, groups::scheduleCancelOrders);

		verify(uppointsService, never()).minusOrderUppoints(any());
	}

	@Test
	void groupsUnpaidSuccessAppliesUppointsAfterCommit() {
		GroupsOrderService groups = groupsService();
		NormalOrders order = unpaidOrder(100L, 50);
		order.setOrderClass("groups");
		when(ordersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(ordersMapper.selectList(any())).thenReturn(List.of(order));

		groups.scheduleCancelOrders();

		verify(uppointsService).minusOrderUppoints(any());
	}

	@Test
	void seckillUnpaidLaterTransactionFailureDoesNotDecrementUppoints() {
		SeckillNormalOrderService seckill = seckillService();
		NormalOrders order = unpaidOrder(100L, 50);
		order.setOrderClass("seckill");
		order.setOrderType("normal");
		when(ordersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(ordersMapper.selectList(any())).thenReturn(List.of(order));
		doThrow(new RuntimeException("process log failed")).when(processLogPublishPort).publish(any());

		assertThrows(RuntimeException.class, seckill::scheduleCancelOrders);

		verify(uppointsService, never()).minusOrderUppoints(any());
	}

	@Test
	void seckillUnpaidSuccessAppliesUppointsAfterCommit() {
		SeckillNormalOrderService seckill = seckillService();
		NormalOrders order = unpaidOrder(100L, 50);
		order.setOrderClass("seckill");
		order.setOrderType("normal");
		when(ordersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(ordersMapper.selectList(any())).thenReturn(List.of(order));

		seckill.scheduleCancelOrders();

		verify(uppointsService).minusOrderUppoints(any());
	}

	@Test
	void presaleTimeoutSuccessAppliesJoinCountAfterCommit() {
		NormalOrderCronService cron = cronService();
		NormalOrders order = unpaidOrder(100L, 0);
		order.setIsPresale(true);
		order.setPayStatus("ADVANCE_PAY");
		order.setPresaleSnapshot(
				"{\"presale_type\":\"deposit\",\"deposit_refundable\":false,\"tail_start\":1,\"tail_end\":2}");
		when(promotionsMapper.selectList(any())).thenReturn(List.of(marketingPromo(100L, 10L, 999L)));
		OrderPresalePaymentNodeMapper nodeMapper = mock(OrderPresalePaymentNodeMapper.class);
		when(nodeMapper.selectOne(any()))
				.thenReturn(presaleNode("deposit", "PAYED"), presaleNode("tail", "NOTPAY"));
		when(nodeMapper.update(any(), any())).thenReturn(1);
		OrderPresaleTailTimeoutService timeout =
				new OrderPresaleTailTimeoutService(
						nodeMapper,
						ordersMapper,
						new ObjectMapper(),
						mock(OrdersPresaleRefundExecutor.class),
						associationsMapper,
						mock(cn.shopex.ecshopx.common.port.order.OrderPresaleStockReleasePort.class),
						mock(CancelOrdersMapper.class),
						processLogPublishPort,
						cron,
						mock(ObjectProvider.class));
		TransactionTemplate tx = new TransactionTemplate(txManager);

		tx.executeWithoutResult(status -> timeout.handleTimeout(order, 10));

		verify(joinCountPort).lessJoinCount(1L, 10L, 999L);
		verify(uppointsService, never()).minusOrderUppoints(any());
	}

	@Test
	void afterCommitJoinCountFailureKeepsPendingAndLeftoverRetriesOnce() {
		NormalOrderCronService cron = cronService();
		NormalOrders order = unpaidOrder(100L, 50);
		stubCronUnpaid(order, marketingPromo(100L, 10L, 999L));
		doThrow(new RuntimeException("join count failed"))
				.doNothing()
				.when(joinCountPort)
				.lessJoinCount(anyLong(), anyLong(), anyLong());

		cron.scheduleCancelOrders();

		verify(joinCountPort, times(1)).lessJoinCount(1L, 10L, 999L);
		verify(ordersMapper, org.mockito.Mockito.atLeastOnce()).update(any(), any());
		assertEquals(true, sideEffectService.hasUnfinished(order));

		sideEffectService.applyForLeftover(order);
		sideEffectService.applyForLeftover(order);

		verify(joinCountPort, times(2)).lessJoinCount(1L, 10L, 999L);
		verify(uppointsService, times(1)).minusOrderUppoints(any());
		assertEquals(false, sideEffectService.hasUnfinished(order));
	}

	@Test
	void presaleTimeoutLaterTransactionFailureDoesNotDecrementJoinCount() {
		NormalOrderCronService cron = cronService();
		NormalOrders order = unpaidOrder(100L, 0);
		order.setIsPresale(true);
		order.setPayStatus("ADVANCE_PAY");
		order.setPresaleSnapshot(
				"{\"presale_type\":\"deposit\",\"deposit_refundable\":false,\"tail_start\":1,\"tail_end\":2}");
		when(promotionsMapper.selectList(any())).thenReturn(List.of(marketingPromo(100L, 10L, 999L)));
		OrderPresalePaymentNodeMapper nodeMapper = mock(OrderPresalePaymentNodeMapper.class);
		when(nodeMapper.selectOne(any()))
				.thenReturn(presaleNode("deposit", "PAYED"), presaleNode("tail", "NOTPAY"));
		when(nodeMapper.update(any(), any())).thenReturn(1);
		OrderPresaleTailTimeoutService timeout =
				new OrderPresaleTailTimeoutService(
						nodeMapper,
						ordersMapper,
						new ObjectMapper(),
						mock(OrdersPresaleRefundExecutor.class),
						associationsMapper,
						mock(cn.shopex.ecshopx.common.port.order.OrderPresaleStockReleasePort.class),
						mock(CancelOrdersMapper.class),
						processLogPublishPort,
						cron,
						mock(ObjectProvider.class));
		doThrow(new RuntimeException("timeout log failed")).when(processLogPublishPort).publish(any());
		TransactionTemplate tx = new TransactionTemplate(txManager);

		assertThrows(
				RuntimeException.class, () -> tx.executeWithoutResult(status -> timeout.handleTimeout(order, 10)));

		verify(joinCountPort, never()).lessJoinCount(anyLong(), anyLong(), anyLong());
	}

	@Test
	void adminUnpaidLaterTransactionFailureDoesNotDecrementUppoints() {
		NormalOrders order = unpaidOrder(200L, 40);
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setDeliveryStatus("PENDING");
		order.setReceiptType("logistics");
		order.setType(0);
		order.setShopId(0L);
		order.setDistributorId(0L);
		order.setSupplierId(0);
		order.setTotalFee("250");
		order.setPoint(0);
		when(ordersMapper.selectOne(any())).thenReturn(order);
		CancelOrdersMapper cancelOrdersMapper = mock(CancelOrdersMapper.class);
		when(cancelOrdersMapper.insert(any(CancelOrders.class)))
				.thenAnswer(
						inv -> {
							CancelOrders row = inv.getArgument(0);
							row.setCancelId(1L);
							return 1;
						});
		NormalOrderStatusUpdateService statusUpdate = mock(NormalOrderStatusUpdateService.class);
		when(statusUpdate.applyStatusUpdate(eq(1L), eq(200L), eq(0L), eq("CANCEL"), eq("SUCCESS")))
				.thenReturn(true);
		AdminNormalOrderFullCancelService admin =
				adminService(
						cancelOrdersMapper,
						statusUpdate,
						mock(NormalOrdersRelDadaMapper.class));
		doThrow(new RuntimeException("process log failed")).when(processLogPublishPort).publish(any());
		TransactionTemplate tx = new TransactionTemplate(txManager);

		assertThrows(
				RuntimeException.class,
				() ->
						tx.executeWithoutResult(
								status ->
										admin.execute(
												1L, "admin", 1L, 0L, 10L, "", 200L, "不想买了", Map.of(), "shop")));

		verify(uppointsService, never()).minusOrderUppoints(any());
	}

	@Test
	void adminUnpaidSuccessAppliesUppointsAfterCommit() {
		NormalOrders order = unpaidOrder(200L, 40);
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setDeliveryStatus("PENDING");
		order.setReceiptType("logistics");
		order.setType(0);
		order.setShopId(0L);
		order.setDistributorId(0L);
		order.setSupplierId(0);
		order.setTotalFee("250");
		order.setPoint(0);
		when(ordersMapper.selectOne(any())).thenReturn(order);
		CancelOrdersMapper cancelOrdersMapper = mock(CancelOrdersMapper.class);
		when(cancelOrdersMapper.insert(any(CancelOrders.class)))
				.thenAnswer(
						inv -> {
							CancelOrders row = inv.getArgument(0);
							row.setCancelId(1L);
							return 1;
						});
		NormalOrderStatusUpdateService statusUpdate = mock(NormalOrderStatusUpdateService.class);
		when(statusUpdate.applyStatusUpdate(eq(1L), eq(200L), eq(0L), eq("CANCEL"), eq("SUCCESS")))
				.thenReturn(true);
		NormalOrdersRelDadaMapper dadaMapper = mock(NormalOrdersRelDadaMapper.class);
		when(dadaMapper.selectOne(any())).thenReturn(null);
		AdminNormalOrderFullCancelService adminService =
				adminService(cancelOrdersMapper, statusUpdate, dadaMapper);
		TransactionTemplate tx = new TransactionTemplate(txManager);

		tx.executeWithoutResult(
				status ->
						adminService.execute(
								1L, "admin", 1L, 0L, 10L, "", 200L, "不想买了", Map.of(), "shop"));

		verify(uppointsService).minusOrderUppoints(any());
	}

	private NormalOrderCronService cronService() {
		NormalOrderCronService cron =
				new NormalOrderCronService(
						ordersMapper,
						associationsMapper,
						promotionsMapper,
						supplierOrderMapper,
						mock(OrderInvoiceCancelOnOrderCancelService.class),
						uppointsService,
						releaseService,
						joinCountPort,
						mock(NormalOrderCancelDiscountRestoreService.class),
						mock(OfflinePaymentMarkCanceledOnOrderCancelService.class),
						processLogPublishPort,
						mock(NormalOrderCancelDispatchPublisher.class),
						mock(ConsumptionOrderJobDispatchPublisher.class),
						mock(FinishOrderJobDispatchPublisher.class));
		ReflectionTestUtils.setField(cron, "oemShuyun", false);
		cron.setTransactionManager(txManager);
		cron.setUnpaidSideEffectService(sideEffectService);
		return cron;
	}

	private GroupsOrderService groupsService() {
		GroupsOrderService groups =
				new GroupsOrderService(
						ordersMapper, associationsMapper, releaseService, uppointsService, processLogPublishPort);
		groups.setTransactionManager(txManager);
		groups.setUnpaidSideEffectService(sideEffectService);
		return groups;
	}

	private SeckillNormalOrderService seckillService() {
		SeckillNormalOrderService seckill =
				new SeckillNormalOrderService(
						ordersMapper, associationsMapper, releaseService, uppointsService, processLogPublishPort);
		seckill.setTransactionManager(txManager);
		seckill.setUnpaidSideEffectService(sideEffectService);
		return seckill;
	}

	private OrderPresaleTailTimeoutService presaleTimeoutService(NormalOrderCronService cron) {
		return new OrderPresaleTailTimeoutService(
				mock(OrderPresalePaymentNodeMapper.class),
				ordersMapper,
				new ObjectMapper(),
				mock(OrdersPresaleRefundExecutor.class),
				associationsMapper,
				mock(cn.shopex.ecshopx.common.port.order.OrderPresaleStockReleasePort.class),
				mock(CancelOrdersMapper.class),
				processLogPublishPort,
				cron,
				mock(ObjectProvider.class));
	}

	private AdminNormalOrderFullCancelService adminService() {
		return adminService(
				mock(CancelOrdersMapper.class),
				mock(NormalOrderStatusUpdateService.class),
				mock(NormalOrdersRelDadaMapper.class));
	}

	private AdminNormalOrderFullCancelService adminService(
			CancelOrdersMapper cancelOrdersMapper,
			NormalOrderStatusUpdateService statusUpdate,
			NormalOrdersRelDadaMapper dadaMapper) {
		when(dadaMapper.selectOne(any())).thenReturn(null);
		AdminNormalOrderFullCancelService admin =
				new AdminNormalOrderFullCancelService(
						ordersMapper,
						mock(SupplierOrderMapper.class),
						cancelOrdersMapper,
						associationsMapper,
						dadaMapper,
						mock(TradeCancelSettingRedisService.class),
						mock(OrderSuccessTradeReadPort.class),
						mock(cn.shopex.ecshopx.aftersales.service.AftersalesRefundService.class),
						mock(PointMemberCancelOrderReturnPointsService.class),
						mock(OrderInvoiceCancelOnOrderCancelService.class),
						mock(DadaLocalDeliveryFormalCancelOrderPort.class),
						mock(ApplicationEventPublisher.class),
						processLogPublishPort,
						uppointsService,
						mock(JushuitanTradeCancelDispatchPublisher.class),
						mock(WdtErpTradeCancelDispatchPublisher.class),
						mock(NormalOrderCancelDispatchPublisher.class),
						mock(TradeRefundDispatchPublisher.class),
						mock(ThirdPartyTradeUpdateDispatchPublisher.class),
						mock(NormalOrderFullCancelItemStoreRestoreService.class),
						statusUpdate,
						mock(PlatformSelfSubCancelSupport.class),
						mock(NormalOrderCancelDiscountRestoreService.class),
						mock(OrderPresaleCancelRefundService.class),
						mock(OfflinePaymentMarkCanceledOnOrderCancelService.class));
		admin.setUnpaidSideEffectService(sideEffectService);
		return admin;
	}

	private void stubCronUnpaid(NormalOrders order, OrderPromotions promo) {
		when(ordersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(ordersMapper.selectList(any())).thenReturn(List.of(order));
		when(promotionsMapper.selectList(any())).thenReturn(List.of(promo));
	}

	private static NormalOrders unpaidOrder(long orderId, int uppointUse) {
		NormalOrders order = new NormalOrders();
		order.setOrderId(orderId);
		order.setCompanyId(1L);
		order.setUserId(10L);
		order.setOrderClass("normal");
		order.setPayType("wechat");
		order.setOrderStatus("NOTPAY");
		order.setPointUse(0);
		order.setUppointUse(uppointUse);
		order.setAutoCancelTime(String.valueOf(System.currentTimeMillis() / 1000L - 120));
		return order;
	}

	private static OrderPromotions marketingPromo(long orderId, long userId, long activityId) {
		OrderPromotions promo = new OrderPromotions();
		promo.setMoid(orderId);
		promo.setUserId(userId);
		promo.setActivityId(activityId);
		promo.setActivityType("marketing_activity");
		return promo;
	}

	private static OrderPresalePaymentNode presaleNode(String type, String payStatus) {
		OrderPresalePaymentNode node = new OrderPresalePaymentNode();
		node.setId("deposit".equals(type) ? 1L : 2L);
		node.setCompanyId(1L);
		node.setOrderId(100L);
		node.setNodeType(type);
		node.setPayStatus(payStatus);
		node.setAmount(100);
		node.setPointFee(0);
		node.setDepositFee(0);
		return node;
	}

	static final class RecordingTxManager extends AbstractPlatformTransactionManager {
		private final ThreadLocal<Object> current = new ThreadLocal<>();

		@Override
		protected Object doGetTransaction() {
			TxObject txObject = new TxObject();
			txObject.state = current.get();
			return txObject;
		}

		@Override
		protected boolean isExistingTransaction(Object transaction) {
			return ((TxObject) transaction).state != null;
		}

		@Override
		protected void doBegin(Object transaction, TransactionDefinition definition) {
			Object state = new Object();
			((TxObject) transaction).state = state;
			current.set(state);
		}

		@Override
		protected void doCommit(DefaultTransactionStatus status) {
			current.remove();
		}

		@Override
		protected void doRollback(DefaultTransactionStatus status) {
			current.remove();
		}

		private static final class TxObject {
			Object state;
		}
	}
}
