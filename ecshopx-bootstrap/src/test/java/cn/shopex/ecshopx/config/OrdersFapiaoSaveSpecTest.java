package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.FapiaoController;
import cn.shopex.ecshopx.companys.service.setting.CompanyBaseSettingService;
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

/** #938 保存发票配置（POST /fapiao/saveFapiaoset）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（8 证实键、无必填；request/body hidden）、成功 data 恒 9 键（fapiao_config 透传 Map + 证实键 example）、200 oneOf 2（成功 + 嵌入 422，无 @Activated）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersFapiaoSaveSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFapiaoSaveSpecTest {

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
		FapiaoController fapiaoController() {
			return new FapiaoController(Mockito.mock(CompanyBaseSettingService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFapiaoSaveOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/fapiao/saveFapiaoset").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("fapiao.saveFapiaoset", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-发票配置"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 操作级 requestBody（无必填键），8 证实键
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertFalse(rb.path("required").asBoolean(), "requestBody required=false（空 map no-op）");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFapiaoSaveBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFapiaoSaveBody");
		assertEquals(8, body.path("properties").size(), "body 恒 8 证实键");
		for (String k : new String[] {"fapiao_switch", "username", "password", "app_id", "key", "url",
				"interface_create", "interface_query"}) {
			assertTrue(body.path("properties").has(k), "body 含 " + k);
		}
		assertTrue(body.path("required").isMissingNode() || body.path("required").isEmpty(), "无必填键");

		// 无显式 parameters（request/body hidden）
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式 parameters");

		// 成功 data 恒 9 键
		JsonNode data = schemas.path("OrdersFapiaoSaveSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersFapiaoSaveData"), "data 引用 setting 行");
		JsonNode dataDoc = schemas.path("OrdersFapiaoSaveData");
		assertEquals(9, dataDoc.path("properties").size(), "data 恒 9 键");
		for (String k : new String[] {"company_id", "community_config", "withdraw_bank", "consumer_hotline",
				"customer_switch", "fapiao_config", "fapiao_switch", "created", "updated"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}
		assertEquals("object", dataDoc.path("properties").path("fapiao_config").path("type").asText());
		assertEquals("integer", dataDoc.path("properties").path("fapiao_switch").path("type").asText());
		assertTrue(dataDoc.path("properties").path("fapiao_config").path("example").toString().contains("username"),
				"fapiao_config example 为证实键样例");

		// 200 oneOf 2：成功 + Dingo 业务失败（嵌入 422）；无 @Activated 形态
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("OrdersFapiaoSaveSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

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