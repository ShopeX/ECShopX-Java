package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.ExportDataController;
import cn.shopex.ecshopx.orders.service.financial.export.FinancialSalesreportExportService;
import cn.shopex.ecshopx.orders.service.invoice.export.InvoiceExportService;
import cn.shopex.ecshopx.orders.service.orderexport.OrderExportService;
import cn.shopex.ecshopx.orders.service.orderexport.OrderNormalDataExportService;
import cn.shopex.ecshopx.orders.service.rights.export.RightsExportService;
import cn.shopex.ecshopx.orders.service.rights.export.consume.RightsConsumeLogExportService;
import cn.shopex.ecshopx.orders.service.tradeexport.TradeExportService;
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

/** #945 导出发票（GET /invoice/exportdata）：live /v3/api-docs/admin 校验 AdminBearer、14 query（order_type 业务必填 + order_date 方法级声明，余 optional）、无 requestBody、成功裸 JSON data.status=true、200 oneOf 3（嵌入 422 + activated 500）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersInvoiceExportSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersInvoiceExportSpecTest {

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
		ExportDataController exportDataController() {
			return new ExportDataController(
					Mockito.mock(FinancialSalesreportExportService.class),
					Mockito.mock(InvoiceExportService.class),
					Mockito.mock(OrderExportService.class),
					Mockito.mock(OrderNormalDataExportService.class),
					Mockito.mock(RightsExportService.class),
					Mockito.mock(RightsConsumeLogExportService.class),
					Mockito.mock(TradeExportService.class),
					Mockito.mock(ObjectMapper.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersInvoiceExportOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/invoice/exportdata").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("invoice.list.export", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据导出"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 14 个 query（13 声明 + order_date 方法级）；order_type 业务必填；request hidden；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 14, "恒 14 个 query 参数");
		boolean sawOrderDate = false;
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			if ("order_date".equals(name)) {
				sawOrderDate = true;
			}
			assertEquals("order_type".equals(name), p.path("required").asBoolean(), name + " required 语义");
		}
		assertTrue(sawOrderDate, "order_date 方法级参数应存在");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功裸 JSON：data → status boolean
		JsonNode success = schemas.path("OrdersInvoiceExportSuccess");
		assertFalse(success.isMissingNode(), "成功 schema 应存在");
		JsonNode data = success.path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersInvoiceExportData"), "data 引用结果对象");
		JsonNode dataDoc = schemas.path("OrdersInvoiceExportData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", dataDoc.path("properties").path("status").path("type").asText());

		// 200 oneOf 3：成功 + Dingo 业务失败（嵌入 422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersInvoiceExportSuccess"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersInvoiceExportActivatedFailEnvelope"));

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}