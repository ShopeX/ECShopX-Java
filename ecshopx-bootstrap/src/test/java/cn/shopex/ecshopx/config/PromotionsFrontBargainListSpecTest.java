package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.BargainPromotionsController;
import cn.shopex.ecshopx.promotions.service.BargainPromotionsListService;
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
 * ECX-11429 砍价列表（GET /api/v1/h5app/wxapp/promotion/bargains）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、page/pageSize 两个可选 integer query（缺省 1/50）、无 requestBody、
 * data 恒 2 键、行 23 键、200 oneOf×2（成功/嵌入 422）、**真实 400** 类型错误、401/403/500。
 */
@SpringBootTest(
		classes = PromotionsFrontBargainListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontBargainListSpecTest {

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
		BargainPromotionsController promotionsFrontV1BargainPromotions() {
			return new BargainPromotionsController(
					Mockito.mock(BargainPromotionsListService.class), new LangueProperties());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontBargainListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotion/bargains").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.bargains", op.path("operationId").asText());
		assertEquals("砍价列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-砍价活动"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size());
		Set<String> names = new LinkedHashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			assertEquals("integer", p.path("schema").path("type").asText());
			names.add(p.path("name").asText());
		}
		assertEquals(Set.of("page", "pageSize"), names);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PromotionsFrontBargainListData").path("properties")));
		Set<String> rowKeys =
				fieldNames(schemas.path("PromotionsFrontBargainListRow").path("properties"));
		assertEquals(
				Set.of(
						"bargain_id", "company_id", "title", "ad_pic", "item_name", "item_pics",
						"item_intro", "mkt_price", "price", "limit_num", "order_num", "bargain_rules",
						"bargain_range", "people_range", "min_price", "begin_time", "end_time",
						"share_msg", "help_pics", "created", "updated", "is_expired", "item_id"),
				rowKeys,
				"行 23 键");
		JsonNode rowProps = schemas.path("PromotionsFrontBargainListRow").path("properties");
		assertEquals("string", rowProps.path("item_id").path("type").asText(), "item_id 字符串列");
		assertEquals("boolean", rowProps.path("is_expired").path("type").asText());
		assertTrue(rowProps.path("is_expired").path("description").asText().contains("恒 false"));
		assertTrue(rowProps.path("people_range").path("$ref").asText()
				.endsWith("PromotionsFrontBargainPeopleRange"));
		assertEquals(
				Set.of("min", "max"),
				fieldNames(schemas.path("PromotionsFrontBargainPeopleRange").path("properties")));
		assertEquals("array", rowProps.path("help_pics").path("type").asText());
		assertEquals("string", rowProps.path("help_pics").path("items").path("type").asText());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, okContent.path("schema").path("oneOf").size());
		assertEquals(3, okContent.path("examples").size());

		assertFalse(op.path("responses").path("400").isMissingNode(), "真实 400 类型错误");
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").path("$ref").asText().endsWith("PromotionsFrontBargainListParam400Envelope"));
		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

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