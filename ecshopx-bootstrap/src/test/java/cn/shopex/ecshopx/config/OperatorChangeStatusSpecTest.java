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

/** #394 修改账号状态：live /v3/api-docs/admin 校验操作级 requestBody 2 键必填、data.status 恒 25 键与默认 AdminBearer。 */
@SpringBootTest(
		classes = OperatorChangeStatusSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorChangeStatusSpecTest {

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
	void changeStatusOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/changestatus").path("put");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("operator.status.change", op.path("operationId").asText());

		// FlexibleBody Map 与 HttpServletRequest 均 hidden：无任何 query/path 参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"双参数 hidden，不应有 parameters");

		// 操作级 requestBody：required=true（@FlexibleBody 缺省 required）+ 文档专用 body schema（2 键）
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(false), "body 必填（required=true）");
		JsonNode bodyContent = requestBody.path("content").path("application/json");
		assertTrue(bodyContent.path("schema").toString().contains("CompanysOperatorChangeStatusBody"));

		JsonNode body = root.path("components").path("schemas").path("CompanysOperatorChangeStatusBody");
		JsonNode bodyProps = body.path("properties");
		assertEquals(2, bodyProps.size(), "请求体恒 2 键");
		assertTrue(bodyProps.has("operator_id") && bodyProps.has("is_disable"));
		JsonNode bodyRequired = body.path("required");
		assertTrue(bodyRequired.toString().contains("operator_id")
				&& bodyRequired.toString().contains("is_disable"), "两键均必填");
		assertTrue(bodyProps.path("is_disable").path("enum").toString().contains("0")
				&& bodyProps.path("is_disable").path("enum").toString().contains("1"), "is_disable 仅 0/1");

		// 成功 data.status：恒 25 键账号行
		JsonNode row = root.path("components").path("schemas").path("CompanysOperatorChangeStatusRow");
		JsonNode props = row.path("properties");
		assertEquals(25, props.size(), "status 行恒 25 键，实际：" + props.size());
		assertEquals("integer", props.path("is_disable").path("type").asText());
		assertEquals("array", props.path("distributor_ids").path("type").asText());
		assertEquals("string", props.path("password").path("type").asText());
		assertTrue(props.has("operator_type") && props.has("dealer_parent_id") && props.has("updated"));
		JsonNode envelopeData =
				root.path("components").path("schemas").path("CompanysOperatorChangeStatusSuccessEnvelope")
						.path("properties").path("data");
		assertTrue(envelopeData.toString().contains("CompanysOperatorChangeStatusData"),
				"data 引用 CompanysOperatorChangeStatusData");
		JsonNode dataStatus =
				root.path("components").path("schemas").path("CompanysOperatorChangeStatusData")
						.path("properties").path("status");
		assertTrue(dataStatus.toString().contains("CompanysOperatorChangeStatusRow"),
				"data.status 引用 CompanysOperatorChangeStatusRow");

		// 200 oneOf 含成功信封、Dingo 业务失败信封与 @Activated 失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorChangeStatusSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysOperatorChangeStatusActivatedFailEnvelope"));

		// 失败响应齐备
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());

		// admin 默认 AdminBearer（方法级 @AdminAuth，无覆盖）
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1);
		assertTrue(security.get(0).has("AdminBearer"));
	}
}