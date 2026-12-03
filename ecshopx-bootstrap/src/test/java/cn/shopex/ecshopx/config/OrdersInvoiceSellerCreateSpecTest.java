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

/** #963 新增销售方（POST /order/invoice-seller/create）：live /v3/api-docs/admin 校验 AdminBearer、query 9 键（optional 通道）+ 操作级 requestBody（9 键，6 必填；request/body hidden）、成功 data 恒 13 键、200 oneOf 2（成功 + 422 嵌入；本方法无 @Activated）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersInvoiceSellerCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersInvoiceSellerCreateSpecTest {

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
	void ordersInvoiceSellerCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/invoice-seller/create").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("order.invoice.seller.create", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-发票销售方"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// query 9 键（optional 通道）；request/body hidden
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 9, "query 9 键共 9 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "query 通道 optional（body 可承载）");
			names.add(p.path("name").asText());
		}
		assertEquals(
				Set.of("seller_company_name", "seller_tax_no", "seller_bank_name", "seller_bank_account",
						"seller_phone", "seller_address", "seller_name", "payee", "reviewer"),
				names);

		// 操作级 requestBody（required=false，query/form 可承载），9 键 6 必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertFalse(rb.path("required").asBoolean(), "requestBody required=false（query/form 通道可省 body）");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersInvoiceSellerCreateBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersInvoiceSellerCreateBody");
		assertEquals(9, body.path("properties").size(), "body 恒 9 键");
		Set<String> required = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			required.add(r.asText());
		}
		assertEquals(
				Set.of("seller_company_name", "seller_tax_no", "seller_bank_name", "seller_bank_account",
						"seller_phone", "seller_address"),
				required, "6 键必填");

		// 成功 data 恒 13 键
		JsonNode data = schemas.path("OrdersInvoiceSellerCreateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersInvoiceSellerCreateData"), "data 引用新建行视图");
		JsonNode dataDoc = schemas.path("OrdersInvoiceSellerCreateData");
		assertEquals(13, dataDoc.path("properties").size(), "data 恒 13 键");
		for (String k : new String[] {"id", "company_id", "seller_name", "payee", "reviewer",
				"seller_company_name", "seller_tax_no", "seller_bank_name", "seller_bank_account",
				"seller_phone", "seller_address", "created_at", "updated_at"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}
		assertEquals("integer", dataDoc.path("properties").path("id").path("type").asText(), "id 数字");
		assertEquals("integer", dataDoc.path("properties").path("company_id").path("type").asText(), "company_id 数字");

		// 200 oneOf 2：成功 + Dingo 业务失败（422）；本方法无 @Activated
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态（无 @Activated）");
		assertTrue(oneOf200.toString().contains("OrdersInvoiceSellerCreateSuccessEnvelope"));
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