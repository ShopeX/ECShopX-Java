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
import java.util.HashSet;
import java.util.Set;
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

/** #971 发票日志列表（GET /order/invoice/log/list）：live /v3/api-docs/admin 校验 AdminBearer、query invoice_id/page/page_size（optional）、request hidden、无 body、成功 data 恒 2 键 {list,total_count}（行 8 键；invoice_id 无效 → 空载荷不报错）、200 单成功形态（无业务 422、无 @Activated）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersInvoiceLogListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersInvoiceLogListSpecTest {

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
	void ordersInvoiceLogListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/invoice/log/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("order.invoice.log.list.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单发票"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// query 3 键（optional）；request hidden；GET 无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "query 3 键共 3 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "query 均 optional");
			names.add(p.path("name").asText());
		}
		assertEquals(Set.of("invoice_id", "page", "page_size"), names);
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 2 键 {list,total_count}；行 8 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("OrdersInvoiceLogListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersInvoiceLogListData"), "data 引用列表结果");
		JsonNode dataDoc = schemas.path("OrdersInvoiceLogListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertEquals("array", dataDoc.path("properties").path("list").path("type").asText(), "list 数组");
		assertTrue(dataDoc.path("properties").path("list").path("items").path("$ref").asText()
				.contains("OrdersInvoiceLogListRow"), "list 元素引用日志行视图");
		JsonNode row = schemas.path("OrdersInvoiceLogListRow");
		assertEquals(8, row.path("properties").size(), "行恒 8 键");
		for (String k : new String[] {"id", "invoice_id", "operator_type", "user_id", "operator_id",
				"operator_content", "create_time", "update_time"}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}

		// 200 单成功形态（无业务 422、无 @Activated）；空载荷 example
		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.path("$ref").asText().contains("OrdersInvoiceLogListSuccessEnvelope"),
				"200 应为成功信封");
		assertTrue(schema200.path("oneOf").isMissingNode(), "200 无 oneOf（无业务失败形态）");
		JsonNode examples = op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples.path("success-empty").path("value").path("data").path("list").isArray(),
				"空载荷 example list=[]");
		assertEquals(0, examples.path("success-empty").path("value").path("data").path("total_count").asInt());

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