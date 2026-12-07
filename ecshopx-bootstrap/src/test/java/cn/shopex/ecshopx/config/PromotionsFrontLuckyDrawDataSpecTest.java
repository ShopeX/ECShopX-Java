package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.TurntableController;
import cn.shopex.ecshopx.promotions.service.TurntableFrontDrawResultService;
import cn.shopex.ecshopx.promotions.service.TurntableFrontJoinTurntableService;
import cn.shopex.ecshopx.promotions.service.TurntableFrontLuckyDrawActInfoService;
import cn.shopex.ecshopx.promotions.service.TurntableFrontLuckyDrawLogService;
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
 * ECX-11429 大转盘活动数据（GET /api/v1/h5app/wxapp/promotion/getLuckyDrawData）：
 * live /v3/api-docs/front 校验 方法级 @FrontNoAuth → security=[]、仅 id 必填语义 query、
 * data 恒 18 键、prize_data 12 声明键且不含概率/库存、user_info 3 键、
 * 200 oneOf×3（成功/嵌入 400/嵌入 422）、401/500 且无 403。
 */
@SpringBootTest(
		classes = PromotionsFrontLuckyDrawDataSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontLuckyDrawDataSpecTest {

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
		TurntableController promotionsFrontV1Turntable() {
			return new TurntableController(
					Mockito.mock(TurntableFrontLuckyDrawActInfoService.class),
					Mockito.mock(TurntableFrontLuckyDrawLogService.class),
					Mockito.mock(TurntableFrontJoinTurntableService.class),
					Mockito.mock(TurntableFrontDrawResultService.class),
					new LangueProperties(),
					Mockito.mock(MessageSource.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontLuckyDrawDataOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotion/getLuckyDrawData").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.getLuckyDrawData", op.path("operationId").asText());
		assertEquals("获取大转盘活动数据", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-大转盘"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");
		assertFalse(op.toString().contains("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 id");
		assertEquals("id", params.get(0).path("name").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "id 必填语义");

		JsonNode schemas = root.path("components").path("schemas");
		Set<String> dataKeys =
				fieldNames(schemas.path("PromotionsFrontLuckyDrawData").path("properties"));
		assertEquals(
				Set.of(
						"id", "company_id", "begin_time", "end_time", "cost_value", "activity_type",
						"activity_name", "activity_template_config", "intro", "limit_total", "limit_day",
						"status", "remain_total", "remain_day", "limit_total_unlimited",
						"limit_day_unlimited", "prize_data", "user_info"),
				dataKeys,
				"data 恒 18 键");
		JsonNode dataProps = schemas.path("PromotionsFrontLuckyDrawData").path("properties");
		assertEquals(3, dataProps.path("status").path("enum").size());
		assertTrue(dataProps.path("remain_total").path("description").asText().contains("null"));
		assertTrue(dataProps.path("user_info").path("description").asText().contains("空数组"));

		Set<String> prizeKeys =
				fieldNames(schemas.path("PromotionsFrontLuckyDrawPrize").path("properties"));
		assertEquals(
				Set.of("prize_id", "prizeId", "sort", "sector_index", "name", "prize_title",
						"type", "prize_type", "value", "prize_value", "backgroundColor", "image"),
				prizeKeys,
				"奖项 12 声明键");
		for (String stripped : Set.of("probability", "prize_probability", "dailyStock", "daily_stock", "stock")) {
			assertFalse(prizeKeys.contains(stripped), "不得暴露 " + stripped);
		}
		assertEquals(
				Set.of("user_id", "company_id", "point"),
				fieldNames(schemas.path("PromotionsFrontLuckyDrawUserInfo").path("properties")));

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, okContent.path("schema").path("oneOf").size());
		assertEquals(4, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 不检查 disabled");
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");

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