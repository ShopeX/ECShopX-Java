package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.distribution.api.admin.v1.DistributeLogsController;
import cn.shopex.ecshopx.distribution.service.DistributeCompanyCountService;
import cn.shopex.ecshopx.distribution.service.DistributeLogsListCoreService;
import cn.shopex.ecshopx.distribution.service.DistributeLogsListRequestGate;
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

/** #540 获取分销统计：live /v3/api-docs/admin 校验 AdminBearer、无入参、标准 ApiResult data 恒 7 键（驼峰 Long）、200 oneOf 3、401 双形态（Dingo + 包装）、无 400。 */
@SpringBootTest(
		classes = DistributionCountSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionCountSpecTest {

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
		DistributeLogsController distributeLogsController() {
			return new DistributeLogsController(
					Mockito.mock(DistributeLogsListRequestGate.class),
					Mockito.mock(DistributeLogsListCoreService.class),
					Mockito.mock(DistributeCompanyCountService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionCountOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distribution/count").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("front.wxapp.distribution.count", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销佣金记录"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无入参，无 requestBody
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		assertTrue(op.path("responses").path("400").isMissingNode(), "无 400 分支");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功标准 ApiResult：data 恒 7 键
		JsonNode envelope = schemas.path("DistributionCountSuccessEnvelope");
		assertTrue(envelope.path("properties").has("code") && envelope.path("properties").has("msg"));
		JsonNode dataProps = schemas.path("DistributionCountData").path("properties");
		assertEquals(7, dataProps.size(), "data 恒 7 键");
		assertTrue(dataProps.has("itemTotalPrice") && dataProps.has("rebateTotal")
				&& dataProps.has("noCloseRebate") && dataProps.has("cashWithdrawalRebate")
				&& dataProps.has("freezeCashWithdrawalRebate") && dataProps.has("rechargeRebate")
				&& dataProps.has("payedRebate"));

		// 200 oneOf 3：成功 + @Activated 失败 + 业务（嵌入 403/422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionCountSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionCountActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器包装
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