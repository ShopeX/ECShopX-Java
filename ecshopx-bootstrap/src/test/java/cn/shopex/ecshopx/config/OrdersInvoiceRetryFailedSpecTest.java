package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.InvoiceController;
import cn.shopex.ecshopx.orders.service.invoice.BaiwangInvoiceSettingService;
import cn.shopex.ecshopx.orders.service.invoice.InvoiceResendEmailService;
import cn.shopex.ecshopx.orders.service.invoice.InvoiceRetryFailedService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceDetailService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceListService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceLogListService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceProtocolService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceSettingService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceUpdateService;
import cn.shopex.ecshopx.companys.service.setting.InvoiceSettingRedisService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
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

/** #975 重新开票（POST /order/invoice/retryFailedInvoice）：live /v3/api-docs/admin 校验 AdminBearer、query invoice_id（optional 通道）+ 操作级 requestBody（1 键必填；request/body hidden）、成功 data 恒 1 键 status=true、200 oneOf 2（成功 + 422 嵌入；本方法无 @Activated）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersInvoiceRetryFailedSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersInvoiceRetryFailedSpecTest {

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
		InvoiceController invoiceController() {
			return new InvoiceController(
					Mockito.mock(BaiwangInvoiceSettingService.class),
					Mockito.mock(OrderInvoiceProtocolService.class),
					Mockito.mock(InvoiceResendEmailService.class),
					Mockito.mock(InvoiceRetryFailedService.class),
					Mockito.mock(OrderInvoiceSettingService.class),
					Mockito.mock(InvoiceSettingRedisService.class),
					Mockito.mock(OrderInvoiceUpdateService.class),
					Mockito.mock(OrderInvoiceDetailService.class),
					Mockito.mock(OrderInvoiceListService.class),
					Mockito.mock(OrderInvoiceLogListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersInvoiceRetryFailedOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/invoice/retryFailedInvoice").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("order.invoice.retryFailed", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单发票"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// query invoice_id（optional 通道）；request/body hidden
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 query invoice_id 一个参数");
		assertEquals("invoice_id", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertFalse(params.get(0).path("required").asBoolean(), "query 通道 optional（body 可承载）");

		// 操作级 requestBody（required=false，query/form 可承载），1 键必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertFalse(rb.path("required").asBoolean(), "requestBody required=false（query/form 通道可省 body）");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersInvoiceRetryFailedBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersInvoiceRetryFailedBody");
		assertEquals(1, body.path("properties").size(), "body 恒 1 键");
		assertEquals("invoice_id", body.path("required").get(0).asText(), "invoice_id 必填");

		// 成功 data 恒 1 键 status=true
		JsonNode data = schemas.path("OrdersInvoiceRetryFailedSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersInvoiceRetryFailedData"), "data 引用重新开票结果");
		JsonNode dataDoc = schemas.path("OrdersInvoiceRetryFailedData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", dataDoc.path("properties").path("status").path("type").asText(), "status 布尔");

		// 200 oneOf 2：成功 + Dingo 业务失败（422）；本方法无 @Activated
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态（无 @Activated）");
		assertTrue(oneOf200.toString().contains("OrdersInvoiceRetryFailedSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态（unauthorized=true → 包装 401001）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 真实 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}