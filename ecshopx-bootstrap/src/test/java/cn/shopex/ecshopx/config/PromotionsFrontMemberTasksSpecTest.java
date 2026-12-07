package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.MemberTasksFrontController;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskBrowseCompletionService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskFrontListService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskFrontParticipationService;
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
 * ECX-11429 浏览任务进度上报（POST /api/v1/h5app/wxapp/promotion/member-tasks/browse-report）：
 * live /v3/api-docs/front 校验 分组默认 FrontToken、操作级 requestBody 3 键（@RequestBody Map 隐藏）、
 * data 恒 1 键 accepted（布尔）、200/401/403/500 且无 422。
 */
@SpringBootTest(
		classes = PromotionsFrontMemberTasksSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontMemberTasksSpecTest {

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
		MemberTasksFrontController promotionsFrontV1MemberTasks() {
			return new MemberTasksFrontController(
					Mockito.mock(MemberTaskFrontListService.class),
					Mockito.mock(MemberTaskFrontParticipationService.class),
					Mockito.mock(MemberTaskBrowseCompletionService.class),
					new LangueProperties());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontMemberTasksOperationContract() throws Exception {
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
						.path("/api/v1/h5app/wxapp/promotion/member-tasks/browse-report")
						.path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals(
				"h5app.wxapp.promotion.member-tasks.browse-report", op.path("operationId").asText());
		assertEquals("浏览任务进度上报", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-会员任务"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(
				op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@RequestBody Map 与 HttpServletRequest 均隐藏");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode reqContent = op.path("requestBody").path("content");
		assertEquals(1, reqContent.size(), "仅 application/json（非 FlexibleBody）");
		assertFalse(op.path("requestBody").path("required").asBoolean());
		assertTrue(reqContent.path("application/json").path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontMemberTaskBrowseReportBody"));
		assertEquals(
				Set.of("task_id", "page", "stay_seconds"),
				fieldNames(schemas.path("PromotionsFrontMemberTaskBrowseReportBody").path("properties")),
				"请求体 3 键");

		JsonNode dataProps = schemas.path("PromotionsFrontMemberTaskBrowseReportData").path("properties");
		assertEquals(Set.of("accepted"), fieldNames(dataProps));
		assertEquals("boolean", dataProps.path("accepted").path("type").asText());
		assertTrue(dataProps.path("accepted").path("description").asText().contains("不代表任务已完成"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "不合格上报静默忽略，无 422");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的历史参与任务（1947）
		JsonNode paOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/member-tasks/participations").path("get");
		assertFalse(paOp.isMissingNode(), "历史参与 GET operation 应存在");
		assertEquals(
				"h5app.wxapp.promotion.member-tasks.participations", paOp.path("operationId").asText());
		assertEquals("历史参与任务", paOp.path("summary").asText());
		assertTrue(paOp.path("security").get(0).has("FrontToken"));
		assertTrue(paOp.path("requestBody").isMissingNode());
		Set<String> paParams = new LinkedHashSet<>();
		for (JsonNode p : paOp.path("parameters")) {
			assertFalse(p.path("required").asBoolean());
			assertEquals("integer", p.path("schema").path("type").asText());
			paParams.add(p.path("name").asText());
		}
		assertEquals(Set.of("page_no", "page_size"), paParams);
		assertEquals(
				Set.of("page_no", "page_size", "total_count", "list"),
				fieldNames(schemas.path("PromotionsFrontMemberTaskParticipationsData").path("properties")),
				"data 恒 4 键");
		Set<String> paRow =
				fieldNames(schemas.path("PromotionsFrontMemberTaskParticipationRow").path("properties"));
		assertEquals(
				Set.of("completion_id", "task_id", "name", "type_label", "completed_at",
						"completed_at_text", "grant_status", "user_task_status", "grant_status_text",
						"rewards"),
				paRow,
				"行 10 声明键（9 固定 + 条件 completed_at_text）");
		assertEquals(3, schemas.path("PromotionsFrontMemberTaskParticipationRow").path("properties")
				.path("user_task_status").path("enum").size());
		assertEquals(
				Set.of("kind", "points", "coupon_id", "title"),
				fieldNames(schemas.path("PromotionsFrontMemberTaskRewardDisplay").path("properties")));
		assertFalse(paOp.path("responses").path("400").isMissingNode(), "分页类型错误 → 真实 400");
		assertTrue(paOp.path("responses").path("422").isMissingNode());
		assertFalse(paOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}