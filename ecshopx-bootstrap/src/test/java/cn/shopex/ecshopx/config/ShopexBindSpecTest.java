package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.api.admin.v1.ShopexBindController;
import cn.shopex.ecshopx.companys.service.shopex.ShopexAdminBindService;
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

/** #408 Shopex账号绑定：live /v3/api-docs/admin 校验操作级 requestBody 2 键、data 恒 1 键 bound、409/429 形态与默认 AdminBearer。 */
@SpringBootTest(
		classes = ShopexBindSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ShopexBindSpecTest {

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
		ShopexBindController shopexBindController() {
			return new ShopexBindController(Mockito.mock(ShopexAdminBindService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void shopexBindOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/shopex-bind").path("post");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.shopex.bind", op.path("operationId").asText());

		// FlexibleBody Map 与 HttpServletRequest 均 hidden：无 query/path 参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"双参数 hidden，不应有 parameters");

		// 操作级 requestBody：application/json + 文档专用 body schema（2 键）
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "body 可省略（required=false）");
		JsonNode bodyContent = requestBody.path("content").path("application/json");
		assertTrue(bodyContent.path("schema").toString().contains("CompanysShopexBindBody"));

		JsonNode body = root.path("components").path("schemas").path("CompanysShopexBindBody");
		JsonNode bodyProps = body.path("properties");
		assertEquals(2, bodyProps.size(), "请求体恒 2 键");
		assertTrue(bodyProps.has("username") && bodyProps.has("password"));

		// 成功 data：恒 1 键 bound
		JsonNode data = root.path("components").path("schemas").path("CompanysShopexBindData");
		JsonNode props = data.path("properties");
		assertEquals(1, props.size(), "data 恒 1 键");
		assertEquals("boolean", props.path("bound").path("type").asText());

		// 200 oneOf 含成功信封与 Dingo 业务失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysShopexBindSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));

		// 失败响应齐备：401/409/429/500
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("409").isMissingNode());
		assertFalse(op.path("responses").path("429").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());

		// admin 默认 AdminBearer（方法级 @AdminAuth，无覆盖）
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1);
		assertTrue(security.get(0).has("AdminBearer"));
	}
}