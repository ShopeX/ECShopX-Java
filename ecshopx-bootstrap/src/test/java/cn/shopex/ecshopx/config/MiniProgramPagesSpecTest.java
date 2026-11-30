package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.MiniProgramController;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.miniprogram.DatacubeMiniProgramPagesService;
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

/** #506 获取小程序的页面及参数信息：live /v3/api-docs/admin 校验 AdminBearer、wxappid 必填 query、Dingo 仅 data 信封（data 直接为数组，页面行 3 键 + pathParams 2 键）、200 oneOf 4、401 双形态、无 400。 */
@SpringBootTest(
		classes = MiniProgramPagesSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MiniProgramPagesSpecTest {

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
		MiniProgramController miniProgramController() {
			return new MiniProgramController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DatacubeShopRoutePermissionService.class),
					Mockito.mock(DatacubeMiniProgramPagesService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void miniProgramPagesOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/datacube/miniprogram/pages").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("miniprogram.pages", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据立方小程序"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// wxappid 必填 query（String）
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 wxappid 一个参数");
		JsonNode p = params.get(0);
		assertEquals("wxappid", p.path("name").asText());
		assertEquals("query", p.path("in").asText());
		assertEquals("string", p.path("schema").path("type").asText());
		assertTrue(p.path("required").asBoolean(false), "wxappid 业务必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		assertTrue(op.path("responses").path("400").isMissingNode(), "无 400 分支");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功 Dingo 信封仅 data 键，data 直接为数组；页面行 3 键；pathParams 2 键
		JsonNode envelope = schemas.path("DatacubeMiniProgramPagesSuccessEnvelope");
		assertEquals(1, envelope.path("properties").size(), "Dingo 信封仅 data 键");
		assertEquals("array", envelope.path("properties").path("data").path("type").asText(),
				"data 直接为数组");
		JsonNode pageRow = schemas.path("DatacubeMiniProgramPageRow").path("properties");
		assertEquals(3, pageRow.size(), "页面行恒 3 键");
		assertTrue(pageRow.has("page") && pageRow.has("label") && pageRow.has("pathParams"));
		assertEquals("array", pageRow.path("pathParams").path("type").asText());
		JsonNode pathParam = schemas.path("DatacubeMiniProgramPathParam").path("properties");
		assertEquals(2, pathParam.size(), "pathParams 元素恒 2 键");
		assertTrue(pathParam.has("param_name") && pathParam.has("param_label"));

		// 200 oneOf 4：成功 + @Activated 失败 + 嵌入 403 + 业务 422
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("DatacubeMiniProgramPagesSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeMiniProgramPagesActivatedFailEnvelope"));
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