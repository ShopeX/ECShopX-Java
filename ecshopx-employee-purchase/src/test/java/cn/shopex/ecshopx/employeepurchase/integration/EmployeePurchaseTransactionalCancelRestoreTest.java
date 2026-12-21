package cn.shopex.ecshopx.employeepurchase.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.port.order.EmployeePurchaseOrderCancelRestorePort;
import cn.shopex.ecshopx.common.port.order.OrderNormalOrderHeaderReadPort;
import cn.shopex.ecshopx.common.port.order.OrderNormalOrderItemsReadPort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.employeepurchase.domain.OrdersRelActivity;
import cn.shopex.ecshopx.employeepurchase.mapper.OrdersRelActivityMapper;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseOrderRestoreItemStoreService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchasePrepaidRestoreService;
import cn.shopex.ecshopx.employeepurchase.service.passphrase.EmployeePurchasePassphraseOrderService;
import cn.shopex.ecshopx.orders.domain.CancelOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.CancelOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderPartialCancelService;
import cn.shopex.ecshopx.orders.service.espier.NormalOrdersCancelUploadImportRowService;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

@SpringJUnitConfig(EmployeePurchaseTransactionalCancelRestoreTest.TxConfig.class)
class EmployeePurchaseTransactionalCancelRestoreTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), CancelOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderAssociations.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderPromotions.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrdersRelActivity.class);
	}

	@Autowired private OrderCancelResourceReleaseService releaseService;
	@Autowired private NormalOrdersCancelUploadImportRowService importRowService;
	@Autowired private EmployeePurchaseOrderRestoreItemStoreService restoreItemStoreService;
	@Autowired private OrdersRelActivityMapper ordersRelActivityMapper;
	@Autowired private OrderNormalOrderItemsReadPort orderNormalOrderItemsReadPort;
	@Autowired private NormalOrdersMapper normalOrdersMapper;
	@Autowired private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Autowired private OrderPromotionsMapper orderPromotionsMapper;
	@Autowired private CancelOrdersMapper cancelOrdersMapper;
	@Autowired private OrderAssociationsMapper orderAssociationsMapper;
	@Autowired private PlatformTransactionManager transactionManager;

	@BeforeEach
	void resetMocks() {
		Mockito.reset(
				restoreItemStoreService,
				ordersRelActivityMapper,
				orderNormalOrderItemsReadPort,
				normalOrdersMapper,
				normalOrdersItemsMapper,
				orderPromotionsMapper,
				cancelOrdersMapper,
				orderAssociationsMapper);
	}

	@Test
	void transactionalImportCancelRestoresEmployeePurchaseQuotaAfterCommit() {
		NormalOrders order = employeeUnpaidOrder();
		NormalOrdersItems item = unpaidItem();
		OrdersRelActivity rel = employeeRel();
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersMapper.update(eq(null), any()))
				.thenAnswer(
						inv -> {
							order.setOrderStatus("CANCEL");
							return 1;
						});
		when(orderAssociationsMapper.update(eq(null), any())).thenReturn(1);
		when(cancelOrdersMapper.insert(any(CancelOrders.class)))
				.thenAnswer(
						inv -> {
							CancelOrders row = inv.getArgument(0);
							row.setCancelId(1L);
							return 1;
						});
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(1);
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(ordersRelActivityMapper.update(eq(null), any())).thenReturn(1);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 200L, "num", 2, "item_fee", 100)));

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("order_id", "100");
		row.put("cancel_reason", "buyer changed mind");
		importRowService.acceptRow(1L, 7L, 0L, 0L, 0L, row, "admin");

		verify(restoreItemStoreService)
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
	}

	@Test
	void transactionalAdminStyleCancelRestoresEmployeePurchaseQuotaAfterCommit() {
		NormalOrders order = employeeUnpaidOrder();
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem();
		OrdersRelActivity rel = employeeRel();
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersMapper.update(eq(null), any())).thenReturn(1);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(1);
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(ordersRelActivityMapper.update(eq(null), any())).thenReturn(1);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 200L, "num", 2, "item_fee", 100)));

		TransactionTemplate tx = new TransactionTemplate(transactionManager);
		tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		tx.executeWithoutResult(status -> releaseService.cancelRemainingAndRelease(order));

		verify(restoreItemStoreService)
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
	}

	private static NormalOrders employeeUnpaidOrder() {
		NormalOrders order = new NormalOrders();
		order.setOrderId(100L);
		order.setCompanyId(1L);
		order.setUserId(9L);
		order.setOrderType("normal");
		order.setOrderClass("employee_purchase");
		order.setOrderStatus("NOTPAY");
		order.setPayStatus("NOTPAY");
		order.setPayType("wechat");
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setDeliveryStatus("PENDING");
		order.setReceiptType("logistics");
		order.setPointUse(0);
		order.setPoint(0);
		order.setTotalFee("250");
		order.setShopId(0L);
		order.setDistributorId(0L);
		order.setSupplierId(0);
		return order;
	}

	private static NormalOrdersItems unpaidItem() {
		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setOrderId(100L);
		item.setCompanyId(1L);
		item.setUserId(9L);
		item.setItemId(200L);
		item.setNum(2);
		item.setDeliveryItemNum(0);
		item.setCancelItemNum(0);
		item.setIsTotalStore(true);
		item.setDistributorId(0L);
		item.setSupplierId(0);
		item.setStorePoolNum(0);
		item.setOrderItemType("normal");
		return item;
	}

	private static OrdersRelActivity employeeRel() {
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setCancelRestoreDone(false);
		return rel;
	}

	@Configuration
	@EnableTransactionManagement(proxyTargetClass = true)
	static class TxConfig {

		@Bean
		PlatformTransactionManager transactionManager() {
			return new AbstractPlatformTransactionManager() {
				@Override
				protected Object doGetTransaction() {
					return new Object();
				}

				@Override
				protected void doBegin(Object transaction, TransactionDefinition definition) {}

				@Override
				protected void doCommit(DefaultTransactionStatus status) {}

				@Override
				protected void doRollback(DefaultTransactionStatus status) {}
			};
		}

		@Bean
		OrdersRelActivityMapper ordersRelActivityMapper() {
			return mock(OrdersRelActivityMapper.class);
		}

		@Bean
		OrderNormalOrderHeaderReadPort orderNormalOrderHeaderReadPort() {
			return mock(OrderNormalOrderHeaderReadPort.class);
		}

		@Bean
		OrderNormalOrderItemsReadPort orderNormalOrderItemsReadPort() {
			return mock(OrderNormalOrderItemsReadPort.class);
		}

		@Bean
		EmployeePurchaseOrderRestoreItemStoreService employeePurchaseOrderRestoreItemStoreService() {
			return mock(EmployeePurchaseOrderRestoreItemStoreService.class);
		}

		@Bean
		EmployeePurchasePrepaidRestoreService employeePurchasePrepaidRestoreService() {
			return mock(EmployeePurchasePrepaidRestoreService.class);
		}

		@Bean
		EmployeePurchasePassphraseOrderService employeePurchasePassphraseOrderService() {
			return mock(EmployeePurchasePassphraseOrderService.class);
		}

		@Bean
		EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort(
				OrderNormalOrderHeaderReadPort headerReadPort,
				OrderNormalOrderItemsReadPort itemsReadPort,
				OrdersRelActivityMapper ordersRelActivityMapper,
				EmployeePurchaseOrderRestoreItemStoreService restoreItemStoreService,
				EmployeePurchasePrepaidRestoreService prepaidRestoreService,
				EmployeePurchasePassphraseOrderService passphraseOrderService,
				PlatformTransactionManager transactionManager) {
			EmployeePurchaseOrderCancelRestorePortImpl port =
					new EmployeePurchaseOrderCancelRestorePortImpl(
							headerReadPort,
							itemsReadPort,
							ordersRelActivityMapper,
							restoreItemStoreService,
							prepaidRestoreService,
							passphraseOrderService);
			port.setTransactionManager(transactionManager);
			return port;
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
		OrderAssociationsMapper orderAssociationsMapper() {
			return mock(OrderAssociationsMapper.class);
		}

		@Bean
		OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort() {
			return mock(OnlineInventoryRuleConsumerPort.class);
		}

		@Bean
		OrderStockResourcePort stockPort() {
			return mock(OrderStockResourcePort.class);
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
		cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper aftersalesRefundMapper() {
			return mock(cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper.class);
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
				PlatformTransactionManager txManager) {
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
		AdminNormalOrderPartialCancelService adminNormalOrderPartialCancelService() {
			return mock(AdminNormalOrderPartialCancelService.class);
		}

		@Bean
		NormalOrdersCancelUploadImportRowService importRowService(
				NormalOrdersMapper normalOrdersMapper,
				OrderAssociationsMapper orderAssociationsMapper,
				CancelOrdersMapper cancelOrdersMapper,
				AdminNormalOrderPartialCancelService partialCancelService,
				OrderCancelResourceReleaseService releaseService) {
			return new NormalOrdersCancelUploadImportRowService(
					normalOrdersMapper,
					orderAssociationsMapper,
					cancelOrdersMapper,
					partialCancelService,
					releaseService);
		}
	}
}
