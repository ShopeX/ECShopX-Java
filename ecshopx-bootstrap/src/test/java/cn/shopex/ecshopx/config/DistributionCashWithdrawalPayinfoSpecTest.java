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

/** #547 获取佣金提现支付信息：live /v3/api-docs/admin 校验 AdminBearer、cash_withdrawal_id path（String 必填）、无 requestBody、标准 ApiResult data 恒 2 键（行 32 键）、200 oneOf 3（成功 + @Activated 失败 + 嵌入业务失败）、401 双形态、403 拦截器、500、无真实 400。 */
@SpringBootTest(
		classes = DistributionCashWithdrawalPayinfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionCashWithdrawalPayinfoSpecTest {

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
	void distributionCashWithdrawalPayinfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths")
						.path("/api/v1/distributor/cash_withdrawal/payinfo/{cash_withdrawal_id}")
						.path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.cash_withdrawal.payinfo", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销佣金提现"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 cash_withdrawal_id 一个 path 参数（String 必填）；HttpServletRequest hidden；GET 无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 cash_withdrawal_id 一个 path 参数");
		assertEquals("cash_withdrawal_id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(false), "path 必填");
		assertEquals("string", params.get(0).path("schema").path("type").asText());
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功标准 ApiResult：data 恒 2 键 list + total_count
		JsonNode dataProps = schemas.path("DistributionCashWithdrawalPayinfoData").path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("list"));
		assertTrue(dataProps.has("total_count"));
		// 行恒 32 键
		JsonNode rowProps = schemas.path("DistributionCashWithdrawalPayinfoRow").path("properties");
		assertEquals(32, rowProps.size(), "商户支付交易行恒 32 键");
		assertTrue(rowProps.has("merchant_trade_id"));
		assertTrue(rowProps.has("rel_scene_name"));
		assertTrue(rowProps.has("bind_card_id"));

		// 200 oneOf 3：成功 + @Activated 失败 + 嵌入业务失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionCashWithdrawalPayinfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionCashWithdrawalPayinfoActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器包装
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 拦截器标准信封 + 500；无真实 400（path 为 String，BadRequest 走嵌入 422）
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
	}
}