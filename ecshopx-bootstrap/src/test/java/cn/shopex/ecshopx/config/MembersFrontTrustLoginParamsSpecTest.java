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
 * ECX-11429 信任登录参数（GET /api/v1/h5app/wxapp/trustlogin/params）：live /v3/api-docs/front 校验
 * 公开面 security=[]、4 个 query 参数、data oneOf 四形态（standard 2 键 / oauth 1 键 / [] / {}）、200 oneOf 失败信封、401 Dingo、500。
 */
@SpringBootTest(
		classes = MembersFrontTrustLoginParamsSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersFrontTrustLoginParamsSpecTest {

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
	void membersFrontTrustLoginParamsOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/trustlogin/params").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.trustlogin.params", op.path("operationId").asText());
		assertEquals("信任登录参数", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");

		Set<String> paramNames = new HashSet<>();
		op.path("parameters").forEach(p -> paramNames.add(p.path("name").asText()));
		assertEquals(Set.of("trustlogin_tag", "version_tag", "redirect_url", "company_id"), paramNames);

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("MembersFrontTrustLoginParamsSuccessEnvelope");
		String dataOneOf = envelope.path("properties").path("data").path("oneOf").toString();
		assertTrue(dataOneOf.contains("MembersFrontTrustLoginParamsStandardData"), "standard 形态");
		assertTrue(dataOneOf.contains("MembersFrontTrustLoginParamsOauthData"), "oauth 形态");
		assertEquals(2, schemas.path("MembersFrontTrustLoginParamsStandardData").path("properties").size(), "standard 2 键");
		assertEquals(1, schemas.path("MembersFrontTrustLoginParamsOauthData").path("properties").size(), "oauth 1 键");
		assertEquals(2, schemas.path("MembersFrontTrustLoginParamsBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("MembersFrontTrustLoginParamsSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersFrontTrustLoginParamsBizFailEnvelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode());

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(schemas.path("MembersFrontTrustLoginParamsStandardData").toString().contains("additionalProp"));
		assertFalse(schemas.path("MembersFrontTrustLoginParamsOauthData").toString().contains("additionalProp"));
	}
}
