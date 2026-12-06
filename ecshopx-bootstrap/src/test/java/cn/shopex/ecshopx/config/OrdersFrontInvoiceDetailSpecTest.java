package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.UserInvoiceController;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserInvoiceCreateService;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserInvoiceProtocolService;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserInvoiceResendEmailService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceDetailService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceListService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceSettingService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceUpdateService;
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
 * ECX-11429 发票申请详情（GET /api/v1/h5app/wxapp/order/invoice/info/{id}）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、path id 必填唯一参数、无 requestBody、
 * data 恒 41 键（复用后台 OrdersInvoiceDetailData；invoice_items 22 键/tickets 4 键/refundDetail oneOf）、
 * 200 oneOf 成功/嵌入 422（i18n 键文案）、401/403（拦截器禁用）/500。
 */
@SpringBootTest(
		classes = OrdersFrontInvoiceDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontInvoiceDetailSpecTest {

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
		UserInvoiceController ordersFrontV1UserInvoice() {
			return new UserInvoiceController(
					Mockito.mock(UserInvoiceCreateService.class),
					Mockito.mock(UserInvoiceResendEmailService.class),
					Mockito.mock(OrderInvoiceSettingService.class),
					Mockito.mock(OrderInvoiceUpdateService.class),
					Mockito.mock(OrderInvoiceDetailService.class),
					Mockito.mock(OrderInvoiceListService.class),
					Mockito.mock(UserInvoiceProtocolService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontInvoiceDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/order/invoice/info/{id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.order.invoice.info.get", op.path("operationId").asText());
		assertEquals("发票申请详情", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-发票"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 path id");
		assertEquals("id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean());
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(41, schemas.path("OrdersInvoiceDetailData").path("properties").size(), "详情 41 键（复用后台）");
		assertEquals(22, schemas.path("OrdersInvoiceDetailItemRow").path("properties").size(), "商品行 22 键");
		assertEquals(4, schemas.path("OrdersInvoiceDetailTicket").path("properties").size(), "票据 4 键");
		assertEquals(2, schemas.path("OrdersInvoiceDetailRefundDetail").path("properties").size(), "退款明细 2 键");
		assertEquals(2, schemas.path("OrdersFrontInvoiceDetailBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersInvoiceDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontInvoiceDetailBizFailEnvelope"));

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