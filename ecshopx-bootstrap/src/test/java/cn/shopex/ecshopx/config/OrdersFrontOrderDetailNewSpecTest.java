package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.WxappOrderController;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutCashierViewService;
import cn.shopex.ecshopx.orders.service.epidemic.OrderEpidemicRegisterFrontDelService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappEpidemicRegisterInfoService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappEpidemicRegisterMixedCatsService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappFrontSelfDeliveryMutationService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappGroupOrderDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappGroupOrderListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappNormalOrderConfirmReceiptService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOfflinePaymentUpdateVoucherService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOfflinePaymentUploadVoucherService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderBindUserOrderService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCancelService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCountOrderAndRightsLogService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCountOrdersService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCreateService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDeliveryService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDetailNewService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderFreightFeeService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderJsPayConfigService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderOfflineBackaccountService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderPickupCodeService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderTrackerPullService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderZitiQrCodeService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 订单详情新（GET /api/v1/h5app/wxapp/order_new/{order_id}）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、path order_id 必填、GET 无 requestBody、
 * data oneOf 订单摘要 12 键（invoice_record allOf 复用 OrdersFapiaolistOrderInfo + 发票 5 键）/ CZ 充值 11 键、
 * 200 oneOf 成功/嵌入 422/嵌入 400（含 500 变体说明）、401/403/500。
 */
@SpringBootTest(
		classes = OrdersFrontOrderDetailNewSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontOrderDetailNewSpecTest {

	@Configuration
	@EnableAutoConfiguration(
			exclude = {
				DataSourceAutoConfiguration.class,
				DataSourceTransactionManagerAutoConfiguration.class,
				HibernateJpaAutoConfiguration.class,
				SecurityAutoConfiguration.class,
				UserDetailsServiceAutoConfiguration.class
			})
	@Import(OpenApiConfig.class)
	static class MiniConfig {
		@Bean
		WxappOrderController ordersFrontV1WxappOrder() {
			return new WxappOrderController(
					Mockito.mock(OrderEpidemicRegisterFrontDelService.class),
					Mockito.mock(WxappOfflinePaymentUploadVoucherService.class),
					Mockito.mock(WxappOfflinePaymentUpdateVoucherService.class),
					Mockito.mock(WxappOrderBindUserOrderService.class),
					Mockito.mock(WxappOrderCreateService.class),
					Mockito.mock(WxappOrderFreightFeeService.class),
					Mockito.mock(WxappOrderCancelService.class),
					Mockito.mock(WxappFrontSelfDeliveryMutationService.class),
					Mockito.mock(WxappNormalOrderConfirmReceiptService.class),
					Mockito.mock(WxappOrderDeliveryService.class),
					Mockito.mock(WxappOrderJsPayConfigService.class),
					Mockito.mock(WxappOrderDetailService.class),
					Mockito.mock(WxappOrderDetailNewService.class),
					Mockito.mock(WxappOrderListService.class),
					Mockito.mock(WxappOrderPickupCodeService.class),
					Mockito.mock(WxappOrderCountOrderAndRightsLogService.class),
					Mockito.mock(WxappEpidemicRegisterInfoService.class),
					Mockito.mock(WxappEpidemicRegisterMixedCatsService.class),
					Mockito.mock(WxappOrderCountOrdersService.class),
					Mockito.mock(WxappGroupOrderListService.class),
					Mockito.mock(WxappGroupOrderDetailService.class),
					Mockito.mock(WxappOrderOfflineBackaccountService.class),
					Mockito.mock(WxappOrderTrackerPullService.class),
					Mockito.mock(WxappOrderZitiQrCodeService.class),
					Mockito.mock(OrderCheckoutCashierViewService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontOrderDetailNewOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/order_new/{order_id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.order_new.detail", op.path("operationId").asText());
		assertEquals("订单详情新", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		java.util.Set<String> paramNames = new java.util.HashSet<>();
		java.util.Set<String> requiredNames = new java.util.HashSet<>();
		op.path("parameters").forEach(p -> {
			paramNames.add(p.path("name").asText() + ":" + p.path("in").asText());
			if (p.path("required").asBoolean()) requiredNames.add(p.path("name").asText());
		});
		assertEquals(java.util.Set.of("order_id:path"), paramNames);
		assertEquals(java.util.Set.of("order_id"), requiredNames);
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(12, schemas.path("OrdersFrontOrderDetailNewData").path("properties").size(), "订单摘要恒 12 键");
		assertEquals(11, schemas.path("OrdersFrontOrderDetailNewRechargeData").path("properties").size(), "充值摘要恒 11 键");
		assertEquals(1, schemas.path("OrdersFrontOrderDetailNewOrderInfoWrap").path("properties").size());
		JsonNode record = schemas.path("OrdersFrontOrderDetailNewInvoiceRecord");
		assertTrue(record.toString().contains("OrdersFapiaolistOrderInfo"), "invoice_record allOf 复用 153 键树");
		assertEquals(5, record.path("allOf").path(1).path("properties").size(), "发票 5 键");
		assertEquals(2, schemas.path("OrdersFrontOrderDetailNewBizFailData").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontOrderDetailNewParam400Data").path("properties").size());

		JsonNode dataOneOf = schemas.path("OrdersFrontOrderDetailNewSuccessEnvelope").path("properties")
				.path("data").path("oneOf");
		assertEquals(2, dataOneOf.size(), "data oneOf 订单/充值");

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontOrderDetailNewSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontOrderDetailNewBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontOrderDetailNewParam400Envelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400（嵌入 200）");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}