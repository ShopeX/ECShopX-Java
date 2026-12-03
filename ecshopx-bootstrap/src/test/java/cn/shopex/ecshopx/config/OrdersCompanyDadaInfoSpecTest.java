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

/** #920 达达同城配信息（GET /api/v1/company/dada/info）：live /v3/api-docs/admin 校验 AdminBearer、无参数/无 requestBody、data 18 键（freight_type/status/is_open 位值字符串、city_list 行 2 键、business_list 字典）、200 oneOf 2（成功含降级 + activated 500，无嵌入 422）、401 oneOf 2（unauthorized=true 包装 401001）、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCompanyDadaInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCompanyDadaInfoSpecTest {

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
	void ordersCompanyDadaInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/company/dada/info").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("company.dada.info", op.path("operationId").asText());
		assertEquals("达达同城配信息", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("管理端-达达同城配"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无业务入参：request hidden；GET 无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "request hidden，无可见参数");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// data 18 键；位值三键字符串；city_list 行 2 键；business_list 字典
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("OrdersCompanyDadaInfoSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCompanyDadaInfoData"), "data 引用信息 schema");
		JsonNode info = schemas.path("OrdersCompanyDadaInfoData");
		assertEquals(18, info.path("properties").size(), "data 18 键（15 行键 + city_list/business_list/error_message）");
		assertEquals("string", info.path("properties").path("freight_type").path("type").asText());
		assertEquals("string", info.path("properties").path("status").path("type").asText());
		assertEquals("string", info.path("properties").path("is_open").path("type").asText());
		JsonNode cityList = info.path("properties").path("city_list");
		assertEquals("array", cityList.path("type").asText());
		assertTrue(cityList.path("items").path("$ref").asText().contains("OrdersCompanyDadaInfoCityRow"));
		assertEquals(2, schemas.path("OrdersCompanyDadaInfoCityRow").path("properties").size(), "城市行 2 键");
		assertEquals("object", info.path("properties").path("business_list").path("type").asText());

		// 200 oneOf 2：成功（含降级形态）+ @Activated 失败；无嵌入 422
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态（无嵌入 422）");
		assertTrue(oneOf200.toString().contains("OrdersCompanyDadaInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCompanyDadaInfoActivatedFailEnvelope"));
		assertFalse(oneOf200.toString().contains("CompanysBizFailEnvelope"), "无业务 422 信封");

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