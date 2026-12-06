package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.members.api.front.v1.TrustLoginController;
import cn.shopex.ecshopx.members.service.admin.AdminTrustLoginListService;
import cn.shopex.ecshopx.members.service.front.TrustLoginParamsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashSet;
import java.util.Set;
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

/**
 * ECX-11429 信任登录列表C端（GET /api/v1/h5app/wxapp/trustlogin/list）：live /v3/api-docs/front 校验
 * 公开面 security=[]、2 个 query 参数、data 直接行数组（5 键无 secret）、401 Dingo、500。
 */
@SpringBootTest(
		classes = MembersFrontTrustLoginListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersFrontTrustLoginListSpecTest {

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
		TrustLoginController trustLoginFrontController() {
			return new TrustLoginController(
					Mockito.mock(AdminTrustLoginListService.class),
					Mockito.mock(TrustLoginParamsService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersFrontTrustLoginListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/trustlogin/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.trustlogin.list", op.path("operationId").asText());
		assertEquals("信任登录列表C端", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-第三方登录"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");

		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");
		Set<String> paramNames = new HashSet<>();
		op.path("parameters").forEach(p -> paramNames.add(p.path("name").asText()));
		assertEquals(Set.of("version_tag", "company_id"), paramNames);

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("MembersFrontTrustLoginListSuccessEnvelope");
		assertEquals("array", envelope.path("properties").path("data").path("type").asText(), "data 直接行数组");
		assertTrue(envelope.path("properties").path("data").path("items").path("$ref").asText()
				.contains("MembersFrontTrustLoginListRow"));
		JsonNode row = schemas.path("MembersFrontTrustLoginListRow");
		assertEquals(5, row.path("properties").size(), "front 行恒 5 键");
		assertTrue(row.path("properties").path("secret").isMissingNode(), "front 脱敏无 secret");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode());

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(row.toString().contains("additionalProp"));
	}
}
