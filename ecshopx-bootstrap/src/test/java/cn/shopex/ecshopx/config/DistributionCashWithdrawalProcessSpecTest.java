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

/** #536 处理佣金提现申请：live /v3/api-docs/admin 校验 AdminBearer、id path + process_type/remarks query（query 优先 body 回退）+ 操作级 requestBody、标准 ApiResult data 恒 status=true、200 oneOf 3、401 双形态（Dingo + 平铺，方法级 unauthorized=false）、无真实 400。 */
@SpringBootTest(
		classes = DistributionCashWithdrawalProcessSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionCashWithdrawalProcessSpecTest {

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
	void distributionCashWithdrawalProcessOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/distribution/cash_withdrawal/{id}").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("distribution.cash_withdrawal.process", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销佣金提现"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 3 个参数：id path 必填，process_type query 必填，remarks query 可选
		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "应有 id/process_type/remarks 三个参数");
		for (JsonNode p : params) {
			String name = p.path("name").asText();
			if ("id".equals(name)) {
				assertEquals("path", p.path("in").asText());
				assertTrue(p.path("required").asBoolean(false));
			} else {
				assertEquals("query", p.path("in").asText());
				assertEquals("process_type".equals(name), p.path("required").asBoolean(false),
						name + " 必填性");
			}
		}

		// 操作级 requestBody（body 回退）：required=false，2 键，process_type 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("DistributionCashWithdrawalProcessBody");
		assertEquals(2, body.path("properties").size(), "请求体恒 2 键");
		assertTrue(body.path("properties").has("process_type") && body.path("properties").has("remarks"));
		assertEquals(1, body.path("required").size(), "process_type 必填");
		assertEquals(3, body.path("properties").path("process_type").path("enum").size(),
				"process_type 3 枚举");

		// 成功标准 ApiResult：data 恒 1 键 status
		JsonNode envelope = schemas.path("DistributionCashWithdrawalProcessSuccessEnvelope");
		assertTrue(envelope.path("properties").has("code") && envelope.path("properties").has("msg"));
		JsonNode dataProps = schemas.path("DistributionCashWithdrawalProcessData").path("properties");
		assertEquals(1, dataProps.size(), "data 恒 1 键");
		assertTrue(dataProps.has("status"));
		assertEquals("boolean", dataProps.path("status").path("type").asText());

		// 200 oneOf 3：成功 + @Activated 失败 + 业务（嵌入 422/403）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionCashWithdrawalProcessSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionCashWithdrawalProcessActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器平铺（方法级 unauthorized=false）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("DistributionCashWithdrawalUnauthorizedPlainEnvelope"));

		// 403 标准信封 + 500；无真实 400
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
	}
}