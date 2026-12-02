package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.members.api.admin.v1.MemberTagActionController;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleCreateService;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleGetService;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleListService;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleStructureService;
import cn.shopex.ecshopx.members.service.admin.MemberTagSegmentRuleUpdateService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

/** #845 预览人群规则（POST /member/segment-rule/preview）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（condition 必填 + distributor_id 可选）、1 query distributor_id（request/body hidden，无 path）、成功 data 2 键（matched_count int / user_ids long 数组）、200 oneOf 3、401 oneOf 2（Dingo + 包装 401001）、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MemberSegmentRulePreviewSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MemberSegmentRulePreviewSpecTest {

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
		MemberTagActionController memberTagActionController() {
			return new MemberTagActionController(
					Mockito.mock(MemberTagSegmentRuleCreateService.class),
					new ObjectMapper(),
					Mockito.mock(MemberTagSegmentRuleUpdateService.class),
					Mockito.mock(MemberTagSegmentRuleListService.class),
					Mockito.mock(MemberTagSegmentRuleGetService.class),
					Mockito.mock(MemberTagSegmentRuleStructureService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void memberSegmentRulePreviewOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/segment-rule/preview").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("member.segment.rule.preview", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-人群规则"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 操作级 requestBody（@FlexibleBody Map → 文档 schema），condition 必填 + distributor_id 可选
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "requestBody required=true");
		JsonNode rbSchema = rb.path("content").path("application/json").path("schema");
		assertTrue(rbSchema.path("$ref").asText().contains("MemberSegmentRulePreviewBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MemberSegmentRulePreviewBody");
		assertEquals(2, body.path("properties").size(), "body 恒 2 键");
		assertTrue(body.path("properties").has("condition") && body.path("properties").has("distributor_id"),
				"body condition + distributor_id 齐全");
		JsonNode bodyRequired = body.path("required");
		assertTrue(bodyRequired.isArray() && bodyRequired.size() == 1, "body 仅 condition 必填");
		assertEquals("condition", bodyRequired.get(0).asText(), "必填键为 condition");

		// 1 query distributor_id（request/body hidden，无 path）
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应 1 个参数（query distributor_id；request/body hidden）");
		JsonNode p0 = params.get(0);
		assertEquals("query", p0.path("in").asText());
		assertEquals("distributor_id", p0.path("name").asText());

		// 成功 data 2 键：matched_count int / user_ids long 数组
		JsonNode data = schemas.path("MemberSegmentRulePreviewSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MemberSegmentRulePreviewData"), "data 引用预览结果");
		JsonNode dataDoc = schemas.path("MemberSegmentRulePreviewData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertEquals("integer", dataDoc.path("properties").path("matched_count").path("type").asText(),
				"matched_count 为整数");
		JsonNode userIds = dataDoc.path("properties").path("user_ids");
		assertEquals("array", userIds.path("type").asText(), "user_ids 为数组");
		assertEquals("integer", userIds.path("items").path("type").asText(), "user_ids 元素为整数（long）");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MemberSegmentRulePreviewSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MemberSegmentRulePreviewActivatedFailEnvelope"));

		// 401 双形态（方法抛 UnauthorizedException + 类级 unauthorized=true）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 含 Dingo 信封");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"), "401 含包装 401001 信封");

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}