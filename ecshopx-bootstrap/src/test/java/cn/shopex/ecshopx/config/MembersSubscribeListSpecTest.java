package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.members.api.admin.v1.MembersSubscribeController;
import cn.shopex.ecshopx.members.service.admin.MembersSubscribeNoticeListService;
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

/** #866 订阅列表（GET /members/subscribe/list）：live /v3/api-docs/admin 校验 AdminBearer、类级 Tag、7 query 参数（均可选）、无 requestBody、成功 data 2 键（total_count/list）、行 15 键、200 oneOf 2（无 422 路径）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersSubscribeListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersSubscribeListSpecTest {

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
		MembersSubscribeController membersSubscribeController() {
			return new MembersSubscribeController(Mockito.mock(MembersSubscribeNoticeListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersSubscribeListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/members/subscribe/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.subscribe.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员订阅"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 7 query 参数，均可选（request hidden）；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 7, "7 个 query 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "参数均可选");
			names.add(p.path("name").asText());
		}
		for (String k : new String[] {
			"time_start_begin", "time_start_end", "sub_type", "rel_id", "sub_status", "page", "pageSize"
		}) {
			assertTrue(names.contains(k), "query 含 " + k);
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 2 键；行 15 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MembersSubscribeListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersSubscribeListData"), "data 引用列表数据");
		JsonNode listData = schemas.path("MembersSubscribeListData");
		assertEquals(2, listData.path("properties").size(), "data 恒 2 键");
		assertEquals("integer", listData.path("properties").path("total_count").path("type").asText());
		JsonNode list = listData.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("MembersSubscribeListRow"), "list 元素引用行");
		JsonNode row = schemas.path("MembersSubscribeListRow");
		assertEquals(15, row.path("properties").size(), "行恒 15 schema 键");
		for (String k : new String[] {
			"sub_id", "company_id", "user_id", "open_id", "rel_id", "sub_type", "remarks",
			"sub_status", "err_reason", "updated", "created", "source", "distributor_id", "username", "item_name"
		}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}

		// 200 oneOf 2：成功 + @Activated 失败（无 422 路径）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("MembersSubscribeListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersSubscribeListActivatedFailEnvelope"));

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