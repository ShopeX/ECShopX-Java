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

/** #542 获取佣金记录：live /v3/api-docs/admin 校验 AdminBearer、4 query（page/pageSize Integer 必填 + distributor_id/is_close 可选）、标准 ApiResult data 恒 2 键（行 19 键）、200 oneOf 3、400 类型错误、401 双形态（Dingo + 包装）。 */
@SpringBootTest(
		classes = DistributionLogsListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionLogsListSpecTest {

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
	void distributionLogsListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distribution/logs").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("front.wxapp.distribution.log", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销佣金记录"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 4 个 query：page/pageSize Integer 必填，distributor_id/is_close String 可选
		JsonNode params = op.path("parameters");
		assertEquals(4, params.size(), "应有 4 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			boolean isInt = "page".equals(name) || "pageSize".equals(name);
			assertEquals(isInt ? "integer" : "string", p.path("schema").path("type").asText(), name + " 类型");
			assertEquals(isInt, p.path("required").asBoolean(false), name + " 必填性");
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功标准 ApiResult：data 恒 2 键；行恒 19 键
		JsonNode envelope = schemas.path("DistributionLogsListSuccessEnvelope");
		assertTrue(envelope.path("properties").has("code") && envelope.path("properties").has("msg"));
		JsonNode dataProps = schemas.path("DistributionLogsListData").path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("total_count") && dataProps.has("list"));
		JsonNode row = schemas.path("DistributionLogsListRow").path("properties");
		assertEquals(19, row.size(), "行恒 19 键");
		assertTrue(row.has("id") && row.has("distributor_id") && row.has("rebate")
				&& row.has("is_close") && row.has("plan_close_date") && row.has("create_time"));

		// 200 oneOf 3：成功 + @Activated 失败 + 业务（嵌入 422/403）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionLogsListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionLogsListActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 400 单形态：参数类型错误
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("CompanysParamTypeMismatchEnvelope"));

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