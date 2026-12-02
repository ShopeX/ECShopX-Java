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

/** #846 规则结构（GET /member/segment-rule/structure）：live /v3/api-docs/admin 校验 AdminBearer、无入参（request hidden，无 requestBody/parameters）、成功 data 为 2 顶层节点数组（member/order），Row 3 键 + total_condition 元素 3 键 + sub 元素 5 键（含多态 map_value）、200 oneOf 3、401 oneOf 2（Dingo + 包装 401001）、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MemberSegmentRuleStructureSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MemberSegmentRuleStructureSpecTest {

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
	void memberSegmentRuleStructureOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/segment-rule/structure").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.segment.rule.structure", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-人群规则"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无显式入参：GET 无 requestBody，无 parameters（request hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式入参（request hidden）");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 为顶层节点数组
		JsonNode data = schemas.path("MemberSegmentRuleStructureSuccessEnvelope").path("properties").path("data");
		assertEquals("array", data.path("type").asText(), "data 为数组");
		assertTrue(data.path("items").path("$ref").asText().contains("MemberSegmentRuleStructureRow"), "data 元素引用顶层节点");

		// Row 3 键：type/total_condition/sub
		JsonNode row = schemas.path("MemberSegmentRuleStructureRow");
		assertEquals(3, row.path("properties").size(), "顶层节点恒 3 键");
		assertTrue(row.path("properties").has("type") && row.path("properties").has("total_condition")
				&& row.path("properties").has("sub"), "type/total_condition/sub 齐全");

		// total_condition 元素 3 键
		JsonNode tc = row.path("properties").path("total_condition");
		assertEquals("array", tc.path("type").asText());
		assertTrue(tc.path("items").path("$ref").asText().contains("MemberSegmentRuleStructureTotalCondition"));
		assertEquals(3, schemas.path("MemberSegmentRuleStructureTotalCondition").path("properties").size(),
				"total_condition 元素 3 键（condition_type/lebel/unit）");

		// sub 元素 5 键（含多态 map_value）
		JsonNode sub = row.path("properties").path("sub");
		assertEquals("array", sub.path("type").asText());
		assertTrue(sub.path("items").path("$ref").asText().contains("MemberSegmentRuleStructureSub"));
		JsonNode subDoc = schemas.path("MemberSegmentRuleStructureSub");
		assertEquals(5, subDoc.path("properties").size(), "sub 元素 5 键");
		assertTrue(subDoc.path("properties").has("type") && subDoc.path("properties").has("lebel")
				&& subDoc.path("properties").has("condition_type") && subDoc.path("properties").has("unit")
				&& subDoc.path("properties").has("map_value"), "sub 5 键齐全（含源码拼写 lebel）");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MemberSegmentRuleStructureSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MemberSegmentRuleStructureActivatedFailEnvelope"));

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