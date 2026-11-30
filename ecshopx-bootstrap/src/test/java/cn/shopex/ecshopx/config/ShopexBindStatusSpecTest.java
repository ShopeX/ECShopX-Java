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

/** #409 Shopex绑定状态：live /v3/api-docs/admin 校验无入参、data 恒 1 键 bound、无 409/429 形态与默认 AdminBearer。 */
@SpringBootTest(
		classes = ShopexBindStatusSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ShopexBindStatusSpecTest {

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
	void shopexBindStatusOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/shopex-bind/status").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.shopex.bind.status", op.path("operationId").asText());

		// 无入参（request hidden）；GET 无 requestBody
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 成功 data：恒 1 键 bound
		JsonNode data = root.path("components").path("schemas").path("CompanysShopexBindStatusData");
		JsonNode props = data.path("properties");
		assertEquals(1, props.size(), "data 恒 1 键");
		assertEquals("boolean", props.path("bound").path("type").asText());

		// 200 oneOf 含成功信封与 Dingo 业务失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysShopexBindStatusSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));

		// 失败响应：401/500；状态查询无 409/429（绑定专属）
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("409").isMissingNode(), "状态查询无 409");
		assertTrue(op.path("responses").path("429").isMissingNode(), "状态查询无 429");

		// admin 默认 AdminBearer（方法级 @AdminAuth，无覆盖）
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1);
		assertTrue(security.get(0).has("AdminBearer"));
	}
}