package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.shuyun.api.callback.v1.ShuyunOpenPlatformTokenCallbackController;
import cn.shopex.ecshopx.shuyun.auth.InboundSignedCallbackPreparer;
import cn.shopex.ecshopx.shuyun.service.openplatform.OpenPlatformConfigService;
import cn.shopex.ecshopx.shuyun.service.openplatform.TokenCallbackService;
import cn.shopex.ecshopx.shuyun.service.openplatform.TrafficAuditWriter;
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
 * ECX-11429 数云 Token 回调（POST /api/v1/shuyun/open-platform/callback/token）：live 默认 /v3/api-docs 校验
 * 签名参数、三种报文形状样例、{code,msg,data} 应答，以及「业务失败仍 200 / 前置失败真实 400·403」。
 */
@SpringBootTest(
		classes = ShuyunTokenCallbackSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ShuyunTokenCallbackSpecTest {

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
		ShuyunOpenPlatformTokenCallbackController shuyunOpenPlatformTokenCallbackV1() {
			return new ShuyunOpenPlatformTokenCallbackController(
					Mockito.mock(TokenCallbackService.class),
					Mockito.mock(TrafficAuditWriter.class),
					Mockito.mock(OpenPlatformConfigService.class),
					new ObjectMapper(),
					Mockito.mock(InboundSignedCallbackPreparer.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void shuyunTokenCallbackOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/shuyun/open-platform/callback/token").path("post");
		assertFalse(op.isMissingNode(), "Token 回调 POST operation 应存在");
		assertTrue(op.path("operationId").asText().startsWith("shuyun.open-platform.callback.token"));
		assertEquals("数云开放平台 Token 回调", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("数云-Token回调"));
		assertTrue(op.path("security").isMissingNode() || op.path("security").size() == 0);

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertFalse(p.path("required").asBoolean());
			if ("query".equals(p.path("in").asText())) {
				query.add(p.path("name").asText());
			} else if ("header".equals(p.path("in").asText())) {
				header.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("appId", "sign", "callBackTime"), query);
		assertEquals(Set.of("SY-Request-Sign", "SY-Request-Time"), header);

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode());
		JsonNode content = rb.path("content").path("application/json");
		assertEquals(3, content.path("examples").size(), "数组 / 单对象 / 空数组三种形状");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("ShuyunTokenCallbackBody").path("properties");
		assertEquals(
				Set.of("appId", "authValue", "accessToken", "isOverDue", "platCode", "limitShops"),
				fieldNames(body));
		assertTrue(body.path("accessToken").path("description").asText().contains("清空已存令牌"));
		assertTrue(body.path("isOverDue").path("description").asText().contains("仅当字段存在"));

		JsonNode ack = schemas.path("ShuyunTokenCallbackAck").path("properties");
		assertEquals(Set.of("code", "msg", "data"), fieldNames(ack));
		assertEquals("integer", ack.path("code").path("type").asText());
		assertEquals("string", ack.path("data").path("type").asText(), "data 恒空串");
		assertEquals(14, ack.path("msg").path("enum").size());

		assertEquals(4, op.path("responses").path("200").path("content").path("application/json")
				.path("examples").size());
		assertFalse(op.path("responses").path("400").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertTrue(op.path("description").asText().contains("业务层失败仍 HTTP 200"));
		assertTrue(op.path("description").asText().contains("冷启动通过"));
		assertTrue(op.path("description").asText().contains("只取首个元素"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		JsonNode alias =
				root.path("paths").path("/api/v1/third/shuyun/open-platform/callback/token").path("post");
		assertFalse(alias.isMissingNode(), "third 别名路径应同样出现在规格中");
		assertEquals(op.path("summary").asText(), alias.path("summary").asText());
		assertEquals(op.path("description").asText(), alias.path("description").asText());
		assertEquals(op.path("tags").toString(), alias.path("tags").toString());
		assertEquals(op.path("parameters").toString(), alias.path("parameters").toString());
		assertEquals(
				op.path("requestBody").path("content").toString(),
				alias.path("requestBody").path("content").toString(),
				"三种报文形状样例一致");
		assertEquals(op.path("responses").toString(), alias.path("responses").toString());
		String tokenBaseId = "shuyun.open-platform.callback.token";
		assertEquals(
				Set.of(tokenBaseId, tokenBaseId + "_1"),
				Set.of(op.path("operationId").asText(), alias.path("operationId").asText()));
		assertFalse(alias.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}