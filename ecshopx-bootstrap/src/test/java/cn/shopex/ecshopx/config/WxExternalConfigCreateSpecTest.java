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

/** #481 创建外部小程序配置：live /v3/api-docs/admin 校验 AdminBearer、requestBody 3 键（2 必填）、data 恒 7 键 + Carbon 时间嵌套、422 失败信封。 */
@SpringBootTest(
		classes = WxExternalConfigCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WxExternalConfigCreateSpecTest {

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
	void wxExternalConfigCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/wxexternalconfig/create").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("wxexternalconfig.create", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody Map hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：required=true，3 键，2 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(false), "@FlexibleBody 缺省 required=true");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysWxExternalConfigCreateBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysWxExternalConfigCreateBody");
		assertEquals(3, body.path("properties").size(), "请求体恒 3 键");
		assertTrue(body.path("properties").has("app_id") && body.path("properties").has("app_name")
				&& body.path("properties").has("app_desc"));
		assertEquals(2, body.path("required").size(), "app_id/app_name 必填");

		// 成功 data：恒 7 键；时间为 Carbon 嵌套 3 键
		JsonNode envelope = schemas.path("CompanysWxExternalConfigCreateSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString()
				.contains("CompanysWxExternalConfigCreateData"));
		JsonNode props = schemas.path("CompanysWxExternalConfigCreateData").path("properties");
		assertEquals(7, props.size(), "data 恒 7 键");
		assertTrue(props.has("wx_external_config_id") && props.has("company_id") && props.has("app_id")
				&& props.has("app_name") && props.has("app_desc") && props.has("created_at")
				&& props.has("updated_at"));
		assertTrue(props.path("created_at").toString().contains("CompanysWxExternalConfigCarbonDateTime"));
		JsonNode carbon = schemas.path("CompanysWxExternalConfigCarbonDateTime").path("properties");
		assertEquals(3, carbon.size(), "Carbon 时间恒 3 键");
		assertTrue(carbon.has("date") && carbon.has("timezone_type") && carbon.has("timezone"));

		// 200 oneOf：成功 + @Activated 失败 + 业务 422 信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysWxExternalConfigCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxExternalConfigCreateActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态 + 403 标准信封 + 500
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
