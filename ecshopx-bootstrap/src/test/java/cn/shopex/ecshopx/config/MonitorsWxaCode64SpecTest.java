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

/** #515 获取监控的小程序码参数：live /v3/api-docs/admin 校验 AdminBearer、GET 双通道等价 query（monitor_id/source_id 必填）、无 requestBody、Dingo 仅 data 信封（base64Image）、200 oneOf 2、401 单 Dingo 形态、无 @Activated/原文 401/嵌入 403。 */
@SpringBootTest(
		classes = MonitorsWxaCode64SpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MonitorsWxaCode64SpecTest {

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
	void monitorsWxaCode64OperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/datacube/monitorsWxaCode64").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("monitors.wxacode64", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据立方页面监控"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 双通道：2 个必填 query（monitor_id/source_id），无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "应有 monitor_id/source_id 两个等价 query");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertTrue(p.path("required").asBoolean(false), p.path("name").asText() + " 必填");
			assertEquals("string", p.path("schema").path("type").asText());
		}
		assertTrue(params.toString().contains("monitor_id") && params.toString().contains("source_id"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不输出 requestBody");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功 Dingo 仅 data；data 恒 1 键 base64Image
		JsonNode envelope = schemas.path("DatacubeMonitorsWxaCode64SuccessEnvelope");
		assertEquals(1, envelope.path("properties").size(), "Dingo 信封仅 data 键");
		JsonNode dataProps = schemas.path("DatacubeMonitorsWxaCode64Data").path("properties");
		assertEquals(1, dataProps.size(), "data 恒 1 键");
		assertTrue(dataProps.has("base64Image"));
		assertEquals("string", dataProps.path("base64Image").path("type").asText());

		// 200 oneOf 2：成功 + 业务 422（无 @Activated/嵌入 403）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("DatacubeMonitorsWxaCode64SuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 单 Dingo 形态（无 oneOf）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(schema401.path("oneOf").isMissingNode(), "401 单形态，无 oneOf");

		// 403 标准信封 + 500；无 400
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无 400 分支");
	}
}