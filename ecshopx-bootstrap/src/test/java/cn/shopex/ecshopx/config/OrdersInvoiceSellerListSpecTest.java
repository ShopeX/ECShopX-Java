package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.InvoiceSellerController;
import cn.shopex.ecshopx.orders.service.invoiceseller.InvoiceSellerAdminCreateService;
import cn.shopex.ecshopx.orders.service.invoiceseller.InvoiceSellerAdminDetailService;
import cn.shopex.ecshopx.orders.service.invoiceseller.InvoiceSellerAdminListService;
import cn.shopex.ecshopx.orders.service.invoiceseller.InvoiceSellerAdminUpdateService;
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

/** #965 发票销售方列表（GET /order/invoice-seller/list）：live /v3/api-docs/admin 校验 AdminBearer、query page/page_size/seller_company_name/seller_tax_no（optional）、request hidden、无 body、成功 data 恒 2 键 {list,total_count}（行 13 键）、200 oneOf 2（成功 + activated 500；无业务 422）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersInvoiceSellerListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersInvoiceSellerListSpecTest {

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
		InvoiceSellerController invoiceSellerController() {
			return new InvoiceSellerController(
					Mockito.mock(InvoiceSellerAdminCreateService.class),
					Mockito.mock(InvoiceSellerAdminUpdateService.class),
					Mockito.mock(InvoiceSellerAdminDetailService.class),
					Mockito.mock(InvoiceSellerAdminListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersInvoiceSellerListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/invoice-seller/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("get.invoice.seller.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-发票销售方"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// query 4 键（optional）；request hidden；GET 无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 4, "query 4 键共 4 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "query 均 optional");
			names.add(p.path("name").asText());
		}
		assertEquals(Set.of("page", "page_size", "seller_company_name", "seller_tax_no"), names);
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 2 键 {list,total_count}
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("OrdersInvoiceSellerListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersInvoiceSellerListData"), "data 引用列表结果");
		JsonNode dataDoc = schemas.path("OrdersInvoiceSellerListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertEquals("array", dataDoc.path("properties").path("list").path("type").asText(), "list 数组");
		assertTrue(dataDoc.path("properties").path("list").path("items").path("$ref").asText()
				.contains("OrdersInvoiceSellerListRow"), "list 元素引用行视图");
		assertTrue(dataDoc.path("properties").path("total_count").path("description").asText().contains("非全局总数"),
				"total_count 应说明为当前页行数");

		// 行恒 13 键
		JsonNode row = schemas.path("OrdersInvoiceSellerListRow");
		assertEquals(13, row.path("properties").size(), "行恒 13 键");
		for (String k : new String[] {"id", "company_id", "seller_name", "payee", "reviewer",
				"seller_company_name", "seller_tax_no", "seller_bank_name", "seller_bank_account",
				"seller_phone", "seller_address", "created_at", "updated_at"}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}
		assertEquals("integer", row.path("properties").path("id").path("type").asText(), "id 数字");

		// 200 oneOf 2：成功 + @Activated 失败（本端点无业务 422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态（无业务 422）");
		assertTrue(oneOf200.toString().contains("OrdersInvoiceSellerListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersInvoiceSellerListActivatedFailEnvelope"));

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