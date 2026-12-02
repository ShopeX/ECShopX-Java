package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.members.api.admin.v1.TrustLoginController;
import cn.shopex.ecshopx.members.service.admin.AdminTrustLoginListService;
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

/** #868 保存信任登录状态（POST /members/trustlogin/setting，PUT 共享方法）：live /v3/api-docs/admin 校验 AdminBearer、6 query 参数（均可选）、操作级 requestBody（9 键均可选；body hidden）、成功 data 布尔（false 亦成功信封）、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersTrustLoginSettingSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersTrustLoginSettingSpecTest {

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
		TrustLoginController trustLoginController() {
			return new TrustLoginController(Mockito.mock(AdminTrustLoginListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersTrustLoginSettingOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode pathItem = root.path("paths").path("/api/v1/members/trustlogin/setting");
		JsonNode op = pathItem.path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertFalse(pathItem.path("put").isMissingNode(), "PUT operation 应存在（共享方法）");
		assertTrue(op.path("operationId").asText().startsWith("member.trustlogin.setting"),
				"operationId 应为 member.trustlogin.setting（springdoc 去重可能加后缀）");
		assertTrue(op.path("tags").toString().contains("管理端-信任登录"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 6 query 参数，均可选（request/body hidden）
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 6, "6 个 query 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "参数均可选");
			names.add(p.path("name").asText());
		}
		for (String k : new String[] {"type", "name", "app_id", "secret", "loginversion", "status"}) {
			assertTrue(names.contains(k), "query 含 " + k);
		}

		// 操作级 requestBody，9 键均可选
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "应有操作级 requestBody");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("MembersTrustLoginSettingBody"), "body 引用文档 schema");
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MembersTrustLoginSettingBody");
		assertEquals(9, body.path("properties").size(), "body 恒 9 键");
		for (String k : new String[] {
			"type", "name", "app_id", "secret", "loginversion", "status", "extra_config", "appId", "loginVersion"
		}) {
			assertTrue(body.path("properties").has(k), "body 含 " + k);
		}
		assertTrue(body.path("required").isMissingNode() || body.path("required").isEmpty(), "body 无必填键");

		// 成功 data 布尔
		JsonNode data = schemas.path("MembersTrustLoginSettingSuccessEnvelope").path("properties").path("data");
		assertEquals("boolean", data.path("type").asText(), "data 为布尔");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MembersTrustLoginSettingSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersTrustLoginSettingActivatedFailEnvelope"));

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

	/** #869 PUT 共享方法：与 POST 同契约（注解复用 #868）。 */
	@Test
	void membersTrustLoginSettingPutOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/members/trustlogin/setting").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertTrue(op.path("operationId").asText().startsWith("member.trustlogin.setting"),
				"operationId 应为 member.trustlogin.setting（springdoc 去重可能加后缀）");
		assertTrue(op.path("tags").toString().contains("管理端-信任登录"), "应有业务子域 Tag");

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 6 query 参数，均可选
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 6, "6 个 query 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "参数均可选");
			names.add(p.path("name").asText());
		}
		for (String k : new String[] {"type", "name", "app_id", "secret", "loginversion", "status"}) {
			assertTrue(names.contains(k), "query 含 " + k);
		}

		// 操作级 requestBody，9 键均可选
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "应有操作级 requestBody");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("MembersTrustLoginSettingBody"), "body 引用文档 schema");
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MembersTrustLoginSettingBody");
		assertEquals(9, body.path("properties").size(), "body 恒 9 键");
		assertTrue(body.path("required").isMissingNode() || body.path("required").isEmpty(), "body 无必填键");

		// 成功 data 布尔
		JsonNode data = schemas.path("MembersTrustLoginSettingSuccessEnvelope").path("properties").path("data");
		assertEquals("boolean", data.path("type").asText(), "data 为布尔");

		// 200 oneOf 3
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MembersTrustLoginSettingSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersTrustLoginSettingActivatedFailEnvelope"));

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