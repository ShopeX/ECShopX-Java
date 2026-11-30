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

/** #420 获取企业微信oauth登录链接：live /v3/api-docs/admin 校验公开 security 空覆盖、GET query company_id、data 恒 1 键 url。 */
@SpringBootTest(
		classes = OperatorWorkwechatAuthorizeurlSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorWorkwechatAuthorizeurlSpecTest {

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
	void workwechatAuthorizeurlOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/workwechat/authorizeurl").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.workwechat.authorizeurl.get", op.path("operationId").asText());

		// 公开端点：空 @SecurityRequirements 覆盖分组默认 → security: []
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "security 应为空数组（公开）");

		// GET：仅 1 个 query 参数 company_id（required=true），无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "GET 仅 company_id 一个 query 参数");
		JsonNode p0 = params.get(0);
		assertEquals("company_id", p0.path("name").asText());
		assertEquals("query", p0.path("in").asText());
		assertTrue(p0.path("required").asBoolean(), "company_id 实际必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 成功 data：恒 1 键 url
		JsonNode data =
				root.path("components").path("schemas").path("CompanysOperatorWorkwechatAuthorizeurlData");
		JsonNode props = data.path("properties");
		assertEquals(1, props.size(), "data 恒 1 键");
		assertEquals("string", props.path("url").path("type").asText());

		// 200 oneOf 含成功信封与 Dingo 业务失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorWorkwechatAuthorizeurlSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));

		// 500 兜底；公开无 HTTP 401/403
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("401").isMissingNode(), "公开端点无 HTTP 401");
		assertTrue(op.path("responses").path("403").isMissingNode(), "公开端点无 HTTP 403");
	}
}