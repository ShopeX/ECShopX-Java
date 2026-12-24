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
 * ECX-11429 订单列表（GET /api/v1/h5app/wxapp/orders）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、19 个可选 query 参数、无 requestBody、
 * data {list,pager,rate_status}（行 allOf 后台 OrdersListNormalRow 基底 + 17 差量键）、
 * 早退 {list:[],total_count:[]} 信封、200 oneOf×3、401/403（拦截器禁用）/500。
 */
@SpringBootTest(
		classes = OrdersFrontOrderListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontOrderListSpecTest {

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
	void ordersFrontOrderListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/orders").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.orders", op.path("operationId").asText());
		assertEquals("订单列表", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		JsonNode params = op.path("parameters");
		assertEquals(19, params.size(), "19 个可选 query");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "均可选");
		}
		assertTrue(params.toString().contains("self_delivery_operator_id"));
		assertTrue(params.toString().contains("invoice_list"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(3, schemas.path("OrdersFrontOrderListData").path("properties").size(), "data 恒 list/pager/rate_status");
		JsonNode row = schemas.path("OrdersFrontOrderListRow");
		JsonNode allOf = row.path("allOf");
		assertEquals(2, allOf.size(), "allOf 基底 + 差量段");
		assertTrue(allOf.get(0).path("$ref").asText().contains("OrdersListNormalRow"));
		assertEquals(169, schemas.path("OrdersListNormalRow").path("properties").size(), "基底 169 键（复用后台，嵌套类另计）");
		assertEquals(17, allOf.get(1).path("properties").size(), "差量 17 键");
		assertEquals(3, schemas.path("OrdersListPager").path("properties").size(), "pager 3 键（复用后台）");
		assertEquals(2, schemas.path("OrdersFrontOrderListEarlyEmptyData").path("properties").size(), "早退 2 键");
		assertEquals("array", schemas.path("OrdersFrontOrderListEarlyEmptyData").path("properties")
				.path("total_count").path("type").asText(), "早退 total_count 空数组");
		assertEquals(2, schemas.path("OrdersFrontOrderListBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontOrderListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontOrderListEarlyEmptyEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontOrderListBizFailEnvelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("success-early-empty"), "早退形态");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}