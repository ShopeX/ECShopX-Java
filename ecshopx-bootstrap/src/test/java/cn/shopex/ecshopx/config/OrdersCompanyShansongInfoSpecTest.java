package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.CompanyRelShansongController;
import cn.shopex.ecshopx.orders.service.companyrelshansong.CompanyRelShansongAdminSaveService;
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

/** #926 闪送配置（GET /company/shansong/info）：live /v3/api-docs/admin 校验 AdminBearer、无入参（request hidden，无 requestBody/parameters）、data 11 键（online/is_open 字符串、freight_type 布尔、business_list 恒在）、200 oneOf 2（成功 + @Activated，无业务 422）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCompanyShansongInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCompanyShansongInfoSpecTest {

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
		CompanyRelShansongController companyRelShansongController() {
			return new CompanyRelShansongController(Mockito.mock(CompanyRelShansongAdminSaveService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersCompanyShansongInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/company/shansong/info").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("company.shansong.info.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-公司闪送"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无显式入参
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式入参（request hidden）");

		JsonNode schemas = root.path("components").path("schemas");
		// data 11 键：10 行键 + business_list
		JsonNode data = schemas.path("OrdersCompanyShansongInfoSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCompanyShansongInfoData"), "data 引用配置信息");
		JsonNode dataDoc = schemas.path("OrdersCompanyShansongInfoData");
		assertEquals(11, dataDoc.path("properties").size(), "data 恒 11 键（10 行键 + business_list）");
		for (String k : new String[] {"id", "company_id", "shop_id", "client_id", "app_secret",
				"online", "freight_type", "is_open", "created", "updated", "business_list"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}
		assertEquals("string", dataDoc.path("properties").path("online").path("type").asText(), "online 为 \"1\"/\"0\" 字符串");
		assertEquals("string", dataDoc.path("properties").path("is_open").path("type").asText(), "is_open 为 \"1\"/\"0\" 字符串");
		assertEquals("boolean", dataDoc.path("properties").path("freight_type").path("type").asText(), "freight_type 保持布尔");
		assertEquals("object", dataDoc.path("properties").path("business_list").path("type").asText(), "business_list 为字典对象");
		assertTrue(dataDoc.path("properties").path("business_list").path("example").toString().contains("医药健康"),
				"business_list example 为全量真实字典");

		// 200 oneOf 2：成功 + @Activated 失败（无业务 422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("OrdersCompanyShansongInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCompanyShansongInfoActivatedFailEnvelope"));
		assertFalse(oneOf200.toString().contains("CompanysBizFailEnvelope"), "无业务 422 形态");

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422");
	}
}