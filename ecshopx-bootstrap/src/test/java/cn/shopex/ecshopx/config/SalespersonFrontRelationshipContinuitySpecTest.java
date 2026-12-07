package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.salesperson.api.front.v1.SalespersonTaskController;
import cn.shopex.ecshopx.salesperson.service.SalespersonRelationshipContinuityService;
import cn.shopex.ecshopx.salesperson.service.SalespersonSubtaskPostService;
import cn.shopex.ecshopx.salesperson.service.SalespersonTaskShareService;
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
 * ECX-11429 关系延续埋点（POST /api/v1/h5app/wxapp/salesperson/relationshipcontinuity）：
 * live /v3/api-docs/front 校验 @FrontNoAuth → security=[]、操作级 requestBody 4 必填键、
 * 标准 ApiResult data 恒 status=true、嵌入 400、异步派发说明。
 */
@SpringBootTest(
		classes = SalespersonFrontRelationshipContinuitySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SalespersonFrontRelationshipContinuitySpecTest {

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
		SalespersonTaskController salespersonFrontV1SalespersonTask() {
			return new SalespersonTaskController(
					Mockito.mock(SalespersonSubtaskPostService.class),
					Mockito.mock(SalespersonRelationshipContinuityService.class),
					Mockito.mock(SalespersonTaskShareService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void salespersonFrontRelationshipContinuityOperationContract() throws Exception {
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
						.path("/api/v1/h5app/wxapp/salesperson/relationshipcontinuity")
						.path("post");
		assertFalse(op.isMissingNode(), "关系延续埋点 POST operation 应存在");
		assertEquals("h5app.wxapp.salesperson.relationshipcontinuity", op.path("operationId").asText());
		assertEquals("关系延续埋点", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-导购任务"));

		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "@FrontNoAuth → security=[]");

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertFalse(rb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(rb.path("content")));
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.endsWith("SalespersonFrontRelationshipContinuityBody"));
		assertEquals(2, rb.path("content").path("application/json").path("examples").size());

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("SalespersonFrontRelationshipContinuityBody");
		assertEquals(
				Set.of("event_type", "event_id", "user_type", "user_id"),
				fieldNames(body.path("properties")));
		Set<String> bodyRequired = new LinkedHashSet<>();
		for (JsonNode r : body.path("required")) {
			bodyRequired.add(r.asText());
		}
		assertEquals(Set.of("event_type", "event_id", "user_type", "user_id"), bodyRequired);
		assertTrue(body.path("properties").path("event_type").path("description").asText()
				.contains("不 trim"));

		Set<String> query = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			if ("query".equals(p.path("in").asText())) {
				assertFalse(p.path("required").asBoolean());
				query.add(p.path("name").asText());
			}
		}
		assertEquals(
				Set.of("event_type", "event_id", "user_type", "user_id", "appid", "company_id"), query);

		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("SalespersonFrontRelationshipContinuitySuccessEnvelope")
						.path("properties")),
				"本端点是标准 ApiResult");
		assertEquals(
				Set.of("status"),
				fieldNames(schemas.path("SalespersonFrontRelationshipContinuityData").path("properties")));
		assertEquals("boolean", schemas.path("SalespersonFrontRelationshipContinuityData")
				.path("properties").path("status").path("type").asText());
		assertEquals(
				2, schemas.path("SalespersonFrontRelationshipContinuityParamFailData")
						.path("properties").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(2, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(op.path("responses").path("422").isMissingNode());
		assertTrue(op.path("description").asText().contains("仅表示 Job 已派发"));
		assertTrue(op.path("description").asText().contains("不按 Content-Type 分叉"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的提交子任务参数（1991）：校验失败也返回 status=true
		JsonNode stOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/subtask/post").path("post");
		assertFalse(stOp.isMissingNode(), "子任务提交 POST operation 应存在");
		assertEquals("h5app.wxapp.salesperson.subtask.post", stOp.path("operationId").asText());
		assertEquals("提交子任务参数", stOp.path("summary").asText());
		assertTrue(stOp.path("security").isArray());
		assertEquals(0, stOp.path("security").size());

		JsonNode stRb = stOp.path("requestBody");
		assertFalse(stRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(stRb.path("content")));
		assertEquals(
				Set.of("subtask_id", "distributor_id", "shop_code", "employee_number", "item_id"),
				fieldNames(schemas.path("SalespersonFrontSubtaskPostBody").path("properties")));

		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("SalespersonFrontSubtaskPostSuccessEnvelope").path("properties")));
		JsonNode stData = schemas.path("SalespersonFrontSubtaskPostData").path("properties");
		assertEquals(Set.of("status", "input", "error"), fieldNames(stData));
		assertEquals("boolean", stData.path("status").path("type").asText());
		assertTrue(stData.path("status").path("description").asText().contains("恒布尔 true"));
		assertTrue(stData.path("error").path("description").asText().contains("条件键"));
		assertEquals(2, stData.path("error").path("enum").size());

		JsonNode stOk = stOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(stOk.path("schema").path("$ref").asText()
				.endsWith("SalespersonFrontSubtaskPostSuccessEnvelope"), "无失败信封，单一 schema");
		assertTrue(stOk.path("schema").path("oneOf").isMissingNode());
		assertEquals(3, stOk.path("examples").size());
		assertFalse(stOp.path("responses").path("401").isMissingNode());
		assertFalse(stOp.path("responses").path("500").isMissingNode());
		assertTrue(stOp.path("responses").path("400").isMissingNode(), "校验失败不走 400");
		assertTrue(stOp.path("responses").path("422").isMissingNode(), "校验失败不走 422");
		assertTrue(stOp.path("description").asText().contains("校验失败不报错"));
		assertFalse(stOp.toString().contains("additionalProp"));

		// 同控制器的完成导购分享任务（1992）：@FrontAuth + 仅 query
		JsonNode shOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/task/share").path("post");
		assertFalse(shOp.isMissingNode(), "分享任务 POST operation 应存在");
		assertEquals("h5app.wxapp.salesperson.task.share", shOp.path("operationId").asText());
		assertEquals("完成导购分享任务", shOp.path("summary").asText());
		assertTrue(shOp.path("security").isArray() && shOp.path("security").size() == 1);
		assertTrue(shOp.path("security").get(0).has("FrontToken"), "方法级 @FrontAuth");
		assertTrue(shOp.path("requestBody").isMissingNode(), "不解析 body");

		Set<String> shQuery = new LinkedHashSet<>();
		Set<String> shRequired = new LinkedHashSet<>();
		for (JsonNode p : shOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			shQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				shRequired.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("salesperson_id", "type", "id"), shQuery);
		assertEquals(Set.of("salesperson_id"), shRequired);

		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("SalespersonFrontTaskShareSuccessEnvelope").path("properties")));
		assertEquals(
				Set.of("status"),
				fieldNames(schemas.path("SalespersonFrontTaskShareData").path("properties")));
		assertEquals("boolean", schemas.path("SalespersonFrontTaskShareData").path("properties")
				.path("status").path("type").asText());
		assertEquals(
				2, schemas.path("SalespersonFrontTaskShareParamFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontTaskShareBizFailData").path("properties").size());

		JsonNode shOk = shOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, shOk.path("schema").path("oneOf").size());
		assertEquals(4, shOk.path("examples").size());
		assertFalse(shOp.path("responses").path("401").isMissingNode());
		assertFalse(shOp.path("responses").path("403").isMissingNode());
		assertFalse(shOp.path("responses").path("500").isMissingNode());
		assertTrue(shOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(shOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(shOp.path("description").asText().contains("afterCommit 异步派发"));
		assertFalse(shOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}