package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.auth.OperatorJwtBlacklistPort;
import cn.shopex.ecshopx.common.auth.OperatorJwtIssuerPort;
import cn.shopex.ecshopx.companys.api.admin.v1.OperatorsController;
import cn.shopex.ecshopx.companys.config.CommonApiTokenProperties;
import cn.shopex.ecshopx.companys.service.OperatorBasicUserService;
import cn.shopex.ecshopx.companys.service.OperatorDistributorSelectionService;
import cn.shopex.ecshopx.companys.service.OperatorGetUserDataService;
import cn.shopex.ecshopx.companys.service.OperatorLogsQueryService;
import cn.shopex.ecshopx.companys.service.OperatorStatusChangeService;
import cn.shopex.ecshopx.companys.service.OperatorsCommandService;
import cn.shopex.ecshopx.companys.service.OperatorsImageVcodeService;
import cn.shopex.ecshopx.companys.service.OperatorsYdleadsService;
import cn.shopex.ecshopx.companys.service.auth.OperatorAuthService;
import cn.shopex.ecshopx.companys.service.auth.OperatorForgetPasswordSmsSendService;
import cn.shopex.ecshopx.companys.service.auth.OperatorPasswordResetService;
import cn.shopex.ecshopx.companys.service.auth.OperatorShopexOAuthAuthorizeUrlService;
import cn.shopex.ecshopx.companys.service.auth.OperatorTokenRefreshService;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassApplyService;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassApproveService;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassDetailPort;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassListService;
import cn.shopex.ecshopx.companys.service.datapass.OperatorDataPassLogQueryService;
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

/** #405 重置密码：live /v3/api-docs/admin 校验公开 security 空覆盖、操作级 requestBody 3 键、data 恒 1 键 message。 */
@SpringBootTest(
		classes = OperatorResetPasswordSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorResetPasswordSpecTest {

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
		OperatorsController operatorsController() {
			return new OperatorsController(
					Mockito.mock(OperatorDataPassApplyService.class),
					Mockito.mock(OperatorDataPassApproveService.class),
					Mockito.mock(OperatorDataPassListService.class),
					Mockito.mock(OperatorDataPassDetailPort.class),
					Mockito.mock(OperatorsYdleadsService.class),
					Mockito.mock(OperatorAuthService.class),
					Mockito.mock(OperatorJwtIssuerPort.class),
					Mockito.mock(OperatorJwtBlacklistPort.class),
					Mockito.mock(OperatorPasswordResetService.class),
					Mockito.mock(OperatorDistributorSelectionService.class),
					Mockito.mock(OperatorForgetPasswordSmsSendService.class),
					Mockito.mock(OperatorsImageVcodeService.class),
					Mockito.mock(OperatorStatusChangeService.class),
					Mockito.mock(OperatorsCommandService.class),
					Mockito.mock(OperatorLogsQueryService.class),
					Mockito.mock(OperatorDataPassLogQueryService.class),
					Mockito.mock(OperatorShopexOAuthAuthorizeUrlService.class),
					Mockito.mock(OperatorBasicUserService.class),
					Mockito.mock(OperatorGetUserDataService.class),
					Mockito.mock(CommonApiTokenProperties.class),
					Mockito.mock(OperatorTokenRefreshService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void resetPasswordOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/resetpassword").path("post");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.resetpassword", op.path("operationId").asText());

		// 公开端点：空 @SecurityRequirements 覆盖分组默认 → security: []
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "security 应为空数组（公开）");

		// FlexibleBody Map 与 HttpServletRequest 均 hidden：无 query/path 参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"双参数 hidden，不应有 parameters");

		// 操作级 requestBody：application/json + 文档专用 body schema（3 键）
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "body 可省略（required=false）");
		JsonNode bodyContent = requestBody.path("content").path("application/json");
		assertTrue(bodyContent.path("schema").toString().contains("CompanysOperatorResetPasswordBody"));

		JsonNode body = root.path("components").path("schemas").path("CompanysOperatorResetPasswordBody");
		JsonNode bodyProps = body.path("properties");
		assertEquals(3, bodyProps.size(), "请求体恒 3 键");
		assertTrue(bodyProps.has("account") && bodyProps.has("code") && bodyProps.has("newpassword"));

		// 成功 data：恒 1 键 message
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorResetPasswordData");
		JsonNode props = data.path("properties");
		assertEquals(1, props.size(), "data 恒 1 键");
		assertEquals("string", props.path("message").path("type").asText());

		// 200 oneOf 含成功信封与 Dingo 业务失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorResetPasswordSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));

		// 500 兜底；公开无拦截器鉴权 → 无 HTTP 401/403 形态
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("401").isMissingNode(), "公开端点无 HTTP 401");
		assertTrue(op.path("responses").path("403").isMissingNode(), "公开端点无 HTTP 403");
	}
}