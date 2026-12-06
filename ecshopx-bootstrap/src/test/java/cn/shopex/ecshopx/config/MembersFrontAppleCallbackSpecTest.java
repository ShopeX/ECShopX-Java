package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.members.api.front.v1.TrustLoginAppleCallbackController;
import cn.shopex.ecshopx.members.service.trustlogin.SocialTrustLoginService;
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
 * ECX-11429 Apple授权回调（GET /api/v1/h5app/wxapp/trustlogin/apple/callback）：live /v3/api-docs/front 校验
 * 公开面 security=[]、5 个 query 参数、302 Location 头、400/500 纯文本、200 嵌入 422。
 */
@SpringBootTest(
		classes = MembersFrontAppleCallbackSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersFrontAppleCallbackSpecTest {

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
		TrustLoginAppleCallbackController trustLoginAppleCallbackController() {
			return new TrustLoginAppleCallbackController(Mockito.mock(SocialTrustLoginService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersFrontAppleCallbackOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/trustlogin/apple/callback").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.trustlogin.apple.callback", op.path("operationId").asText());
		assertEquals("Apple授权回调", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-第三方登录"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");

		Set<String> paramNames = new HashSet<>();
		op.path("parameters").forEach(p -> paramNames.add(p.path("name").asText()));
		assertEquals(Set.of("state", "code", "error", "error_description", "h5_host"), paramNames);

		assertFalse(op.path("responses").path("302").path("headers").path("Location").isMissingNode(), "302 应声明 Location 头");
		assertFalse(op.path("responses").path("400").path("content").path("text/plain").isMissingNode(), "400 纯文本");
		assertFalse(op.path("responses").path("500").path("content").path("text/plain").isMissingNode(), "500 纯文本");
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontAppleCallbackBizFailEnvelope"));

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(2, schemas.path("MembersFrontAppleCallbackBizFailData").path("properties").size());
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(op.path("x-method-alias").isMissingNode(), "POST 别名扩展应存在（form_post 同契约）");
	}
}
