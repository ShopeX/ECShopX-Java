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

/** #522 更新来源：live /v3/api-docs/admin 校验 AdminBearer、1 必填 path 参数 + FlexibleBody hidden 操作级 requestBody（复用 CreateBody）、标准 ApiResult data 恒 6 键、200 oneOf 4、401 双形态、无 400。 */
@SpringBootTest(
		classes = SourcesUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SourcesUpdateSpecTest {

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
	void sourcesUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/datacube/sources/{source_id}");
		JsonNode op = path.path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("source.update", op.path("operationId").asText());
		assertEquals("source.detail", path.path("get").path("operationId").asText(),
				"同路径 GET operation 不受影响");
		assertEquals("source.delete", path.path("delete").path("operationId").asText(),
				"同路径 DELETE operation 不受影响");
		assertTrue(op.path("tags").toString().contains("管理端-数据立方来源"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 1 个必填 path 参数（String）；FlexibleBody hidden 无参数残留
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 source_id 一个参数");
		JsonNode p = params.get(0);
		assertEquals("source_id", p.path("name").asText());
		assertEquals("path", p.path("in").asText());
		assertTrue(p.path("required").asBoolean(false), "path 参数必填");
		assertEquals("string", p.path("schema").path("type").asText());

		// 操作级 requestBody：required=false，复用 CreateBody（2 键，source_name 必填）
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "@FlexibleBody(required=false)");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("DatacubeSourcesCreateBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("DatacubeSourcesCreateBody");
		assertEquals(2, body.path("properties").size(), "请求体恒 2 键");
		assertEquals(1, body.path("required").size(), "仅 source_name 必填");

		// 成功标准 ApiResult：data 恒 6 键
		JsonNode envelope = schemas.path("DatacubeSourcesUpdateSuccessEnvelope");
		assertTrue(envelope.path("properties").has("code") && envelope.path("properties").has("msg"));
		JsonNode dataProps = schemas.path("DatacubeSourcesUpdateData").path("properties");
		assertEquals(6, dataProps.size(), "data 恒 6 键");
		assertTrue(dataProps.has("source_id") && dataProps.has("source_name") && dataProps.has("tags_id")
				&& dataProps.has("updated"));

		// 200 oneOf 4：成功 + @Activated 失败 + 嵌入 403 + 业务 422
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("DatacubeSourcesUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeSourcesUpdateActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataForbiddenEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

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