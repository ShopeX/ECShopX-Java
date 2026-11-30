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

/** #413 获取微信oauth登录链接：live /v3/api-docs/admin 校验公开 security 空覆盖、company_id 必填、data 恒 1 键 url。 */
@SpringBootTest(
		classes = OperatorWechatAuthorizeUrlSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorWechatAuthorizeUrlSpecTest {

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
	void wechatAuthorizeUrlOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/wechat/authorizeurl").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.wechat.authorizeurl.get", op.path("operationId").asText());

		// 公开端点：空 @SecurityRequirements 覆盖分组默认 → security: []
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "security 应为空数组（公开）");

		// GET 无 requestBody；company_id query 必填，request hidden
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "应仅 company_id 一个参数");
		assertEquals("company_id", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(false), "company_id 必填");

		// 成功 data：恒 1 键 url
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorWechatAuthorizeUrlData");
		JsonNode props = data.path("properties");
		assertEquals(1, props.size(), "data 恒 1 键");
		assertEquals("string", props.path("url").path("type").asText());

		// 200 oneOf 含成功信封与 Dingo 业务失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorWechatAuthorizeUrlSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));

		// 500 兜底；公开无 HTTP 401/403
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("401").isMissingNode(), "公开端点无 HTTP 401");
		assertTrue(op.path("responses").path("403").isMissingNode(), "公开端点无 HTTP 403");
	}
}