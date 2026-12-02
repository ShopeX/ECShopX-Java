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

/** #853 新增标签组（POST /member/tag-group）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（5 键，group_name 必填；tags 元素 9 键 tag_name 必填；request/body hidden）、成功 data 8 键组行（不含 tags）、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MemberTagGroupCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MemberTagGroupCreateSpecTest {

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
	void memberTagGroupCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/tag-group").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("member.taggroup.add", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员标签"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 操作级 requestBody，5 键，group_name 必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "requestBody required=true");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("MemberTagGroupCreateBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MemberTagGroupCreateBody");
		assertEquals(5, body.path("properties").size(), "body 恒 5 键");
		for (String k : new String[] {"group_name", "description", "tag_ids", "tags", "country_code"}) {
			assertTrue(body.path("properties").has(k), "body 含 " + k);
		}
		JsonNode bodyRequired = body.path("required");
		assertTrue(bodyRequired.isArray() && bodyRequired.size() == 1, "body 仅 group_name 必填");
		assertEquals("group_name", bodyRequired.get(0).asText());
		// tag_ids 数组元素 integer
		JsonNode tagIds = body.path("properties").path("tag_ids");
		assertEquals("array", tagIds.path("type").asText());
		assertEquals("integer", tagIds.path("items").path("type").asText());
		// tags 数组元素 9 键，tag_name 必填
		JsonNode tags = body.path("properties").path("tags");
		assertEquals("array", tags.path("type").asText());
		assertTrue(tags.path("items").path("$ref").asText().contains("MemberTagGroupCreateTagItem"), "tags 元素引用标签项");
		JsonNode tagItem = schemas.path("MemberTagGroupCreateTagItem");
		assertEquals(9, tagItem.path("properties").size(), "tags 元素 9 键");
		assertTrue(tagItem.path("required").toString().contains("tag_name"), "tags 元素 tag_name 必填");

		// 无显式 parameters（request/body hidden）
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式 parameters");

		// 成功 data 8 键组行（不含 tags）
		JsonNode data = schemas.path("MemberTagGroupCreateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MemberTagGroupRow"), "data 引用组行");
		JsonNode groupRow = schemas.path("MemberTagGroupRow");
		assertEquals(8, groupRow.path("properties").size(), "组行 8 键");
		assertFalse(groupRow.path("properties").has("tags"), "组行不含 tags");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MemberTagGroupCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MemberTagGroupCreateActivatedFailEnvelope"));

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}