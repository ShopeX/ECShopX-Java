package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.members.api.admin.v1.MembersWhitelistController;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistCreateDataService;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistDeleteDataService;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistGetInfoService;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistGetListsService;
import cn.shopex.ecshopx.members.service.admin.MembersWhitelistUpdateDataService;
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

/** #873 白名单列表（GET /members/whitelist/list）：live /v3/api-docs/admin 校验 AdminBearer、3 query 参数（均可选）、无 requestBody、成功 data 3 键（total_count/list 复用详情行 6 键/datapass_block 恒 0）、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersWhitelistListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersWhitelistListSpecTest {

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
		MembersWhitelistController membersWhitelistController() {
			return new MembersWhitelistController(
					Mockito.mock(MembersWhitelistCreateDataService.class),
					Mockito.mock(MembersWhitelistUpdateDataService.class),
					Mockito.mock(MembersWhitelistGetListsService.class),
					Mockito.mock(MembersWhitelistGetInfoService.class),
					Mockito.mock(MembersWhitelistDeleteDataService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersWhitelistListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/members/whitelist/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.whitelist.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员白名单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 3 query 参数，均可选（request hidden）；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "3 个 query 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "参数均可选");
			names.add(p.path("name").asText());
		}
		for (String k : new String[] {"page", "pageSize", "mobile"}) {
			assertTrue(names.contains(k), "query 含 " + k);
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 3 键；list 复用详情行 6 键；datapass_block integer
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MembersWhitelistListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersWhitelistListData"), "data 引用列表数据");
		JsonNode listData = schemas.path("MembersWhitelistListData");
		assertEquals(3, listData.path("properties").size(), "data 恒 3 键");
		assertEquals("integer", listData.path("properties").path("total_count").path("type").asText());
		assertEquals("integer", listData.path("properties").path("datapass_block").path("type").asText());
		JsonNode list = listData.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("MembersWhitelistInfoRow"), "list 复用详情行");
		assertEquals(6, schemas.path("MembersWhitelistInfoRow").path("properties").size(), "行恒 6 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MembersWhitelistListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersWhitelistListActivatedFailEnvelope"));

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