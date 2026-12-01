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

/** #650 更新配置的请求字段开关（PUT /request_fields/switch）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（3 键 id/type/switch，switch 经 @JsonProperty 重命名；request/body hidden 无 parameters）、成功 data 恒 1 键 status boolean、200 oneOf 3、401 单 Dingo、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierRequestFieldsSwitchSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierRequestFieldsSwitchSpecTest {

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
	void espierRequestFieldsSwitchOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/config/request_fields/switch").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("espier.config.request_fields.switch", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-配置请求字段"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body 均 hidden → 无 parameters；PUT 有操作级 requestBody
		assertEquals(0, op.path("parameters").size(), "request/body hidden，无 query/path 参数");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode(), "PUT 应有 requestBody");
		JsonNode bodySchema =
				reqBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("EspierRequestFieldsSwitchBody"), "body 引用开关入参");

		JsonNode schemas = root.path("components").path("schemas");
		// 请求体 3 键：id/type/switch（switch 为 Java 关键字，经 @JsonProperty 重命名）
		JsonNode body = schemas.path("EspierRequestFieldsSwitchBody");
		assertEquals(3, body.path("properties").size(), "请求体恒 3 键");
		Set<String> bodyKeys = new HashSet<>();
		body.path("properties").fieldNames().forEachRemaining(bodyKeys::add);
		assertEquals(Set.of("id", "type", "switch"), bodyKeys, "3 个请求键为 id/type/switch");

		// 成功 data 恒 1 键 status（boolean）
		JsonNode data =
				schemas.path("EspierRequestFieldsSwitchSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EspierRequestFieldsSwitchData"), "data 引用开关结果");
		JsonNode dataDoc = schemas.path("EspierRequestFieldsSwitchData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", dataDoc.path("properties").path("status").path("type").asText(), "status 为 boolean");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EspierRequestFieldsSwitchSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierRequestFieldsSwitchActivatedFailEnvelope"));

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}