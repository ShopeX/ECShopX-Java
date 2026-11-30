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

/** #400 获取oauth登出链接：live /v3/api-docs/admin 校验公开 security 空覆盖、无入参、data 恒 1 键 url 与无 401/403 形态。 */
@SpringBootTest(
		classes = OperatorOauthLogoutSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorOauthLogoutSpecTest {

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
	void oauthLogoutOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/oauth/logout").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.oauth.logout.get", op.path("operationId").asText());

		// 公开端点：空 @SecurityRequirements 覆盖分组默认 → security: []
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "security 应为空数组（公开）");

		// 无入参；GET 无 requestBody
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 200 → 成功信封；data 恒 1 键 url
		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.toString().contains("CompanysOperatorOauthLogoutSuccessEnvelope"));
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorOauthLogoutData");
		JsonNode props = data.path("properties");
		assertEquals(1, props.size(), "data 恒 1 键");
		assertEquals("string", props.path("url").path("type").asText());

		// 500 兜底；公开无业务校验 → 无 401/403 形态
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("401").isMissingNode(), "公开端点无 401");
		assertTrue(op.path("responses").path("403").isMissingNode(), "公开端点无 403");
	}
}