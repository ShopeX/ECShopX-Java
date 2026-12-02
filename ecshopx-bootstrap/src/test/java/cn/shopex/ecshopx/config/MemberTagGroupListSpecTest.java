package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.members.api.admin.v1.MemberTagsController;
import cn.shopex.ecshopx.members.service.MemberTagsCreateService;
import cn.shopex.ecshopx.members.service.MemberTagsListService;
import cn.shopex.ecshopx.members.service.MemberTagsRelUserService;
import cn.shopex.ecshopx.members.service.MemberTagsUpdateService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberRelTagsUserIdsQueryService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashSet;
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

/** #852 标签组列表（GET /member/tag-group）：live /v3/api-docs/admin 校验 AdminBearer、5 query 参数均可选（request hidden，无 requestBody）、成功 data 2 键 total_count/list（组行 9 键含 tags，tags 元素复用 19 键标签行）、200 oneOf 2（成功 + @Activated，无业务 422）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MemberTagGroupListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MemberTagGroupListSpecTest {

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
		MemberTagsController memberTagsController() {
			return new MemberTagsController(
					Mockito.mock(MemberTagsCreateService.class),
					Mockito.mock(MemberTagsRelUserService.class),
					Mockito.mock(MemberTagsUpdateService.class),
					Mockito.mock(MemberTagsListService.class),
					Mockito.mock(AdminMemberRelTagsUserIdsQueryService.class),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void memberTagGroupListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/tag-group").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.taggroup.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员标签"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；5 个 query 参数均可选
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(5, params.size(), "应 5 个 query 参数");
		Set<String> expected = new HashSet<>(Set.of("page", "pageSize", "page_size", "group_name", "with_system"));
		Set<String> seen = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "query 参数均可选");
			seen.add(p.path("name").asText());
		}
		assertEquals(expected, seen, "5 个 query 参数齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 2 键 total_count + list
		JsonNode data = schemas.path("MemberTagGroupListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MemberTagGroupListData"), "data 引用列表结果");
		JsonNode dataDoc = schemas.path("MemberTagGroupListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertEquals("integer", dataDoc.path("properties").path("total_count").path("type").asText());
		JsonNode list = dataDoc.path("properties").path("list");
		assertEquals("array", list.path("type").asText(), "list 为数组");
		assertTrue(list.path("items").path("$ref").asText().contains("MemberTagGroupListRow"), "list 元素引用组行");

		// 组行 9 键，tags 复用 19 键标签行
		JsonNode row = schemas.path("MemberTagGroupListRow");
		assertEquals(9, row.path("properties").size(), "组行恒 9 键");
		for (String k : new String[] {"group_id", "group_name", "description", "company_id",
				"distributor_id", "wechat_group_id", "created", "updated", "tags"}) {
			assertTrue(row.path("properties").has(k), "组行含 " + k);
		}
		assertEquals("string", row.path("properties").path("group_id").path("type").asText(), "group_id 为字符串");
		JsonNode tags = row.path("properties").path("tags");
		assertEquals("array", tags.path("type").asText(), "tags 为数组");
		assertTrue(tags.path("items").path("$ref").asText().contains("MemberTagListRow"), "tags 元素复用标签行");
		assertEquals(19, schemas.path("MemberTagListRow").path("properties").size(), "标签行 19 键");

		// 200 oneOf 2：成功 + @Activated 失败（无业务 422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("MemberTagGroupListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MemberTagGroupListActivatedFailEnvelope"));
		assertFalse(oneOf200.toString().contains("CompanysBizFailEnvelope"), "无业务 422 形态");

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422");
	}
}