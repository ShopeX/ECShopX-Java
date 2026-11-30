package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.api.admin.v1.WxExternalConfigController;
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigCreateService;
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigDeleteService;
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigListService;
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigRoutesListService;
import cn.shopex.ecshopx.companys.service.wxexternalconfig.WxExternalConfigUpdateService;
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

/** #484 获取外部小程序配置路径列表：live /v3/api-docs/admin 校验 AdminBearer、4 可选 query、data 恒 total_count+list（行 8 键）、400 类型错误/失败信封。 */
@SpringBootTest(
		classes = WxExternalConfigRoutesListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WxExternalConfigRoutesListSpecTest {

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
		WxExternalConfigController wxExternalConfigController() {
			return new WxExternalConfigController(
					Mockito.mock(WxExternalConfigCreateService.class),
					Mockito.mock(WxExternalConfigUpdateService.class),
					Mockito.mock(WxExternalConfigListService.class),
					Mockito.mock(WxExternalConfigRoutesListService.class),
					Mockito.mock(WxExternalConfigDeleteService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wxExternalConfigRoutesListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wxexternalconfigroutes/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("wxexternalconfigroutes.list", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 4 个可选 query 参数
		JsonNode params = op.path("parameters");
		assertEquals(4, params.size(), "应仅 page/page_size/app_id/route_info 四个参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 应可选");
		}
		assertTrue(params.toString().contains("page") && params.toString().contains("page_size")
				&& params.toString().contains("app_id") && params.toString().contains("route_info"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// data：恒 2 键 total_count + list（行 8 键）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("CompanysWxExternalConfigRoutesListSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString()
				.contains("CompanysWxExternalConfigRoutesListData"));
		JsonNode props = schemas.path("CompanysWxExternalConfigRoutesListData").path("properties");
		assertEquals(2, props.size(), "data 恒 2 键");
		assertTrue(props.has("total_count") && props.has("list"));
		assertTrue(props.path("list").path("items").toString()
				.contains("CompanysWxExternalConfigRoutesListRow"));
		JsonNode row = schemas.path("CompanysWxExternalConfigRoutesListRow").path("properties");
		assertEquals(8, row.size(), "行恒 8 键");
		assertTrue(row.has("wx_external_config_id") && row.has("app_id") && row.has("app_name")
				&& row.has("app_desc") && row.has("wx_external_routes_id") && row.has("route_name")
				&& row.has("route_info") && row.has("route_desc"));

		// 200 oneOf：成功 + @Activated 失败（无 422 业务分支）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("CompanysWxExternalConfigRoutesListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxExternalConfigRoutesListActivatedFailEnvelope"));

		// 400 类型错误 + 401 双形态 + 403 标准信封 + 500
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
