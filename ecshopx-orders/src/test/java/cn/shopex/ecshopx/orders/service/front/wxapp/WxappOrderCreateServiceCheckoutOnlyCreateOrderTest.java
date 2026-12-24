package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.SendPayOrdersRemindJobDispatchPublisher;
import cn.shopex.ecshopx.common.distribution.DistributorGetInfoSimpleByDistributorIdPort;
import cn.shopex.ecshopx.common.distribution.DistributorWhiteListCheckUserValidPort;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.orders.service.epidemic.OrderEpidemicRegisterValidateService;
import cn.shopex.ecshopx.orders.service.epidemic.OrderEpidemicRegisterWxappAfterOrderService;
import cn.shopex.ecshopx.orders.service.payment.OrdersPaymentDoPaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappOrderCreateServiceCheckoutOnlyCreateOrderTest {

	@Mock private WxappOrderSourceFromResolveService wxappOrderSourceFromResolveService;
	@Mock private WxappOrderClientIpResolveService wxappOrderClientIpResolveService;
	@Mock private OrderEpidemicRegisterValidateService orderEpidemicRegisterValidateService;
	@Mock private OrderEpidemicRegisterWxappAfterOrderService orderEpidemicRegisterWxappAfterOrderService;
	@Mock private WxappOrderSalespersonResolveService wxappOrderSalespersonResolveService;
	@Mock private WxappOrderTypeRegistry wxappOrderTypeRegistry;
	@Mock private MemberAccountService memberAccountService;
	@Mock private OrdersPaymentDoPaymentService ordersPaymentDoPaymentService;
	@Mock private DistributorGetInfoSimpleByDistributorIdPort distributorGetInfoSimpleByDistributorIdPort;
	@Mock private CompanyDefaultCurrencyService companyDefaultCurrencyService;
	@Mock private DistributorWhiteListCheckUserValidPort distributorWhiteListCheckUserValidPort;
	@Mock private ObjectMapper objectMapper;
	@Mock private SendPayOrdersRemindJobDispatchPublisher sendPayOrdersRemindJobDispatchPublisher;
	@Mock private OrderProcessLogPublishPort orderProcessLogPublishPort;
	@Mock private WxappOrderNewCreateResponsePayFieldsEnricher wxappOrderNewCreateResponsePayFieldsEnricher;
	@Mock private HttpServletRequest httpServletRequest;

	private WxappOrderCreateService service;

	@BeforeEach
	void setUp() {
		service =
				new WxappOrderCreateService(
						wxappOrderSourceFromResolveService,
						wxappOrderClientIpResolveService,
						orderEpidemicRegisterValidateService,
						orderEpidemicRegisterWxappAfterOrderService,
						wxappOrderSalespersonResolveService,
						wxappOrderTypeRegistry,
						memberAccountService,
						ordersPaymentDoPaymentService,
						distributorGetInfoSimpleByDistributorIdPort,
						companyDefaultCurrencyService,
						distributorWhiteListCheckUserValidPort,
						objectMapper,
						sendPayOrdersRemindJobDispatchPublisher,
						orderProcessLogPublishPort,
						wxappOrderNewCreateResponsePayFieldsEnricher);
		when(wxappOrderSourceFromResolveService.resolve(any(Long.class), any(), any()))
				.thenReturn("wxapp");
		when(wxappOrderClientIpResolveService.resolve(any())).thenReturn("127.0.0.1");
		CurrencyExchangeRate rate = new CurrencyExchangeRate();
		rate.setCurrency("CNY");
		rate.setRate(1.0);
		rate.setSymbol("￥");
		when(companyDefaultCurrencyService.getCur(any(Long.class))).thenReturn(rate);
	}

	@Test
	void checkoutOnlyCreateOrderReturnsPayloadWithoutPayOrEpidemicRegister() throws Exception {
		Map<String, Object> epidemic = Map.of("name", "tester");
		when(objectMapper.readValue(any(String.class), any(com.fasterxml.jackson.core.type.TypeReference.class)))
				.thenReturn(epidemic);

		LinkedHashMap<String, Object> checkoutResult = new LinkedHashMap<>();
		checkoutResult.put("order_created", false);
		checkoutResult.put("order_id", "1001");
		checkoutResult.put("pay_type", "wxpay");
		checkoutResult.put("total_fee", 1990);
		checkoutResult.put("snapshot_id", 11L);
		checkoutResult.put("title", "结算商品");
		checkoutResult.put("items", List.of(Map.of("item_id", 1, "num", 1)));
		checkoutResult.put("discount_fee", 0);
		checkoutResult.put("freight_fee", 100);
		checkoutResult.put("pay_status", "NOTPAY");
		checkoutResult.put("pay_fee", 1990);
		checkoutResult.put(
				"checkout_params",
				Map.of("order_type", "normal", "company_id", 1L, "user_id", 9L, "pay_type", "wxpay"));
		checkoutResult.put(
				"checkout_order_data",
				Map.of("total_fee", 1990, "items", List.of(Map.of("item_id", 1, "num", 1))));
		when(wxappOrderTypeRegistry.create(any())).thenReturn(checkoutResult);

		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.put("company_id", 1L);
		merged.put("user_id", 9L);
		merged.put("order_type", "normal");
		merged.put("pay_type", "wxpay");
		merged.put("epidemic_register_info", "{\"name\":\"tester\"}");
		Map<String, Object> auth = Map.of("user_id", 9L, "company_id", 1L);

		Map<String, Object> out = service.createOrder(httpServletRequest, merged, auth);

		verify(orderEpidemicRegisterWxappAfterOrderService, never()).run(any(), any());
		verify(ordersPaymentDoPaymentService, never()).doPayment(any(), any(), any(Boolean.class));
		verify(orderProcessLogPublishPort, never()).publish(any());
		assertEquals(false, out.get("order_created"));
		assertFalse(out.containsKey("trade_id"));
		assertFalse(out.containsKey("checkout_params"));
		assertFalse(out.containsKey("checkout_order_data"));
		assertFalse(out.containsKey("snapshot_id"));
		assertFalse(out.containsKey("title"));
		assertFalse(out.containsKey("items"));
		assertFalse(out.containsKey("discount_fee"));
		assertFalse(out.containsKey("freight_fee"));
		assertFalse(out.containsKey("pay_status"));
		assertFalse(out.containsKey("pay_fee"));
		verify(wxappOrderNewCreateResponsePayFieldsEnricher, never()).enrich(anyLong(), any());
	}
}