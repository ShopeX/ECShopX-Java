package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.CategoryTaxRateController;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminCreateService;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminDeleteService;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminDetailService;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminListService;
import cn.shopex.ecshopx.orders.service.categorytaxrate.CategoryTaxRateAdminUpdateService;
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

/** #957 分类税率详情（GET /order/category-taxrate/info/{id}）：live /v3/api-docs/admin 校验 AdminBearer、path id（required）、无 query/body、成功 data 恒 8 键（category_ids JSON 文本或 null）、200 oneOf 2（成功 + 422 嵌入；本方法无 @Activated）、401 仅拦截器 Dingo 单形态（方法不抛 UnauthorizedException）、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCategoryTaxRateDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCategoryTaxRateDetailSpecTest {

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
		CategoryTaxRateController categoryTaxRateController() {
			return new CategoryTaxRateController(
					Mockito.mock(CategoryTaxRateAdminCreateService.class),
					Mockito.mock(CategoryTaxRateAdminUpdateService.class),
					Mockito.mock(CategoryTaxRateAdminDetailService.class),
					Mockito.mock(CategoryTaxRateAdminListService.class),
					Mockito.mock(CategoryTaxRateAdminDeleteService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersCategoryTaxRateDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/category-taxrate/info/{id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("order.category.taxrate.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分类税率"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 path id（required）；无 query/body
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path id 一个参数");
		assertEquals("id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "path id 必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 8 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("OrdersCategoryTaxRateDetailSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCategoryTaxRateDetailData"), "data 引用行视图");
		JsonNode dataDoc = schemas.path("OrdersCategoryTaxRateDetailData");
		assertEquals(8, dataDoc.path("properties").size(), "data 恒 8 键");
		for (String k : new String[] {"id", "company_id", "sales_party_id", "tax_rate_type",
				"category_ids", "invoice_tax_rate", "created_at", "updated_at"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}
		assertEquals("integer", dataDoc.path("properties").path("id").path("type").asText(), "id 数字");
		assertEquals("string", dataDoc.path("properties").path("category_ids").path("type").asText(),
				"category_ids JSON 文本");
		// springdoc 2.8.13 对对象组件属性剥离 nullable=true（见 AllSettingsGetSpecTest 先例），null 形态以 description 说明
		assertTrue(dataDoc.path("properties").path("category_ids").path("description").asText().contains("null"),
				"category_ids description 应说明 null 形态");

		// 200 oneOf 2：成功 + Dingo 业务失败（422）；本方法无 @Activated
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态（无 @Activated）");
		assertTrue(oneOf200.toString().contains("OrdersCategoryTaxRateDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 仅拦截器 Dingo 单形态（方法内不抛 UnauthorizedException，无包装 401001）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 应为拦截器 Dingo 信封");
		assertFalse(schema401.toString().contains("CompanysAuthFailWrappedEnvelope"), "无包装 401001 形态");

		// 真实 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}