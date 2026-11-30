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

/** #532 deposit.rule.list：live /v3/api-docs/admin 校验 AdminBearer、2 隐式 query（page/pageSize 可选）、标准 ApiResult data 恒 2 键（行 6 键驼峰）、200 oneOf 3、401 双形态、无 400/422。 */
@SpringBootTest(
		classes = DepositRechargeRuleListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DepositRechargeRuleListSpecTest {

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
	void depositRechargeRuleListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/deposit/rechargerules").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("deposit.rule.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-储值充值"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 2 个隐式 query（page/pageSize 可选），无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "应有 page/pageSize 两个隐式 query");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 应可选");
			assertEquals("string", p.path("schema").path("type").asText());
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		assertTrue(op.path("responses").path("400").isMissingNode(), "无 400 分支");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功标准 ApiResult：data 恒 2 键；行恒 6 键驼峰
		JsonNode envelope = schemas.path("DepositRechargeRuleListSuccessEnvelope");
		assertTrue(envelope.path("properties").has("code") && envelope.path("properties").has("msg"));
		JsonNode dataProps = schemas.path("DepositRechargeRuleListData").path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("total_count") && dataProps.has("list"));
		JsonNode row = schemas.path("DepositRechargeRuleListRow").path("properties");
		assertEquals(6, row.size(), "行恒 6 键");
		assertTrue(row.has("id") && row.has("companyId") && row.has("money")
				&& row.has("ruleType") && row.has("ruleData") && row.has("createTime"));

		// 200 oneOf 3：成功 + @Activated 失败 + 嵌入 403
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DepositRechargeRuleListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DepositRechargeRuleListActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DepositRechargeForbiddenEnvelope"));

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("DepositRechargeUnauthorizedPlainEnvelope"));

		// 403 标准信封 + 500
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}