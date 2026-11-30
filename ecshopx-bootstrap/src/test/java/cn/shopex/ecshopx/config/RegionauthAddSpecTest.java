package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.api.admin.v1.RegionauthController;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthCreateService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthDelService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthDetailService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthEnableService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthListService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthUpdateService;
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

/** #430 地区权限添加：live /v3/api-docs/admin 校验 AdminBearer、requestBody 1 键必填、data 恒 status=true、@Activated 失败信封。 */
@SpringBootTest(
		classes = RegionauthAddSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class RegionauthAddSpecTest {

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
		RegionauthController regionauthController() {
			return new RegionauthController(
					Mockito.mock(RegionauthCreateService.class),
					Mockito.mock(RegionauthEnableService.class),
					Mockito.mock(RegionauthUpdateService.class),
					Mockito.mock(RegionauthDelService.class),
					Mockito.mock(RegionauthListService.class),
					Mockito.mock(RegionauthDetailService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void regionauthAddOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/regionauth");
		JsonNode op = path.path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("companys.regionauth.add", op.path("operationId").asText());
		assertFalse(path.path("get").isMissingNode(), "同路径 GET 列表 operation 不受影响");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody Map hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：1 键 regionauth_name 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "requestBody required=true");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysRegionauthAddBody"));
		JsonNode body = root.path("components").path("schemas").path("CompanysRegionauthAddBody");
		assertEquals(1, body.path("properties").size(), "请求体恒 1 键");
		assertTrue(body.path("properties").has("regionauth_name"));
		assertEquals(1, body.path("required").size(), "regionauth_name 必填");
		assertEquals("regionauth_name", body.path("required").get(0).asText());

		// 成功 data：恒 1 键 status boolean
		JsonNode data = root.path("components").path("schemas").path("CompanysRegionauthAddData");
		JsonNode props = data.path("properties");
		assertEquals(1, props.size(), "data 恒 1 键");
		assertEquals("boolean", props.path("status").path("type").asText());

		// 200 oneOf 含成功信封、@Activated 失败信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysRegionauthAddSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysRegionauthAddActivatedFailEnvelope"));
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