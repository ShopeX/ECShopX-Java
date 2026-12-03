package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.CompanyRelDadaController;
import cn.shopex.ecshopx.orders.service.companyreldada.CompanyRelDadaAdminCreateService;
import cn.shopex.ecshopx.orders.service.companyreldada.CompanyRelDadaAdminInfoService;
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

/** #919 创建达达同城配（POST /api/v1/company/dada/create）：live /v3/api-docs/admin 校验 AdminBearer、request/body hidden（无可见参数）、操作级 requestBody OrdersCompanyDadaCreateBody 11 键、成功 data 恒 15 键（布尔三键）、200 oneOf 3（422 嵌入 + activated 500）、401 oneOf 2（unauthorized=true 包装 401001）、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCompanyDadaCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCompanyDadaCreateSpecTest {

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
		CompanyRelDadaController companyRelDadaController() {
			return new CompanyRelDadaController(
					Mockito.mock(CompanyRelDadaAdminCreateService.class),
					Mockito.mock(CompanyRelDadaAdminInfoService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersCompanyDadaCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/company/dada/create").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("company.dada.create", op.path("operationId").asText());
		assertEquals("创建达达同城配", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("管理端-达达同城配"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body 均 hidden → 无可见参数；body 走操作级 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "request/body hidden，无可见参数");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode(), "操作级 requestBody 应存在");
		assertTrue(
				reqBody.path("content").path("application/json").path("schema").path("$ref").asText()
						.contains("OrdersCompanyDadaCreateBody"),
				"requestBody 引用 OrdersCompanyDadaCreateBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(11, schemas.path("OrdersCompanyDadaCreateBody").path("properties").size(), "请求体 11 键");

		// 成功信封 data 恒 15 键；freight_type/status/is_open 布尔
		JsonNode data =
				schemas.path("OrdersCompanyDadaCreateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCompanyDadaCreateData"), "data 引用关联行");
		JsonNode row = schemas.path("OrdersCompanyDadaCreateData");
		assertEquals(15, row.path("properties").size(), "data 恒 15 键");
		assertEquals("boolean", row.path("properties").path("freight_type").path("type").asText());
		assertEquals("boolean", row.path("properties").path("status").path("type").asText());
		assertEquals("boolean", row.path("properties").path("is_open").path("type").asText());

		// 200 oneOf 3：成功 + Dingo 业务失败（422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersCompanyDadaCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCompanyDadaCreateActivatedFailEnvelope"));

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}