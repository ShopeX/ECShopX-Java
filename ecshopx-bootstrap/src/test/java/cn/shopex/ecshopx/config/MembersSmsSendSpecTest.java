package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.members.api.admin.v1.SmsController;
import cn.shopex.ecshopx.members.service.admin.AdminMemberSmsSendService;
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

/** #848 会员群发短信（POST /member/smssend）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（mobile 必填字符串数组 + sms_content 可选）、无显式 parameters（request/body hidden）、成功 data 8 键（send_to_phones 字符串数组）、200 oneOf 3、401 oneOf 2（Dingo + 包装 401001）、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersSmsSendSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersSmsSendSpecTest {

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
		SmsController smsController() {
			return new SmsController(Mockito.mock(AdminMemberSmsSendService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersSmsSendOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/smssend").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("member.smssend", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员群发短信"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 操作级 requestBody（@FlexibleBody Map → 文档 schema），mobile 必填 + sms_content 可选
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "requestBody required=true");
		JsonNode rbSchema = rb.path("content").path("application/json").path("schema");
		assertTrue(rbSchema.path("$ref").asText().contains("MembersSmsSendBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MembersSmsSendBody");
		assertEquals(2, body.path("properties").size(), "body 恒 2 键");
		JsonNode mobile = body.path("properties").path("mobile");
		assertEquals("array", mobile.path("type").asText(), "mobile 为数组");
		assertEquals("string", mobile.path("items").path("type").asText(), "mobile 元素为字符串");
		assertEquals("string", body.path("properties").path("sms_content").path("type").asText());
		JsonNode bodyRequired = body.path("required");
		assertTrue(bodyRequired.isArray() && bodyRequired.size() == 1, "body 仅 mobile 必填");
		assertEquals("mobile", bodyRequired.get(0).asText(), "必填键为 mobile");

		// 无显式 parameters（request/body hidden）
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式 parameters");

		// 成功 data 8 键
		JsonNode data = schemas.path("MembersSmsSendSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersSmsSendData"), "data 引用群发日志");
		JsonNode dataDoc = schemas.path("MembersSmsSendData");
		assertEquals(8, dataDoc.path("properties").size(), "data 恒 8 键");
		for (String k : new String[] {"log_id", "company_id", "send_to_phones", "sms_content",
				"operator", "status", "created", "updated"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}
		JsonNode phones = dataDoc.path("properties").path("send_to_phones");
		assertEquals("array", phones.path("type").asText(), "send_to_phones 为数组");
		assertEquals("string", phones.path("items").path("type").asText(), "send_to_phones 元素为字符串");
		assertEquals("integer", dataDoc.path("properties").path("status").path("type").asText());

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MembersSmsSendSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersSmsSendActivatedFailEnvelope"));

		// 401 双形态（方法抛 UnauthorizedException + 类级 unauthorized=true）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 含 Dingo 信封");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"), "401 含包装 401001 信封");

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}