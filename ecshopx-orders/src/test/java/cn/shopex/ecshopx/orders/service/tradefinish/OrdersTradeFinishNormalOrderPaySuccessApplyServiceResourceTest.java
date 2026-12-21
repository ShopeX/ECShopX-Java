package cn.shopex.ecshopx.orders.service.tradefinish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeUpdateDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.resource.OrderPaidAssetConfirmService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceServiceTestSupport;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrdersTradeFinishNormalOrderPaySuccessApplyServiceResourceTest {

	@Mock private OrderCouponResourcePort couponPort;
	@Mock private OrderPointResourcePort pointPort;
	@Mock private OrderQuotaResourcePort quotaPort;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private OrderAssociationsMapper orderAssociationsMapper;
	@Mock private SupplierOrderMapper supplierOrderMapper;
	@Mock private OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;
	@Mock private OrderPresalePaymentStateService presalePaymentStateService;
	@Mock private ThirdPartyTradeUpdateDispatchPublisher thirdPartyTradeUpdateDispatchPublisher;

	private OrderPaidAssetConfirmService confirmService;

	private OrdersTradeFinishNormalOrderPaySuccessApplyService service;

	private final AtomicInteger paidUpdates = new AtomicInteger();
	private final AtomicBoolean couponUnconfirmed = new AtomicBoolean(true);
	private final AtomicBoolean pointUnconfirmed = new AtomicBoolean(true);
	private final AtomicBoolean quotaUnconfirmed = new AtomicBoolean(true);

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(assistant, OrderAssociations.class);
		TableInfoHelper.initTableInfo(assistant, SupplierOrder.class);
	}

	@BeforeEach
	void stubPaidOrderTransition() {
		paidUpdates.set(0);
		couponUnconfirmed.set(true);
		pointUnconfirmed.set(true);
		quotaUnconfirmed.set(true);
		when(normalOrdersMapper.update(any(), any())).thenAnswer(invocation -> paidUpdates.getAndIncrement() == 0 ? 1 : 0);
		when(orderAssociationsMapper.update(any(), any())).thenReturn(1);
		when(supplierOrderMapper.update(any(), any())).thenReturn(1);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(java.util.List.of());
		when(couponPort.hasUnconfirmedCoupon(anyLong(), anyLong(), anyLong()))
				.thenAnswer(invocation -> couponUnconfirmed.get());
		when(pointPort.hasUnconfirmedPoint(anyLong(), anyLong(), anyLong(), anyInt()))
				.thenAnswer(invocation -> pointUnconfirmed.get());
		when(quotaPort.hasUnconfirmedQuota(anyLong(), anyLong())).thenAnswer(invocation -> quotaUnconfirmed.get());
		doAnswer(
						invocation -> {
							couponUnconfirmed.set(false);
							return null;
						})
				.when(couponPort)
				.confirmCoupon(anyLong(), anyLong(), anyLong());
		doAnswer(
						invocation -> {
							pointUnconfirmed.set(false);
							return null;
						})
				.when(pointPort)
				.confirmPoint(anyLong(), anyLong(), anyLong(), anyInt());
		doAnswer(
						invocation -> {
							quotaUnconfirmed.set(false);
							return null;
						})
				.when(quotaPort)
				.confirmQuota(anyLong(), anyLong());
		confirmService = org.mockito.Mockito.spy(new OrderPaidAssetConfirmService(couponPort, pointPort, quotaPort));
		service =
				new OrdersTradeFinishNormalOrderPaySuccessApplyService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderAssociationsMapper,
						supplierOrderMapper,
						orderValiditySettingRedisReadService,
						presalePaymentStateService,
						thirdPartyTradeUpdateDispatchPublisher,
						confirmService);
		service.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());
	}

	@Test
	void paidOrderConfirmsAssetsOnce() {
		stubNormalUnpaidOrder();
		service.markPayedIfNeeded(successPayload(100L, "PAYED"));
		verify(couponPort).confirmCoupon(1L, 9L, 100L);
		verify(pointPort).confirmPoint(1L, 9L, 100L, 20);
		verify(quotaPort).confirmQuota(1L, 100L);
	}

	@Test
	void presaleDepositDoesNotConfirmAssets() {
		NormalOrders before = unpaidOrder();
		before.setIsPresale(true);
		before.setPresaleSnapshot("{\"presale_type\":\"deposit\"}");
		NormalOrders after = unpaidOrder();
		after.setIsPresale(true);
		after.setPayStatus("ADVANCE_PAY");
		after.setOrderStatus("NOTPAY");
		when(normalOrdersMapper.selectOne(any())).thenReturn(before, after);
		service.markPayedIfNeeded(successPayload(100L, "ADVANCE_PAY"));
		verify(couponPort, never()).confirmCoupon(1L, 9L, 100L);
	}

	@Test
	void repeatedPayNotifyDoesNotConfirmTwice() {
		when(normalOrdersMapper.selectOne(any()))
				.thenAnswer(
						invocation -> {
							NormalOrders order = unpaidOrder();
							if (paidUpdates.get() > 0) {
								order.setOrderStatus("PAYED");
								order.setPayStatus("PAYED");
							}
							return order;
						});
		service.markPayedIfNeeded(successPayload(100L, "PAYED"));
		service.markPayedIfNeeded(successPayload(100L, "PAYED"));
		verify(couponPort, times(1)).confirmCoupon(1L, 9L, 100L);
	}

	@Test
	void confirmFailureKeepsOrderPaidAndRetryConfirmsOnce() {
		NormalOrders order = unpaidOrder();
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersMapper.update(any(), any()))
				.thenAnswer(
						invocation -> {
							if ("PAYED".equals(order.getPayStatus()) || "PAYED".equals(order.getOrderStatus())) {
								return 0;
							}
							order.setOrderStatus("PAYED");
							order.setPayStatus("PAYED");
							return 1;
						});
		when(couponPort.hasUnconfirmedCoupon(1L, 9L, 100L)).thenReturn(true);
		when(pointPort.hasUnconfirmedPoint(1L, 9L, 100L, 20)).thenReturn(true);
		when(quotaPort.hasUnconfirmedQuota(1L, 100L)).thenReturn(true);
		doThrow(new ResourceException("confirm failed"))
				.doNothing()
				.when(couponPort)
				.confirmCoupon(1L, 9L, 100L);

		assertThrows(ResourceException.class, () -> service.markPayedIfNeeded(successPayload(100L, "PAYED")));
		assertEquals("PAYED", order.getPayStatus());
		assertEquals("PAYED", order.getOrderStatus());

		service.markPayedIfNeeded(successPayload(100L, "PAYED"));
		verify(couponPort, times(2)).confirmCoupon(1L, 9L, 100L);
		verify(pointPort, times(1)).confirmPoint(1L, 9L, 100L, 20);
		verify(quotaPort, times(1)).confirmQuota(1L, 100L);
	}

	@Test
	void retryPartialConfirmSkipsConfirmedPointAndFinishesQuota() {
		NormalOrders paid = unpaidOrder();
		paid.setOrderStatus("PAYED");
		paid.setPayStatus("PAYED");
		when(normalOrdersMapper.selectOne(any())).thenReturn(paid);
		when(normalOrdersMapper.update(any(), any())).thenReturn(0);
		when(couponPort.hasUnconfirmedCoupon(1L, 9L, 100L)).thenReturn(false);
		when(pointPort.hasUnconfirmedPoint(1L, 9L, 100L, 20)).thenReturn(false);
		when(quotaPort.hasUnconfirmedQuota(1L, 100L)).thenReturn(true);

		service.markPayedIfNeeded(successPayload(100L, "PAYED"));

		verify(couponPort, never()).confirmCoupon(1L, 9L, 100L);
		verify(pointPort, never()).confirmPoint(1L, 9L, 100L, 20);
		verify(quotaPort).confirmQuota(1L, 100L);
	}

	@Test
	void confirmFailureKeepsPayedAndRetryConfirmsRemainingAssets() {
		NormalOrders order = unpaidOrder();
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersMapper.update(any(), any()))
				.thenAnswer(
						invocation -> {
							if ("PAYED".equals(order.getPayStatus()) || "PAYED".equals(order.getOrderStatus())) {
								return 0;
							}
							order.setOrderStatus("PAYED");
							order.setPayStatus("PAYED");
							return 1;
						});
		when(couponPort.hasUnconfirmedCoupon(1L, 9L, 100L)).thenReturn(true, false);
		when(pointPort.hasUnconfirmedPoint(1L, 9L, 100L, 20)).thenReturn(true, false);
		when(quotaPort.hasUnconfirmedQuota(1L, 100L)).thenReturn(true);
		doThrow(new ResourceException("quota confirm failed"))
				.doNothing()
				.when(quotaPort)
				.confirmQuota(1L, 100L);

		assertThrows(ResourceException.class, () -> service.markPayedIfNeeded(successPayload(100L, "PAYED")));
		assertEquals("PAYED", order.getPayStatus());
		assertEquals("PAYED", order.getOrderStatus());

		service.markPayedIfNeeded(successPayload(100L, "PAYED"));
		verify(couponPort, times(1)).confirmCoupon(1L, 9L, 100L);
		verify(pointPort, times(1)).confirmPoint(1L, 9L, 100L, 20);
		verify(quotaPort, times(2)).confirmQuota(1L, 100L);
	}

	@Test
	void casMissReloadsPaidOrderAndRetriesPendingConfirm() {
		NormalOrders stale = unpaidOrder();
		NormalOrders paid = unpaidOrder();
		paid.setOrderStatus("PAYED");
		paid.setPayStatus("PAYED");
		when(normalOrdersMapper.selectOne(any())).thenReturn(stale, paid);
		when(normalOrdersMapper.update(any(), any())).thenReturn(0);
		when(couponPort.hasUnconfirmedCoupon(1L, 9L, 100L)).thenReturn(false);
		when(pointPort.hasUnconfirmedPoint(1L, 9L, 100L, 20)).thenReturn(false);
		when(quotaPort.hasUnconfirmedQuota(1L, 100L)).thenReturn(true);

		service.markPayedIfNeeded(successPayload(100L, "PAYED"));

		verify(quotaPort).confirmQuota(1L, 100L);
		verify(pointPort, never()).confirmPoint(1L, 9L, 100L, 20);
	}

	@Test
	void confirmRunsThroughRequiresNewEntryAfterPayedCommit() {
		stubNormalUnpaidOrder();
		TransactionSynchronizationManager.initSynchronization();
		TransactionSynchronizationManager.setActualTransactionActive(true);
		try {
			service.markPayedIfNeeded(successPayload(100L, "PAYED"));
			verify(confirmService, never()).confirmUnconfirmedPaidOrderAssets(1L, 9L, 100L, 20);
			verify(couponPort, never()).confirmCoupon(1L, 9L, 100L);

			for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
				sync.afterCommit();
			}

			verify(confirmService).confirmUnconfirmedPaidOrderAssets(1L, 9L, 100L, 20);
			verify(couponPort).confirmCoupon(1L, 9L, 100L);
			verify(pointPort).confirmPoint(1L, 9L, 100L, 20);
			verify(quotaPort).confirmQuota(1L, 100L);
		} finally {
			TransactionSynchronizationManager.clear();
		}
	}

	private void stubNormalUnpaidOrder() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(unpaidOrder());
	}

	private static NormalOrders unpaidOrder() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(100L);
		order.setUserId(9L);
		order.setPointUse(20);
		order.setOrderStatus("NOTPAY");
		order.setPayStatus("NOTPAY");
		order.setOrderClass("normal");
		order.setTotalFee("100");
		return order;
	}

	private static Map<String, Object> successPayload(long orderId, String status) {
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("company_id", 1L);
		payload.put("order_id", orderId);
		payload.put("user_id", 9L);
		payload.put("point_use", 20);
		payload.put("pay_status", status);
		payload.put("trade_source_type", "normal");
		payload.put("trade_state", "SUCCESS");
		return payload;
	}
}
