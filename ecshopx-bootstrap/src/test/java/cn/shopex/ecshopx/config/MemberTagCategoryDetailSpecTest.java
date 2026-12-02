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

/** #859 标签分类详情（GET /member/tagcategory/{category_id}）：live /v3/api-docs/admin 校验 AdminBearer、path category_id 唯一显式参数、无 requestBody、成功 data 6 键行（category_id/company_id 数字）或空形态 data=[]、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MemberTagCategoryDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MemberTagCategoryDetailSpecTest {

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
	void memberTagCategoryDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/tagcategory/{category_id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.tagcategory.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员标签分类"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一显式参数：path category_id（request hidden）；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path category_id 一个显式参数");
		JsonNode cid = params.get(0);
		assertEquals("category_id", cid.path("name").asText());
		assertEquals("path", cid.path("in").asText());
		assertTrue(cid.path("required").asBoolean(), "category_id required=true");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data：6 键行（category_id/company_id 数字）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MemberTagCategoryDetailSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MemberTagCategoryDetailRow"), "data 引用分类行");
		JsonNode row = schemas.path("MemberTagCategoryDetailRow");
		assertEquals(6, row.path("properties").size(), "分类行恒 6 键");
		for (String k : new String[] {"category_id", "category_name", "sort", "company_id", "created", "updated"}) {
			assertTrue(row.path("properties").has(k), "分类行含 " + k);
		}
		assertEquals("integer", row.path("properties").path("category_id").path("type").asText(), "category_id 为数字");
		assertEquals("integer", row.path("properties").path("company_id").path("type").asText(), "company_id 为数字");

		// 空形态 data：array（恒 []）
		JsonNode emptyData = schemas.path("MemberTagCategoryDetailEmptyEnvelope").path("properties").path("data");
		assertEquals("array", emptyData.path("type").asText(), "空形态 data 为数组");

		// 200 oneOf 3：成功行 + 空形态 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MemberTagCategoryDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MemberTagCategoryDetailEmptyEnvelope"));
		assertTrue(oneOf200.toString().contains("MemberTagCategoryDetailActivatedFailEnvelope"));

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}