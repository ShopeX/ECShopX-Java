package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.deposit.api.admin.v1.RechargeController;
import cn.shopex.ecshopx.deposit.service.DepositAdminRechargeService;
import cn.shopex.ecshopx.deposit.service.DepositCountIndexReadService;
import cn.shopex.ecshopx.deposit.service.DepositShopRoutePermissionService;
import cn.shopex.ecshopx.deposit.service.DepositTradeListDatapassService;
import cn.shopex.ecshopx.deposit.service.DepositTradeListService;
import cn.shopex.ecshopx.deposit.service.RechargeAgreementReadService;
import cn.shopex.ecshopx.deposit.service.RechargeAgreementWriteService;
import cn.shopex.ecshopx.deposit.service.RechargeMultipleWriteService;
import cn.shopex.ecshopx.deposit.service.RechargeRuleCreateService;
import cn.shopex.ecshopx.deposit.service.RechargeRuleDeleteService;
import cn.shopex.ecshopx.deposit.service.RechargeRuleListService;
import cn.shopex.ecshopx.deposit.service.RechargeRuleUpdateService;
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

/** #530 deposit.rule.edit：live /v3/api-docs/admin 校验 AdminBearer、FlexibleBody hidden + 操作级 requestBody（id/fixed_money/rule_type 必填）、标准 ApiResult data 恒 status=true、200 oneOf 4（含嵌入 400/422）、401 双形态、无真实 400。 */
@SpringBootTest(
		classes = DepositRechargeRuleUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DepositRechargeRuleUpdateSpecTest {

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
		RechargeController rechargeController() {
			return new RechargeController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DepositShopRoutePermissionService.class),
					Mockito.mock(RechargeRuleCreateService.class),
					Mockito.mock(RechargeRuleUpdateService.class),
					Mockito.mock(RechargeRuleDeleteService.class),
					Mockito.mock(RechargeAgreementReadService.class),
					Mockito.mock(RechargeAgreementWriteService.class),
					Mockito.mock(DepositAdminRechargeService.class),
					Mockito.mock(RechargeMultipleWriteService.class),
					Mockito.mock(DepositCountIndexReadService.class),
					Mockito.mock(RechargeRuleListService.class),
					Mockito.mock(DepositTradeListService.class),
					Mockito.mock(DepositTradeListDatapassService.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void depositRechargeRuleUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/deposit/rechargerule");
		JsonNode op = path.path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("deposit.rule.edit", op.path("operationId").asText());
		assertEquals("deposit.rule.create", path.path("post").path("operationId").asText(),
				"同路径 POST operation 不受影响");
		assertTrue(op.path("tags").toString().contains("管理端-储值充值"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：required=false，4 键，id/fixed_money/rule_type 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "@FlexibleBody(required=false)");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("DepositRechargeRuleUpdateBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("DepositRechargeRuleUpdateBody");
		assertEquals(4, body.path("properties").size(), "请求体恒 4 键");
		assertTrue(body.path("properties").has("id") && body.path("properties").has("fixed_money")
				&& body.path("properties").has("rule_type") && body.path("properties").has("rule_data"));
		assertEquals(3, body.path("required").size(), "id/fixed_money/rule_type 必填");

		// 成功标准 ApiResult：data 恒 1 键 status
		JsonNode envelope = schemas.path("DepositRechargeRuleUpdateSuccessEnvelope");
		assertTrue(envelope.path("properties").has("code") && envelope.path("properties").has("msg"));
		JsonNode dataProps = schemas.path("DepositRechargeRuleUpdateData").path("properties");
		assertEquals(1, dataProps.size(), "data 恒 1 键");
		assertTrue(dataProps.has("status"));
		assertEquals("boolean", dataProps.path("status").path("type").asText());

		// 200 oneOf 4：成功 + @Activated 失败 + 嵌入 403 + 业务（嵌入 400/422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("DepositRechargeRuleUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DepositRechargeRuleUpdateActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DepositRechargeForbiddenEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("DepositRechargeUnauthorizedPlainEnvelope"));

		// 403 标准信封 + 500；无真实 400
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400（业务失败嵌入 400/422）");
	}
}