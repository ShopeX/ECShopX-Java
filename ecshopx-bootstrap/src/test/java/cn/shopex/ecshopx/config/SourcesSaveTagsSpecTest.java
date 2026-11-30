package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.SourcesController;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.SourcesCreateService;
import cn.shopex.ecshopx.datacube.service.SourcesDeleteService;
import cn.shopex.ecshopx.datacube.service.SourcesDetailService;
import cn.shopex.ecshopx.datacube.service.SourcesListService;
import cn.shopex.ecshopx.datacube.service.SourcesPatchSaveTagsService;
import cn.shopex.ecshopx.datacube.service.SourcesUpdateService;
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

/** #517 来源绑定会员标签：live /v3/api-docs/admin 校验 AdminBearer、FlexibleBody hidden + 操作级 requestBody（tags_id/source_ids 可选）、成功 200 空响应体、200 oneOf 3（全失败形态）、401 双形态、无 400。 */
@SpringBootTest(
		classes = SourcesSaveTagsSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SourcesSaveTagsSpecTest {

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
		SourcesController sourcesController() {
			return new SourcesController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DatacubeShopRoutePermissionService.class),
					Mockito.mock(SourcesCreateService.class),
					Mockito.mock(SourcesDeleteService.class),
					Mockito.mock(SourcesUpdateService.class),
					Mockito.mock(SourcesPatchSaveTagsService.class),
					Mockito.mock(SourcesListService.class),
					Mockito.mock(SourcesDetailService.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void sourcesSaveTagsOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/datacube/savetags").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("source.savetags", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据立方来源"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：required=false，2 键均可选
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "@FlexibleBody(required=false)");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("DatacubeSourcesSaveTagsBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("DatacubeSourcesSaveTagsBody");
		assertEquals(2, body.path("properties").size(), "请求体恒 2 键");
		assertTrue(body.path("properties").has("tags_id") && body.path("properties").has("source_ids"));
		assertTrue(body.path("required").isMissingNode() || body.path("required").isEmpty(),
				"tags_id/source_ids 均可选");

		// 200 oneOf 3：@Activated 失败 + 嵌入 403 + 业务 422（成功为空响应体）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DatacubeSourcesSaveTagsActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataForbiddenEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(op.path("responses").path("200").path("description").asText().contains("空响应体"),
				"200 描述须注明成功空响应体");

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("DatacubeCompanyDataUnauthorizedPlainEnvelope"));

		// 403 标准信封 + 500；无 400
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无 400 分支");
	}
}