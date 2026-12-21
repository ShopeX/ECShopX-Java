package cn.shopex.ecshopx.orders.service.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.service.AftersalesRefundService;
import cn.shopex.ecshopx.common.dispatch.JushuitanTradeCancelDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.NormalOrderCancelDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeRefundCancelSaasErpDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeUpdateDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.TradeRefundDispatchPublisher;
import cn.shopex.ecshopx.orders.service.admin.PartialDeliveryFulfillmentReconcileService;
import cn.shopex.ecshopx.common.dispatch.WdtErpTradeCancelDispatchPublisher;
import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.port.localdelivery.DadaLocalDeliveryFormalCancelOrderPort;
import cn.shopex.ecshopx.common.port.localdelivery.DadaLocalDeliveryReAddOrderPort;
import cn.shopex.ecshopx.common.port.order.EmployeePurchaseOrderCancelRestorePort;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.common.port.order.OrderSuccessTradeReadPort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.companys.service.setting.TradeCancelSettingRedisService;
import cn.shopex.ecshopx.orders.domain.CancelOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.NormalOrdersRelDada;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrderProfit;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.CancelOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersRelDadaMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderProfitMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceCancelOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.offline.OfflinePaymentMarkCanceledOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleCancelRefundService;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.point.service.PointMemberCancelOrderReturnPointsService;
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.SavepointManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@SpringJUnitConfig(AdminCancelReleaseFailureKeepsCancelTransactionTest.TxConfig.class)
class AdminCancelReleaseFailureKeepsCancelTransactionTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), CancelOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderAssociations.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderPromotions.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), SupplierOrder.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersRelDada.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderProfit.class);
		TableInfoHelper.initTableInfo(
				new MapperBuilderAssistant(cfg, ""),
				cn.shopex.ecshopx.aftersales.domain.AftersalesRefund.class);
	}

	@Autowired private AdminNormalOrderFullCancelService adminCancelService;
	@Autowired private AdminOrderPassRefundService passRefundService;
	@Autowired private OrderCancelResourceReleaseService releaseService;
	@Autowired private RecordingTxManager txManager;
	private final TxStockPort stockPort = TxConfig.STOCK;
	@Autowired private NormalOrdersMapper normalOrdersMapper;
	@Autowired private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Autowired private CancelOrdersMapper cancelOrdersMapper;
	@Autowired private NormalOrdersRelDadaMapper normalOrdersRelDadaMapper;
	@Autowired private OrderPromotionsMapper orderPromotionsMapper;
	@Autowired private SupplierOrderMapper supplierOrderMapper;
	@Autowired private NormalOrderStatusUpdateService statusUpdateService;
	@Autowired private AftersalesRefundService aftersalesRefundService;
	@Autowired private PlatformSelfSubCancelSupport platformSelfSubCancelSupport;
	@Autowired private ApplicationContext applicationContext;
	@Autowired private OrderInvoiceCancelOnOrderCancelService invoiceCancelService;
	@Autowired private PartialDeliveryFulfillmentReconcileService partialDeliveryFulfillmentReconcileService;
	@Autowired private TradeRefundDispatchPublisher tradeRefundDispatchPublisher;

	private NormalOrdersItems item;

	@BeforeEach
	void resetTxAndStock() {
		txManager.reset();
		stockPort.failRelease.set(true);
		stockPort.releaseCalls.set(0);
		stockPort.releasedWhileTxActive = false;
		stockPort.leftoverQty = 0;
		org.mockito.Mockito.reset(
				invoiceCancelService, partialDeliveryFulfillmentReconcileService, tradeRefundDispatchPublisher);
		org.mockito.Mockito.clearInvocations(
				normalOrdersMapper, normalOrdersItemsMapper, statusUpdateService, cancelOrdersMapper);
		item = unpaidItem();
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(1);
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(supplierOrderMapper.selectCount(any())).thenReturn(0L);
		when(statusUpdateService.applyStatusUpdate(eq(1L), eq(100L), eq(0L), eq("CANCEL"), eq("SUCCESS")))
				.thenReturn(true);
		when(aftersalesRefundService.countReadySupplierSubCancelRefunds(1L, 100L)).thenReturn(0L);
		when(platformSelfSubCancelSupport.countReadyPlatformSelfSubCancelRefunds(1L, 100L)).thenReturn(0L);
		when(platformSelfSubCancelSupport.hasApprovedFullOrderCancelRefund(1L, 100L)).thenReturn(false);
	}

	@AfterEach
	void clearTx() {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.clearSynchronization();
		}
		TransactionSynchronizationManager.setActualTransactionActive(false);
	}

	@Test
	void adminNotPayCancelReleaseFailureKeepsCancelCommittedAndLeftoverCanRetry() {
		NormalOrders notPay = unpaidOrder("NOTPAY");
		NormalOrders canceled = unpaidOrder("CANCEL");
		AtomicInteger loads = new AtomicInteger();
		when(normalOrdersMapper.selectOne(any()))
				.thenAnswer(inv -> loads.getAndIncrement() == 0 ? notPay : canceled);
		when(normalOrdersRelDadaMapper.selectOne(any())).thenReturn(null);
		when(cancelOrdersMapper.insert(any(CancelOrders.class)))
				.thenAnswer(
						inv -> {
							CancelOrders c = inv.getArgument(0);
							c.setCancelId(1L);
							return 1;
						});

		adminCancelService.execute(1L, "admin", 1L, 0L, 9L, "", 100L, "客户现在不想购买", Map.of(), "shop");

		assertTrue(txManager.committed, "admin cancel outer transaction must commit after caught release failure");
		assertFalse(txManager.rolledBack, "caught release failure must not leave outer transaction rollback-only");
		verify(statusUpdateService).applyStatusUpdate(1L, 100L, 0L, "CANCEL", "SUCCESS");
		verify(normalOrdersItemsMapper, atLeastOnce()).update(eq(null), any());
		assertTrue(item.getCancelItemNum() != null && item.getCancelItemNum() > 0);

		stockPort.failRelease.set(false);
		stockPort.leftoverQty = 2;
		releaseService.retryReleaseFromCancelQty(canceled);

		assertTrue(stockPort.releaseCalls.get() >= 2, "leftover retry must release after kept cancel");
	}

	@Test
	void passRefundReleaseFailureKeepsCancelCommittedAndLeftoverCanRetry() {
		NormalOrders canceled = unpaidOrder("CANCEL");
		canceled.setPayStatus("PAYED");
		canceled.setCancelStatus("SUCCESS");
		when(normalOrdersMapper.selectOne(any())).thenReturn(canceled);

		passRefundService.updateMainOrderCancelSuccess(1L, 100L, 0L);

		assertTrue(txManager.committed, "pass-refund outer transaction must commit after caught release failure");
		assertFalse(txManager.rolledBack, "caught release failure must not leave outer transaction rollback-only");
		verify(statusUpdateService).applyStatusUpdate(1L, 100L, 0L, "CANCEL", "SUCCESS");
		verify(normalOrdersItemsMapper, atLeastOnce()).update(eq(null), any());
		assertTrue(item.getCancelItemNum() != null && item.getCancelItemNum() > 0);

		stockPort.failRelease.set(false);
		stockPort.leftoverQty = 2;
		releaseService.retryReleaseFromCancelQty(canceled);

		assertTrue(stockPort.releaseCalls.get() >= 2, "leftover retry must release after kept cancel");
	}

	@Test
	void laterCancelTransactionFailureDoesNotReleaseResources() {
		NormalOrders notPay = unpaidOrder("NOTPAY");
		NormalOrders canceled = unpaidOrder("CANCEL");
		AtomicInteger loads = new AtomicInteger();
		when(normalOrdersMapper.selectOne(any()))
				.thenAnswer(inv -> loads.getAndIncrement() == 0 ? notPay : canceled);
		when(normalOrdersRelDadaMapper.selectOne(any())).thenReturn(null);
		when(cancelOrdersMapper.insert(any(CancelOrders.class)))
				.thenAnswer(
						inv -> {
							CancelOrders c = inv.getArgument(0);
							c.setCancelId(1L);
							return 1;
						});
		stockPort.failRelease.set(false);
		doThrow(new RuntimeException("invoice cancel failed"))
				.when(invoiceCancelService)
				.updateInvoiceStatusCancel(1L, 100L, "cancel");

		assertThrows(
				RuntimeException.class,
				() ->
						adminCancelService.execute(
								1L, "admin", 1L, 0L, 9L, "", 100L, "客户现在不想购买", Map.of(), "shop"));

		assertTrue(txManager.rolledBack, "later cancel-transaction failure must roll back cancel");
		assertFalse(txManager.committed, "rolled-back cancel must not commit");
		assertTrue(
				stockPort.releaseCalls.get() >= 1,
				"four resource ports must run inside the cancel transaction before commit");
		assertTrue(
				stockPort.releasedWhileTxActive,
				"release must run while the cancel transaction is still active");
	}

	@Test
	void postReleaseFailureKeepsAlreadyCommittedCancel() {
		NormalOrders notPay = unpaidOrder("NOTPAY");
		NormalOrders canceled = unpaidOrder("CANCEL");
		AtomicInteger loads = new AtomicInteger();
		when(normalOrdersMapper.selectOne(any()))
				.thenAnswer(inv -> loads.getAndIncrement() == 0 ? notPay : canceled);
		when(normalOrdersRelDadaMapper.selectOne(any())).thenReturn(null);
		when(cancelOrdersMapper.insert(any(CancelOrders.class)))
				.thenAnswer(
						inv -> {
							CancelOrders c = inv.getArgument(0);
							c.setCancelId(1L);
							return 1;
						});
		stockPort.failRelease.set(false);
		doThrow(new RuntimeException("post-release dispatch failed"))
				.when(tradeRefundDispatchPublisher)
				.publish(any());

		assertThrows(
				RuntimeException.class,
				() ->
						adminCancelService.execute(
								1L, "admin", 1L, 0L, 9L, "", 100L, "客户现在不想购买", Map.of(), "shop"));

		assertTrue(txManager.committed, "cancel transaction must commit after in-transaction release");
		assertFalse(txManager.rolledBack, "post-commit dispatch failure must not roll back committed cancel");
		assertTrue(stockPort.releaseCalls.get() >= 1, "release runs inside the cancel transaction before commit");
		assertTrue(
				stockPort.releasedWhileTxActive,
				"release must run while the cancel transaction is still active");
		verify(statusUpdateService).applyStatusUpdate(1L, 100L, 0L, "CANCEL", "SUCCESS");
		assertTrue(item.getCancelItemNum() != null && item.getCancelItemNum() > 0);
	}

	@Test
	void passRefundLaterFailureDoesNotReleaseResources() {
		NormalOrders canceled = unpaidOrder("CANCEL");
		canceled.setPayStatus("PAYED");
		canceled.setCancelStatus("SUCCESS");
		when(normalOrdersMapper.selectOne(any())).thenReturn(canceled);
		stockPort.failRelease.set(false);
		doThrow(new RuntimeException("reconcile failed"))
				.when(partialDeliveryFulfillmentReconcileService)
				.reconcileIfFullyProcessed(1L, 100L);

		assertThrows(
				RuntimeException.class, () -> passRefundService.updateMainOrderCancelSuccess(1L, 100L, 0L));

		assertTrue(txManager.rolledBack, "later pass-refund failure must roll back cancel");
		assertTrue(
				stockPort.releaseCalls.get() >= 1,
				"four resource ports must run inside the cancel transaction before commit");
		assertTrue(
				stockPort.releasedWhileTxActive,
				"release must run while the cancel transaction is still active");
	}

	private static NormalOrders unpaidOrder(String status) {
		NormalOrders order = new NormalOrders();
		order.setOrderId(100L);
		order.setCompanyId(1L);
		order.setUserId(9L);
		order.setOrderClass("normal");
		order.setOrderStatus(status);
		order.setPayStatus("NOTPAY".equals(status) ? "NOTPAY" : "PAYED");
		order.setPayType("wechat");
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setDeliveryStatus("PENDING");
		order.setReceiptType("logistics");
		order.setType(0);
		order.setShopId(0L);
		order.setDistributorId(0L);
		order.setSupplierId(0);
		order.setTotalFee("250");
		order.setPoint(0);
		order.setPointUse(0);
		order.setUppointUse(0);
		return order;
	}

	private static NormalOrdersItems unpaidItem() {
		NormalOrdersItems row = new NormalOrdersItems();
		row.setId(11L);
		row.setOrderId(100L);
		row.setCompanyId(1L);
		row.setUserId(9L);
		row.setItemId(200L);
		row.setNum(2);
		row.setDeliveryItemNum(0);
		row.setCancelItemNum(0);
		row.setIsTotalStore(true);
		row.setDistributorId(0L);
		row.setSupplierId(0);
		row.setStorePoolNum(0);
		row.setOrderItemType("normal");
		return row;
	}

	@Configuration
	@EnableTransactionManagement
	static class TxConfig {

		@Bean
		RecordingTxManager transactionManager() {
			return new RecordingTxManager();
		}

		static final TxStockPort STOCK = new TxStockPort();

		@Bean
		OrderStockResourcePort stockPort() {
			return STOCK;
		}

		@Bean
		NormalOrdersMapper normalOrdersMapper() {
			return mock(NormalOrdersMapper.class);
		}

		@Bean
		NormalOrdersItemsMapper normalOrdersItemsMapper() {
			return mock(NormalOrdersItemsMapper.class);
		}

		@Bean
		OrderPromotionsMapper orderPromotionsMapper() {
			return mock(OrderPromotionsMapper.class);
		}

		@Bean
		CancelOrdersMapper cancelOrdersMapper() {
			return mock(CancelOrdersMapper.class);
		}

		@Bean
		NormalOrdersRelDadaMapper normalOrdersRelDadaMapper() {
			return mock(NormalOrdersRelDadaMapper.class);
		}

		@Bean
		OrderAssociationsMapper orderAssociationsMapper() {
			return mock(OrderAssociationsMapper.class);
		}

		@Bean
		SupplierOrderMapper supplierOrderMapper() {
			return mock(SupplierOrderMapper.class);
		}

		@Bean
		OrderProfitMapper orderProfitMapper() {
			return mock(OrderProfitMapper.class);
		}

		@Bean
		cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper aftersalesRefundMapper() {
			return mock(cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper.class);
		}

		@Bean
		OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort() {
			return mock(OnlineInventoryRuleConsumerPort.class);
		}

		@Bean
		OrderCouponResourcePort couponPort() {
			return mock(OrderCouponResourcePort.class);
		}

		@Bean
		OrderPointResourcePort pointPort() {
			return mock(OrderPointResourcePort.class);
		}

		@Bean
		OrderQuotaResourcePort quotaPort() {
			return mock(OrderQuotaResourcePort.class);
		}

		@Bean
		EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort() {
			return mock(EmployeePurchaseOrderCancelRestorePort.class);
		}

		@Bean
		OrderResourceLineFactory orderResourceLineFactory(
				NormalOrdersItemsMapper itemsMapper, OnlineInventoryRuleConsumerPort port) {
			return new OrderResourceLineFactory(itemsMapper, port);
		}

		@Bean
		OrderCancelResourceReleaseService releaseService(
				NormalOrdersMapper ordersMapper,
				NormalOrdersItemsMapper itemsMapper,
				OrderPromotionsMapper promotionsMapper,
				OrderResourceLineFactory factory,
				OrderStockResourcePort stockPort,
				OrderCouponResourcePort couponPort,
				OrderPointResourcePort pointPort,
				OrderQuotaResourcePort quotaPort,
				EmployeePurchaseOrderCancelRestorePort employeePort,
				cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper aftersalesRefundMapper,
				org.springframework.transaction.PlatformTransactionManager txManager) {
			OrderCancelResourceReleaseService service =
					new OrderCancelResourceReleaseService(
							ordersMapper,
							itemsMapper,
							promotionsMapper,
							factory,
							stockPort,
							couponPort,
							pointPort,
							quotaPort,
							employeePort,
							aftersalesRefundMapper);
			service.setTransactionManager(txManager);
			return service;
		}

		@Bean
		NormalOrderFullCancelItemStoreRestoreService restoreService(
				OrderCancelResourceReleaseService releaseService) {
			return new NormalOrderFullCancelItemStoreRestoreService(releaseService);
		}

		@Bean
		NormalOrderStatusUpdateService statusUpdateService() {
			return mock(NormalOrderStatusUpdateService.class);
		}

		@Bean
		AftersalesRefundService aftersalesRefundService() {
			return mock(AftersalesRefundService.class);
		}

		@Bean
		PlatformSelfSubCancelSupport platformSelfSubCancelSupport() {
			return mock(PlatformSelfSubCancelSupport.class);
		}

		@Bean
		OrderInvoiceCancelOnOrderCancelService invoiceCancelService() {
			return mock(OrderInvoiceCancelOnOrderCancelService.class);
		}

		@Bean
		TradeRefundDispatchPublisher tradeRefundDispatchPublisher() {
			return mock(TradeRefundDispatchPublisher.class);
		}

		@Bean
		PartialDeliveryFulfillmentReconcileService partialDeliveryFulfillmentReconcileService() {
			return mock(PartialDeliveryFulfillmentReconcileService.class);
		}

		@Bean
		AdminNormalOrderFullCancelService adminCancelService(
				NormalOrdersMapper normalOrdersMapper,
				SupplierOrderMapper supplierOrderMapper,
				CancelOrdersMapper cancelOrdersMapper,
				OrderAssociationsMapper orderAssociationsMapper,
				NormalOrdersRelDadaMapper normalOrdersRelDadaMapper,
				NormalOrderFullCancelItemStoreRestoreService restoreService,
				NormalOrderStatusUpdateService statusUpdateService,
				OrderInvoiceCancelOnOrderCancelService invoiceCancelService,
				TradeRefundDispatchPublisher tradeRefundDispatchPublisher) {
			return new AdminNormalOrderFullCancelService(
					normalOrdersMapper,
					supplierOrderMapper,
					cancelOrdersMapper,
					orderAssociationsMapper,
					normalOrdersRelDadaMapper,
					mock(TradeCancelSettingRedisService.class),
					mock(OrderSuccessTradeReadPort.class),
					mock(AftersalesRefundService.class),
					mock(PointMemberCancelOrderReturnPointsService.class),
					invoiceCancelService,
					mock(DadaLocalDeliveryFormalCancelOrderPort.class),
					mock(ApplicationEventPublisher.class),
					mock(OrderProcessLogPublishPort.class),
					mock(PointMemberMinusOrderUppointsService.class),
					mock(JushuitanTradeCancelDispatchPublisher.class),
					mock(WdtErpTradeCancelDispatchPublisher.class),
					mock(NormalOrderCancelDispatchPublisher.class),
					tradeRefundDispatchPublisher,
					mock(ThirdPartyTradeUpdateDispatchPublisher.class),
					restoreService,
					statusUpdateService,
					mock(PlatformSelfSubCancelSupport.class),
					mock(NormalOrderCancelDiscountRestoreService.class),
					mock(OrderPresaleCancelRefundService.class),
					mock(OfflinePaymentMarkCanceledOnOrderCancelService.class));
		}

		@Bean
		AdminOrderPassRefundService passRefundService(
				ApplicationContext applicationContext,
				AftersalesRefundService aftersalesRefundService,
				CancelOrdersMapper cancelOrdersMapper,
				NormalOrdersMapper normalOrdersMapper,
				OrderAssociationsMapper orderAssociationsMapper,
				SupplierOrderMapper supplierOrderMapper,
				NormalOrdersRelDadaMapper normalOrdersRelDadaMapper,
				OrderProfitMapper orderProfitMapper,
				NormalOrderFullCancelItemStoreRestoreService restoreService,
				NormalOrderStatusUpdateService statusUpdateService,
				PlatformSelfSubCancelSupport platformSelfSubCancelSupport,
				PartialDeliveryFulfillmentReconcileService partialDeliveryFulfillmentReconcileService) {
			return new AdminOrderPassRefundService(
					applicationContext,
					aftersalesRefundService,
					cancelOrdersMapper,
					normalOrdersMapper,
					orderAssociationsMapper,
					supplierOrderMapper,
					normalOrdersRelDadaMapper,
					orderProfitMapper,
					mock(OrderSuccessTradeReadPort.class),
					mock(OrderInvoiceCancelOnOrderCancelService.class),
					mock(OrderProcessLogPublishPort.class),
					mock(AdminOrderBrokerageCancelOnRefundPassService.class),
					mock(PointMemberCancelOrderReturnPointsService.class),
					mock(DadaLocalDeliveryReAddOrderPort.class),
					mock(AdminOrderEmployeePurchaseRestoreOnRefundPassService.class),
					mock(ApplicationEventPublisher.class),
					mock(JushuitanTradeCancelDispatchPublisher.class),
					mock(WdtErpTradeCancelDispatchPublisher.class),
					mock(ThirdPartyTradeUpdateDispatchPublisher.class),
					mock(ThirdPartyTradeRefundCancelSaasErpDispatchPublisher.class),
					restoreService,
					statusUpdateService,
					platformSelfSubCancelSupport,
					partialDeliveryFulfillmentReconcileService,
					mock(NormalOrderCancelDiscountRestoreService.class));
		}
	}

	static final class TxStockPort implements OrderStockResourcePort {
		final AtomicBoolean failRelease = new AtomicBoolean(true);
		final AtomicInteger releaseCalls = new AtomicInteger();
		volatile boolean releasedWhileTxActive;
		volatile int leftoverQty;

		@Override
		public void freezeStock(long companyId, long orderId, List<OrderResourceLine> lines) {}

		@Override
		public void fulfillStock(long companyId, long orderId, List<OrderResourceLine> lines) {}

		@Override
		@Transactional
		public void releaseStock(long companyId, long orderId, List<OrderResourceLine> lines) {
			releaseCalls.incrementAndGet();
			releasedWhileTxActive = TransactionSynchronizationManager.isActualTransactionActive();
			if (failRelease.get()) {
				throw new RuntimeException("stock failed");
			}
		}

		@Override
		public void adjustBookStock(long companyId, long itemId, long distributorId, int bookStore) {}

		@Override
		public int leftoverReleaseQty(long companyId, OrderResourceLine line, int explainedOpenFreeze) {
			return leftoverQty;
		}
	}

	static final class RecordingTxManager extends AbstractPlatformTransactionManager {
		private final ThreadLocal<TxState> current = new ThreadLocal<>();
		private final ThreadLocal<Integer> suspendDepth = ThreadLocal.withInitial(() -> 0);
		private final ThreadLocal<Boolean> outerStarted = ThreadLocal.withInitial(() -> false);
		volatile boolean committed;
		volatile boolean rolledBack;

		RecordingTxManager() {
			setNestedTransactionAllowed(true);
		}

		void reset() {
			committed = false;
			rolledBack = false;
			current.remove();
			suspendDepth.remove();
			outerStarted.remove();
		}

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
			TxState state = new TxState();
			state.outer = !outerStarted.get() && current.get() == null && suspendDepth.get() == 0;
			if (state.outer) {
				outerStarted.set(true);
			}
			((TxObject) transaction).state = state;
			current.set(state);
		}

		@Override
		protected Object doSuspend(Object transaction) {
			TxState suspended = current.get();
			current.remove();
			suspendDepth.set(suspendDepth.get() + 1);
			((TxObject) transaction).state = null;
			return suspended;
		}

		@Override
		protected void doResume(Object transaction, Object suspendedResources) {
			suspendDepth.set(Math.max(0, suspendDepth.get() - 1));
			current.set((TxState) suspendedResources);
			if (transaction instanceof TxObject txObject) {
				txObject.state = (TxState) suspendedResources;
			}
		}

		@Override
		protected void doCommit(DefaultTransactionStatus status) {
			TxObject txObject = (TxObject) status.getTransaction();
			if (txObject.state != null && txObject.state.outer) {
				committed = true;
			}
			current.remove();
		}

		@Override
		protected void doRollback(DefaultTransactionStatus status) {
			TxObject txObject = (TxObject) status.getTransaction();
			if (txObject.state != null && txObject.state.outer) {
				rolledBack = true;
			}
			current.remove();
		}

		private static final class TxObject implements SavepointManager {
			TxState state;
			private int savepointSeq;

			@Override
			public Object createSavepoint() {
				return ++savepointSeq;
			}

			@Override
			public void rollbackToSavepoint(Object savepoint) {}

			@Override
			public void releaseSavepoint(Object savepoint) {}
		}

		private static final class TxState {
			boolean outer;
		}
	}
}
