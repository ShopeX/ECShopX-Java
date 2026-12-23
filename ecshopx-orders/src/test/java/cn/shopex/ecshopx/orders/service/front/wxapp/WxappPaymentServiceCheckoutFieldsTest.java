package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.deposit.service.DepositTradeWxappPaymentService;
import cn.shopex.ecshopx.members.mapper.MembersAssociationsMapper;
import cn.shopex.ecshopx.members.mapper.WechatUsersMapper;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.mapper.DistributionDistributorPeekMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderDetailService;
import cn.shopex.ecshopx.orders.service.admin.OrderAssociationEffectiveTypeService;
import cn.shopex.ecshopx.orders.service.payment.OrderPrescriptionPaymentGuardService;
import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentDoPaymentService;
import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentTradeQueryService;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleWxappPayFeeService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappPaymentServiceCheckoutFieldsTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, OrderAssociations.class);
	}

	@Mock private DepositTradeWxappPaymentService depositTradeWxappPaymentService;
	@Mock private OrderAssociationsMapper orderAssociationsMapper;
	@Mock private OrderAssociationEffectiveTypeService orderAssociationEffectiveTypeService;
	@Mock private AdminNormalOrderDetailService adminNormalOrderDetailService;
	@Mock private OrderPrescriptionPaymentGuardService orderPrescriptionPaymentGuardService;
	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private DistributionDistributorPeekMapper distributionDistributorPeekMapper;
	@Mock private MembersAssociationsMapper membersAssociationsMapper;
	@Mock private WechatUsersMapper wechatUsersMapper;
	@Mock private OrderPresaleWxappPayFeeService orderPresaleWxappPayFeeService;
	@Mock private OrdersPaymentDoPaymentService ordersPaymentDoPaymentService;
	@Mock private OrdersPaymentTradeQueryService ordersPaymentTradeQueryService;

	@Captor private ArgumentCaptor<Map<String, Object>> paymentDataCaptor;

	private WxappPaymentService service;

	@BeforeEach
	void setUp() {
		service =
				new WxappPaymentService(
						depositTradeWxappPaymentService,
						orderAssociationsMapper,
						orderAssociationEffectiveTypeService,
						adminNormalOrderDetailService,
						orderPrescriptionPaymentGuardService,
						normalOrdersMapper,
						distributionDistributorPeekMapper,
						ordersPaymentDoPaymentService,
						ordersPaymentTradeQueryService,
						membersAssociationsMapper,
						wechatUsersMapper,
						orderPresaleWxappPayFeeService);
	}

	@Test
	void copyCheckoutPayFieldsCopiesKnownKeysOnly() {
		Map<String, Object> source = new LinkedHashMap<>();
		source.put("checkout_params", Map.of("items", List.of(Map.of("item_id", 1, "num", 2))));
		source.put("checkout_order_data", Map.of("fingerprint", "A"));
		source.put("checkout_action", "continue_pay");
		source.put("old_order_id", "100");
		source.put("ignored", "x");
		Map<String, Object> target = new LinkedHashMap<>();
		WxappPaymentService.copyCheckoutPayFields(source, target);
		assertThat(target)
				.containsEntry("checkout_action", "continue_pay")
				.containsEntry("old_order_id", "100")
				.containsKeys("checkout_params", "checkout_order_data")
				.doesNotContainKey("ignored");
	}

	@Test
	void doPaymentForwardsCheckoutFieldsToOrdersPayment() {
		HttpServletRequest request = mock(HttpServletRequest.class);
		LinkedHashMap<String, Object> auth = new LinkedHashMap<>();
		auth.put("company_id", 1L);
		auth.put("user_id", 9L);
		auth.put("open_id", "openid-1");
		auth.put("wxapp_appid", "wxapp-1");
		when(request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR)).thenReturn(auth);
		when(ordersPaymentDoPaymentService.doPayment(any(), paymentDataCaptor.capture(), eq(false)))
				.thenReturn(Map.of());

		Map<String, Object> query = new LinkedHashMap<>();
		query.put("pay_type", "wxpay");
		query.put("total_fee", "9900");
		query.put("checkout_params", Map.of());
		query.put("checkout_order_data", Map.of("total_fee", 9900));
		query.put("checkout_action", "view_old_order");
		query.put("old_order_id", "20261223001");

		service.doPayment(request, query);

		Map<String, Object> forwarded = paymentDataCaptor.getValue();
		assertThat(forwarded)
				.containsEntry("checkout_action", "view_old_order")
				.containsEntry("old_order_id", "20261223001")
				.containsKeys("checkout_params", "checkout_order_data");
		verify(ordersPaymentDoPaymentService).doPayment(eq(auth), any(), eq(false));
	}

	@Test
	void paymentWithoutOrderIdAndCheckoutPayloadsDelegatesToDoPaymentWithoutAssociationLookup() {
		LinkedHashMap<String, Object> auth = new LinkedHashMap<>();
		auth.put("company_id", 1L);
		auth.put("user_id", 9L);
		auth.put("open_id", "oid");
		auth.put("wxapp_appid", "wxa");

		when(ordersPaymentDoPaymentService.doPayment(any(), paymentDataCaptor.capture(), eq(false)))
				.thenReturn(Map.of("trade_id", "T1"));

		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("pay_type", "wxpay");
		merged.put("checkout_params", Map.of("items", List.of()));
		merged.put("checkout_order_data", Map.of("total_fee", 8800, "pay_fee", 8800));
		merged.put("checkout_action", "continue_pay");

		service.payment(mock(HttpServletRequest.class), merged, auth);

		verify(orderAssociationsMapper, never()).selectOne(any());
		verify(adminNormalOrderDetailService, never()).buildOrderBundle(anyLong(), anyString(), anyBoolean());
		Map<String, Object> data = paymentDataCaptor.getValue();
		assertThat(data)
				.containsEntry("company_id", 1L)
				.containsEntry("user_id", 9L)
				.containsEntry("pay_type", "wxpay")
				.containsEntry("pay_fee", 8800)
				.containsEntry("total_fee", 8800)
				.containsEntry("open_id", "oid")
				.containsEntry("wxa_appid", "wxa")
				.containsEntry("checkout_action", "continue_pay")
				.containsKeys("checkout_params", "checkout_order_data");
		assertThat(data.get("order_id")).satisfies(
				oid -> assertThat(String.valueOf(oid).trim()).isIn("", "0"));
	}

	@Test
	void paymentWithFormalOrderIdStillUsesAssociationPathDespiteCheckoutFields() {
		long orderId = 5001L;
		LinkedHashMap<String, Object> auth = new LinkedHashMap<>();
		auth.put("company_id", 1L);

		OrderAssociations assoc = new OrderAssociations();
		assoc.setCompanyId(1L);
		assoc.setOrderId(orderId);
		assoc.setOrderStatus("NOTPAY");
		assoc.setOrderType("normal");
		assoc.setOrderClass("normal");
		assoc.setUserId(9L);

		NormalOrders normalOrder = new NormalOrders();
		normalOrder.setCompanyId(1L);
		normalOrder.setOrderId(orderId);
		normalOrder.setTotalFee("8800");

		when(orderAssociationsMapper.selectOne(any())).thenReturn(assoc);
		when(orderAssociationEffectiveTypeService.effectiveOrderType(assoc)).thenReturn("normal");
		Map<String, Object> orderInfo = new LinkedHashMap<>();
		orderInfo.put("user_id", 9L);
		orderInfo.put("total_fee", "8800");
		orderInfo.put("title", "t");
		when(adminNormalOrderDetailService.buildOrderBundle(eq(1L), eq(Long.toString(orderId)), eq(false)))
				.thenReturn(Map.of("orderInfo", orderInfo));
		when(normalOrdersMapper.selectOne(any())).thenReturn(normalOrder);
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		when(ordersPaymentDoPaymentService.doPayment(any(), any(), eq(false)))
				.thenReturn(new LinkedHashMap<>());

		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("order_id", Long.toString(orderId));
		merged.put("pay_type", "wxpay");
		merged.put("checkout_params", Map.of());
		merged.put("checkout_order_data", Map.of("total_fee", 8800));

		service.payment(mock(HttpServletRequest.class), merged, auth);

		verify(adminNormalOrderDetailService).buildOrderBundle(1L, Long.toString(orderId), false);
		verify(orderPrescriptionPaymentGuardService)
				.assertOrderPrescriptionAllowsPay(anyLong(), anyString(), any());
	}

	@Test
	void doPaymentWithoutPoiidWhenCheckoutPayloadsPresent() {
		HttpServletRequest request = mock(HttpServletRequest.class);
		LinkedHashMap<String, Object> auth = new LinkedHashMap<>();
		auth.put("company_id", 1L);
		auth.put("user_id", 9L);
		auth.put("open_id", "openid-1");
		auth.put("wxapp_appid", "wxapp-1");
		when(request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR)).thenReturn(auth);
		when(ordersPaymentDoPaymentService.doPayment(any(), paymentDataCaptor.capture(), eq(false)))
				.thenReturn(Map.of());

		Map<String, Object> query = new LinkedHashMap<>();
		query.put("pay_type", "adapay");
		query.put("pay_channel", "wx_lite");
		query.put("checkout_params", Map.of());
		query.put("checkout_order_data", Map.of("total_fee", 5000, "pay_fee", 5000));

		service.doPayment(request, query);

		verify(ordersPaymentDoPaymentService).doPayment(eq(auth), any(), eq(false));
		assertThat(paymentDataCaptor.getValue()).containsEntry("pay_type", "adapay").containsEntry("pay_channel", "wx_lite");
	}
}