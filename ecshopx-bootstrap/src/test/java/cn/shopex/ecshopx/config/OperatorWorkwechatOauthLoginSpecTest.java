package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.auth.OperatorJwtIssuerPort;
import cn.shopex.ecshopx.companys.api.admin.v1.WorkWechatController;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.auth.OperatorAuthService;
import cn.shopex.ecshopx.companys.service.auth.workwechatoauth.OperatorWorkWechatOauthAuthorizeUrlService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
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

/** #422 企业微信oauth登录：live /v3/api-docs/admin 校验公开 security 空覆盖、requestBody 4 键（2 必填）、双形态 data 各恒 5 键、真实 HTTP 401（401001）。 */
@SpringBootTest(
		classes = OperatorWorkwechatOauthLoginSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorWorkwechatOauthLoginSpecTest {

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
		WorkWechatController workWechatController() {
			return new WorkWechatController(
					Mockito.mock(OperatorAuthService.class),
					Mockito.mock(OperatorJwtIssuerPort.class),
					Mockito.mock(Validator.class),
					Mockito.mock(OperatorWorkWechatOauthAuthorizeUrlService.class),
					Mockito.mock(OperatorLogsWriteService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void workwechatOauthLoginOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/workwechat/oauth/login").path("post");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.workwechat.oauth.login", op.path("operationId").asText());

		// 公开端点：空 @SecurityRequirements 覆盖分组默认 → security: []
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "security 应为空数组（公开）");

		// FlexibleBody DTO hidden：无 query/path 参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：4 键，code/company_id 必填，token/yzm 条件必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "requestBody required=true");
		JsonNode bodyContent = requestBody.path("content").path("application/json");
		assertTrue(bodyContent.path("schema").toString().contains("CompanysOperatorWorkwechatOauthLoginBody"));

		JsonNode body = root.path("components").path("schemas").path("CompanysOperatorWorkwechatOauthLoginBody");
		JsonNode bodyProps = body.path("properties");
		assertEquals(4, bodyProps.size(), "请求体恒 4 键");
		assertTrue(bodyProps.has("code") && bodyProps.has("company_id")
				&& bodyProps.has("token") && bodyProps.has("yzm"));
		JsonNode bodyRequired = body.path("required");
		assertEquals(2, bodyRequired.size(), "仅 code/company_id 无条件必填");
		for (JsonNode key : bodyRequired) {
			assertTrue(key.asText().equals("code") || key.asText().equals("company_id"),
					"required 只应含 code/company_id：" + key.asText());
		}

		// unbound data：恒 5 键（token 空串占位，check_token 返回）
		JsonNode unbound =
				root.path("components").path("schemas").path("CompanysOperatorWorkwechatOauthLoginUnboundData");
		JsonNode unboundProps = unbound.path("properties");
		assertEquals(5, unboundProps.size(), "unbound data 恒 5 键");
		assertTrue(unboundProps.has("status") && unboundProps.has("token") && unboundProps.has("company_id")
				&& unboundProps.has("work_userid") && unboundProps.has("check_token"));

		// success data：恒 5 键
		JsonNode success =
				root.path("components").path("schemas").path("CompanysOperatorWorkwechatOauthLoginSuccessData");
		JsonNode successProps = success.path("properties");
		assertEquals(5, successProps.size(), "success data 恒 5 键");
		assertEquals("string", successProps.path("token").path("type").asText());
		assertTrue(successProps.has("status") && successProps.has("company_id")
				&& successProps.has("work_userid") && successProps.has("check_token"));

		// 200 oneOf 含两成功形态与 Dingo 业务失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorWorkwechatOauthLoginSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysOperatorWorkwechatOauthLoginUnboundEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));

		// 真实 HTTP 401（unauthorized=true 包装信封 code=401001）+ 500 兜底；无 403
		JsonNode resp401 = op.path("responses").path("401");
		assertFalse(resp401.isMissingNode(), "应有真实 HTTP 401");
		assertTrue(resp401.path("content").path("application/json").path("schema").toString()
				.contains("CompanysAuthFailWrappedEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "公开端点无 HTTP 403");
	}
}