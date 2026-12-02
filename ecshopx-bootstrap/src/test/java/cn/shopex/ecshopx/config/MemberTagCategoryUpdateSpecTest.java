package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.members.api.admin.v1.TagsCategoryController;
import cn.shopex.ecshopx.members.service.TagsCategoryCreateService;
import cn.shopex.ecshopx.members.service.TagsCategoryListService;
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

/** #860 更新标签分类（PUT /member/tagcategory/{category_id}）：live /v3/api-docs/admin 校验 AdminBearer、path category_id 唯一显式参数、操作级 requestBody（3 键，category_name 必填；request/body hidden）、成功 data 6 键回读行（category_id/company_id 字符串）、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MemberTagCategoryUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MemberTagCategoryUpdateSpecTest {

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
		TagsCategoryController tagsCategoryController() {
			return new TagsCategoryController(
					Mockito.mock(TagsCategoryCreateService.class),
					Mockito.mock(TagsCategoryListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void memberTagCategoryUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/tagcategory/{category_id}").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("member.tagcategory.update", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员标签分类"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一显式参数：path category_id（request/body hidden）
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path category_id 一个显式参数");
		JsonNode cid = params.get(0);
		assertEquals("category_id", cid.path("name").asText());
		assertEquals("path", cid.path("in").asText());
		assertTrue(cid.path("required").asBoolean(), "category_id required=true");

		// 操作级 requestBody，3 键，category_name 必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "PUT 应有操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "requestBody required=true");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("MemberTagCategoryUpdateBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MemberTagCategoryUpdateBody");
		assertEquals(3, body.path("properties").size(), "body 恒 3 键");
		for (String k : new String[] {"category_name", "sort", "relTagIds"}) {
			assertTrue(body.path("properties").has(k), "body 含 " + k);
		}
		JsonNode bodyRequired = body.path("required");
		assertTrue(bodyRequired.isArray() && bodyRequired.size() == 1, "body 仅 category_name 必填");
		assertEquals("category_name", bodyRequired.get(0).asText());
		// relTagIds 数组元素 integer
		JsonNode relTagIds = body.path("properties").path("relTagIds");
		assertEquals("array", relTagIds.path("type").asText());
		assertEquals("integer", relTagIds.path("items").path("type").asText());

		// 成功 data 6 键回读行（category_id/company_id 字符串）
		JsonNode data = schemas.path("MemberTagCategoryUpdateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MemberTagCategoryUpdateRow"), "data 引用回读行");
		JsonNode row = schemas.path("MemberTagCategoryUpdateRow");
		assertEquals(6, row.path("properties").size(), "回读行恒 6 键");
		assertEquals("string", row.path("properties").path("category_id").path("type").asText(), "category_id 为字符串");
		assertEquals("string", row.path("properties").path("company_id").path("type").asText(), "company_id 为字符串");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MemberTagCategoryUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MemberTagCategoryUpdateActivatedFailEnvelope"));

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