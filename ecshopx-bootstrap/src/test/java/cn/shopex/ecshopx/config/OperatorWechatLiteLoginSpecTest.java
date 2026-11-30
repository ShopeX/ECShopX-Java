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

/** #417 小程序登录：live /v3/api-docs/admin 校验公开 security 空覆盖、操作级 requestBody 5 键全必填、data 恒 1 键 token。 */
@SpringBootTest(
		classes = OperatorWechatLiteLoginSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorWechatLiteLoginSpecTest {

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
	void wechatLiteLoginOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/wechat/lite/login").path("post");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.wechat.lite.login", op.path("operationId").asText());

		// 公开端点：空 @SecurityRequirements 覆盖分组默认 → security: []
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "security 应为空数组（公开）");

		// FlexibleBody DTO hidden：无 query/path 参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：application/json + 文档专用 body schema（5 键全必填）
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "requestBody required=true");
		JsonNode bodyContent = requestBody.path("content").path("application/json");
		assertTrue(bodyContent.path("schema").toString().contains("CompanysOperatorWechatLiteLoginBody"));

		JsonNode body = root.path("components").path("schemas").path("CompanysOperatorWechatLiteLoginBody");
		JsonNode bodyProps = body.path("properties");
		assertEquals(5, bodyProps.size(), "请求体恒 5 键");
		assertTrue(bodyProps.has("company_id") && bodyProps.has("app_id") && bodyProps.has("app_type")
				&& bodyProps.has("openid") && bodyProps.has("unionid"));
		JsonNode bodyRequired = body.path("required");
		assertEquals(5, bodyRequired.size(), "5 键均必填");
		for (JsonNode key : bodyRequired) {
			assertTrue(bodyProps.has(key.asText()), "required 键必须在 properties 中：" + key.asText());
		}

		// 成功 data：恒 1 键 token
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorWechatLiteLoginData");
		JsonNode props = data.path("properties");
		assertEquals(1, props.size(), "data 恒 1 键");
		assertEquals("string", props.path("token").path("type").asText());

		// 200 oneOf 含成功信封与 Dingo 业务失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorWechatLiteLoginSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));

		// 500 兜底；公开无 HTTP 401/403
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("401").isMissingNode(), "公开端点无 HTTP 401");
		assertTrue(op.path("responses").path("403").isMissingNode(), "公开端点无 HTTP 403");
	}
}