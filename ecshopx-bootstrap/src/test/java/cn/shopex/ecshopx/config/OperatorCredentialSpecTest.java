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

/** #395 登陆获取证书：live /v3/api-docs/admin 校验 GET 16 query 参数、security 空覆盖、证书 data 8 键与 401 包装形态。 */
@SpringBootTest(
		classes = OperatorCredentialSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorCredentialSpecTest {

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
	void credentialOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/credential").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.credential.get", op.path("operationId").asText());

		// 内部 token 端点：空 @SecurityRequirements 覆盖分组默认 → security: []
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "security 应为空数组（非 AdminBearer）");

		// GET 双通道：无 requestBody，body 键按等价 query 表达
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 16 个 query 参数（操作级声明）；仅 token 必填
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 16, "应有 16 个参数，实际：" + params.size());
		int requiredCount = 0;
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), p.path("name").asText() + " 应为 query");
			if (p.path("required").asBoolean(false)) {
				assertEquals("token", p.path("name").asText(), "仅 token 必填");
				requiredCount++;
			}
		}
		assertEquals(1, requiredCount);

		// 200 oneOf：成功信封 + Dingo 业务失败信封（含嵌入 400/403）
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorCredentialSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));

		// 证书 data：恒 7 键 + 条件键 distributor_ids（原始 JSON 字符串）
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorCredentialData");
		JsonNode props = data.path("properties");
		assertEquals(8, props.size(), "data 8 键（7 恒有 + distributor_ids 条件）");
		assertEquals("string", props.path("id").path("type").asText());
		assertEquals("boolean", props.path("is_authorizer").path("type").asText());
		assertEquals("string", props.path("distributor_ids").path("type").asText());
		assertTrue(props.has("company_id") && props.has("mobile") && props.has("operator_type")
				&& props.has("logintype") && props.has("menu_type"));
		assertFalse(props.has("password"), "证书摘要不含密码");
		assertFalse(props.has("merchant_id"), "控制器移除 merchant_id");
		assertFalse(props.has("shop_ids"), "控制器移除 shop_ids");

		// 401 包装形态（staff/merchant 分支 UnauthorizedException）；500 兜底；无 HTTP 403 形态
		JsonNode resp401 = op.path("responses").path("401");
		assertFalse(resp401.isMissingNode());
		assertTrue(resp401.path("content").path("application/json").path("schema").toString()
				.contains("CompanysAuthFailWrappedEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "无拦截器/HTTP 403 形态");
	}
}