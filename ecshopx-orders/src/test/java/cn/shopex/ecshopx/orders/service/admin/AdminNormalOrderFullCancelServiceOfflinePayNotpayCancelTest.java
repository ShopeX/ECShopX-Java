package cn.shopex.ecshopx.orders.service.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.service.AftersalesRefundService;
import cn.shopex.ecshopx.common.dispatch.JushuitanTradeCancelDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.NormalOrderCancelDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeUpdateDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.TradeRefundDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WdtErpTradeCancelDispatchPublisher;
import cn.shopex.ecshopx.common.port.localdelivery.DadaLocalDeliveryFormalCancelOrderPort;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.common.port.order.OrderSuccessTradeReadPort;
import cn.shopex.ecshopx.companys.service.setting.TradeCancelSettingRedisService;
import cn.shopex.ecshopx.orders.domain.CancelOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.CancelOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersRelDadaMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceCancelOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.offline.OfflinePaymentMarkCanceledOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleCancelRefundService;
import cn.shopex.ecshopx.point.service.PointMemberCancelOrderReturnPointsService;
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
@DisplayName("NOTPAY 线下转账整单取消同步凭证已取消")
class AdminNormalOrderFullCancelServiceOfflinePayNotpayCancelTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), CancelOrders.class);
	}

	@Test
	void notPayOfflineCancel_marksPendingOfflinePaymentCanceled() {
		NormalOrdersMapper normalOrdersMapper = mock(NormalOrdersMapper.class);
		CancelOrdersMapper cancelOrdersMapper = mock(CancelOrdersMapper.class);
		NormalOrdersRelDadaMapper normalOrdersRelDadaMapper = mock(NormalOrdersRelDadaMapper.class);
		NormalOrderStatusUpdateService statusUpdateService = mock(NormalOrderStatusUpdateService.class);
		OfflinePaymentMarkCanceledOnOrderCancelService offlineMarkCanceled =
				mock(OfflinePaymentMarkCanceledOnOrderCancelService.class);
		NormalOrderFullCancelItemStoreRestoreService storeRestore =
				mock(NormalOrderFullCancelItemStoreRestoreService.class);

		NormalOrders order = new NormalOrders();
		order.setOrderId(200L);
		order.setCompanyId(38L);
		order.setUserId(100L);
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setOrderStatus("NOTPAY");
		order.setDeliveryStatus("PENDING");
		order.setReceiptType("logistics");
		order.setType(0);
		order.setPayType("offline_pay");
		order.setShopId(0L);
		order.setDistributorId(269L);
		order.setSupplierId(0);
		order.setTotalFee("250");
		order.setPoint(0);

		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersRelDadaMapper.selectOne(any())).thenReturn(null);
		when(statusUpdateService.applyStatusUpdate(eq(38L), eq(200L), eq(0L), eq("CANCEL"), eq("SUCCESS")))
				.thenReturn(true);
		when(cancelOrdersMapper.insert(any(CancelOrders.class)))
				.thenAnswer(
						inv -> {
							CancelOrders c = inv.getArgument(0);
							c.setCancelId(1L);
							return 1;
						});

		AdminNormalOrderFullCancelService svc =
				new AdminNormalOrderFullCancelService(
						normalOrdersMapper,
						mock(SupplierOrderMapper.class),
						cancelOrdersMapper,
						mock(OrderAssociationsMapper.class),
						normalOrdersRelDadaMapper,
						mock(TradeCancelSettingRedisService.class),
						mock(OrderSuccessTradeReadPort.class),
						mock(AftersalesRefundService.class),
						mock(PointMemberCancelOrderReturnPointsService.class),
						mock(OrderInvoiceCancelOnOrderCancelService.class),
						mock(DadaLocalDeliveryFormalCancelOrderPort.class),
						mock(ApplicationEventPublisher.class),
						mock(OrderProcessLogPublishPort.class),
						mock(PointMemberMinusOrderUppointsService.class),
						mock(JushuitanTradeCancelDispatchPublisher.class),
						mock(WdtErpTradeCancelDispatchPublisher.class),
						mock(NormalOrderCancelDispatchPublisher.class),
						mock(TradeRefundDispatchPublisher.class),
						mock(ThirdPartyTradeUpdateDispatchPublisher.class),
						storeRestore,
						statusUpdateService,
						mock(PlatformSelfSubCancelSupport.class),
						mock(NormalOrderCancelDiscountRestoreService.class),
						mock(OrderPresaleCancelRefundService.class),
						offlineMarkCanceled);

		svc.execute(38L, "admin", 1L, 0L, 100L, "", 200L, "客户现在不想购买", Map.of(), "shop");

		verify(offlineMarkCanceled).markCanceledIfPending(38L, 200L);
	}
}