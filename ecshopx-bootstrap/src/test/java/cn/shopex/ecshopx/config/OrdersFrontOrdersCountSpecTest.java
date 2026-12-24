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
 * ECX-11429 订单权益统计（GET /api/v1/h5app/wxapp/orders/count）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、order_type 可选唯一参数、无 requestBody、
 * data 双形态（service 4 键 / 非 service 2 键）、200 oneOf×2、401/403（拦截器禁用）/500、无业务失败。
 */
@SpringBootTest(
		classes = OrdersFrontOrdersCountSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontOrdersCountSpecTest {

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
	void ordersFrontOrdersCountOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/orders/count").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.orders.count", op.path("operationId").asText());
		assertEquals("订单权益统计", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 order_type");
		assertEquals("order_type", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertFalse(params.get(0).path("required").asBoolean());
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(4, schemas.path("OrdersFrontOrdersCountData").path("properties").size(), "service 4 键");
		assertEquals(2, schemas.path("OrdersFrontOrdersCountTwoKeyData").path("properties").size(), "非 service 2 键");

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontOrdersCountSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontOrdersCountTwoKeyEnvelope"));

		JsonNode examples200 =
				op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples200.has("success-service"));
		assertTrue(examples200.has("success-normal"));
		assertTrue(examples200.has("success-zero"), "falsy 全 0 形态");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败信封");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}