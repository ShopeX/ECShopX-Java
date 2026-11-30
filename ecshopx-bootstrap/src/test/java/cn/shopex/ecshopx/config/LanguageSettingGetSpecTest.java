package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.api.admin.v1.LanguageSettingController;
import cn.shopex.ecshopx.companys.service.setting.LanguageSettingRedisService;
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

/** #442 获取语言设置：live /v3/api-docs/admin 校验 AdminBearer、无参数、data 7 键、languages 行 4 键、@Activated 失败信封。 */
@SpringBootTest(
		classes = LanguageSettingGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class LanguageSettingGetSpecTest {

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
		LanguageSettingController languageSettingController() {
			return new LanguageSettingController(Mockito.mock(LanguageSettingRedisService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void languageSettingGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/setting/language").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.language.setting.get", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无参数、无 requestBody
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无请求参数");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 成功 data：6 固定键 + 条件 updatedAt = 7 properties
		JsonNode data = root.path("components").path("schemas").path("CompanysLanguageSettingGetData");
		JsonNode props = data.path("properties");
		assertEquals(7, props.size(), "data 6 固定键 + updatedAt");
		assertTrue(props.has("version") && props.has("defaultLanguage") && props.has("enabledCount")
				&& props.has("languages") && props.has("configValid") && props.has("configWarning")
				&& props.has("updatedAt"));

		// languages 行：恒 4 键
		assertTrue(props.path("languages").path("items").toString().contains("CompanysLanguageSettingGetRow"));
		JsonNode row = root.path("components").path("schemas").path("CompanysLanguageSettingGetRow");
		assertEquals(4, row.path("properties").size(), "行恒 4 键");
		assertTrue(row.path("properties").has("code") && row.path("properties").has("displayName")
				&& row.path("properties").has("enabled") && row.path("properties").has("sort"));

		// 200 oneOf 含成功信封与 @Activated 失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysLanguageSettingGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysLanguageSettingGetActivatedFailEnvelope"));

		// 401 双形态 + 403 标准信封 + 500
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}