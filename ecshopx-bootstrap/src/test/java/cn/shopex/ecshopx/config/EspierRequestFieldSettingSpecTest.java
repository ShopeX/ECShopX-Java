package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.espier.api.admin.v1.ConfigRequestFieldsController;
import cn.shopex.ecshopx.espier.service.config.ConfigRequestFieldsApplicationService;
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

/** #644 获取配置请求字段的配置项（GET 双通道）：live /v3/api-docs/admin 校验 AdminBearer、module_type query（body hidden、无 GET requestBody）、成功 data 1 键 switch_first_auth_force_validation（integer）、200 oneOf 2（成功 + @Activated 失败）、401 单 Dingo、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierRequestFieldSettingSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierRequestFieldSettingSpecTest {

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
		ConfigRequestFieldsController configRequestFieldsController() {
			return new ConfigRequestFieldsController(
					Mockito.mock(ConfigRequestFieldsApplicationService.class),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void espierRequestFieldSettingOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/config/request_field_setting").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("espier.config.request_field_setting.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-配置请求字段"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；module_type query（request/body hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 module_type 一个 query 参数");
		assertEquals("module_type", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 1 键 switch_first_auth_force_validation（integer）
		JsonNode data = schemas.path("EspierRequestFieldSettingSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EspierRequestFieldSettingData"), "data 引用配置项");
		JsonNode dataDoc = schemas.path("EspierRequestFieldSettingData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertTrue(dataDoc.path("properties").has("switch_first_auth_force_validation"), "data.switch_first_auth_force_validation");
		assertEquals("integer", dataDoc.path("properties").path("switch_first_auth_force_validation").path("type").asText(),
				"switch_first_auth_force_validation 为 integer");

		// 200 oneOf 2：成功 + @Activated 失败（本方法无业务校验失败）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("EspierRequestFieldSettingSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierRequestFieldSettingActivatedFailEnvelope"));

		// 401 单 Dingo 形态
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 为 Dingo 信封");
		assertFalse(schema401.toString().contains("CompanysAuthFailWrappedEnvelope"), "无包装 401001 形态");

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422");
	}
}