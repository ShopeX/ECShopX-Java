package cn.shopex.ecshopx.orders.service.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.mapper.CancelOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersRelDadaMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceCancelOnOrderCancelService;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleCancelRefundService;
import cn.shopex.ecshopx.point.service.PointMemberCancelOrderReturnPointsService;
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
@DisplayName("预售待付尾款取消走已付审批路径")
class AdminNormalOrderFullCancelServicePresaleDepositPhaseTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), NormalOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderAssociations.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), CancelOrders.class);
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), SupplierOrder.class);
	}

	@Test
	@DisplayName("ADVANCE_PAY 申请取消：WAIT_CHECK + READY 矩阵退款，不当场 CANCEL")
	@SuppressWarnings("unchecked")
	void depositPhaseCancel_createsReadyRefundAndWaitProcess() {
		NormalOrdersMapper normalOrdersMapper = mock(NormalOrdersMapper.class);
		SupplierOrderMapper supplierOrderMapper = mock(SupplierOrderMapper.class);
		CancelOrdersMapper cancelOrdersMapper = mock(CancelOrdersMapper.class);
		OrderAssociationsMapper orderAssociationsMapper = mock(OrderAssociationsMapper.class);
		NormalOrdersRelDadaMapper normalOrdersRelDadaMapper = mock(NormalOrdersRelDadaMapper.class);
		TradeCancelSettingRedisService tradeCancelSettingRedisService = mock(TradeCancelSettingRedisService.class);
		OrderSuccessTradeReadPort orderSuccessTradeReadPort = mock(OrderSuccessTradeReadPort.class);
		AftersalesRefundService aftersalesRefundService = mock(AftersalesRefundService.class);
		NormalOrderStatusUpdateService statusUpdateService = mock(NormalOrderStatusUpdateService.class);
		NormalOrderFullCancelItemStoreRestoreService storeRestore =
				mock(NormalOrderFullCancelItemStoreRestoreService.class);
		OrderPresaleCancelRefundService presaleCancelRefund =
				mock(OrderPresaleCancelRefundService.class);

		NormalOrders order = new NormalOrders();
		order.setOrderId(300L);
		order.setCompanyId(1L);
		order.setUserId(100L);
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setOrderStatus("NOTPAY");
		order.setPayStatus("ADVANCE_PAY");
		order.setIsPresale(true);
		order.setDeliveryStatus("PENDING");
		order.setReceiptType("logistics");
		order.setType(0);
		order.setShopId(1L);
		order.setDistributorId(10L);
		order.setSupplierId(0);
		order.setTotalFee("20000");
		order.setPoint(0);
		order.setPayType("wxpay");
		order.setFreightFee(0);
		order.setFreightType("normal");
		order.setOrderType("normal");
		order.setPresaleSnapshot(
				"{\"presale_type\":\"deposit\",\"deposit_refundable\":true}");

		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersRelDadaMapper.selectOne(any())).thenReturn(null);
		when(tradeCancelSettingRedisService.getCancelSetting(1L)).thenReturn(Map.of("repeat_cancel", false));
		when(cancelOrdersMapper.selectOne(any())).thenReturn(null);
		when(cancelOrdersMapper.insert(any(CancelOrders.class)))
				.thenAnswer(
						inv -> {
							CancelOrders c = inv.getArgument(0);
							c.setCancelId(55L);
							return 1;
						});

		OrderPresaleRefundPolicy.Decision decision =
				new OrderPresaleRefundPolicy.Decision(true, 5700, 300, false, 0, 0, false, true);
		when(presaleCancelRefund.onPayedCancel(eq(order), eq("PENDING"), eq("不想要了"), eq(true)))
				.thenReturn(new OrderPresaleCancelRefundService.Outcome(true, true, decision, true));
		when(presaleCancelRefund.buildReadyRefundSlices(eq(order), eq(decision)))
				.thenReturn(
						List.of(
								new OrderPresaleCancelRefundService.NodeReadyRefundSlice(
										"deposit", 5700, 300, "tid-deposit")));

		Map<String, Object> trade = new LinkedHashMap<>();
		trade.put("trade_id", "tid-deposit");
		trade.put("pay_type", "wxpay");
		trade.put("fee_type", "CNY");
		trade.put("cur_fee_type", "CNY");
		trade.put("cur_fee_rate", 1.0f);
		trade.put("cur_fee_symbol", "￥");
		trade.put("merchant_id", 0L);
		when(orderSuccessTradeReadPort.successTradeByTradeId(1L, "tid-deposit")).thenReturn(Optional.of(trade));

		AdminNormalOrderFullCancelService svc =
				new AdminNormalOrderFullCancelService(
						normalOrdersMapper,
						supplierOrderMapper,
						cancelOrdersMapper,
						orderAssociationsMapper,
						normalOrdersRelDadaMapper,
						tradeCancelSettingRedisService,
						orderSuccessTradeReadPort,
						aftersalesRefundService,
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
						presaleCancelRefund,
						mock(cn.shopex.ecshopx.orders.service.offline.OfflinePaymentMarkCanceledOnOrderCancelService.class));

		Map<String, Object> result =
				svc.execute(1L, "shop", 0L, 0L, 100L, "13800000000", 300L, "不想要了", Map.of(), "shop");

		assertThat(result.get("refund_status")).isEqualTo("WAIT_CHECK");
		assertThat(result.get("progress")).isEqualTo(0);

		verify(statusUpdateService).applyStatusUpdate(1L, 300L, 0L, null, "WAIT_PROCESS");
		verify(storeRestore, never()).restoreOnCancelSuccess(any(Long.class), any(Long.class), any(Long.class));
		verify(presaleCancelRefund, never()).onNotPayCancel(any(), any());

		ArgumentCaptor<Map<String, Object>> refundCaptor = ArgumentCaptor.forClass(Map.class);
		verify(aftersalesRefundService).createRefund(refundCaptor.capture());
		assertThat(refundCaptor.getValue().get("refund_fee")).isEqualTo(5700);
		assertThat(refundCaptor.getValue().get("refund_point")).isEqualTo(300);
		assertThat(refundCaptor.getValue().get("refund_status")).isEqualTo("READY");
	}

	@Test
	@DisplayName("全款预售已付待发货取消：WAIT_CHECK + READY，不走售后自动退")
	@SuppressWarnings("unchecked")
	void fullPayedCancel_createsReadyRefundAndWaitProcess() {
		NormalOrdersMapper normalOrdersMapper = mock(NormalOrdersMapper.class);
		CancelOrdersMapper cancelOrdersMapper = mock(CancelOrdersMapper.class);
		OrderAssociationsMapper orderAssociationsMapper = mock(OrderAssociationsMapper.class);
		NormalOrdersRelDadaMapper normalOrdersRelDadaMapper = mock(NormalOrdersRelDadaMapper.class);
		TradeCancelSettingRedisService tradeCancelSettingRedisService = mock(TradeCancelSettingRedisService.class);
		OrderSuccessTradeReadPort orderSuccessTradeReadPort = mock(OrderSuccessTradeReadPort.class);
		AftersalesRefundService aftersalesRefundService = mock(AftersalesRefundService.class);
		NormalOrderStatusUpdateService statusUpdateService = mock(NormalOrderStatusUpdateService.class);
		OrderPresaleCancelRefundService presaleCancelRefund = mock(OrderPresaleCancelRefundService.class);

		NormalOrders order = new NormalOrders();
		order.setOrderId(301L);
		order.setCompanyId(1L);
		order.setUserId(100L);
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setOrderStatus("PAYED");
		order.setPayStatus("PAYED");
		order.setIsPresale(true);
		order.setDeliveryStatus("PENDING");
		order.setReceiptType("logistics");
		order.setType(0);
		order.setShopId(1L);
		order.setDistributorId(10L);
		order.setSupplierId(0);
		order.setTotalFee("100");
		order.setPoint(0);
		order.setPayType("wxpay");
		order.setFreightFee(0);
		order.setFreightType("normal");
		order.setOrderType("normal");
		order.setPresaleSnapshot("{\"presale_type\":\"full\"}");

		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		when(normalOrdersRelDadaMapper.selectOne(any())).thenReturn(null);
		when(tradeCancelSettingRedisService.getCancelSetting(1L)).thenReturn(Map.of("repeat_cancel", false));
		when(cancelOrdersMapper.selectOne(any())).thenReturn(null);
		when(cancelOrdersMapper.insert(any(CancelOrders.class)))
				.thenAnswer(
						inv -> {
							CancelOrders c = inv.getArgument(0);
							c.setCancelId(56L);
							return 1;
						});

		OrderPresaleRefundPolicy.Decision decision =
				new OrderPresaleRefundPolicy.Decision(false, 0, 0, true, 100, 0, false, true);
		when(presaleCancelRefund.onPayedCancel(eq(order), eq("PENDING"), eq("不想要了"), eq(true)))
				.thenReturn(new OrderPresaleCancelRefundService.Outcome(true, true, decision, true));
		when(presaleCancelRefund.buildReadyRefundSlices(eq(order), eq(decision)))
				.thenReturn(
						List.of(
								new OrderPresaleCancelRefundService.NodeReadyRefundSlice(
										"full", 100, 0, "tid-full")));

		Map<String, Object> trade = new LinkedHashMap<>();
		trade.put("trade_id", "tid-full");
		trade.put("pay_type", "wxpay");
		trade.put("fee_type", "CNY");
		trade.put("cur_fee_type", "CNY");
		trade.put("cur_fee_rate", 1.0f);
		trade.put("cur_fee_symbol", "￥");
		trade.put("merchant_id", 0L);
		when(orderSuccessTradeReadPort.successTradeByTradeId(1L, "tid-full")).thenReturn(Optional.of(trade));

		AdminNormalOrderFullCancelService svc =
				new AdminNormalOrderFullCancelService(
						normalOrdersMapper,
						mock(SupplierOrderMapper.class),
						cancelOrdersMapper,
						orderAssociationsMapper,
						normalOrdersRelDadaMapper,
						tradeCancelSettingRedisService,
						orderSuccessTradeReadPort,
						aftersalesRefundService,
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
						mock(NormalOrderFullCancelItemStoreRestoreService.class),
						statusUpdateService,
						mock(PlatformSelfSubCancelSupport.class),
						mock(NormalOrderCancelDiscountRestoreService.class),
						presaleCancelRefund,
						mock(cn.shopex.ecshopx.orders.service.offline.OfflinePaymentMarkCanceledOnOrderCancelService.class));

		Map<String, Object> result =
				svc.execute(1L, "shop", 0L, 0L, 100L, "13800000000", 301L, "不想要了", Map.of(), "shop");

		assertThat(result.get("refund_status")).isEqualTo("WAIT_CHECK");
		verify(statusUpdateService).applyStatusUpdate(1L, 301L, 0L, null, "WAIT_PROCESS");

		ArgumentCaptor<Map<String, Object>> refundCaptor = ArgumentCaptor.forClass(Map.class);
		verify(aftersalesRefundService).createRefund(refundCaptor.capture());
		assertThat(refundCaptor.getValue().get("refund_fee")).isEqualTo(100);
		assertThat(refundCaptor.getValue().get("refund_status")).isEqualTo("READY");
		assertThat(refundCaptor.getValue().get("refund_type")).isEqualTo("1");
	}
}
