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

		// 同控制器的矩阵绑定回打（2086）：text/plain 纯文本，path companyId + 5 个签名/业务参数
		JsonNode mxPath = root.path("paths").path("/api/third/saascert/matrix/callback/{companyId}");
		JsonNode mx = mxPath.path("get");
		assertFalse(mx.isMissingNode(), "矩阵回打 GET operation 应存在");
		assertTrue(mx.path("operationId").asText().startsWith("third.saascert.matrix.callback"));
		assertEquals("矩阵绑定节点回打", mx.path("summary").asText());
		assertTrue(mx.path("requestBody").isMissingNode());
		assertTrue(mx.path("security").isMissingNode() || mx.path("security").size() == 0);

		Set<String> mxQuery = new LinkedHashSet<>();
		Set<String> mxPathParams = new LinkedHashSet<>();
		for (JsonNode p : mx.path("parameters")) {
			if ("path".equals(p.path("in").asText())) {
				assertTrue(p.path("required").asBoolean());
				assertEquals("int64", p.path("schema").path("format").asText());
				mxPathParams.add(p.path("name").asText());
			} else {
				assertEquals("query", p.path("in").asText());
				mxQuery.add(p.path("name").asText());
				if ("status".equals(p.path("name").asText())) {
					assertEquals(2, p.path("schema").path("enum").size());
				}
			}
		}
		assertEquals(Set.of("companyId"), mxPathParams);
		assertEquals(Set.of("certi_ac", "status", "node_type", "node_id", "shop_name"), mxQuery);

		JsonNode mxOk = mx.path("responses").path("200").path("content");
		assertEquals(Set.of("text/plain"), fieldNames(mxOk), "应答为纯文本");
		JsonNode plain = mxOk.path("text/plain");
		assertEquals("string", plain.path("schema").path("type").asText());
		assertEquals(4, plain.path("schema").path("enum").size(), "succ/sign error/node_type is exists/error");
		assertEquals(4, plain.path("examples").size());
		assertFalse(mx.path("responses").path("400").isMissingNode(), "long 路径绑定有真实 400");
		assertFalse(mx.path("responses").path("500").isMissingNode());
		assertTrue(mx.path("description").asText().contains("按公司取"));
		assertTrue(mx.path("description").asText().contains("其它 status（含缺失）也返回 succ"));
		assertTrue(mx.path("description").asText().contains("回填 Redis"));
		assertFalse(mx.toString().contains("additionalProp"));

		JsonNode mxPost = mxPath.path("post");
		assertFalse(mxPost.isMissingNode(), "矩阵回打 POST 映射应存在");
		assertEquals(mx.path("summary").asText(), mxPost.path("summary").asText());
		assertEquals(mx.path("description").asText(), mxPost.path("description").asText());
		assertEquals(mx.path("tags").toString(), mxPost.path("tags").toString());
		assertEquals(mx.path("parameters").toString(), mxPost.path("parameters").toString());
		assertEquals(mx.path("responses").toString(), mxPost.path("responses").toString());
		assertTrue(mxPost.path("requestBody").isMissingNode(), "POST 同样不读 JSON body");
		assertTrue(
				mxPost.path("security").isMissingNode() || mxPost.path("security").size() == 0,
				"POST 亦为公开端点");
		assertEquals(
				Set.of("third.saascert.matrix.callback", "third.saascert.matrix.callback_1"),
				Set.of(mx.path("operationId").asText(), mxPost.path("operationId").asText()));
		assertFalse(mxPost.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}