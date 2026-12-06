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
 * ECX-11429 发票申请列表（GET /api/v1/h5app/wxapp/order/invoice/list）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、query page/page_size/regionauth_id 三可选参数、无 requestBody、
 * data 恒 {list,total_count}（复用后台 OrdersInvoiceListData；行 41 键/invoice_items 19 键）、
 * 200 oneOf 成功/嵌入 422 参数错误、401/403（拦截器禁用）/500。
 */
@SpringBootTest(
		classes = OrdersFrontInvoiceListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontInvoiceListSpecTest {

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
	void ordersFrontInvoiceListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/order/invoice/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.order.invoice.list", op.path("operationId").asText());
		assertEquals("发票申请列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-发票"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "page/page_size/regionauth_id");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "均可选");
		}
		assertTrue(params.toString().contains("page_size"));
		assertTrue(params.toString().contains("regionauth_id"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(2, schemas.path("OrdersInvoiceListData").path("properties").size(), "data 恒 list/total_count");
		assertEquals(41, schemas.path("OrdersInvoiceListRow").path("properties").size(), "行 41 键（复用后台）");
		assertEquals(19, schemas.path("OrdersInvoiceListItemRow").path("properties").size(), "invoice_items 行 19 键");
		assertEquals(2, schemas.path("OrdersFrontInvoiceListBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersInvoiceListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontInvoiceListBizFailEnvelope"));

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