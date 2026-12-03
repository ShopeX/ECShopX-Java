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

/** #967 百旺发票配置（GET /order/invoice/baiwangInvoiceSetting）：live /v3/api-docs/admin 校验 AdminBearer、无入参（request hidden）、成功信封恒 success=true + data 三形态（15 键配置对象/空数组/null）、200 单成功形态（无业务 422、无 @Activated）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersBaiwangInvoiceSettingGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersBaiwangInvoiceSettingGetSpecTest {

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
	void ordersBaiwangInvoiceSettingGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/invoice/baiwangInvoiceSetting").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("order.invoice.baiwang.setting.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单发票"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无入参（request hidden）；GET 无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "request hidden，无显式参数");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功信封：success 恒 true；data oneOf 配置对象/空数组；null 形态见 example
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("OrdersBaiwangInvoiceSettingGetSuccessEnvelope");
		JsonNode inner = envelope.path("properties").path("data");
		assertTrue(inner.path("$ref").asText().contains("OrdersBaiwangInvoiceSettingGetData"), "data 引用查询结果信封");
		JsonNode innerDoc = schemas.path("OrdersBaiwangInvoiceSettingGetData");
		assertEquals(3, innerDoc.path("properties").size(), "信封恒 3 键 success/message/data");
		assertEquals("boolean", innerDoc.path("properties").path("success").path("type").asText(), "success 布尔");
		JsonNode payloadOneOf = innerDoc.path("properties").path("data").path("oneOf");
		assertEquals(2, payloadOneOf.size(), "载荷 oneOf 对象/空数组两组件");
		assertTrue(payloadOneOf.toString().contains("OrdersBaiwangInvoiceSettingConfig"));
		assertTrue(payloadOneOf.toString().contains("OrdersBaiwangInvoiceSettingEmptyArray"));
		assertTrue(innerDoc.path("properties").path("data").path("description").asText().contains("null"),
				"载荷 description 应说明 null 形态");

		JsonNode config = schemas.path("OrdersBaiwangInvoiceSettingConfig");
		assertEquals(15, config.path("properties").size(), "配置对象恒 15 键");
		for (String k : new String[] {"appKey", "appSecret", "username", "password", "orgAuthCode", "taxNo",
				"terminal", "mobile", "drawer", "payee", "checker", "tax_rate", "api_url", "token_url", "updated_at"}) {
			assertTrue(config.path("properties").has(k), "配置含 " + k);
		}
		assertEquals("array", schemas.path("OrdersBaiwangInvoiceSettingEmptyArray").path("type").asText(),
				"空数组形态为 array");

		// 200 单成功形态（无业务 422、无 @Activated）；三形态 example
		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.path("$ref").asText().contains("OrdersBaiwangInvoiceSettingGetSuccessEnvelope"),
				"200 应为成功信封");
		assertTrue(schema200.path("oneOf").isMissingNode(), "200 无 oneOf（无业务失败形态）");
		JsonNode examples = op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples.path("success-not-exists").path("value").path("data").path("data").isArray(),
				"配置不存在 example data=[]");
		assertTrue(examples.path("success-data-null").path("value").path("data").path("data").isNull(),
				"解析失败 example data=null");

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