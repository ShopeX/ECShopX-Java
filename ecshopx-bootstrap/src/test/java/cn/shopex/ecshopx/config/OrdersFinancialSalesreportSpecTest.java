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

/** #941 财务销售报表（GET /financial/salesreport）：live /v3/api-docs/admin 校验 AdminBearer、7 个 optional query、无 requestBody、成功裸 JSON 恒 1 键 status=true（非 ApiResult 信封）、200 oneOf 3（成功 + 嵌入 422 + @Activated）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersFinancialSalesreportSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFinancialSalesreportSpecTest {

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
	void ordersFinancialSalesreportOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/financial/salesreport").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("financial.salesreport.export", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据导出"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 7 个 optional query；request hidden；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 7, "恒 7 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), p.path("name").asText() + " optional");
		}

		JsonNode schemas = root.path("components").path("schemas");
		// 成功裸 JSON 恒 1 键 status boolean
		JsonNode success = schemas.path("OrdersFinancialSalesreportSuccess");
		assertFalse(success.isMissingNode(), "成功 schema 应存在");
		assertEquals(1, success.path("properties").size(), "裸 JSON 恒 1 键");
		assertEquals("boolean", success.path("properties").path("status").path("type").asText());
		assertTrue(success.path("properties").path("status").path("description").asText().contains("非 ApiResult")
				|| success.path("properties").path("status").path("description").asText().contains("裸 JSON"),
				"裸 JSON 语义注明");

		// 200 oneOf 3：成功 + Dingo 业务失败（嵌入 422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersFinancialSalesreportSuccess"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFinancialSalesreportActivatedFailEnvelope"));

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