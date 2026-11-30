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

/** #483 更新外部小程序配置：live /v3/api-docs/admin 校验 AdminBearer、path 必填、requestBody 3 键（app_name 必填）、data 复用 7 键回显、422 失败信封。 */
@SpringBootTest(
		classes = WxExternalConfigUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WxExternalConfigUpdateSpecTest {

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
	void wxExternalConfigUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/wxexternalconfig/update/{wx_external_config_id}").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("wxexternalconfig.update", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一显式入参：wx_external_config_id（path，必填）；body hidden
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 wx_external_config_id 一个参数");
		assertEquals("wx_external_config_id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(false), "path 参数应必填");

		// 操作级 requestBody：required=true，3 键，app_name 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(false), "@FlexibleBody 缺省 required=true");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysWxExternalConfigUpdateBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysWxExternalConfigUpdateBody");
		assertEquals(3, body.path("properties").size(), "请求体恒 3 键");
		assertTrue(body.path("properties").has("app_name") && body.path("properties").has("app_id")
				&& body.path("properties").has("app_desc"));
		assertEquals(1, body.path("required").size(), "仅 app_name 必填");
		assertTrue(body.path("required").toString().contains("app_name"));

		// 成功 data：复用创建 7 键组件
		JsonNode envelope = schemas.path("CompanysWxExternalConfigUpdateSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString()
				.contains("CompanysWxExternalConfigCreateData"));
		assertEquals(7, schemas.path("CompanysWxExternalConfigCreateData").path("properties").size());

		// 200 oneOf：成功 + @Activated 失败 + 业务 422 信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysWxExternalConfigUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxExternalConfigUpdateActivatedFailEnvelope"));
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
