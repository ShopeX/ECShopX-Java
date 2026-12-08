package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.api.front.v1.TopicController;
import cn.shopex.ecshopx.wsugc.service.topic.FrontUgcTopicCreateService;
import cn.shopex.ecshopx.wsugc.service.topic.FrontUgcTopicListService;
import cn.shopex.ecshopx.wsugc.service.topic.TopicDetailService;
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
import org.springframework.core.env.Environment;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 创建话题（POST /api/v1/h5app/wxapp/ugc/topic/create）：live /v3/api-docs/front 校验
 * 方法级 @FrontAuth → FrontToken、四键白名单请求体、data 17 键（无 mobile、operator_id 恒 null）、
 * 同名校验按入参 company_id 范围（缺失则 IS NULL）。
 */
@SpringBootTest(
		classes = WsugcFrontTopicCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WsugcFrontTopicCreateSpecTest {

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
		TopicController wsugcFrontV1Topic() {
			return new TopicController(
					Mockito.mock(FrontUgcTopicCreateService.class),
					Mockito.mock(FrontUgcTopicListService.class),
					Mockito.mock(H5BearerJwtClaimsService.class),
					Mockito.mock(TopicDetailService.class),
					Mockito.mock(Environment.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wsugcFrontTopicCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/ugc/topic/create").path("post");
		assertFalse(op.isMissingNode(), "创建话题 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.topic.create", op.path("operationId").asText());
		assertEquals("创建话题", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-UGC话题"));
		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"));

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertEquals(Set.of("application/json"), fieldNames(rb.path("content")));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("WsugcFrontTopicCreateBody").path("properties");
		assertEquals(
				Set.of("topic_name", "topic_id", "user_id", "company_id"), fieldNames(body));
		assertTrue(body.path("topic_id").path("description").asText().contains("服务侧不读取"));
		assertTrue(body.path("company_id").path("description").asText().contains("IS NULL"));

		Set<String> query = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			query.add(p.path("name").asText());
		}
		assertEquals(Set.of("topic_name", "topic_id", "user_id", "company_id"), query);

		JsonNode data = schemas.path("WsugcFrontTopicCreateData").path("properties");
		assertEquals(17, data.size(), "16 输出列 + message");
		assertFalse(data.has("mobile"), "成功响应不返回 mobile");
		assertTrue(data.path("operator_id").path("description").asText().contains("恒 null"));
		assertTrue(data.path("ai_verify_time").path("description").asText().contains("恒 null"));
		assertTrue(data.path("is_top").path("description").asText().contains("恒 0"));
		assertEquals("integer", data.path("user_id").path("type").asText(), "user_id 输出 int");
		assertEquals(3, data.path("message").path("enum").size());
		assertEquals(3, data.path("status").path("enum").size());
		assertEquals(
				3,
				schemas.path("WsugcFrontTopicCreateBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("company_id IS NULL"));
		assertTrue(op.path("description").asText().contains("写库 company_id 取 claims"));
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