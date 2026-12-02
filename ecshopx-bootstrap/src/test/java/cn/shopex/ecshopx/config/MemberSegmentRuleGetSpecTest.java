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

/** #843 人群规则详情（GET /member/segment-rule/{rule_id}）：live /v3/api-docs/admin 校验 AdminBearer、1 path rule_id + 1 query distributor_id（request hidden，无 requestBody）、成功 data 9 键（tags 2 键明细）、200 oneOf 3、401 单 Dingo、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MemberSegmentRuleGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MemberSegmentRuleGetSpecTest {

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
	void memberSegmentRuleGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/segment-rule/{rule_id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.segment.rule.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-人群规则"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；1 path rule_id + 1 query distributor_id
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "应 2 个参数");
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

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 9 键
		JsonNode data = schemas.path("MemberSegmentRuleGetSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MemberSegmentRuleGetRow"), "data 引用规则行");
		JsonNode row = schemas.path("MemberSegmentRuleGetRow");
		assertEquals(9, row.path("properties").size(), "规则行恒 9 键");
		assertTrue(row.path("properties").has("rule_id") && row.path("properties").has("condition")
				&& row.path("properties").has("tag_ids") && row.path("properties").has("tags")
				&& row.path("properties").has("status") && row.path("properties").has("updated"));
		// tags 元素 2 键
		JsonNode tags = row.path("properties").path("tags");
		assertEquals("array", tags.path("type").asText());
		assertTrue(tags.path("items").path("$ref").asText().contains("MemberSegmentRuleGetTag"));
		assertEquals(2, schemas.path("MemberSegmentRuleGetTag").path("properties").size(), "tags 元素 2 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MemberSegmentRuleGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MemberSegmentRuleGetActivatedFailEnvelope"));

		// 401 单 Dingo 形态（方法不抛 UnauthorizedException）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 为 Dingo 信封");
		assertFalse(schema401.toString().contains("CompanysAuthFailWrappedEnvelope"), "无包装 401001 形态");

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}