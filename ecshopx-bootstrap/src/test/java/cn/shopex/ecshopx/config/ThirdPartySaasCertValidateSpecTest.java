package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.thirdparty.api.v1.SaasCertPublicV1Controller;
import cn.shopex.ecshopx.thirdparty.service.saascert.SaasCertBindShopNodeService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Iterator;
import java.util.LinkedHashSet;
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
 * ECX-11429 Shopex 证书反查（GET /api/third/saascert/cert/validate）：live 默认 /v3/api-docs 校验
 * 公开端点、GET/POST 双方法同契约、certi_ac 签名参数与恒 200 的 res/msg/info 三键应答。
 */
@SpringBootTest(
		classes = ThirdPartySaasCertValidateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ThirdPartySaasCertValidateSpecTest {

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
		SaasCertPublicV1Controller thirdPartySaasCertPublicV1() {
			return new SaasCertPublicV1Controller(Mockito.mock(SaasCertBindShopNodeService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void thirdPartySaasCertValidateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/third/saascert/cert/validate");
		JsonNode op = path.path("get");
		assertFalse(op.isMissingNode(), "证书反查 GET operation 应存在于默认规格");
		assertTrue(op.path("operationId").asText().startsWith("third.saascert.cert.validate"));
		assertEquals("Shopex证书反查", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("第三方-SaaS证书与矩阵"));
		assertTrue(op.path("security").isMissingNode() || op.path("security").size() == 0);
		assertTrue(op.path("requestBody").isMissingNode(), "不读 JSON body");

		Set<String> query = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			query.add(p.path("name").asText());
		}
		assertEquals(Set.of("certi_ac", "node_id"), query);

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode ack = schemas.path("ThirdPartySaasCertValidateAck").path("properties");
		assertEquals(Set.of("res", "msg", "info"), fieldNames(ack));
		assertEquals(2, ack.path("res").path("enum").size());
		assertEquals("string", ack.path("msg").path("type").asText());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertTrue(ok.path("schema").path("$ref").asText().endsWith("ThirdPartySaasCertValidateAck"));
		assertEquals(2, ok.path("examples").size());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("401").isMissingNode(), "公开端点无 401");
		assertTrue(op.path("description").asText().contains("GET 与 POST 等价"));
		assertTrue(op.path("description").asText().contains("不拼键名"));
		assertTrue(op.path("description").asText().contains("同名多值只取第一个"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同方法的 POST（2085）契约一致；POST 下 form-urlencoded 参数同样进入签名材料
		JsonNode post = path.path("post");
		assertFalse(post.isMissingNode(), "POST 映射应同样出现在规格中");
		assertEquals(op.path("summary").asText(), post.path("summary").asText());
		assertEquals(op.path("description").asText(), post.path("description").asText());
		assertEquals(op.path("tags").toString(), post.path("tags").toString());
		assertEquals(op.path("parameters").toString(), post.path("parameters").toString());
		assertEquals(op.path("responses").toString(), post.path("responses").toString());
		assertTrue(post.path("requestBody").isMissingNode(), "POST 同样不读 JSON body");
		assertTrue(
				post.path("security").isMissingNode() || post.path("security").size() == 0,
				"POST 亦为公开端点");
		assertEquals(
				Set.of("third.saascert.cert.validate", "third.saascert.cert.validate_1"),
				Set.of(op.path("operationId").asText(), post.path("operationId").asText()));
		assertFalse(post.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}