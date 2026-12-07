package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.RecommendLikeController;
import cn.shopex.ecshopx.promotions.service.RecommendLikeListService;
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
 * ECX-11429 C 端猜你喜欢（GET /api/v1/h5app/wxapp/promotions/recommendlike）：live /v3/api-docs/front 校验
 * 类级 @FrontNoAuth → security=[]、data 恒 2 键、行复用管理端 PromotionsRecommendLikeListRow、
 * distributor_id 非法为嵌入 400、pageSize 缺省 6、无真实 400/403/422。
 */
@SpringBootTest(
		classes = PromotionsFrontRecommendLikeSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontRecommendLikeSpecTest {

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
		RecommendLikeController promotionsFrontV1RecommendLike() {
			return new RecommendLikeController(
					Mockito.mock(RecommendLikeListService.class), new LangueProperties());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontRecommendLikeOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/h5app/wxapp/promotions/recommendlike").path("get");
		assertFalse(op.isMissingNode(), "猜你喜欢 GET operation 应存在");
		assertEquals("h5app.wxapp.promotions.recommendlike.list", op.path("operationId").asText());
		assertEquals("猜你喜欢", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-猜你喜欢"));

		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "类级 @FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		String pageSizeDefault = null;
		for (JsonNode p : op.path("parameters")) {
			assertFalse(p.path("required").asBoolean(), "全部入参可选");
			("header".equals(p.path("in").asText()) ? header : query).add(p.path("name").asText());
			if ("pageSize".equals(p.path("name").asText())) {
				pageSizeDefault = p.path("schema").path("default").asText();
			}
		}
		assertEquals(
				Set.of("page", "pageSize", "distributor_id", "country_code", "appid", "company_id"), query);
		assertEquals(Set.of("authorizer-appid", "Accept-Language"), header);
		assertEquals("6", pageSizeDefault, "C 端 pageSize 缺省 6");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PromotionsFrontRecommendLikeData").path("properties")));
		assertTrue(schemas.path("PromotionsFrontRecommendLikeData").path("properties")
				.path("list").path("items").path("$ref").asText()
				.endsWith("PromotionsRecommendLikeListRow"), "行结构与管理端同源");
		assertFalse(schemas.path("PromotionsRecommendLikeListRow").isMissingNode());
		assertEquals(
				2, schemas.path("PromotionsFrontRecommendLikeParamFailData").path("properties").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(3, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务 422");
		assertTrue(op.path("description").asText().contains("isCanSale 恒 TRUE"));
		assertTrue(op.path("description").asText().contains("claims.user_id"));
		assertTrue(op.path("description").asText().contains("无 ORDER BY"));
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