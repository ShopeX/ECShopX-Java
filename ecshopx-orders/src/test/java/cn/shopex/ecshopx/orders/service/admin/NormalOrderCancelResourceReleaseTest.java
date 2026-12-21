package cn.shopex.ecshopx.orders.service.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


import cn.shopex.ecshopx.common.dispatch.ConsumptionOrderJobDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.FinishOrderJobDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.NormalOrderCancelDispatchPublisher;
import cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort;
import cn.shopex.ecshopx.common.port.order.EmployeePurchaseOrderCancelRestorePort;
import cn.shopex.ecshopx.common.port.order.OrderCancelMarketingJoinCountPort;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import cn.shopex.ecshopx.orders.service.NormalOrderCronService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceCancelOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.offline.OfflinePaymentMarkCanceledOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class NormalOrderCancelResourceReleaseTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderAssociations.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderPromotions.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), SupplierOrder.class);
		TableInfoHelper.initTableInfo(
				new MapperBuilderAssistant(cfg, ""),
				cn.shopex.ecshopx.aftersales.domain.AftersalesRefund.class);
	}

	@Mock private OrderStockResourcePort stockPort;
	@Mock private OrderCouponResourcePort couponPort;
	@Mock private OrderPointResourcePort pointPort;
	@Mock private OrderQuotaResourcePort quotaPort;
	@Mock private NormalOrderFullCancelItemStoreRestoreService restoreService;

	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private OrderAssociationsMapper orderAssociationsMapper;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private OrderPromotionsMapper orderPromotionsMapper;
	@Mock private SupplierOrderMapper supplierOrderMapper;
	@Mock private OrderInvoiceCancelOnOrderCancelService orderInvoiceCancelOnOrderCancelService;
	@Mock private PointMemberMinusOrderUppointsService pointMemberMinusOrderUppointsService;
	@Mock private OrderCancelMarketingJoinCountPort orderCancelMarketingJoinCountPort;
	@Mock private NormalOrderCancelDiscountRestoreService normalOrderCancelDiscountRestoreService;
	@Mock private OfflinePaymentMarkCanceledOnOrderCancelService offlinePaymentMarkCanceledOnOrderCancelService;
	@Mock private OrderProcessLogPublishPort orderProcessLogPublishPort;
	@Mock private NormalOrderCancelDispatchPublisher normalOrderCancelDispatchPublisher;
	@Mock private ConsumptionOrderJobDispatchPublisher consumptionOrderJobDispatchPublisher;
	@Mock private FinishOrderJobDispatchPublisher finishOrderJobDispatchPublisher;
	@Mock private OnlineInventoryRuleConsumerPort onlineInventoryRuleConsumerPort;
	@Mock private EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort;
	@Mock private cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper aftersalesRefundMapper;
	private NormalOrderCronService cronService;
	private OrderCancelResourceReleaseService releaseService;

	@BeforeEach
	void setUp() {
		OrderResourceLineFactory factory =
				new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
		releaseService =
				new OrderCancelResourceReleaseService(
						normalOrdersMapper,
						normalOrdersItemsMapper,
						orderPromotionsMapper,
						factory,
						stockPort,
						couponPort,
						pointPort,
						quotaPort,
						employeePurchaseOrderCancelRestorePort,
						aftersalesRefundMapper);
		cronService =
				new NormalOrderCronService(
						normalOrdersMapper,
						orderAssociationsMapper,
						orderPromotionsMapper,
						supplierOrderMapper,
						orderInvoiceCancelOnOrderCancelService,
						pointMemberMinusOrderUppointsService,
						releaseService,
						orderCancelMarketingJoinCountPort,
						normalOrderCancelDiscountRestoreService,
						offlinePaymentMarkCanceledOnOrderCancelService,
						orderProcessLogPublishPort,
						normalOrderCancelDispatchPublisher,
						consumptionOrderJobDispatchPublisher,
						finishOrderJobDispatchPublisher);
		ReflectionTestUtils.setField(cronService, "oemShuyun", false);
		lenient().when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(1);
		lenient().when(normalOrdersMapper.selectOne(any())).thenReturn(unpaidOrder());
		lenient()
				.when(quotaPort.unreleasedLimitQty(anyLong(), anyLong(), anyLong(), anyLong(), anyLong()))
				.thenReturn(99);
	}

	@Test
	void unpaidCancelReleasesAllReservedResources() {
		stubUnpaidCancel(unpaidOrder(), unpaidItem(2, 0, 0));

		cronService.scheduleCancelOrders();

		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort).releaseCoupon(1L, 9L, 100L, false);
		verify(pointPort).releasePoint(1L, 9L, 100L, 20, false);
		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
		verify(restoreService, never()).restoreOnCancelSuccess(1L, 100L, 0L);
	}

	@Test
	void cronCancelSuccessClearsPending() {
		NormalOrders order = unpaidOrder();
		NormalOrdersItems item = unpaidItem(2, 0, 0);
		stubUnpaidCancel(order, item);
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);

		cronService.scheduleCancelOrders();

		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		assertTrue(
				pendingCleared(),
				"successful cron cancel must clear cancel_resource_pending after release");
	}

	@Test
	void leftoverRetryAfterSuccessfulCronCancelDoesNotReleaseStockWhenSurplusGone() {
		NormalOrders order = unpaidOrder();
		NormalOrdersItems item = unpaidItem(2, 0, 0);
		stubUnpaidCancel(order, item);
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);

		cronService.scheduleCancelOrders();

		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), anyList());
		assertTrue(pendingCleared(), "successful cron cancel must clear pending before leftover retry");

		order.setOrderStatus("CANCEL");
		order.setCancelResourcePending(0);
		item.setCancelItemNum(2);
		releaseService.retryReleaseFromCancelQty(order);

		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void dualCancelAfterPartialFulfillReleasesRemainingStoreAndWarehouseSplit() {
		NormalOrdersItems item = unpaidItem(3, 1, 0);
		item.setDistributorId(5L);
		item.setStorePoolNum(2);
		stubUnpaidCancel(unpaidOrder(), item);
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(1L)).thenReturn(true);

		cronService.scheduleCancelOrders();

		verify(stockPort)
				.releaseStock(
						eq(1L),
						eq(100L),
						argThat(
								lines ->
										lines.size() == 1
												&& lines.get(0).getQty() == 2
												&& lines.get(0).getStorePoolNum() == 1
												&& "DUAL".equalsIgnoreCase(lines.get(0).getPoolType())));
	}

	@Test
	void failedDualPartialCancelLeftoverKeepsOriginalSplitThenNextCancelUsesPostSuccessSplit() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		item.setDistributorId(5L);
		item.setStorePoolNum(1);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(1L)).thenReturn(true);
		doThrow(new RuntimeException("stock failed")).when(stockPort).releaseStock(eq(1L), eq(100L), anyList());

		try {
			releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));
		} catch (RuntimeException ignored) {
			// first partial cancel keeps cancel qty
		}

		org.mockito.Mockito.doNothing().when(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(1);

		releaseService.retryReleaseFromCancelQty(order);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<List<cn.shopex.ecshopx.common.resource.OrderResourceLine>> leftoverCap =
				ArgumentCaptor.forClass(List.class);
		verify(stockPort, org.mockito.Mockito.atLeastOnce())
				.releaseStock(eq(1L), eq(100L), leftoverCap.capture());
		cn.shopex.ecshopx.common.resource.OrderResourceLine leftoverLine =
				leftoverCap.getAllValues().get(leftoverCap.getAllValues().size() - 1).get(0);
		org.junit.jupiter.api.Assertions.assertEquals(1, leftoverLine.getQty());
		org.junit.jupiter.api.Assertions.assertEquals(1, leftoverLine.getStorePoolNum());
		org.junit.jupiter.api.Assertions.assertEquals("DUAL", leftoverLine.getPoolType());

		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		item.setCancelItemNum(2);
		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<List<cn.shopex.ecshopx.common.resource.OrderResourceLine>> nextCap =
				ArgumentCaptor.forClass(List.class);
		verify(stockPort, org.mockito.Mockito.atLeastOnce())
				.releaseStock(eq(1L), eq(100L), nextCap.capture());
		cn.shopex.ecshopx.common.resource.OrderResourceLine nextLine =
				nextCap.getAllValues().get(nextCap.getAllValues().size() - 1).get(0);
		org.junit.jupiter.api.Assertions.assertEquals(1, nextLine.getQty());
		org.junit.jupiter.api.Assertions.assertEquals(0, nextLine.getStorePoolNum());
		org.junit.jupiter.api.Assertions.assertEquals("DUAL", nextLine.getPoolType());
	}

	@Test
	void laterDualPartialCancelRetriesFailedPreviousReleaseBeforeUsingRemainingSplit() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		item.setDistributorId(5L);
		item.setStorePoolNum(1);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(1L)).thenReturn(true);
		doThrow(new RuntimeException("stock failed")).when(stockPort).releaseStock(eq(1L), eq(100L), anyList());

		try {
			releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));
		} catch (RuntimeException ignored) {
			// first partial cancel keeps cancel qty
		}

		org.mockito.Mockito.doNothing().when(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(1);
		org.mockito.Mockito.clearInvocations(stockPort);
		item.setCancelItemNum(2);

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		org.mockito.InOrder inOrder = org.mockito.Mockito.inOrder(stockPort);
		inOrder.verify(stockPort)
				.releaseStock(
						eq(1L),
						eq(100L),
						argThat(
								lines ->
										lines.size() == 1
												&& lines.get(0).getQty() == 1
												&& lines.get(0).getStorePoolNum() == 1));
		inOrder.verify(stockPort)
				.releaseStock(
						eq(1L),
						eq(100L),
						argThat(
								lines ->
										lines.size() == 1
												&& lines.get(0).getQty() == 1
												&& lines.get(0).getStorePoolNum() == 0));
	}

	@Test
	void dualLeftoverCountsSameStoreDistributorOpenQtyAsStoreOccupancy() {
		NormalOrders leftover = unpaidOrder();
		leftover.setOrderStatus("CANCEL");
		NormalOrdersItems leftoverItem = unpaidItem(2, 0, 2);
		leftoverItem.setDistributorId(5L);
		leftoverItem.setStorePoolNum(1);
		NormalOrdersItems openItem = unpaidItem(2, 0, 0);
		openItem.setId(21L);
		openItem.setOrderId(200L);
		openItem.setDistributorId(5L);
		openItem.setIsTotalStore(false);
		openItem.setStorePoolNum(0);
		stubDualLeftoverAgainstOpen(leftover, leftoverItem, openItem, "ziti");

		cronService.scheduleCancelOrders();

		verify(stockPort, org.mockito.Mockito.atLeastOnce())
				.leftoverDualReleaseLine(eq(1L), any(), eq(2), eq(0));
	}

	@Test
	void dualLeftoverDoesNotCountOtherStoreStoreFreezeAsStoreOccupancy() {
		NormalOrders leftover = unpaidOrder();
		leftover.setOrderStatus("CANCEL");
		NormalOrdersItems leftoverItem = unpaidItem(2, 0, 2);
		leftoverItem.setDistributorId(5L);
		leftoverItem.setStorePoolNum(1);
		NormalOrdersItems openItem = unpaidItem(2, 0, 0);
		openItem.setId(21L);
		openItem.setOrderId(200L);
		openItem.setDistributorId(9L);
		openItem.setStorePoolNum(1);
		stubDualLeftoverAgainstOpen(leftover, leftoverItem, openItem, "logistics");

		cronService.scheduleCancelOrders();

		verify(stockPort, org.mockito.Mockito.atLeastOnce())
				.leftoverDualReleaseLine(eq(1L), any(), eq(0), eq(1));
	}

	@Test
	void storeLeftoverCountsSameStoreDualRemainingStoreSplitOnly() {
		NormalOrders leftover = unpaidOrder();
		leftover.setOrderStatus("CANCEL");
		leftover.setReceiptType("ziti");
		NormalOrdersItems leftoverItem = unpaidItem(2, 0, 2);
		leftoverItem.setDistributorId(5L);
		leftoverItem.setIsTotalStore(false);
		leftoverItem.setStorePoolNum(0);
		NormalOrdersItems openItem = unpaidItem(2, 0, 0);
		openItem.setId(21L);
		openItem.setOrderId(200L);
		openItem.setDistributorId(5L);
		openItem.setStorePoolNum(1);
		stubDualLeftoverAgainstOpen(leftover, leftoverItem, openItem, "logistics");
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt()))
				.thenAnswer(
						invocation -> {
							int explained = invocation.getArgument(2);
							return explained >= 2 ? 0 : 2;
						});

		cronService.scheduleCancelOrders();

		verify(stockPort).releaseStock(eq(1L), eq(100L), argThat(lines -> lines.get(0).getQty() == 2));
	}

	@Test
	void leftoverClippedDualQtyDoesNotReuseOriginalStorePoolNum() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem(3, 0, 2);
		item.setDistributorId(5L);
		item.setStorePoolNum(2);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(1L)).thenReturn(true);
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(1);

		cronService.scheduleCancelOrders();

		verify(stockPort)
				.releaseStock(
						eq(1L),
						eq(100L),
						argThat(
								lines ->
										lines.size() == 1
												&& lines.get(0).getQty() == 1
												&& lines.get(0).getStorePoolNum() == 1
												&& lines.get(0).getStorePoolNum() != 2));
	}

	@Test
	void pointPayCanceledLeftoverIsRetried() {
		NormalOrders order = unpaidOrder();
		order.setPayType("point");
		order.setPayStatus("PAYED");
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(2);
		when(couponPort.hasUnreleasedCoupon(1L, 9L, 100L, true)).thenReturn(true);
		when(pointPort.hasUnreleasedPoint(eq(1L), eq(9L), eq(100L), eq(20), eq(true), anyInt()))
				.thenReturn(true);

		cronService.scheduleCancelOrders();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, times(2)).selectCount(cap.capture());
		String leftoverSql =
				String.valueOf(cap.getAllValues().get(1).getSqlSegment())
						+ String.valueOf(cap.getAllValues().get(1).getParamNameValuePairs());
		org.junit.jupiter.api.Assertions.assertFalse(leftoverSql.contains("point"));
		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(pointPort).releasePoint(1L, 9L, 100L, 20, true);
	}

	@Test
	void unpaidPointPayCancelReleasesFrozenPointUse() {
		NormalOrders order = unpaidOrder();
		order.setPayType("point");
		stubUnpaidCancel(order, unpaidItem(2, 0, 0));

		cronService.scheduleCancelOrders();

		verify(pointPort).releasePoint(1L, 9L, 100L, 20, false);
	}

	@Test
	void paidPointPayCancelReleasesConfirmedPointUse() {
		NormalOrders order = unpaidOrder();
		order.setPayType("point");
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(unpaidItem(2, 0, 0)));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(1);

		releaseService.cancelRemainingAndRelease(order);

		verify(pointPort).releasePoint(1L, 9L, 100L, 20, true);
	}

	@Test
	void unpaidPointPayLeftoverRetryReleasesFrozenPointUse() {
		NormalOrders order = unpaidOrder();
		order.setPayType("point");
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(pointPort.hasUnreleasedPoint(eq(1L), eq(9L), eq(100L), eq(20), eq(false), anyInt()))
				.thenReturn(true);

		cronService.scheduleCancelOrders();

		verify(pointPort).releasePoint(1L, 9L, 100L, 20, false);
	}

	@Test
	void paidPointPayLeftoverRetryReleasesConfirmedPointUse() {
		NormalOrders order = unpaidOrder();
		order.setPayType("point");
		order.setPayStatus("PAYED");
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(pointPort.hasUnreleasedPoint(eq(1L), eq(9L), eq(100L), eq(20), eq(true), anyInt()))
				.thenReturn(true);

		cronService.scheduleCancelOrders();

		verify(pointPort).releasePoint(1L, 9L, 100L, 20, true);
	}

	@Test
	void partialCancelAfterShipReleasesOnlyUnshippedQty() {
		stubUnpaidCancel(unpaidOrder(), unpaidItem(2, 1, 0));

		cronService.scheduleCancelOrders();

		verify(stockPort).releaseStock(eq(1L), eq(100L), argThat(lines -> lines.get(0).getQty() == 1));
		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), argThat(lines -> !lines.isEmpty() && lines.get(0).getQty() == 1));
	}

	@Test
	void repeatedCancelDoesNotReleaseAgain() {
		NormalOrdersItems item = unpaidItem(2, 0, 0);
		stubUnpaidCancel(unpaidOrder(), item);

		cronService.scheduleCancelOrders();
		cronService.scheduleCancelOrders();

		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort, times(1)).releaseCoupon(1L, 9L, 100L, false);
	}

	@Test
	void releaseFailureKeepsCancelItemNum() {
		stubUnpaidCancel(unpaidOrder(), unpaidItem(2, 0, 0));
		doThrow(new RuntimeException("release failed")).when(stockPort).releaseStock(eq(1L), eq(100L), anyList());

		cronService.scheduleCancelOrders();

		verify(normalOrdersItemsMapper, times(1)).update(eq(null), any());
		verify(stockPort, times(2)).releaseStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void giftLineReleasesWithOrderLine() {
		NormalOrdersItems item = unpaidItem(2, 0, 0);
		NormalOrdersItems gift = unpaidItem(1, 0, 0);
		gift.setId(12L);
		gift.setItemId(201L);
		gift.setOrderItemType("gift");
		when(normalOrdersMapper.selectCount(any())).thenReturn(1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(unpaidOrder()));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item, gift));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(supplierOrderMapper.selectCount(any())).thenReturn(0L);

		cronService.scheduleCancelOrders();

		verify(stockPort).releaseStock(eq(1L), eq(100L), argThat(lines -> lines.size() == 2
				&& lines.stream().anyMatch(line -> line.isGift() && line.getQty() == 1)));
	}

	@Test
	void paidCancelUsesAlreadyConfirmed() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		stubUnpaidCancel(order, unpaidItem(2, 0, 0));

		cronService.scheduleCancelOrders();

		verify(couponPort).releaseCoupon(1L, 9L, 100L, true);
		verify(pointPort).releasePoint(1L, 9L, 100L, 20, true);
	}

	@Test
	void secondPartialCancelReleasesOnlyNewQty() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		NormalOrdersItems item = unpaidItem(3, 0, 2);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		OrderPromotions limit = new OrderPromotions();
		limit.setMoid(100L);
		limit.setItemId(200L);
		limit.setActivityId(88L);
		limit.setActivityType("limited_buy");
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of(limit));

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		verify(stockPort).releaseStock(eq(1L), eq(100L), argThat(lines -> lines.get(0).getQty() == 1));
		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), argThat(lines -> !lines.isEmpty() && lines.get(0).getQty() == 1));
	}

	@Test
	void laterRetryFinishesLeftoverResourcesWithoutRereleasingStock() {
		NormalOrders order = unpaidOrder();
		NormalOrdersItems item = unpaidItem(2, 0, 0);
		stubUnpaidCancel(order, item);
		doThrow(new RuntimeException("coupon failed")).when(couponPort).releaseCoupon(1L, 9L, 100L, false);

		cronService.scheduleCancelOrders();

		verify(normalOrdersItemsMapper, times(1)).update(eq(null), any());
		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort, times(2)).releaseCoupon(1L, 9L, 100L, false);
		verify(pointPort, never()).releasePoint(1L, 9L, 100L, 20, false);
		verify(quotaPort, never()).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());

		order.setOrderStatus("CANCEL");
		item.setCancelItemNum(2);
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(couponPort.hasUnreleasedCoupon(1L, 9L, 100L, false)).thenReturn(true);
		when(pointPort.hasUnreleasedPoint(eq(1L), eq(9L), eq(100L), eq(20), eq(false), anyInt()))
				.thenReturn(true);
		when(quotaPort.hasUnreleasedQuota(1L, 100L)).thenReturn(true);
		OrderPromotions limit = new OrderPromotions();
		limit.setMoid(100L);
		limit.setItemId(200L);
		limit.setActivityId(88L);
		limit.setActivityType("limited_buy");
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of(limit));
		org.mockito.Mockito.doNothing().when(couponPort).releaseCoupon(1L, 9L, 100L, false);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));

		cronService.scheduleCancelOrders();

		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort, times(3)).releaseCoupon(1L, 9L, 100L, false);
		verify(pointPort).releasePoint(1L, 9L, 100L, 20, false);
		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void sharedPoolLeftoverRetryDoesNotReleaseStockWhenSurplusIsZero() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		NormalOrdersItems live = unpaidItem(2, 0, 0);
		live.setId(21L);
		live.setOrderId(200L);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item), List.of(live));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		lenient().when(stockPort.sharesFrozenPool(eq(1L), any(), any())).thenReturn(true);
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt()))
				.thenAnswer(
						invocation -> {
							int explained = invocation.getArgument(2);
							return explained >= 2 ? 0 : 2;
						});
		when(couponPort.hasUnreleasedCoupon(1L, 9L, 100L, false)).thenReturn(true);

		cronService.scheduleCancelOrders();

		verify(stockPort, never()).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort).releaseCoupon(1L, 9L, 100L, false);
	}

	@Test
	void unpaidLeftoverRetryDoesNotReleasePointWhenFrozenBelongsToAnotherOpenOrder() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		NormalOrders otherOpen = unpaidOrder();
		otherOpen.setOrderId(200L);
		otherOpen.setOrderStatus("NOTPAY");
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order), List.of(otherOpen));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(pointPort.hasUnreleasedPoint(eq(1L), eq(9L), eq(100L), eq(20), eq(false), anyInt()))
				.thenAnswer(invocation -> invocation.<Integer>getArgument(5) < 20);

		cronService.scheduleCancelOrders();

		verify(pointPort, never()).releasePoint(1L, 9L, 100L, 20, false);
	}

	@Test
	void leftoverQuotaRetryFinishesSeckillQuota() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		order.setOrderClass("seckill");
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		item.setActId(77L);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(quotaPort.hasUnreleasedSeckillQuota(1L, 100L)).thenReturn(true);

		cronService.scheduleCancelOrders();

		verify(quotaPort)
				.releaseQuota(
						eq(1L),
						eq(9L),
						eq(100L),
						argThat(
								lines ->
										lines.stream()
												.anyMatch(
														line ->
																"SECKILL_QUOTA"
																		.equalsIgnoreCase(line.getPoolType()))));
	}

	@Test
	void staleCancelItemNumUpdateDoesNotReleaseStock() {
		stubUnpaidCancel(unpaidOrder(), unpaidItem(2, 0, 0));
		when(normalOrdersItemsMapper.update(eq(null), any())).thenReturn(0);

		cronService.scheduleCancelOrders();

		verify(stockPort, never()).releaseStock(eq(1L), eq(100L), anyList());
		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrdersItems>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersItemsMapper, atLeastOnce()).update(eq(null), cap.capture());
		String sql = String.valueOf(cap.getValue().getSqlSegment()) + cap.getValue().getSqlSet();
		org.junit.jupiter.api.Assertions.assertTrue(
				sql.contains("cancel_item_num") || cap.getValue().getSqlSet().contains("cancel_item_num"));
	}

	@Test
	void shopadminCanceledLeftoverIsRetried() {
		NormalOrders order = unpaidOrder();
		order.setOrderClass("shopadmin");
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(couponPort.hasUnconfirmedCoupon(1L, 9L, 100L)).thenReturn(false);
		when(pointPort.hasUnconfirmedPoint(1L, 9L, 100L, 20)).thenReturn(false);
		when(quotaPort.hasUnconfirmedQuota(1L, 100L)).thenReturn(false);
		when(couponPort.hasUnreleasedCoupon(1L, 9L, 100L, true)).thenReturn(true);

		cronService.scheduleCancelOrders();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, times(2)).selectCount(cap.capture());
		String leftoverSql =
				String.valueOf(cap.getAllValues().get(1).getSqlSegment())
						+ String.valueOf(cap.getAllValues().get(1).getParamNameValuePairs());
		org.junit.jupiter.api.Assertions.assertTrue(leftoverSql.contains("shopadmin"));
		verify(couponPort).releaseCoupon(1L, 9L, 100L, true);
	}

	@Test
	void partialCancelReleaseFailureRetriesWithoutSecondStockRelease() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		NormalOrdersItems item = unpaidItem(3, 0, 2);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		OrderPromotions limit = new OrderPromotions();
		limit.setMoid(100L);
		limit.setItemId(200L);
		limit.setActivityId(88L);
		limit.setActivityType("limited_buy");
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of(limit));
		doThrow(new RuntimeException("quota failed")).when(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());

		try {
			releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));
		} catch (RuntimeException ignored) {
			// first approve keeps cancel qty
		}

		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), anyList());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(quotaPort.hasUnreleasedQuota(1L, 100L)).thenReturn(true);
		org.mockito.Mockito.doNothing().when(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());

		releaseService.retryReleaseFromCancelQty(order);

		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), anyList());
		verify(quotaPort, times(3)).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void canceledOrderWithZeroCancelQtyStillWritesCancelAndReleases() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem(2, 0, 0);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		cronService.scheduleCancelOrders();

		verify(normalOrdersItemsMapper).update(eq(null), any());
		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort).releaseCoupon(1L, 9L, 100L, false);
	}

	@Test
	void supplierScopeCancelWithRemainingSiblingDoesNotReleaseCouponOrPoints() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		NormalOrdersItems supplierItem = unpaidItem(2, 0, 0);
		supplierItem.setSupplierId(7);
		NormalOrdersItems sibling = unpaidItem(2, 0, 0);
		sibling.setId(12L);
		sibling.setItemId(201L);
		sibling.setSupplierId(8);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrdersItems> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("supplier_id")) {
								return List.of(supplierItem);
							}
							return List.of(supplierItem, sibling);
						});
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		releaseService.cancelRemainingAndRelease(1L, 100L, 7L);

		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort, never()).releaseCoupon(eq(1L), eq(9L), eq(100L), eq(true));
		verify(pointPort, never()).releasePoint(eq(1L), eq(9L), eq(100L), eq(20), eq(true));
	}

	@Test
	void successfulPartialCancelThenLeftoverLimitRetryDoesNotReleaseQuotaAgain() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		OrderPromotions limit = new OrderPromotions();
		limit.setMoid(100L);
		limit.setItemId(200L);
		limit.setActivityId(88L);
		limit.setActivityType("limited_buy");
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of(limit));
		when(quotaPort.hasUnreleasedQuota(1L, 100L)).thenReturn(true);
		when(quotaPort.unreleasedLimitQty(1L, 100L, 88L, 200L, 0L)).thenReturn(2);

		releaseService.retryReleaseFromCancelQty(order);

		verify(quotaPort, never()).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void failedPartialCancelThenLeftoverLimitRetryReleasesOnlyUnreleasedCanceledQty() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		OrderPromotions limit = new OrderPromotions();
		limit.setMoid(100L);
		limit.setItemId(200L);
		limit.setActivityId(88L);
		limit.setActivityType("limited_buy");
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of(limit));
		when(quotaPort.hasUnreleasedQuota(1L, 100L)).thenReturn(true);
		when(quotaPort.unreleasedLimitQty(1L, 100L, 88L, 200L, 0L)).thenReturn(3);
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);

		releaseService.retryReleaseFromCancelQty(order);

		verify(quotaPort)
				.releaseQuota(
						eq(1L),
						eq(9L),
						eq(100L),
						argThat(
								lines ->
										lines.size() == 1
												&& lines.get(0).getQty() == 1
												&& "LIMIT".equalsIgnoreCase(lines.get(0).getPoolType())));
	}

	@Test
	void twoCanceledOrdersOnSameStockPoolReleaseSurplusOnceWithoutReducingLiveFreeze() {
		NormalOrders first = unpaidOrder();
		first.setOrderStatus("CANCEL");
		NormalOrders second = unpaidOrder();
		second.setOrderId(101L);
		second.setOrderStatus("CANCEL");
		NormalOrdersItems firstItem = unpaidItem(2, 0, 2);
		NormalOrdersItems secondItem = unpaidItem(2, 0, 2);
		secondItem.setId(12L);
		secondItem.setOrderId(101L);
		NormalOrdersItems live = unpaidItem(2, 0, 0);
		live.setId(21L);
		live.setOrderId(200L);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 2L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(first, second));
		when(normalOrdersMapper.selectOne(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrders> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("200")) {
								NormalOrders liveOrder = unpaidOrder();
								liveOrder.setOrderId(200L);
								liveOrder.setOrderStatus("NOTPAY");
								return liveOrder;
							}
							return first;
						});
		when(normalOrdersItemsMapper.selectList(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrdersItems> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("IFNULL(num,0)")) {
								return List.of(live);
							}
							if (sql.contains("101")) {
								return List.of(secondItem);
							}
							return List.of(firstItem);
						});
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		lenient().when(stockPort.sharesFrozenPool(eq(1L), any(), any())).thenReturn(true);
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt()))
				.thenAnswer(
						invocation -> {
							cn.shopex.ecshopx.common.resource.OrderResourceLine line = invocation.getArgument(1);
							int explained = invocation.getArgument(2);
							return Math.min(line.getQty(), Math.max(0, 4 - explained));
						});

		cronService.scheduleCancelOrders();

		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), argThat(lines -> lines.get(0).getQty() == 2));
		verify(stockPort, never()).releaseStock(eq(1L), eq(101L), anyList());
		verify(stockPort, never()).releaseStock(eq(1L), eq(200L), anyList());
	}

	@Test
	void secondSeckillPartialCancelReleasesCumulativeQty() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setOrderClass("seckill");
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		item.setActId(77L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		item.setCancelItemNum(2);
		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		verify(quotaPort)
				.releaseQuota(
						eq(1L),
						eq(9L),
						eq(100L),
						argThat(
								lines ->
										lines.stream()
												.anyMatch(
														line ->
																"SECKILL_QUOTA".equalsIgnoreCase(line.getPoolType())
																		&& line.getQty() == 2)));

		releaseService.retryReleaseFromCancelQty(order);
		verify(quotaPort, times(1))
				.releaseQuota(
						eq(1L),
						eq(9L),
						eq(100L),
						argThat(
								lines ->
										lines.stream()
												.anyMatch(
														line ->
																"SECKILL_QUOTA".equalsIgnoreCase(line.getPoolType())
																		&& line.getQty() == 2)));
	}

	@Test
	void leftoverLimitRetrySkipsReleasedRowsAndReleasesHeldRows() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		NormalOrdersItems released = unpaidItem(2, 0, 2);
		NormalOrdersItems held = unpaidItem(2, 0, 2);
		held.setId(12L);
		held.setItemId(201L);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(released, held));
		OrderPromotions releasedLimit = new OrderPromotions();
		releasedLimit.setMoid(100L);
		releasedLimit.setItemId(200L);
		releasedLimit.setActivityId(88L);
		releasedLimit.setActivityType("limited_buy");
		OrderPromotions heldLimit = new OrderPromotions();
		heldLimit.setMoid(100L);
		heldLimit.setItemId(201L);
		heldLimit.setActivityId(89L);
		heldLimit.setActivityType("limited_buy");
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of(releasedLimit, heldLimit));
		when(quotaPort.hasUnreleasedQuota(1L, 100L)).thenReturn(true);
		when(quotaPort.unreleasedLimitQty(1L, 100L, 88L, 200L, 0L)).thenReturn(0);
		when(quotaPort.unreleasedLimitQty(1L, 100L, 89L, 201L, 0L)).thenReturn(2);

		releaseService.retryReleaseFromCancelQty(order);

		verify(quotaPort)
				.releaseQuota(
						eq(1L),
						eq(9L),
						eq(100L),
						argThat(
								lines ->
										lines.size() == 1
												&& lines.get(0).getItemId() == 201L
												&& lines.get(0).getQty() == 2
												&& "LIMIT".equalsIgnoreCase(lines.get(0).getPoolType())));
	}

	@Test
	void partialCancelLeftoverScanIsCompanyScoped() {
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of());

		cronService.scheduleCancelOrders();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeastOnce()).selectList(cap.capture());
		boolean sawPayedPendingBound = false;
		boolean sawAgeDrop = false;
		for (LambdaQueryWrapper<NormalOrders> wrapper : cap.getAllValues()) {
			String sql =
					String.valueOf(wrapper.getSqlSegment()) + String.valueOf(wrapper.getParamNameValuePairs());
			if (sql.contains("PAYED") && sql.contains("cancel_resource_pending")) {
				sawPayedPendingBound = true;
				if (sql.contains("update_time")) {
					sawAgeDrop = true;
				}
			}
		}
		org.junit.jupiter.api.Assertions.assertTrue(sawPayedPendingBound);
		org.junit.jupiter.api.Assertions.assertFalse(sawAgeDrop);
	}

	@Test
	void presalePassRefundWithRefundPointDoesNotReleasePoint() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setIsPresale(true);
		NormalOrdersItems item = unpaidItem(2, 0, 0);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		cn.shopex.ecshopx.aftersales.domain.AftersalesRefund refund =
				new cn.shopex.ecshopx.aftersales.domain.AftersalesRefund();
		refund.setCompanyId(1L);
		refund.setOrderId(100L);
		refund.setRefundPoint(20);
		when(aftersalesRefundMapper.selectList(any())).thenReturn(List.of(refund));

		releaseService.cancelRemainingAndRelease(order);

		verify(pointPort, never()).releasePoint(eq(1L), eq(9L), eq(100L), eq(20), eq(true));
		verify(couponPort).releaseCoupon(1L, 9L, 100L, true);
		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void leftoverRetryQueryIsBounded() {
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of());

		cronService.scheduleCancelOrders();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, times(2)).selectCount(cap.capture());
		String leftoverSql =
				String.valueOf(cap.getAllValues().get(1).getSqlSegment())
						+ String.valueOf(cap.getAllValues().get(1).getParamNameValuePairs());
		org.junit.jupiter.api.Assertions.assertTrue(leftoverSql.contains("CANCEL") || leftoverSql.contains("order_status"));
		org.junit.jupiter.api.Assertions.assertTrue(
				leftoverSql.contains("cancel_resource_pending"),
				"leftover scan must skip successfully released CANCEL orders");
		org.junit.jupiter.api.Assertions.assertFalse(leftoverSql.contains("update_time"));
	}

	@Test
	void offlineLeftoverRetryQueryIsBoundedWithoutAgingOut() {
		when(normalOrdersMapper.countOfflinePayCancelable(org.mockito.ArgumentMatchers.anyLong())).thenReturn(0L);
		when(normalOrdersMapper.selectCount(any())).thenReturn(1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of());

		cronService.scheduleOfflinePayCancelOrders();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper).selectCount(cap.capture());
		String leftoverSql =
				String.valueOf(cap.getValue().getSqlSegment())
						+ String.valueOf(cap.getValue().getParamNameValuePairs());
		org.junit.jupiter.api.Assertions.assertTrue(leftoverSql.contains("cancel_resource_pending"));
		org.junit.jupiter.api.Assertions.assertFalse(leftoverSql.contains("update_time"));
	}

	@Test
	void oldCanceledOrderWithWrittenCancelQtyStillRetriesUnreleasedLeftover() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		order.setUpdateTime((int) (System.currentTimeMillis() / 1000L) - 8 * 24 * 3600);
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(couponPort.hasUnreleasedCoupon(1L, 9L, 100L, false)).thenReturn(true);

		cronService.scheduleCancelOrders();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, times(2)).selectCount(cap.capture());
		String leftoverSql =
				String.valueOf(cap.getAllValues().get(1).getSqlSegment())
						+ String.valueOf(cap.getAllValues().get(1).getParamNameValuePairs());
		org.junit.jupiter.api.Assertions.assertFalse(
				leftoverSql.contains("update_time"),
				"old CANCEL leftovers with written cancel qty must not age out");
		org.junit.jupiter.api.Assertions.assertTrue(leftoverSql.contains("cancel_resource_pending"));
		verify(couponPort).releaseCoupon(1L, 9L, 100L, false);
	}

	@Test
	void employeePurchasePartialCancelDoesNotRestoreWholeOrderQuota() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setOrderClass("employee_purchase");
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(employeePurchaseOrderCancelRestorePort.isShareStore(1L, 100L)).thenReturn(false);

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(employeePurchaseOrderCancelRestorePort, never()).restoreOnOrderCancel(100L, 1L);
	}

	@Test
	void partialCancelFirstApproveReleasesStockWithoutLeftoverGating() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		verify(stockPort).releaseStock(eq(1L), eq(100L), argThat(lines -> lines.get(0).getQty() == 1));
	}

	@Test
	void writingPartialCancelQtyMarksCancelResourcePending() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setCancelResourcePending(0);
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeastOnce()).update(eq(null), cap.capture());
		boolean sawPending = false;
		for (LambdaUpdateWrapper<NormalOrders> wrapper : cap.getAllValues()) {
			String sql = String.valueOf(wrapper.getSqlSet()) + wrapper.getParamNameValuePairs();
			if (sql.contains("cancel_resource_pending") && sql.contains("1")) {
				sawPending = true;
			}
		}
		org.junit.jupiter.api.Assertions.assertTrue(sawPending);
	}

	@Test
	void payedPartialCancelLeftoverScanIsBoundedWithoutAgingOut() {
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of());

		cronService.scheduleCancelOrders();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeastOnce()).selectList(cap.capture());
		boolean sawPayedPendingBound = false;
		for (LambdaQueryWrapper<NormalOrders> wrapper : cap.getAllValues()) {
			String sql =
					String.valueOf(wrapper.getSqlSegment()) + String.valueOf(wrapper.getParamNameValuePairs());
			if ((sql.contains("PAYED") || sql.contains("WAIT_BUYER_CONFIRM"))
					&& sql.contains("cancel_resource_pending")) {
				sawPayedPendingBound = true;
				org.junit.jupiter.api.Assertions.assertFalse(sql.contains("update_time"));
				org.junit.jupiter.api.Assertions.assertTrue(
						sql.contains("WAIT_BUYER_CONFIRM"),
						"partial-cancel leftover scan must include WAIT_BUYER_CONFIRM");
				org.junit.jupiter.api.Assertions.assertTrue(
						sql.contains("orders_normal_orders.order_id")
								&& sql.contains("orders_normal_orders.company_id"),
						"PAYED leftover EXISTS must correlate to the outer order row");
				org.junit.jupiter.api.Assertions.assertFalse(
						sql.contains("i.order_id = order_id") || sql.contains("i.company_id = company_id"),
						"unqualified order_id/company_id would match any canceled item");
			}
		}
		org.junit.jupiter.api.Assertions.assertTrue(
				sawPayedPendingBound, "PAYED leftover scan must bound by cancel_resource_pending");
	}

	@Test
	void oldPayedPartialCancelLeftoverStillRetriesWithoutAgeDrop() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setCancelResourcePending(1);
		order.setUpdateTime((int) (System.currentTimeMillis() / 1000L) - 8 * 24 * 3600);
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(1);

		cronService.scheduleCancelOrders();

		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void successfulPayedPartialCancelClearsPendingThenLaterCancelSetsPendingAgain() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));
		releaseService.retryReleaseFromCancelQty(order);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> firstCap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeastOnce()).update(eq(null), firstCap.capture());
		boolean sawCleared = false;
		for (LambdaUpdateWrapper<NormalOrders> wrapper : firstCap.getAllValues()) {
			String sql = String.valueOf(wrapper.getSqlSet()) + wrapper.getParamNameValuePairs();
			if (sql.contains("cancel_resource_pending") && sql.contains("0")) {
				sawCleared = true;
			}
		}
		org.junit.jupiter.api.Assertions.assertTrue(sawCleared);

		org.mockito.Mockito.clearInvocations(normalOrdersMapper);
		item.setCancelItemNum(2);
		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> secondCap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeastOnce()).update(eq(null), secondCap.capture());
		boolean sawPendingAgain = false;
		for (LambdaUpdateWrapper<NormalOrders> wrapper : secondCap.getAllValues()) {
			String sql = String.valueOf(wrapper.getSqlSet()) + wrapper.getParamNameValuePairs();
			if (sql.contains("cancel_resource_pending") && sql.contains("1")) {
				sawPendingAgain = true;
			}
		}
		org.junit.jupiter.api.Assertions.assertTrue(sawPendingAgain);
	}

	@Test
	void cacheReadFailureDoesNotClearCancelResourcePending() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(stockPort.hasUnreleasedReleaseCache(eq(1L), any()))
				.thenThrow(new RuntimeException("pool read failed"));

		org.junit.jupiter.api.Assertions.assertThrows(
				RuntimeException.class, () -> releaseService.retryReleaseFromCancelQty(order));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeast(0)).update(eq(null), cap.capture());
		for (LambdaUpdateWrapper<NormalOrders> wrapper : cap.getAllValues()) {
			String sql = String.valueOf(wrapper.getSqlSet()) + wrapper.getParamNameValuePairs();
			org.junit.jupiter.api.Assertions.assertFalse(
					sql.contains("cancel_resource_pending") && sql.contains("0"),
					"cache read failure must keep cancel_resource_pending=1");
		}
	}

	@Test
	void unfinishedEmployeeRestoreKeepsPayedPartialCancelPending() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setOrderClass("employee_purchase");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(3, 0, 3);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(employeePurchaseOrderCancelRestorePort.isShareStore(1L, 100L)).thenReturn(false);
		when(employeePurchaseOrderCancelRestorePort.isCancelRestoreDone(1L, 100L)).thenReturn(false);

		releaseService.retryReleaseFromCancelQty(order);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeast(0)).update(eq(null), cap.capture());
		for (LambdaUpdateWrapper<NormalOrders> wrapper : cap.getAllValues()) {
			String sql = String.valueOf(wrapper.getSqlSet()) + wrapper.getParamNameValuePairs();
			org.junit.jupiter.api.Assertions.assertFalse(
					sql.contains("cancel_resource_pending") && sql.contains("0"),
					"unfinished employee restore must keep cancel_resource_pending=1");
		}
		verify(employeePurchaseOrderCancelRestorePort).restoreOnOrderCancel(100L, 1L);
	}

	@Test
	void zeroFeeConfirmedOrderCancelUsesAlreadyConfirmed() {
		NormalOrders order = unpaidOrder();
		order.setTotalFee("0");
		order.setOrderStatus("NOTPAY");
		order.setPayStatus("NOTPAY");
		stubUnpaidCancel(order, unpaidItem(2, 0, 0));
		when(couponPort.hasUnconfirmedCoupon(1L, 9L, 100L)).thenReturn(false);
		when(pointPort.hasUnconfirmedPoint(1L, 9L, 100L, 20)).thenReturn(false);
		when(quotaPort.hasUnconfirmedQuota(1L, 100L)).thenReturn(false);

		cronService.scheduleCancelOrders();

		verify(couponPort).releaseCoupon(1L, 9L, 100L, true);
		verify(pointPort).releasePoint(1L, 9L, 100L, 20, true);
	}

	@Test
	void retryAfterCouponFailureDoesNotRereleaseStock() {
		stubUnpaidCancel(unpaidOrder(), unpaidItem(2, 0, 0));
		doThrow(new RuntimeException("coupon failed")).doNothing()
				.when(couponPort)
				.releaseCoupon(1L, 9L, 100L, false);

		cronService.scheduleCancelOrders();

		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort, times(2)).releaseCoupon(1L, 9L, 100L, false);
		verify(pointPort).releasePoint(1L, 9L, 100L, 20, false);
		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void employeePurchaseCancelReleasesFrozenStock() {
		NormalOrders order = unpaidOrder();
		order.setOrderClass("employee_purchase");
		stubUnpaidCancel(order, unpaidItem(2, 0, 0));
		when(employeePurchaseOrderCancelRestorePort.isShareStore(1L, 100L)).thenReturn(false);

		cronService.scheduleCancelOrders();

		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(employeePurchaseOrderCancelRestorePort, atLeastOnce()).restoreOnOrderCancel(100L, 1L);
	}

	@Test
	void employeePurchaseRestoreFailureIsRetriedByLeftover() {
		NormalOrders order = unpaidOrder();
		order.setOrderClass("employee_purchase");
		stubUnpaidCancel(order, unpaidItem(2, 0, 0));
		when(normalOrdersMapper.selectCount(any())).thenReturn(1L, 0L);
		when(employeePurchaseOrderCancelRestorePort.isShareStore(1L, 100L)).thenReturn(false);
		doThrow(new RuntimeException("restore failed"))
				.doNothing()
				.when(employeePurchaseOrderCancelRestorePort)
				.restoreOnOrderCancel(100L, 1L);

		cronService.scheduleCancelOrders();

		verify(employeePurchaseOrderCancelRestorePort).restoreOnOrderCancel(100L, 1L);

		order.setOrderStatus("CANCEL");
		NormalOrdersItems canceled = unpaidItem(2, 0, 2);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(canceled));
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);

		cronService.scheduleCancelOrders();

		verify(employeePurchaseOrderCancelRestorePort, times(2)).restoreOnOrderCancel(100L, 1L);
	}

	@Test
	void unapprovedPartialCancelApplyIsNotLeftoverReleased() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setCancelResourcePending(0);
		NormalOrdersItems item = unpaidItem(3, 1, 1);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));

		cronService.scheduleCancelOrders();

		verify(stockPort, never()).releaseStock(eq(1L), eq(100L), anyList());
		verify(quotaPort, never()).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void approvedPartialCancelLeftoverStillRetries() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(3, 1, 1);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(1);

		cronService.scheduleCancelOrders();

		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void waitBuyerConfirmPartialCancelLeftoverIsRetriedAndPendingClears() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("WAIT_BUYER_CONFIRM");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(3, 2, 1);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(1, 0);

		cronService.scheduleCancelOrders();

		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeastOnce()).update(eq(null), cap.capture());
		boolean sawCleared = false;
		for (LambdaUpdateWrapper<NormalOrders> wrapper : cap.getAllValues()) {
			String sql = String.valueOf(wrapper.getSqlSet()) + wrapper.getParamNameValuePairs();
			if (sql.contains("cancel_resource_pending") && sql.contains("0")) {
				sawCleared = true;
			}
		}
		org.junit.jupiter.api.Assertions.assertTrue(sawCleared);
	}

	@Test
	void partialShipRemainingCancelDoesNotReleaseCouponOrPoints() {
		NormalOrders order = unpaidOrder();
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		NormalOrdersItems item = unpaidItem(3, 1, 2);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 2));

		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort, never()).releaseCoupon(eq(1L), eq(9L), eq(100L), eq(true));
		verify(pointPort, never()).releasePoint(eq(1L), eq(9L), eq(100L), eq(20), eq(true));
	}

	@Test
	void seckillLeftoverSuccessClearsPending() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		order.setOrderClass("seckill");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		item.setActId(77L);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(quotaPort.hasUnreleasedSeckillQuota(1L, 100L)).thenReturn(true, false);

		releaseService.retryReleaseFromCancelQty(order);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeastOnce()).update(eq(null), cap.capture());
		boolean sawCleared = false;
		for (LambdaUpdateWrapper<NormalOrders> wrapper : cap.getAllValues()) {
			String sql = String.valueOf(wrapper.getSqlSet()) + wrapper.getParamNameValuePairs();
			if (sql.contains("cancel_resource_pending") && sql.contains("0")) {
				sawCleared = true;
			}
		}
		org.junit.jupiter.api.Assertions.assertTrue(sawCleared);
	}

	@Test
	void leftoverRetryReleasesThisLineCancelQtyWhenFreezeStillHeld() {
		NormalOrders leftover = unpaidOrder();
		leftover.setOrderStatus("CANCEL");
		leftover.setCancelResourcePending(1);
		NormalOrdersItems leftoverItem = unpaidItem(2, 0, 2);
		when(normalOrdersMapper.selectOne(any())).thenReturn(leftover);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(leftoverItem));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(2);

		releaseService.retryReleaseFromCancelQty(leftover);

		verify(stockPort)
				.releaseStock(
						eq(1L),
						eq(100L),
						argThat(lines -> lines.size() == 1 && lines.get(0).getQty() == 2));
	}

	@Test
	void leftoverRetryFailsVisibleWhenOpenOccupancyOrderMissing() {
		NormalOrders leftover = unpaidOrder();
		leftover.setOrderStatus("CANCEL");
		leftover.setOrderClass("seckill");
		leftover.setCancelResourcePending(1);
		NormalOrdersItems leftoverItem = unpaidItem(2, 0, 2);
		leftoverItem.setActId(77L);
		NormalOrdersItems openItem = unpaidItem(2, 0, 0);
		openItem.setId(21L);
		openItem.setOrderId(200L);
		openItem.setActId(77L);
		when(normalOrdersMapper.selectOne(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrders> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("200")) {
								return null;
							}
							return leftover;
						});
		when(normalOrdersItemsMapper.selectList(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrdersItems> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("IFNULL(num,0)")) {
								return List.of(openItem);
							}
							if (sql.contains("200")) {
								return List.of(openItem);
							}
							return List.of(leftoverItem);
						});
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		lenient()
				.when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt()))
				.thenAnswer(
						invocation -> {
							int explained = invocation.getArgument(2);
							return explained >= 2 ? 0 : 2;
						});

		org.junit.jupiter.api.Assertions.assertThrows(
				RuntimeException.class, () -> releaseService.retryReleaseFromCancelQty(leftover));
		verify(stockPort, never()).releaseStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void leftoverRetryDoesNotReleaseStillHeldPartialCancelFreezeOfAnotherOrder() {
		NormalOrders leftover = unpaidOrder();
		leftover.setOrderStatus("CANCEL");
		leftover.setCancelResourcePending(1);
		NormalOrdersItems leftoverItem = unpaidItem(2, 0, 2);
		NormalOrders open = unpaidOrder();
		open.setOrderId(200L);
		open.setPayStatus("PAYED");
		open.setOrderStatus("PAYED");
		open.setCancelResourcePending(0);
		NormalOrdersItems openItem = unpaidItem(2, 0, 1);
		openItem.setId(21L);
		openItem.setOrderId(200L);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(leftover));
		when(normalOrdersMapper.selectOne(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrders> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("200")) {
								return open;
							}
							return leftover;
						});
		when(normalOrdersItemsMapper.selectList(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrdersItems> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("IFNULL(num,0)")) {
								return List.of(openItem);
							}
							if (sql.contains("200")) {
								return List.of(openItem);
							}
							return List.of(leftoverItem);
						});
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt()))
				.thenAnswer(
						invocation -> {
							int explained = invocation.getArgument(2);
							return explained >= 2 ? 0 : 2;
						});

		cronService.scheduleCancelOrders();

		verify(stockPort, org.mockito.Mockito.atLeastOnce()).leftoverReleaseQty(eq(1L), any(), eq(2));
		verify(stockPort, never()).releaseStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void leftoverRetryDoesNotReleaseApprovedUnreleasedPartialCancelFreezeOfAnotherOrder() {
		NormalOrders leftover = unpaidOrder();
		leftover.setOrderStatus("CANCEL");
		leftover.setCancelResourcePending(1);
		NormalOrdersItems leftoverItem = unpaidItem(2, 0, 2);
		NormalOrders open = unpaidOrder();
		open.setOrderId(200L);
		open.setPayStatus("PAYED");
		open.setOrderStatus("PAYED");
		open.setCancelResourcePending(1);
		NormalOrdersItems openItem = unpaidItem(2, 0, 1);
		openItem.setId(21L);
		openItem.setOrderId(200L);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(leftover), List.of(open));
		when(normalOrdersMapper.selectOne(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrders> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("200")) {
								return open;
							}
							return leftover;
						});
		when(normalOrdersItemsMapper.selectList(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrdersItems> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("IFNULL(num,0)")) {
								return List.of(openItem);
							}
							if (sql.contains("200")) {
								return List.of(openItem);
							}
							return List.of(leftoverItem);
						});
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt()))
				.thenAnswer(
						invocation -> {
							int explained = invocation.getArgument(2);
							return explained >= 2 ? 0 : 2;
						});

		cronService.scheduleCancelOrders();

		verify(stockPort, org.mockito.Mockito.atLeastOnce()).leftoverReleaseQty(eq(1L), any(), eq(2));
		verify(stockPort, never()).releaseStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void presalePartialCancelKeepsRemainingReservation() {
		NormalOrders order = unpaidOrder();
		order.setIsPresale(true);
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		NormalOrdersItems item = unpaidItem(3, 0, 1);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void presaleWholeRemainingCancelReleasesRest() {
		NormalOrders order = unpaidOrder();
		order.setIsPresale(true);
		order.setPayStatus("PAYED");
		order.setOrderStatus("PAYED");
		NormalOrdersItems item = unpaidItem(3, 1, 0);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		releaseService.cancelRemainingAndRelease(order);

		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void payedPartialCancelLeftoverScanIsScopedByCompany() {
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of());

		releaseService.retryPayedPartialCancelLeftovers(1L);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper).selectList(cap.capture());
		String sql =
				String.valueOf(cap.getValue().getSqlSegment())
						+ String.valueOf(cap.getValue().getParamNameValuePairs());
		org.junit.jupiter.api.Assertions.assertTrue(
				sql.contains("company_id") || sql.contains("companyId"),
				"PAYED leftover scan must stay inside the caller company");
	}

	@Test
	void unpaidPresaleCancelReleasesPresaleLimit() {
		NormalOrders order = unpaidOrder();
		order.setIsPresale(true);
		stubUnpaidCancel(order, unpaidItem(2, 0, 0));

		cronService.scheduleCancelOrders();

		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void presaleTailTimeoutCancelReleasesPresaleLimit() {
		NormalOrders order = unpaidOrder();
		order.setIsPresale(true);
		order.setPayStatus("ADVANCE_PAY");
		order.setOrderStatus("CANCEL");
		NormalOrdersItems item = unpaidItem(2, 0, 0);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		releaseService.cancelRemainingAndRelease(order);

		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void leftoverRetryFinishesFailedPresaleLimitRelease() {
		NormalOrders order = unpaidOrder();
		order.setIsPresale(true);
		order.setOrderStatus("CANCEL");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(quotaPort.unreleasedPresaleLimitQty(1L, 100L)).thenReturn(2);

		releaseService.retryReleaseFromCancelQty(order);

		verify(quotaPort).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
	}

	@Test
	void cancelOrderWithRemainingFreezeAndZeroPendingIsLeftoverRetried() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		order.setCancelResourcePending(0);
		NormalOrdersItems item = unpaidItem(2, 0, 0);
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());

		cronService.scheduleCancelOrders();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, times(2)).selectCount(cap.capture());
		String leftoverSql =
				String.valueOf(cap.getAllValues().get(1).getSqlSegment())
						+ String.valueOf(cap.getAllValues().get(1).getParamNameValuePairs());
		org.junit.jupiter.api.Assertions.assertTrue(
				leftoverSql.contains("IFNULL(num,0)")
						|| leftoverSql.contains("delivery_item_num")
						|| leftoverSql.contains("cancel_item_num"),
				"CANCEL leftover scan must still pick remaining freeze when pending was never set");
		verify(normalOrdersItemsMapper).update(eq(null), any());
		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
	}

	@Test
	void leftoverSeckillUsesPromotionActivityIdWhenItemActIdMissing() {
		NormalOrders order = unpaidOrder();
		order.setOrderStatus("CANCEL");
		order.setOrderClass("seckill");
		order.setCancelResourcePending(1);
		NormalOrdersItems item = unpaidItem(2, 0, 2);
		item.setActId(0L);
		OrderPromotions promo = new OrderPromotions();
		promo.setMoid(100L);
		promo.setItemId(200L);
		promo.setActivityId(77L);
		promo.setActivityType("limited_time_sale");
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of(promo));
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt())).thenReturn(0);
		when(quotaPort.hasUnreleasedSeckillQuota(1L, 100L)).thenReturn(true);

		releaseService.retryReleaseFromCancelQty(order);

		verify(quotaPort)
				.releaseQuota(
						eq(1L),
						eq(9L),
						eq(100L),
						argThat(
								lines ->
										lines.stream()
												.anyMatch(
														line ->
																"SECKILL_QUOTA"
																				.equalsIgnoreCase(
																						line.getPoolType())
																		&& line.getSupplierId() == 77L)));
	}

	private void stubDualLeftoverAgainstOpen(
			NormalOrders leftover,
			NormalOrdersItems leftoverItem,
			NormalOrdersItems openItem,
			String openReceiptType) {
		when(normalOrdersMapper.selectCount(any())).thenReturn(0L, 1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(leftover));
		when(normalOrdersMapper.selectOne(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrders> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("200")) {
								NormalOrders openOrder = unpaidOrder();
								openOrder.setOrderId(200L);
								openOrder.setOrderStatus("NOTPAY");
								openOrder.setReceiptType(openReceiptType);
								openOrder.setDistributorId(openItem.getDistributorId());
								return openOrder;
							}
							return leftover;
						});
		when(normalOrdersItemsMapper.selectList(any()))
				.thenAnswer(
						invocation -> {
							@SuppressWarnings("unchecked")
							LambdaQueryWrapper<NormalOrdersItems> wrapper = invocation.getArgument(0);
							String sql =
									String.valueOf(wrapper.getSqlSegment())
											+ String.valueOf(wrapper.getParamNameValuePairs());
							if (sql.contains("IFNULL(num,0)")) {
								return List.of(openItem);
							}
							if (sql.contains("200")) {
								return List.of(openItem);
							}
							return List.of(leftoverItem);
						});
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(onlineInventoryRuleConsumerPort.isOnlineInventoryRuleConsumerEnabled(1L)).thenReturn(true);
		lenient().when(stockPort.sharesFrozenPool(eq(1L), any(), any())).thenReturn(true);
		lenient()
				.when(stockPort.leftoverDualReleaseLine(eq(1L), any(), anyInt(), anyInt()))
				.thenReturn(null);
	}

	private boolean pendingCleared() {
		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersMapper, atLeastOnce()).update(eq(null), cap.capture());
		for (LambdaUpdateWrapper<NormalOrders> wrapper : cap.getAllValues()) {
			String sqlSet = String.valueOf(wrapper.getSqlSet());
			Map<String, Object> params = wrapper.getParamNameValuePairs();
			if (sqlSet.contains("cancel_resource_pending")
					&& params != null
					&& params.containsValue(0)) {
				return true;
			}
		}
		return false;
	}

	private void stubUnpaidCancel(NormalOrders order, NormalOrdersItems item) {
		when(normalOrdersMapper.selectCount(any())).thenReturn(1L);
		when(normalOrdersMapper.selectList(any())).thenReturn(List.of(order));
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(orderPromotionsMapper.selectList(any())).thenReturn(List.of());
		when(supplierOrderMapper.selectCount(any())).thenReturn(0L);
	}

	private static NormalOrders unpaidOrder() {
		NormalOrders order = new NormalOrders();
		order.setOrderId(100L);
		order.setCompanyId(1L);
		order.setUserId(9L);
		order.setOrderClass("normal");
		order.setOrderStatus("NOTPAY");
		order.setPayStatus("NOTPAY");
		order.setPayType("wechat");
		order.setPointUse(20);
		order.setUppointUse(0);
		order.setReceiptType("logistics");
		order.setAutoCancelTime(String.valueOf(System.currentTimeMillis() / 1000L - 120));
		return order;
	}

	private static NormalOrdersItems unpaidItem(int num, int delivered, int cancelled) {
		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setOrderId(100L);
		item.setCompanyId(1L);
		item.setUserId(9L);
		item.setItemId(200L);
		item.setNum(num);
		item.setDeliveryItemNum(delivered);
		item.setCancelItemNum(cancelled);
		item.setIsTotalStore(true);
		item.setDistributorId(0L);
		item.setSupplierId(0);
		item.setStorePoolNum(0);
		item.setOrderItemType("normal");
		return item;
	}
}
