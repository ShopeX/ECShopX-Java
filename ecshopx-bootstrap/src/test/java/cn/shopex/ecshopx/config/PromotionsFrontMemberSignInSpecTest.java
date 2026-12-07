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
		classes = PromotionsFrontMemberSignInSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontMemberSignInSpecTest {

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
	void promotionsFrontMemberSignInOperationContract() throws Exception {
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

		// 同控制器的自然周日历（1939）
		JsonNode calOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/member-signin/calendar").path("get");
		assertFalse(calOp.isMissingNode(), "日历 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.member-signin.calendar", calOp.path("operationId").asText());
		assertEquals("会员签到自然周日历", calOp.path("summary").asText());
		assertTrue(calOp.path("security").get(0).has("FrontToken"));
		assertTrue(calOp.path("requestBody").isMissingNode());
		assertEquals(1, calOp.path("parameters").size());
		assertEquals("week_start", calOp.path("parameters").get(0).path("name").asText());
		assertFalse(calOp.path("parameters").get(0).path("required").asBoolean());
		assertTrue(calOp.path("description").asText().contains("GET 但有写"), "须标注提醒兜底写副作用");

		assertEquals(
				Set.of("week_start", "week_end", "signed_today", "current_activity_id", "rule_desc", "days"),
				fieldNames(schemas.path("PromotionsFrontSignInCalendarData").path("properties")));
		assertTrue(schemas.path("PromotionsFrontSignInCalendarData").path("properties")
				.path("current_activity_id").path("description").asText().contains("条件键"));
		assertEquals(7, schemas.path("PromotionsFrontSignInCalendarData").path("properties")
				.path("days").path("minItems").asInt());
		assertEquals(
				Set.of("date", "signed", "daily_points", "display", "activity_seq"),
				fieldNames(schemas.path("PromotionsFrontSignInCalendarDay").path("properties")));
		assertEquals(
				2, schemas.path("PromotionsFrontSignInCalendarWeekFailData").path("properties").size());
		assertEquals(2, calOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertTrue(calOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(calOp.toString().contains("additionalProp"));

		// 同控制器的月记录（1940）
		JsonNode recOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/member-signin/records").path("get");
		assertFalse(recOp.isMissingNode(), "月记录 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.member-signin.records", recOp.path("operationId").asText());
		assertEquals("会员签到月记录", recOp.path("summary").asText());
		assertTrue(recOp.path("security").get(0).has("FrontToken"));
		assertTrue(recOp.path("requestBody").isMissingNode());
		assertEquals(1, recOp.path("parameters").size());
		assertEquals("month", recOp.path("parameters").get(0).path("name").asText());
		assertTrue(recOp.path("parameters").get(0).path("required").asBoolean(), "month 必填");
		assertEquals(
				Set.of("month", "days"),
				fieldNames(schemas.path("PromotionsFrontSignInRecordsData").path("properties")));
		JsonNode recDays = schemas.path("PromotionsFrontSignInRecordsData").path("properties").path("days");
		assertEquals(28, recDays.path("minItems").asInt());
		assertEquals(31, recDays.path("maxItems").asInt());
		Set<String> recDayKeys =
				fieldNames(schemas.path("PromotionsFrontSignInRecordDay").path("properties"));
		assertEquals(
				Set.of("date", "signed", "daily_points", "display", "day_status", "activity_seq"),
				recDayKeys,
				"月记录日元素比日历多 day_status");
		assertEquals(4, schemas.path("PromotionsFrontSignInRecordDay").path("properties")
				.path("day_status").path("enum").size());
		assertFalse(
				fieldNames(schemas.path("PromotionsFrontSignInCalendarDay").path("properties"))
						.contains("day_status"),
				"日历端不应有 day_status");
		assertEquals(
				2, schemas.path("PromotionsFrontSignInRecordsMonthFailData").path("properties").size());
		assertEquals(2, recOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertTrue(recOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(recOp.toString().contains("additionalProp"));

		// 同控制器的提醒状态（1941）
		JsonNode remOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/member-signin/reminder").path("get");
		assertFalse(remOp.isMissingNode(), "提醒状态 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.member-signin.reminder", remOp.path("operationId").asText());
		assertEquals("会员签到提醒状态", remOp.path("summary").asText());
		assertTrue(remOp.path("security").get(0).has("FrontToken"));
		assertTrue(remOp.path("parameters").isMissingNode() || remOp.path("parameters").isEmpty());
		assertTrue(remOp.path("requestBody").isMissingNode());
		JsonNode remProps = schemas.path("PromotionsFrontSignInReminderData").path("properties");
		assertEquals(
				Set.of("enabled", "subscribe_accepted", "subscribed", "next_push_time"),
				fieldNames(remProps),
				"data 恒 4 键");
		assertEquals("boolean", remProps.path("subscribed").path("type").asText());
		assertTrue(remProps.path("next_push_time").path("description").asText().contains("null"));
		assertTrue(remOp.path("responses").path("422").isMissingNode());
		assertFalse(remOp.toString().contains("additionalProp"));

		// 同路径的提醒开关写端（1942）
		JsonNode putOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/member-signin/reminder").path("put");
		assertFalse(putOp.isMissingNode(), "提醒开关 PUT operation 应存在");
		assertEquals(
				"h5app.wxapp.promotion.member-signin.reminder.put", putOp.path("operationId").asText());
		assertEquals("会员签到提醒开关", putOp.path("summary").asText());
		assertTrue(putOp.path("security").get(0).has("FrontToken"));
		assertTrue(putOp.path("parameters").isMissingNode() || putOp.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");
		JsonNode putReq = putOp.path("requestBody");
		assertTrue(putReq.path("required").asBoolean(), "@FlexibleBody 默认 required=true");
		assertTrue(putReq.path("content").path("application/json").path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontSignInReminderSaveBody"));
		assertEquals(
				Set.of("enabled"),
				fieldNames(schemas.path("PromotionsFrontSignInReminderSaveBody").path("properties")));
		assertEquals(
				2, schemas.path("PromotionsFrontSignInReminderSaveFailData").path("properties").size());
		assertEquals(2, putOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertFalse(putOp.path("responses").path("400").isMissingNode(), "非法 JSON → 真实 400");
		assertTrue(putOp.path("responses").path("400").path("content").path("application/json")
				.path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontSignInReminderSaveBody400Envelope"));
		assertTrue(putOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(putOp.toString().contains("additionalProp"));

		// 订阅回写（1943）
		JsonNode cbOp = root.path("paths")
				.path("/api/v1/h5app/wxapp/promotion/member-signin/reminder/subscribe-callback").path("post");
		assertFalse(cbOp.isMissingNode(), "订阅回写 POST operation 应存在");
		assertEquals(
				"h5app.wxapp.promotion.member-signin.reminder.subscribe-callback",
				cbOp.path("operationId").asText());
		assertEquals("会员签到订阅回写", cbOp.path("summary").asText());
		assertTrue(cbOp.path("security").get(0).has("FrontToken"));
		assertTrue(cbOp.path("parameters").isMissingNode() || cbOp.path("parameters").isEmpty());
		assertTrue(cbOp.path("requestBody").path("required").asBoolean());
		assertEquals(
				Set.of("accepted", "template_id"),
				fieldNames(schemas.path("PromotionsFrontSignInSubscribeCallbackBody").path("properties")));
		assertTrue(schemas.path("PromotionsFrontSignInSubscribeCallbackBody").path("properties")
				.path("accepted").path("description").asText().contains("推断"));
		assertEquals(
				2, schemas.path("PromotionsFrontSignInSubscribeCallbackFailData").path("properties").size());
		assertEquals(2, cbOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertFalse(cbOp.path("responses").path("400").isMissingNode());
		assertTrue(cbOp.path("responses").path("422").isMissingNode());
		assertFalse(cbOp.toString().contains("additionalProp"));

		// 奖励记录（1944）
		JsonNode rwOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/member-signin/rewards").path("get");
		assertFalse(rwOp.isMissingNode(), "奖励记录 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.member-signin.rewards", rwOp.path("operationId").asText());
		assertEquals("会员签到奖励记录", rwOp.path("summary").asText());
		assertTrue(rwOp.path("security").get(0).has("FrontToken"));
		assertTrue(rwOp.path("requestBody").isMissingNode());
		Set<String> rwParams = new LinkedHashSet<>();
		for (JsonNode p : rwOp.path("parameters")) {
			assertFalse(p.path("required").asBoolean());
			rwParams.add(p.path("name").asText());
		}
		assertEquals(Set.of("activity_id", "page", "page_size"), rwParams);
		assertEquals(
				Set.of("list", "total_count", "page", "page_size"),
				fieldNames(schemas.path("PromotionsFrontSignInRewardsData").path("properties")),
				"data 恒 4 键");
		assertEquals(
				Set.of("id", "record_type", "activity_id", "activity_name", "title", "tier_count",
						"reward_items", "created"),
				fieldNames(schemas.path("PromotionsFrontSignInRewardRow").path("properties")),
				"行 8 声明键（4 固定 + 4 条件）");
		assertEquals(2, schemas.path("PromotionsFrontSignInRewardRow").path("properties")
				.path("record_type").path("enum").size());
		assertEquals(
				Set.of("type", "amount", "coupon_id", "title"),
				fieldNames(schemas.path("PromotionsFrontSignInRewardItem").path("properties")));
		assertFalse(rwOp.path("responses").path("400").isMissingNode(), "activity_id 类型错误 → 真实 400");
		assertTrue(rwOp.path("responses").path("422").isMissingNode());
		assertFalse(rwOp.toString().contains("additionalProp"));

		// 签到提交（1945）
		JsonNode signOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/member-signin/sign").path("post");
		assertFalse(signOp.isMissingNode(), "签到提交 POST operation 应存在");
		assertEquals("h5app.wxapp.promotion.member-signin.sign", signOp.path("operationId").asText());
		assertEquals("会员签到提交", signOp.path("summary").asText());
		assertTrue(signOp.path("security").get(0).has("FrontToken"));
		assertTrue(signOp.path("parameters").isMissingNode() || signOp.path("parameters").isEmpty(), "无入参");
		assertTrue(signOp.path("requestBody").isMissingNode());
		assertEquals(
				Set.of("signed_today", "daily_points", "activity", "new_grants"),
				fieldNames(schemas.path("PromotionsFrontSignInSignData").path("properties")));
		assertTrue(schemas.path("PromotionsFrontSignInSignData").path("properties")
				.path("new_grants").path("description").asText().contains("条件键"));
		assertEquals(
				Set.of("id", "name", "progress_count"),
				fieldNames(schemas.path("PromotionsFrontSignInSignActivity").path("properties")));
		assertEquals(
				Set.of("tier_count", "title", "reward_items"),
				fieldNames(schemas.path("PromotionsFrontSignInSignGrant").path("properties")));
		assertFalse(signOp.path("responses").path("409").isMissingNode(), "重复签到 → 真实 409");
		assertEquals(
				Set.of("message", "status_code"),
				fieldNames(schemas.path("PromotionsFrontSignInSignConflictData").path("properties")));
		assertTrue(signOp.path("responses").path("422").isMissingNode());
		assertFalse(signOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}