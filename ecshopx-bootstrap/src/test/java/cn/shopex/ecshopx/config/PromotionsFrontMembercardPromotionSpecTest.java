package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.RegisterPromotionsController;
import cn.shopex.ecshopx.promotions.service.RegisterPromotionsConfigReadService;
import cn.shopex.ecshopx.promotions.service.register.RegisterPromotionsMembercardPromotionService;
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
 * ECX-11429 付费会员卡（GET /api/v1/h5app/wxapp/promotion/getMemberCard）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、无参数/无 requestBody、data 恒 1 键 status（布尔或 18 键订单对象）、
 * card_type 4 键、200/401/403/500 且无 400/422（内部异常降级）。
 */
@SpringBootTest(
		classes = PromotionsFrontMembercardPromotionSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontMembercardPromotionSpecTest {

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
		RegisterPromotionsController promotionsFrontV1RegisterPromotions() {
			return new RegisterPromotionsController(
					Mockito.mock(RegisterPromotionsMembercardPromotionService.class),
					Mockito.mock(RegisterPromotionsConfigReadService.class),
					new LangueProperties());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontMembercardPromotionOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotion/getMemberCard").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.getMemberCard", op.path("operationId").asText());
		assertEquals("付费会员卡", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-注册营销"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(
				op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode(), "无 requestBody");
		assertTrue(op.path("description").asText().contains("GET 但有写副作用"), "须标注写副作用");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataProps = schemas.path("PromotionsFrontMembercardPromotionData").path("properties");
		assertEquals(Set.of("status"), fieldNames(dataProps), "data 恒 1 键");
		assertEquals(2, dataProps.path("status").path("oneOf").size(), "布尔或订单对象");
		assertTrue(dataProps.path("status").path("oneOf").toString().contains("boolean"));
		assertTrue(dataProps.path("status").path("oneOf").toString()
				.contains("PromotionsFrontMembercardOrder"));

		assertEquals(
				Set.of(
						"order_id", "vip_grade_id", "lv_type", "mobile", "title", "price", "card_type",
						"discount", "distributor_id", "source_id", "source_type", "monitor_id",
						"order_status", "created", "updated", "fee_type", "fee_rate", "fee_symbol"),
				fieldNames(schemas.path("PromotionsFrontMembercardOrder").path("properties")),
				"订单 18 键");
		assertEquals(
				Set.of("day", "desc", "name", "price"),
				fieldNames(schemas.path("PromotionsFrontMembercardCardType").path("properties")),
				"card_type 4 键");
		assertTrue(schemas.path("PromotionsFrontMembercardCardType").path("description").asText()
				.contains("动态键"), "非 custom 分支须说明动态键");

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertTrue(okContent.path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontMembercardPromotionSuccessEnvelope"));
		assertEquals(2, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "内部异常降级，无 422");
		assertTrue(op.path("responses").path("400").isMissingNode(), "内部异常降级，无 400");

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