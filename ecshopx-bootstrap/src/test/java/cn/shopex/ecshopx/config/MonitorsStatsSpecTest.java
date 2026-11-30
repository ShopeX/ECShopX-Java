package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.SourcesMonitorsController;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.MonitorsAddService;
import cn.shopex.ecshopx.datacube.service.MonitorsDeleteService;
import cn.shopex.ecshopx.datacube.service.MonitorsDetailService;
import cn.shopex.ecshopx.datacube.service.MonitorsListService;
import cn.shopex.ecshopx.datacube.service.MonitorsRelSourcesService;
import cn.shopex.ecshopx.datacube.service.MonitorsStatsService;
import cn.shopex.ecshopx.datacube.service.MonitorsWxaCode64Service;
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

/** #514 获取监控页面的来源统计：live /v3/api-docs/admin 校验 AdminBearer、monitor_id/date_type 必填 + date_type 6 枚举、Dingo 仅 data 信封（stats_total 9 键 + stats_list 行 13 键）、200 oneOf 4、401 双形态、无 400。 */
@SpringBootTest(
		classes = MonitorsStatsSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MonitorsStatsSpecTest {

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
		SourcesMonitorsController sourcesMonitorsController() {
			return new SourcesMonitorsController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DatacubeShopRoutePermissionService.class),
					Mockito.mock(MonitorsAddService.class),
					Mockito.mock(MonitorsDeleteService.class),
					Mockito.mock(MonitorsDetailService.class),
					Mockito.mock(MonitorsListService.class),
					Mockito.mock(MonitorsRelSourcesService.class),
					Mockito.mock(MonitorsStatsService.class),
					Mockito.mock(MonitorsWxaCode64Service.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void monitorsStatsOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/datacube/monitorsstats").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("monitors.stats", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据立方页面监控"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 4 个 query：monitor_id/date_type 必填，begin_date/end_date 可选；全 String
		JsonNode params = op.path("parameters");
		assertEquals(4, params.size(), "应有 4 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertEquals("string", p.path("schema").path("type").asText());
			String name = p.path("name").asText();
			boolean expectRequired = "monitor_id".equals(name) || "date_type".equals(name);
			assertEquals(expectRequired, p.path("required").asBoolean(false), name + " 必填性");
			if ("date_type".equals(name)) {
				assertEquals(6, p.path("schema").path("enum").size(), "date_type 6 枚举");
			}
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		assertTrue(op.path("responses").path("400").isMissingNode(), "无 400 分支");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功 Dingo 仅 data；data 恒 2 键；stats_total 9 键；stats_list 行 13 键
		JsonNode envelope = schemas.path("DatacubeMonitorsStatsSuccessEnvelope");
		assertEquals(1, envelope.path("properties").size(), "Dingo 信封仅 data 键");
		JsonNode dataProps = schemas.path("DatacubeMonitorsStatsData").path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("stats_total") && dataProps.has("stats_list"));
		JsonNode total = schemas.path("DatacubeMonitorsStatsTotal").path("properties");
		assertEquals(9, total.size(), "stats_total 恒 9 键");
		assertTrue(total.has("total_pv") && total.has("total_pay_amount")
				&& total.has("total_conversion_rate") && total.has("total_register_num"));
		JsonNode row = schemas.path("DatacubeMonitorsStatsRow").path("properties");
		assertEquals(13, row.size(), "stats_list 行恒 13 键");
		assertTrue(row.has("source_name") && row.has("register_num") && row.has("conversion_rate")
				&& row.has("total_pay_amount"));

		// 200 oneOf 4：成功 + @Activated 失败 + 嵌入 403 + 业务 422
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("DatacubeMonitorsStatsSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeMonitorsStatsActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataForbiddenEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("DatacubeCompanyDataUnauthorizedPlainEnvelope"));

		// 403 标准信封 + 500
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}