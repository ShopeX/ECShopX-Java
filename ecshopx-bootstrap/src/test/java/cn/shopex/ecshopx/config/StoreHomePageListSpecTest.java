package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.employeepurchase.api.admin.v1.StoreHomePageAdminController;
import cn.shopex.ecshopx.employeepurchase.service.StoreHomePageService;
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

/** #627 内购模版列表（GET）：live /v3/api-docs/admin 校验 AdminBearer、3 query 参数（request hidden、无 requestBody）、成功 data 2 键 list/total_count、模版行 13 键、200 oneOf 3（成功 + Dingo 422 + @Activated 失败）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = StoreHomePageListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class StoreHomePageListSpecTest {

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
		StoreHomePageAdminController storeHomePageAdminController() {
			return new StoreHomePageAdminController(Mockito.mock(StoreHomePageService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void storeHomePageListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/employeepurchase/store-home-page").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("employeepurchase.store_home_page.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-内购模版"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；3 个 query 参数（request hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "应 3 个 query 参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), "全部为 query");
			queryNames.add(p.path("name").asText());
		}
		assertTrue(queryNames.containsAll(Set.of("page", "pageSize", "distributor_id")), "3 个 query 键齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 2 键 list + total_count
		JsonNode data = schemas.path("StoreHomePageListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("StoreHomePageListData"), "data 引用列表数据");
		JsonNode dataDoc = schemas.path("StoreHomePageListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertTrue(dataDoc.path("properties").has("list") && dataDoc.path("properties").has("total_count"));
		JsonNode list = dataDoc.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("StoreHomePageListRow"), "list 元素引用模版行");

		// 模版行 13 键
		JsonNode row = schemas.path("StoreHomePageListRow");
		assertEquals(13, row.path("properties").size(), "模版行恒 13 键");
		assertTrue(row.path("properties").has("id") && row.path("properties").has("template_name")
				&& row.path("properties").has("page_name") && row.path("properties").has("is_open")
				&& row.path("properties").has("weapp_customize_page_id"), "含关键列");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("StoreHomePageListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("StoreHomePageListActivatedFailEnvelope"));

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