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

/** #396 获取操作员信息：live /v3/api-docs/admin 校验 GET 3 参数、data 双分支 oneOf、店铺行/角色行键集与默认 AdminBearer。 */
@SpringBootTest(
		classes = OperatorGetInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorGetInfoSpecTest {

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
	void getInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/getinfo").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.getinfo.get", op.path("operationId").asText());

		// GET 无 requestBody；3 个 query 参数（operator_id 忽略 / is_app / country_code），均可选
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "应有 3 个参数，实际：" + params.size());
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 可选");
			assertTrue(
					p.path("name").asText().equals("operator_id")
							|| p.path("name").asText().equals("is_app")
							|| p.path("name").asText().equals("country_code"),
					"未知参数：" + p.path("name").asText());
		}

		// 200 → 成功信封；data oneOf 双分支
		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.toString().contains("CompanysOperatorGetInfoSuccessEnvelope"));
		JsonNode dataOneOf =
				root.path("components").path("schemas").path("CompanysOperatorGetInfoSuccessEnvelope")
						.path("properties").path("data").path("oneOf");
		assertEquals(2, dataOneOf.size(), "data oneOf：Salesperson / Normal");
		assertTrue(dataOneOf.toString().contains("CompanysOperatorGetInfoSalesperson"));
		assertTrue(dataOneOf.toString().contains("CompanysOperatorGetInfoNormal"));

		// Normal 分支 33 键
		JsonNode normal = root.path("components").path("schemas").path("CompanysOperatorGetInfoNormal");
		JsonNode normalProps = normal.path("properties");
		assertEquals(33, normalProps.size(), "Normal 33 键，实际：" + normalProps.size());
		assertTrue(normalProps.has("logintype") && normalProps.has("supplier_check_status")
				&& normalProps.has("username_lang") && normalProps.has("contact_lang")
				&& normalProps.has("split_ledger_info_lang") && normalProps.has("work_userid")
				&& normalProps.has("role_data") && normalProps.has("distributors")
				&& normalProps.has("password") && normalProps.has("distributor_ids"));

		// Salesperson 分支 10 键
		JsonNode salesperson = root.path("components").path("schemas").path("CompanysOperatorGetInfoSalesperson");
		assertEquals(10, salesperson.path("properties").size(), "Salesperson 10 键");
		assertTrue(salesperson.path("properties").has("logintype")
				&& salesperson.path("properties").has("shop_area_ids"));

		// 店铺行 80 键 + 嵌套自配送规则
		JsonNode store = root.path("components").path("schemas").path("CompanysOperatorGetInfoStoreRow");
		JsonNode storeProps = store.path("properties");
		assertEquals(80, storeProps.size(), "店铺行 80 键，实际：" + storeProps.size());
		assertTrue(storeProps.has("is_center") && storeProps.has("selfDeliveryRule")
				&& storeProps.has("store_address") && storeProps.has("distance_show"));
		JsonNode rule = root.path("components").path("schemas").path("CompanysOperatorGetInfoSelfDeliveryRule");
		assertEquals(4, rule.path("properties").size());
		JsonNode tier = root.path("components").path("schemas").path("CompanysOperatorGetInfoSelfDeliveryTier");
		assertEquals(3, tier.path("properties").size());

		// 角色行 8 键
		JsonNode role = root.path("components").path("schemas").path("CompanysOperatorGetInfoRoleRow");
		assertEquals(8, role.path("properties").size());
		assertTrue(role.path("properties").has("permission") && role.path("properties").has("role_source"));

		// 失败响应：401/403/500；无业务 422 形态
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());

		// admin 默认 AdminBearer（方法级 @AdminAuth，无覆盖）
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1);
		assertTrue(security.get(0).has("AdminBearer"));
	}
}