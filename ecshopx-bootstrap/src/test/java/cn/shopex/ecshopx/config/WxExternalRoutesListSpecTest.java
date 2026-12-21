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

/** #487 获取外部小程序路径列表：live /v3/api-docs/admin 校验 AdminBearer、4 query 参数、data 恒 total_count+list（行 8 键）、422/400/失败信封。 */
@SpringBootTest(
		classes = WxExternalRoutesListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WxExternalRoutesListSpecTest {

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
	void wxExternalRoutesListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wxexternalroutes/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("wxexternalroutes.list", op.path("operationId").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		JsonNode params = op.path("parameters");
		assertEquals(4, params.size(), "应含 wx_external_config_id/page/page_size/route_name 四个 query 参数");
		assertTrue(params.toString().contains("wx_external_config_id")
				&& params.toString().contains("page")
				&& params.toString().contains("page_size")
				&& params.toString().contains("route_name"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("CompanysWxExternalRoutesListSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString()
				.contains("CompanysWxExternalRoutesListData"));
		JsonNode props = schemas.path("CompanysWxExternalRoutesListData").path("properties");
		assertEquals(2, props.size(), "data 恒 2 键");
		assertTrue(props.has("total_count") && props.has("list"));
		JsonNode row = schemas.path("CompanysWxExternalRoutesListRow").path("properties");
		assertEquals(8, row.size(), "行恒 8 键");
		assertTrue(row.has("wx_external_routes_id")
				&& row.has("company_id")
				&& row.has("wx_external_config_id")
				&& row.has("route_name")
				&& row.has("route_info")
				&& row.has("route_desc")
				&& row.has("created_at")
				&& row.has("updated_at"));

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态（成功 + @Activated 失败 + 422 业务失败）");
		assertTrue(oneOf200.toString().contains("CompanysWxExternalRoutesListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxExternalRoutesListActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("CompanysParamTypeMismatchEnvelope"));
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
