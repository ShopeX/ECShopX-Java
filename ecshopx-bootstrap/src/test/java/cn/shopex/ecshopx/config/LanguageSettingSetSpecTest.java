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

/** #443 保存语言设置：live /v3/api-docs/admin 校验 AdminBearer、requestBody 3 键（2 必填）、data 恒 6 键、@Activated 失败信封。 */
@SpringBootTest(
		classes = LanguageSettingSetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class LanguageSettingSetSpecTest {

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
	void languageSettingSetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/setting/language");
		JsonNode op = path.path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("companys.language.setting.set", op.path("operationId").asText());
		assertFalse(path.path("get").isMissingNode(), "同路径 GET operation 不受影响");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody Map hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：3 键，defaultLanguage/languages 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "requestBody required 应为 false 或缺省");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysLanguageSettingSetBody"));
		JsonNode body = root.path("components").path("schemas").path("CompanysLanguageSettingSetBody");
		assertEquals(3, body.path("properties").size(), "请求体恒 3 键");
		assertTrue(body.path("properties").has("version") && body.path("properties").has("defaultLanguage")
				&& body.path("properties").has("languages"));
		assertEquals(2, body.path("required").size(), "defaultLanguage/languages 必填");

		// languages 元素 schema：code 必填 + enabled
		assertTrue(body.path("properties").path("languages").path("items").toString()
				.contains("CompanysLanguageSettingSetItem"));
		JsonNode item = root.path("components").path("schemas").path("CompanysLanguageSettingSetItem");
		assertEquals(2, item.path("properties").size(), "元素恒 2 键");
		assertEquals(1, item.path("required").size(), "code 必填");

		// 成功 data：恒 6 键
		JsonNode data = root.path("components").path("schemas").path("CompanysLanguageSettingSetData");
		assertEquals(6, data.path("properties").size(), "data 恒 6 键");
		assertTrue(data.path("properties").has("result") && data.path("properties").has("version")
				&& data.path("properties").has("enabledCount") && data.path("properties").has("message"));

		// 200 oneOf 含成功信封、@Activated 失败信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysLanguageSettingSetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysLanguageSettingSetActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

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