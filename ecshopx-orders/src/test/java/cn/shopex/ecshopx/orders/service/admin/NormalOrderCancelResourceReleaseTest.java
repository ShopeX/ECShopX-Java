package cn.shopex.ecshopx.orders.service.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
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
						employeePurchaseOrderCancelRestorePort);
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
		when(quotaPort.hasUnreleasedQuota(1L, 100L)).thenReturn(true);
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt()))
				.thenAnswer(invocation -> ((cn.shopex.ecshopx.common.resource.OrderResourceLine) invocation.getArgument(1)).getQty());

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
		when(stockPort.sharesFrozenPool(eq(1L), any(), any())).thenReturn(true);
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
		verify(normalOrdersItemsMapper).update(eq(null), cap.capture());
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
		when(couponPort.hasUnreleasedCoupon(1L, 9L, 100L, false)).thenReturn(true);

		cronService.scheduleCancelOrders();

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		verify(normalOrdersMapper, times(2)).selectCount(cap.capture());
		String leftoverSql =
				String.valueOf(cap.getAllValues().get(1).getSqlSegment())
						+ String.valueOf(cap.getAllValues().get(1).getParamNameValuePairs());
		org.junit.jupiter.api.Assertions.assertTrue(leftoverSql.contains("shopadmin"));
		verify(couponPort).releaseCoupon(1L, 9L, 100L, false);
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
		when(quotaPort.hasUnreleasedQuota(1L, 100L)).thenReturn(true);
		when(stockPort.leftoverReleaseQty(eq(1L), any(), anyInt()))
				.thenAnswer(invocation -> ((cn.shopex.ecshopx.common.resource.OrderResourceLine) invocation.getArgument(1)).getQty());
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

		releaseService.releaseAlreadyCanceledQty(1L, 100L, Map.of(11L, 1));

		verify(stockPort, times(1)).releaseStock(eq(1L), eq(100L), anyList());
		verify(quotaPort, times(2)).releaseQuota(eq(1L), eq(9L), eq(100L), anyList());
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
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		cronService.scheduleCancelOrders();

		verify(normalOrdersItemsMapper).update(eq(null), any());
		verify(stockPort).releaseStock(eq(1L), eq(100L), anyList());
		verify(couponPort).releaseCoupon(1L, 9L, 100L, false);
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
		verify(employeePurchaseOrderCancelRestorePort).restoreOnOrderCancel(100L, 1L);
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
