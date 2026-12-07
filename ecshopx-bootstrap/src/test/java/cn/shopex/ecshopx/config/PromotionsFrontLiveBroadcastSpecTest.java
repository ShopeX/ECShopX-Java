package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.LiveBroadcastController;
import cn.shopex.ecshopx.promotions.service.LiveRoomListService;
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
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 直播列表（GET /api/v1/h5app/wxapp/promotion/live/list）：live /v3/api-docs/front 校验
 * 类级 @FrontNoAuth → security=[]、4 个 query（page/page_size 必填）、无 requestBody、
 * data 恒 2 键、行 4 个可证固定键（微信透传动态键集）、
 * 200 oneOf×3（成功/嵌入 400 带 errors/嵌入 422）、401/500 且无 403。
 */
@SpringBootTest(
		classes = PromotionsFrontLiveBroadcastSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontLiveBroadcastSpecTest {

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
		LiveBroadcastController promotionsFrontV1LiveBroadcast() {
			return new LiveBroadcastController(
					Mockito.mock(LiveRoomListService.class),
					Mockito.mock(MessageSource.class),
					new LangueProperties(),
					Mockito.mock(CompanyLanguageResolver.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontLiveBroadcastOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotion/live/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.live.list", op.path("operationId").asText());
		assertEquals("直播列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-微信直播"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");
		assertFalse(op.toString().contains("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		Set<String> required = new LinkedHashSet<>();
		Set<String> optional = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			(p.path("required").asBoolean() ? required : optional).add(p.path("name").asText());
		}
		assertEquals(Set.of("page", "page_size"), required);
		assertEquals(Set.of("appid", "company_id"), optional);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("list", "total_count"),
				fieldNames(schemas.path("PromotionsFrontLiveListData").path("properties")),
				"data 恒 2 键");
		assertEquals(
				Set.of("live_status", "start_time", "end_time", "live_time_text"),
				fieldNames(schemas.path("PromotionsFrontLiveRoomRow").path("properties")),
				"行 4 个可证固定键");
		assertTrue(schemas.path("PromotionsFrontLiveRoomRow").path("description").asText().contains("动态键集"));

		JsonNode failProps = schemas.path("PromotionsFrontLiveListParamFailData").path("properties");
		assertEquals(Set.of("message", "errors", "status_code"), fieldNames(failProps));
		assertEquals("object", failProps.path("errors").path("type").asText());
		assertEquals(
				2, schemas.path("PromotionsFrontLiveListBizFailData").path("properties").size());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, okContent.path("schema").path("oneOf").size());
		assertEquals(5, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 不检查 disabled");
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的回放列表（1950）
		JsonNode rpOp = root.path("paths").path("/api/v1/h5app/wxapp/promotion/replay/list").path("get");
		assertFalse(rpOp.isMissingNode(), "回放列表 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.replay.list", rpOp.path("operationId").asText());
		assertEquals("回放列表", rpOp.path("summary").asText());
		assertTrue(rpOp.path("security").isArray() && rpOp.path("security").isEmpty());
		assertTrue(rpOp.path("requestBody").isMissingNode());
		Set<String> rpRequired = new LinkedHashSet<>();
		Set<String> rpOptional = new LinkedHashSet<>();
		for (JsonNode p : rpOp.path("parameters")) {
			(p.path("required").asBoolean() ? rpRequired : rpOptional).add(p.path("name").asText());
		}
		assertEquals(Set.of("room_id", "page", "page_size"), rpRequired, "三者必填");
		assertEquals(Set.of("appid", "company_id"), rpOptional);
		assertEquals(
				Set.of("list", "total_count"),
				fieldNames(schemas.path("PromotionsFrontReplayListData").path("properties")));
		assertTrue(schemas.path("PromotionsFrontReplayListData").path("properties")
				.path("list").path("description").asText().contains("live_time_text"),
				"须说明本端点不写 live_time_text");
		assertEquals(
				Set.of("message", "errors", "status_code"),
				fieldNames(schemas.path("PromotionsFrontReplayListParamFailData").path("properties")));
		assertEquals(3, rpOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertEquals(5, rpOp.path("responses").path("200").path("content")
				.path("application/json").path("examples").size());
		assertTrue(rpOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(rpOp.path("responses").path("403").isMissingNode());
		assertFalse(rpOp.toString().contains("additionalProp1"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}