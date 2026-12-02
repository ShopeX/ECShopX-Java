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

/** #844 编辑人群规则（PUT /member/segment-rule/{rule_id}）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（5 键均可选）、1 path rule_id + 1 query distributor_id（request/body hidden）、成功 data 4 键均字符串（status=success）、200 oneOf 3、401 oneOf 2（Dingo + 包装 401001）、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MemberSegmentRuleUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MemberSegmentRuleUpdateSpecTest {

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
	void memberSegmentRuleUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/segment-rule/{rule_id}").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("member.segment.rule.update", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-人群规则"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 操作级 requestBody（@FlexibleBody Map → 文档 schema），5 键均可选
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "PUT 应有操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "requestBody required=true（至少一项）");
		JsonNode rbSchema = rb.path("content").path("application/json").path("schema");
		assertTrue(rbSchema.path("$ref").asText().contains("MemberSegmentRuleUpdateBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MemberSegmentRuleUpdateBody");
		assertEquals(5, body.path("properties").size(), "body 恒 5 键");
		assertTrue(body.path("properties").has("rule_name") && body.path("properties").has("description")
				&& body.path("properties").has("condition") && body.path("properties").has("tag_ids")
				&& body.path("properties").has("status"), "body 5 键齐全");
		assertTrue(body.path("required").isMissingNode() || body.path("required").isEmpty(),
				"body 各键均可选（无 required 列表）");

		// 1 path rule_id + 1 query distributor_id（request/body hidden）
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "应 2 个参数（request/body hidden）");
		boolean hasPath = false;
		boolean hasQuery = false;
		for (JsonNode p : params) {
			if ("path".equals(p.path("in").asText()) && "rule_id".equals(p.path("name").asText())) {
				hasPath = true;
				assertTrue(p.path("required").asBoolean(), "rule_id 必填");
			}
			if ("query".equals(p.path("in").asText()) && "distributor_id".equals(p.path("name").asText())) {
				hasQuery = true;
			}
		}
		assertTrue(hasPath && hasQuery, "path rule_id + query distributor_id 齐全");

		// 成功 data 4 键均字符串（status 固定 success）
		JsonNode data = schemas.path("MemberSegmentRuleUpdateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MemberSegmentRuleUpdateData"), "data 引用更新结果");
		JsonNode dataDoc = schemas.path("MemberSegmentRuleUpdateData");
		assertEquals(4, dataDoc.path("properties").size(), "data 恒 4 键");
		for (String k : new String[] {"rule_id", "rule_name", "description", "status"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
			assertEquals("string", dataDoc.path("properties").path(k).path("type").asText(), k + " 为字符串");
		}

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MemberSegmentRuleUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MemberSegmentRuleUpdateActivatedFailEnvelope"));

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