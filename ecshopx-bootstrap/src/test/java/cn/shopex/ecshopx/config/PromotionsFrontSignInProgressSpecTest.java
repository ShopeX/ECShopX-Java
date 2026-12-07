package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.promotions.api.front.v1.MemberSignInController;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInCalendarService;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInQueryService;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInReminderService;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInSignService;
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
 * ECX-11429 会员签到活动进度（GET /api/v1/h5app/wxapp/promotion/member-signin/activity/progress）：
 * live /v3/api-docs/front 校验 分组默认 FrontToken、无参数/无 requestBody、
 * data 恒 2 键（activity 可为 null）、活动 7 键、档位 4 声明键（2 条件）、券摘要 2 键、
 * 200/401/403/500 且无 422。
 */
@SpringBootTest(
		classes = PromotionsFrontSignInProgressSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontSignInProgressSpecTest {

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
		MemberSignInController promotionsFrontV1MemberSignIn() {
			return new MemberSignInController(
					Mockito.mock(MemberSignInCalendarService.class),
					Mockito.mock(MemberSignInSignService.class),
					Mockito.mock(MemberSignInQueryService.class),
					Mockito.mock(MemberSignInReminderService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontSignInProgressOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths")
						.path("/api/v1/h5app/wxapp/promotion/member-signin/activity/progress")
						.path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals(
				"h5app.wxapp.promotion.member-signin.activity.progress", op.path("operationId").asText());
		assertEquals("会员签到活动进度", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-会员签到"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(
				op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode(), "无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataProps = schemas.path("PromotionsFrontSignInProgressData").path("properties");
		assertEquals(Set.of("progress_count", "activity"), fieldNames(dataProps), "data 恒 2 键");
		assertTrue(dataProps.path("activity").path("description").asText().contains("null"));
		assertTrue(dataProps.path("activity").path("$ref").asText()
				.endsWith("PromotionsFrontSignInActivity"));

		assertEquals(
				Set.of("id", "name", "begin_time", "end_time", "progress_count", "period_days", "tiers"),
				fieldNames(schemas.path("PromotionsFrontSignInActivity").path("properties")),
				"活动 7 键");
		Set<String> tierKeys =
				fieldNames(schemas.path("PromotionsFrontSignInTier").path("properties"));
		assertEquals(Set.of("tier_count", "points_reward", "coupon_summary", "status"), tierKeys);
		JsonNode tierProps = schemas.path("PromotionsFrontSignInTier").path("properties");
		assertTrue(tierProps.path("points_reward").path("description").asText().contains("条件键"));
		assertTrue(tierProps.path("coupon_summary").path("description").asText().contains("条件键"));
		assertEquals(4, tierProps.path("status").path("enum").size());
		assertEquals(
				Set.of("id", "title"),
				fieldNames(schemas.path("PromotionsFrontSignInCouponSummary").path("properties")));

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertTrue(okContent.path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontSignInProgressSuccessEnvelope"));
		assertEquals(2, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败分支");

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