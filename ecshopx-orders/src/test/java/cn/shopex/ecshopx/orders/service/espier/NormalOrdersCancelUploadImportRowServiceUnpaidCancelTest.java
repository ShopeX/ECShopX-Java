package cn.shopex.ecshopx.orders.service.espier;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.order.EmployeePurchaseOrderCancelRestorePort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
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
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NormalOrdersCancelUploadImportRowServiceUnpaidCancelTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrdersItems.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), CancelOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderAssociations.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderPromotions.class);
	}

	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private OrderAssociationsMapper orderAssociationsMapper;
	@Mock private CancelOrdersMapper cancelOrdersMapper;
	@Mock private AdminNormalOrderPartialCancelService adminNormalOrderPartialCancelService;
	@Mock private NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock private OrderPromotionsMapper orderPromotionsMapper;
	@Mock private OrderStockResourcePort stockPort;
	@Mock private OrderCouponResourcePort couponPort;
	@Mock private OrderPointResourcePort pointPort;
	@Mock private OrderQuotaResourcePort quotaPort;
	@Mock private EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort;
	@Mock private cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper aftersalesRefundMapper;
	@Mock
	private cn.shopex.ecshopx.common.order.normal.OnlineInventoryRuleConsumerPort
			onlineInventoryRuleConsumerPort;

	@Test
	void unpaidImportCancelWritesCancelQtyAndReleasesResources() {
		long companyId = 1L;
		long orderId = 100L;
		NormalOrders order = unpaidOrder(companyId, orderId);
		NormalOrdersItems item = unpaidItem(companyId, orderId);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersMapper.update(eq(null), any())).thenReturn(1);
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

		OrderResourceLineFactory factory =
				new OrderResourceLineFactory(normalOrdersItemsMapper, onlineInventoryRuleConsumerPort);
		OrderCancelResourceReleaseService releaseService =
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
		NormalOrdersCancelUploadImportRowService service =
				new NormalOrdersCancelUploadImportRowService(
						normalOrdersMapper,
						orderAssociationsMapper,
						cancelOrdersMapper,
						adminNormalOrderPartialCancelService,
						releaseService);

		Map<String, Object> row = new LinkedHashMap<>();
		row.put("order_id", "100");
		row.put("cancel_reason", "buyer changed mind");
		service.acceptRow(companyId, 7L, 0L, 0L, 0L, row, "admin");

		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaUpdateWrapper<NormalOrdersItems>> itemCap =
				ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
		verify(normalOrdersItemsMapper, atLeastOnce()).update(eq(null), itemCap.capture());
		boolean wroteCancelQty = false;
		for (LambdaUpdateWrapper<NormalOrdersItems> wrapper : itemCap.getAllValues()) {
			String sql = String.valueOf(wrapper.getSqlSet()) + wrapper.getParamNameValuePairs();
			if (sql.contains("cancel_item_num") || sql.contains("cancelItemNum")) {
				wroteCancelQty = true;
			}
		}
		assertTrue(wroteCancelQty, "unpaid import cancel must write cancel_item_num");
		assertTrue(item.getCancelItemNum() != null && item.getCancelItemNum() > 0);
		verify(stockPort).releaseStock(eq(companyId), eq(orderId), anyList());
		verify(couponPort).releaseCoupon(companyId, 9L, orderId, false);
		verify(pointPort).releasePoint(companyId, 9L, orderId, 20, false);
		verify(quotaPort).releaseQuota(eq(companyId), eq(9L), eq(orderId), anyList());
	}

	private static NormalOrders unpaidOrder(long companyId, long orderId) {
		NormalOrders order = new NormalOrders();
		order.setOrderId(orderId);
		order.setCompanyId(companyId);
		order.setUserId(9L);
		order.setOrderType("normal");
		order.setOrderClass("normal");
		order.setOrderStatus("NOTPAY");
		order.setPayStatus("NOTPAY");
		order.setPayType("wechat");
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setDeliveryStatus("PENDING");
		order.setReceiptType("logistics");
		order.setPointUse(20);
		order.setPoint(0);
		order.setTotalFee("250");
		order.setShopId(0L);
		order.setDistributorId(0L);
		order.setSupplierId(0);
		return order;
	}

	private static NormalOrdersItems unpaidItem(long companyId, long orderId) {
		NormalOrdersItems item = new NormalOrdersItems();
		item.setId(11L);
		item.setOrderId(orderId);
		item.setCompanyId(companyId);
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
}
