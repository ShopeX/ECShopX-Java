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
 * ECX-11429 更新发票申请（POST /api/v1/h5app/wxapp/order/invoice/update）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、操作级 requestBody 三 mediaType（allOf 基底 OrdersInvoiceUpdateBody 34 列 + 4 覆写键）、
 * data=更新后 36 列行（复用 OrdersInvoiceUpdateRow）、
 * 200 oneOf 成功/嵌入 422（取消/常规校验/订单校验 11 文案）、401/403（拦截器禁用）/500。
 */
@SpringBootTest(
		classes = OrdersFrontInvoiceUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontInvoiceUpdateSpecTest {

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
	void ordersFrontInvoiceUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/order/invoice/update").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.order.invoice.update", op.path("operationId").asText());
		assertEquals("更新发票申请", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-发票"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode requestBody = op.path("requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "invoice_id 必填 → requestBody required");
		JsonNode content = requestBody.path("content");
		assertEquals(3, content.size(), "三 mediaType");
		assertTrue(content.path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFrontInvoiceUpdateBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFrontInvoiceUpdateBody");
		JsonNode allOf = body.path("allOf");
		assertEquals(2, allOf.size(), "allOf 基底 + 覆写段");
		assertTrue(allOf.get(0).path("$ref").asText().contains("OrdersInvoiceUpdateBody"));
		assertEquals(34, schemas.path("OrdersInvoiceUpdateBody").path("properties").size(), "基底 34 列（复用后台）");
		JsonNode diffProps = allOf.get(1).path("properties");
		assertEquals(4, diffProps.size(), "覆写段 invoice_id/invoice_type/company_title/invoice_status");
		assertTrue(diffProps.has("invoice_id"));
		assertTrue(body.toString().contains("invoice_id"), "required 归并到 schema 级仍含 invoice_id");

		assertEquals(36, schemas.path("OrdersInvoiceUpdateRow").path("properties").size(), "更新后行 36 列（复用后台）");
		assertTrue(schemas.path("OrdersFrontInvoiceUpdateSuccessEnvelope").path("properties").path("data")
				.path("$ref").asText().contains("OrdersInvoiceUpdateRow"));
		assertEquals(2, schemas.path("OrdersFrontInvoiceUpdateBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontInvoiceUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontInvoiceUpdateBizFailEnvelope"));

		JsonNode examples200 =
				op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples200.has("fail-cancel-status"));
		assertTrue(examples200.has("fail-validation"));
		assertTrue(content.path("application/json").path("examples").has("cancel"), "取消分支请求 example");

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