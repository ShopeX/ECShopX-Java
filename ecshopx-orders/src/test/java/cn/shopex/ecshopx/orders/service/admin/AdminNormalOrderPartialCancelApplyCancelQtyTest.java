package cn.shopex.ecshopx.orders.service.admin;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.service.AftersalesShopPartialCancelCreateService;
import cn.shopex.ecshopx.common.dispatch.SendAfterSaleWaitDealNoticeJobDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.AftersalesPresaleRefundScopePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminNormalOrderPartialCancelApplyCancelQtyTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
	}

	@Mock NormalOrdersMapper normalOrdersMapper;
	@Mock NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock SupplierOrderMapper supplierOrderMapper;
	@Mock AftersalesShopPartialCancelCreateService aftersalesShopPartialCancelCreateService;
	@Mock OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;
	@Mock SendAfterSaleWaitDealNoticeJobDispatchPublisher noticePublisher;
	@Mock PlatformSelfSubCancelSupport platformSelfSubCancelSupport;
	@Mock PartialDeliveryFulfillmentReconcileService partialDeliveryFulfillmentReconcileService;
	@Mock AftersalesPresaleRefundScopePort aftersalesPresaleRefundScopePort;

	@InjectMocks AdminNormalOrderPartialCancelService adminNormalOrderPartialCancelService;

	@Test
	void partialCancelApplyDoesNotIncreaseCancelItemNumPastRemainingFreeze() {
		long companyId = 1L;
		long orderId = 100L;
		long userId = 9L;

		NormalOrders order = new NormalOrders();
		order.setCompanyId(companyId);
		order.setOrderId(orderId);
		order.setUserId(userId);
		order.setOrderStatus("PAYED");
		order.setDeliveryStatus("PARTAIL");
		order.setType(0);
		order.setSupplierId(0);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setCompanyId(companyId);
		item.setOrderId(orderId);
		item.setSupplierId(0);
		item.setNum(2);
		item.setDeliveryItemNum(1);
		item.setCancelItemNum(1);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.selectOne(any())).thenReturn(item);
		when(normalOrdersItemsMapper.update(any(), any())).thenReturn(0);
		when(aftersalesPresaleRefundScopePort.resolveScope(companyId, orderId)).thenReturn(Optional.empty());

		Map<String, Object> createOut = new LinkedHashMap<>();
		createOut.put("aftersales_bn", 202610099999L);
		createOut.put("refund_fee", 0);
		createOut.put("refund_point", 0);
		when(aftersalesShopPartialCancelCreateService.createForShopPartialCancel(
						eq(companyId),
						eq(orderId),
						eq(userId),
						eq(0L),
						eq("shop"),
						eq(1L),
						eq("买家取消"),
						any(),
						any(),
						any()))
				.thenReturn(createOut);

		assertThrows(
				ResourceException.class,
				() ->
						adminNormalOrderPartialCancelService.execute(
								companyId, "shop", 1L, 0L, userId, orderId, "买家取消"));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrdersItems>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersItemsMapper).update(eq(null), cap.capture());
		String sql =
				String.valueOf(cap.getValue().getSqlSegment())
						+ String.valueOf(cap.getValue().getParamNameValuePairs())
						+ cap.getValue().getSqlSet();
		assertTrue(sql.contains("delivery_item_num") || sql.contains("IFNULL(num,0)"));
		verify(partialDeliveryFulfillmentReconcileService, never())
				.reconcileIfFullyProcessed(eq(companyId), eq(orderId));
	}

	@Test
	void partialCancelApplyTreatsNullCancelAndDeliveryQtyAsZero() {
		long companyId = 1L;
		long orderId = 100L;
		long userId = 9L;

		NormalOrders order = new NormalOrders();
		order.setCompanyId(companyId);
		order.setOrderId(orderId);
		order.setUserId(userId);
		order.setOrderStatus("PAYED");
		order.setDeliveryStatus("PARTAIL");
		order.setType(0);
		order.setSupplierId(0);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setCompanyId(companyId);
		item.setOrderId(orderId);
		item.setSupplierId(0);
		item.setNum(2);
		item.setDeliveryItemNum(null);
		item.setCancelItemNum(null);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.selectOne(any())).thenReturn(item);
		when(normalOrdersItemsMapper.update(any(), any()))
				.thenAnswer(
						invocation -> {
							LambdaUpdateWrapper<NormalOrdersItems> wrapper = invocation.getArgument(1);
							String sql = String.valueOf(wrapper.getSqlSegment());
							boolean cancelNullSafe =
									sql.contains("IFNULL(cancel_item_num,0) =")
											|| sql.contains("IFNULL(cancel_item_num, 0) =");
							boolean deliveryNullSafe =
									sql.contains("IFNULL(delivery_item_num,0) =")
											|| sql.contains("IFNULL(delivery_item_num, 0) =");
							return cancelNullSafe && deliveryNullSafe ? 1 : 0;
						});
		when(aftersalesPresaleRefundScopePort.resolveScope(companyId, orderId)).thenReturn(Optional.empty());
		when(orderValiditySettingRedisReadService.readPlatformSetting(companyId))
				.thenReturn(Map.of("auto_aftersales", false));

		Map<String, Object> createOut = new LinkedHashMap<>();
		createOut.put("aftersales_bn", 202610099999L);
		createOut.put("refund_fee", 0);
		createOut.put("refund_point", 0);
		when(aftersalesShopPartialCancelCreateService.createForShopPartialCancel(
						eq(companyId),
						eq(orderId),
						eq(userId),
						eq(0L),
						eq("shop"),
						eq(1L),
						eq("买家取消"),
						any(),
						any(),
						any()))
				.thenReturn(createOut);

		adminNormalOrderPartialCancelService.execute(
				companyId, "shop", 1L, 0L, userId, orderId, "买家取消");

		verify(normalOrdersItemsMapper).update(eq(null), any());
	}

	@Test
	void partialCancelApplyDoesNotWriteCancelResourcePending() {
		long companyId = 1L;
		long orderId = 100L;
		long userId = 9L;

		NormalOrders order = new NormalOrders();
		order.setCompanyId(companyId);
		order.setOrderId(orderId);
		order.setUserId(userId);
		order.setOrderStatus("PAYED");
		order.setDeliveryStatus("PARTAIL");
		order.setType(0);
		order.setSupplierId(0);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setCompanyId(companyId);
		item.setOrderId(orderId);
		item.setSupplierId(0);
		item.setNum(2);
		item.setDeliveryItemNum(1);
		item.setCancelItemNum(0);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));
		when(normalOrdersItemsMapper.selectOne(any())).thenReturn(item);
		when(normalOrdersItemsMapper.update(any(), any())).thenReturn(1);
		when(aftersalesPresaleRefundScopePort.resolveScope(companyId, orderId)).thenReturn(Optional.empty());
		when(orderValiditySettingRedisReadService.readPlatformSetting(companyId))
				.thenReturn(Map.of("auto_aftersales", false));

		Map<String, Object> createOut = new LinkedHashMap<>();
		createOut.put("aftersales_bn", 202610099999L);
		createOut.put("refund_fee", 0);
		createOut.put("refund_point", 0);
		when(aftersalesShopPartialCancelCreateService.createForShopPartialCancel(
						eq(companyId),
						eq(orderId),
						eq(userId),
						eq(0L),
						eq("shop"),
						eq(1L),
						eq("买家取消"),
						any(),
						any(),
						any()))
				.thenReturn(createOut);

		adminNormalOrderPartialCancelService.execute(
				companyId, "shop", 1L, 0L, userId, orderId, "买家取消");

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrders>> cap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersMapper, org.mockito.Mockito.atLeast(0)).update(eq(null), cap.capture());
		for (LambdaUpdateWrapper<NormalOrders> wrapper : cap.getAllValues()) {
			String sql = String.valueOf(wrapper.getSqlSet()) + wrapper.getParamNameValuePairs();
			org.junit.jupiter.api.Assertions.assertFalse(
					sql.contains("cancel_resource_pending"),
					"unapproved partial cancel apply must not write cancel_resource_pending");
		}
	}
}
