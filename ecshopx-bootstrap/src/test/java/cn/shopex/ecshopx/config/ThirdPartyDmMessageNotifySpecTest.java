package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.DmMessageNotifyController;
import cn.shopex.ecshopx.thirdparty.service.dm.DmMessageNotifyWebhookService;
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
 * ECX-11429 达摩消息订阅回调（POST /api/v1/third/dm/messageNotify/{companyId}）：live 默认 /v3/api-docs 校验
 * 路径 companyId、17 键信封请求体、data 74 键（72 卡行 + status/noop）、五种 example 与 400/401/500。
 */
@SpringBootTest(
		classes = ThirdPartyDmMessageNotifySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ThirdPartyDmMessageNotifySpecTest {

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
		DmMessageNotifyController thirdPartyDmMessageNotifyThirdApiV1() {
			return new DmMessageNotifyController(Mockito.mock(DmMessageNotifyWebhookService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void thirdPartyDmMessageNotifyOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/third/dm/messageNotify/{companyId}").path("post");
		assertFalse(op.isMissingNode(), "达摩回调 POST operation 应存在于默认规格");
		assertEquals("third.dm.messageNotify", op.path("operationId").asText());
		assertEquals("达摩消息订阅回调 messageNotify", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("第三方-达摩消息回调"));

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		Set<String> pathParams = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			switch (p.path("in").asText()) {
				case "path" -> {
					assertTrue(p.path("required").asBoolean());
					pathParams.add(p.path("name").asText());
				}
				case "header" -> header.add(p.path("name").asText());
				default -> query.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("companyId"), pathParams);
		assertEquals(Set.of("topic", "event", "authorizer_appid"), query);
		assertEquals(Set.of("Authorizer-Appid", "Authorization"), header);

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("ThirdPartyDmMessageNotifyBody").path("properties");
		assertEquals(17, body.size(), "4 topic 别名 + 5 event 别名 + content/postdata + 6 信封键");
		assertTrue(body.has("Topic") && body.has("msg_Event"));
		assertEquals(4, body.path("topic").path("enum").size());
		assertEquals(2, body.path("event").path("enum").size());

		JsonNode data = schemas.path("ThirdPartyDmMessageNotifyData").path("properties");
		assertEquals(74, data.size(), "72 卡行键 + status + noop");
		assertTrue(data.has("abstract"), "JSON 键为 abstract");
		assertTrue(data.has("status") && data.has("noop"));
		assertEquals("array", data.path("tag_ids").path("type").asText());
		assertTrue(data.path("begin_time").path("description").asText().contains("同值"));
		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("ThirdPartyDmMessageNotifySuccessEnvelope").path("properties")),
				"外层只有 data");

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(5, ok.path("examples").size());
		assertEquals(
				4,
				schemas.path("ThirdPartyDmMessageNotifyBizFailData").path("properties")
						.path("message").path("enum").size());
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("400").isMissingNode());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("占位实现"));
		assertTrue(op.path("description").asText().contains("cardTemplateCreate 不在归一化内"));
		assertTrue(op.path("description").asText().contains("body 覆盖同名 query/form"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}