package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.OrderInvoiceController;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserOrderInvoiceWxappListService;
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
 * ECX-11429 订单发票列表（GET /api/v1/h5app/wxapp/orders/invoice）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken（类级 @FrontAuth）、page/pageSize 2 可选参数、无 requestBody、
 * data {total_count,list}（行 allOf OrdersFrontOrderListRow + invoice_url；shapeA 6 键兜底）、
 * 200 单成功信封、401/403（拦截器禁用）/500、无业务失败。
 */
@SpringBootTest(
		classes = OrdersFrontOrderInvoiceListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontOrderInvoiceListSpecTest {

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
		OrderInvoiceController ordersFrontV1OrderInvoice() {
			return new OrderInvoiceController(Mockito.mock(UserOrderInvoiceWxappListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontOrderInvoiceListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/orders/invoice").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.orders.invoice", op.path("operationId").asText());
		assertEquals("订单发票列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-订单发票"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "page/pageSize");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(2, schemas.path("OrdersFrontOrderInvoiceListData").path("properties").size(), "data 恒 total_count/list");
		JsonNode row = schemas.path("OrdersFrontOrderInvoiceListRow");
		JsonNode allOf = row.path("allOf");
		assertEquals(2, allOf.size(), "allOf 基底 + invoice_url 段");
		assertTrue(allOf.get(0).path("$ref").asText().contains("OrdersFrontOrderListRow"));
		assertTrue(allOf.get(1).path("properties").has("invoice_url"));
		assertEquals(6, schemas.path("OrdersFrontOrderInvoiceFallbackRow").path("properties").size(), "shapeA 兜底 6 键");
		JsonNode listItems = schemas.path("OrdersFrontOrderInvoiceListData").path("properties").path("list").path("items");
		assertEquals(2, listItems.path("oneOf").size(), "行双形态 oneOf");
		assertTrue(listItems.path("oneOf").toString().contains("OrdersFrontOrderInvoiceFallbackRow"));

		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.path("$ref").asText().contains("OrdersFrontOrderInvoiceListSuccessEnvelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("success-empty"), "早退形态");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败信封");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}