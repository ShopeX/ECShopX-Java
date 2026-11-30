package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.port.MerchantPaymentTradeQueryPort;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.distribution.api.admin.v1.CashWithdrawalController;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalListCoreService;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalListRequestGate;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalPayinfoRequestGate;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalProcessRequestGate;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalProcessService;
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

/** #537 获取佣金提现列表：live /v3/api-docs/admin 校验 AdminBearer、5 query（page/pageSize Integer 必填 + mobile/status/distributor_id 可选）、标准 ApiResult data 恒 2 键（行 16 键）、200 oneOf 3、400 类型错误、401 双形态（Dingo + 包装）、无 requestBody。 */
@SpringBootTest(
		classes = DistributionCashWithdrawalListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionCashWithdrawalListSpecTest {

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
		CashWithdrawalController cashWithdrawalController() {
			return new CashWithdrawalController(
					Mockito.mock(CashWithdrawalListRequestGate.class),
					Mockito.mock(CashWithdrawalListCoreService.class),
					Mockito.mock(CashWithdrawalPayinfoRequestGate.class),
					Mockito.mock(MerchantPaymentTradeQueryPort.class),
					Mockito.mock(CashWithdrawalProcessRequestGate.class),
					Mockito.mock(CashWithdrawalProcessService.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionCashWithdrawalListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distribution/cash_withdrawals").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.cash_withdrawal.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销佣金提现"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 5 个 query：page/pageSize Integer 必填，mobile/status/distributor_id String 可选
		JsonNode params = op.path("parameters");
		assertEquals(5, params.size(), "应有 5 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			boolean isInt = "page".equals(name) || "pageSize".equals(name);
			assertEquals(isInt ? "integer" : "string", p.path("schema").path("type").asText(), name + " 类型");
			assertEquals(isInt, p.path("required").asBoolean(false), name + " 必填性");
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功标准 ApiResult：data 恒 2 键；行恒 16 键
		JsonNode envelope = schemas.path("DistributionCashWithdrawalListSuccessEnvelope");
		assertTrue(envelope.path("properties").has("code") && envelope.path("properties").has("msg"));
		JsonNode dataProps = schemas.path("DistributionCashWithdrawalListData").path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("list") && dataProps.has("total_count"));
		JsonNode row = schemas.path("DistributionCashWithdrawalListRow").path("properties");
		assertEquals(16, row.size(), "行恒 16 键");
		assertTrue(row.has("id") && row.has("distributor_id") && row.has("money")
				&& row.has("status") && row.has("alipay_name") && row.has("alipay_account"));

		// 200 oneOf 3：成功 + @Activated 失败 + 业务（嵌入 422/403）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionCashWithdrawalListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionCashWithdrawalListActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 400 单形态：参数类型错误
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("CompanysParamTypeMismatchEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器包装（类级 unauthorized=true）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 标准信封 + 500
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}