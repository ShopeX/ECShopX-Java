package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.auth.OperatorJwtIssuerPort;
import cn.shopex.ecshopx.companys.api.admin.v1.WxappController;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.auth.OperatorAuthService;
import cn.shopex.ecshopx.companys.service.auth.wechatoauth.OperatorWechatOauthAuthorizeUrlService;
import cn.shopex.ecshopx.companys.service.operator.OperatorWechatBindSmsCodeService;
import cn.shopex.ecshopx.wechat.service.DistributorWechatFacade;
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

/** #418 微信oauth登录：live /v3/api-docs/admin 校验公开 security 空覆盖、requestBody 4 键（2 必填）、unbound 6 键 / success 7 键、真实 HTTP 401。 */
@SpringBootTest(
		classes = OperatorWechatOauthLoginSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorWechatOauthLoginSpecTest {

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
		WxappController wxappController() {
			return new WxappController(
					Mockito.mock(OperatorAuthService.class),
					Mockito.mock(OperatorJwtIssuerPort.class),
					Mockito.mock(Validator.class),
					Mockito.mock(DistributorWechatFacade.class),
					Mockito.mock(OperatorWechatBindSmsCodeService.class),
					Mockito.mock(OperatorWechatOauthAuthorizeUrlService.class),
					Mockito.mock(OperatorLogsWriteService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wechatOauthLoginOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/wechat/oauth/login").path("post");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.wechat.oauth.login", op.path("operationId").asText());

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
		assertTrue(bodyContent.path("schema").toString().contains("CompanysOperatorWechatOauthLoginBody"));

		JsonNode body = root.path("components").path("schemas").path("CompanysOperatorWechatOauthLoginBody");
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

		// unbound data：恒 6 键（无 token / check_token）
		JsonNode unbound =
				root.path("components").path("schemas").path("CompanysOperatorWechatOauthLoginUnboundData");
		JsonNode unboundProps = unbound.path("properties");
		assertEquals(6, unboundProps.size(), "unbound data 恒 6 键");
		assertTrue(unboundProps.has("status") && unboundProps.has("company_id") && unboundProps.has("app_id")
				&& unboundProps.has("app_type") && unboundProps.has("openid") && unboundProps.has("unionid"));
		assertFalse(unboundProps.has("token"), "unbound 不返回 token");
		assertFalse(unboundProps.has("check_token"), "check_token 只写 Redis，不返回");

		// success data：恒 7 键（含 token）
		JsonNode success =
				root.path("components").path("schemas").path("CompanysOperatorWechatOauthLoginSuccessData");
		JsonNode successProps = success.path("properties");
		assertEquals(7, successProps.size(), "success data 恒 7 键");
		assertEquals("string", successProps.path("token").path("type").asText());
		assertTrue(successProps.has("status") && successProps.has("company_id") && successProps.has("app_id")
				&& successProps.has("app_type") && successProps.has("openid") && successProps.has("unionid"));

		// 200 oneOf 含两成功形态与 Dingo 业务失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorWechatOauthLoginSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysOperatorWechatOauthLoginUnboundEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));

		// 真实 HTTP 401（unauthorized=false 标准信封）+ 500 兜底；无 403
		JsonNode resp401 = op.path("responses").path("401");
		assertFalse(resp401.isMissingNode(), "应有真实 HTTP 401");
		assertTrue(resp401.path("content").path("application/json").path("schema").toString()
				.contains("CompanysOperatorWechatOauthLoginUnauthorizedEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "公开端点无 HTTP 403");
	}
}