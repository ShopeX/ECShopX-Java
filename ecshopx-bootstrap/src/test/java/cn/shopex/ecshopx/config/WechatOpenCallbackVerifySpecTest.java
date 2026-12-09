package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.dispatch.WechatSubscribeDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WxShopsAddDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WxShopsUpdateDispatchPublisher;
import cn.shopex.ecshopx.wechat.api.open.WechatOpenPlatformCallbackReplayGuard;
import cn.shopex.ecshopx.wechat.api.open.WechatOpenPlatformMessageCallbackController;
import cn.shopex.ecshopx.wechat.mapper.WechatAuthMapper;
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
 * ECX-11429 微信开放平台回调 URL 校验（GET /wechatAuth/callback/{authorizerAppId}）：
 * live 默认 /v3/api-docs 校验四个必填 query、echostr 参与签名、text/plain 回显与 403 空体。
 */
@SpringBootTest(
		classes = WechatOpenCallbackVerifySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WechatOpenCallbackVerifySpecTest {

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
		WechatOpenPlatformMessageCallbackController wechatOpenPlatformMessageCallbackController() {
			return new WechatOpenPlatformMessageCallbackController(
					Mockito.mock(WechatSubscribeDispatchPublisher.class),
					Mockito.mock(WxShopsAddDispatchPublisher.class),
					Mockito.mock(WxShopsUpdateDispatchPublisher.class),
					Mockito.mock(WechatAuthMapper.class),
					Mockito.mock(WechatOpenPlatformCallbackReplayGuard.class),
					"",
					300);
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wechatOpenCallbackVerifyOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/wechatAuth/callback/{authorizerAppId}").path("get");
		assertFalse(op.isMissingNode(), "URL 校验 GET operation 应存在于默认规格");
		assertEquals("wechatAuth.callback.verify", op.path("operationId").asText());
		assertEquals("微信开放平台回调URL校验", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("微信-开放平台回调"));
		assertTrue(op.path("security").isMissingNode() || op.path("security").size() == 0);
		assertTrue(op.path("requestBody").isMissingNode());

		Set<String> query = new LinkedHashSet<>();
		Set<String> pathParams = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertTrue(p.path("required").asBoolean(), "四个 query 与路径变量均必填");
			if ("path".equals(p.path("in").asText())) {
				pathParams.add(p.path("name").asText());
			} else {
				assertEquals("query", p.path("in").asText());
				query.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("authorizerAppId"), pathParams);
		assertEquals(Set.of("signature", "timestamp", "nonce", "echostr"), query);

		JsonNode ok = op.path("responses").path("200").path("content");
		assertEquals(Set.of("text/plain"), fieldNames(ok));
		assertEquals("string", ok.path("text/plain").path("schema").path("type").asText());
		assertFalse(op.path("responses").path("400").isMissingNode());
		JsonNode forbidden = op.path("responses").path("403");
		assertFalse(forbidden.isMissingNode());
		assertTrue(forbidden.path("content").isMissingNode(), "403 为空响应体");
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("echostr 参与签名"));
		assertTrue(op.path("description").asText().contains("为空时跳过校验"));
		assertTrue(op.path("description").asText().contains("不参与任何逻辑"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的 POST 事件推送（2091）：三种 consumes、双签名模式、200 success / 404 fail
		JsonNode post = root.path("paths").path("/wechatAuth/callback/{authorizerAppId}").path("post");
		assertFalse(post.isMissingNode(), "事件推送 POST operation 应存在");
		assertEquals("wechatAuth.callback.message", post.path("operationId").asText());
		assertEquals("微信开放平台事件推送", post.path("summary").asText());

		Set<String> pQuery = new LinkedHashSet<>();
		Set<String> pPath = new LinkedHashSet<>();
		for (JsonNode p : post.path("parameters")) {
			if ("path".equals(p.path("in").asText())) {
				pPath.add(p.path("name").asText());
			} else {
				assertEquals("query", p.path("in").asText());
				assertFalse(p.path("required").asBoolean(), "POST 的签名 query 均可选");
				pQuery.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("authorizerAppId"), pPath);
		assertEquals(Set.of("signature", "msg_signature", "timestamp", "nonce"), pQuery);

		JsonNode rb = post.path("requestBody");
		assertFalse(rb.isMissingNode());
		assertTrue(rb.path("required").asBoolean());
		assertEquals(
				Set.of("application/xml", "text/xml", "text/plain"), fieldNames(rb.path("content")));
		assertEquals(2, rb.path("content").path("application/xml").path("examples").size());

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode xml = schemas.path("WechatOpenCallbackEventXml").path("properties");
		assertEquals(9, xml.size(), "MsgType/Event/FromUserName + 5 审核字段 + Encrypt");
		assertEquals(4, xml.path("Event").path("enum").size());
		assertTrue(xml.path("Encrypt").path("description").asText().contains("整个报文被忽略"));

		JsonNode pOk = post.path("responses").path("200").path("content");
		assertEquals(Set.of("text/plain"), fieldNames(pOk));
		assertEquals(1, pOk.path("text/plain").path("schema").path("enum").size(), "恒 success");
		JsonNode notFound = post.path("responses").path("404").path("content");
		assertEquals(Set.of("text/plain"), fieldNames(notFound));
		assertEquals("fail", notFound.path("text/plain").path("schema").path("enum").get(0).asText());
		assertTrue(post.path("responses").path("403").path("content").isMissingNode(), "403 空体");
		assertFalse(post.path("responses").path("400").isMissingNode());
		assertFalse(post.path("responses").path("500").isMissingNode());
		assertTrue(post.path("description").asText().contains("签名双模式"));
		assertTrue(post.path("description").asText().contains("早于签名校验"));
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