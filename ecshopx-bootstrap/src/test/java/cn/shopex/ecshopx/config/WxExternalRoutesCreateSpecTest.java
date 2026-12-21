package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.mcp.McpModuleConfiguration;
import cn.shopex.ecshopx.companys.api.admin.v1.WxExternalRoutesController;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesCreateService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesDeleteService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesListService;
import cn.shopex.ecshopx.companys.service.wxexternalroutes.WxExternalRoutesUpdateService;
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

/** #486 创建外部小程序路径：live /v3/api-docs/admin 校验 AdminBearer、requestBody 4 键、data 恒 8 键（Carbon 时间）、422 业务失败信封。 */
@SpringBootTest(
		classes = WxExternalRoutesCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WxExternalRoutesCreateSpecTest {

	@Configuration
	@EnableAutoConfiguration(
			exclude = {
				DataSourceAutoConfiguration.class,
				DataSourceTransactionManagerAutoConfiguration.class,
				HibernateJpaAutoConfiguration.class,
				SecurityAutoConfiguration.class,
				UserDetailsServiceAutoConfiguration.class,
				McpModuleConfiguration.class
			})
	@Import(OpenApiConfig.class)
	static class MiniConfig {
		@Bean
		WxExternalRoutesController wxExternalRoutesController() {
			return new WxExternalRoutesController(
					Mockito.mock(WxExternalRoutesListService.class),
					Mockito.mock(WxExternalRoutesCreateService.class),
					Mockito.mock(WxExternalRoutesUpdateService.class),
					Mockito.mock(WxExternalRoutesDeleteService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wxExternalRoutesCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wxexternalroutes/create").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("wxexternalroutes.create", op.path("operationId").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"不应有 query/path parameters");
		assertTrue(op.path("requestBody").path("content").path("application/json")
				.path("schema").toString().contains("CompanysWxExternalRoutesCreateBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysWxExternalRoutesCreateBody").path("properties");
		assertEquals(4, body.size(), "请求体 4 键");
		assertTrue(body.has("wx_external_config_id")
				&& body.has("route_name")
				&& body.has("route_info")
				&& body.has("route_desc"));

		JsonNode props = schemas.path("CompanysWxExternalRoutesCreateData").path("properties");
		assertEquals(8, props.size(), "成功 data 恒 8 键");

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysWxExternalRoutesCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxExternalRoutesCreateActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}
