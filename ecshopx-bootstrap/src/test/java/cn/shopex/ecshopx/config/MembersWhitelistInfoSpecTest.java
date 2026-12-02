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

/** #871 白名单详情（GET /members/whitelist/{id}）：live /v3/api-docs/admin 校验 AdminBearer、path id 唯一显式参数（description 注明有效入参 query id）、无 requestBody、成功 data 6 键行或空形态 data=[]、200 oneOf 4、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersWhitelistInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersWhitelistInfoSpecTest {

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
	void membersWhitelistInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/members/whitelist/{id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.whitelist.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员白名单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一显式参数：path id（占位；description 注明有效入参为同名 query id）；无 requestBody
		// 注：springdoc 会将同名 method-level query @Parameter 与 @PathVariable 合并，故 query id 语义写入 description
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path id 一个显式参数");
		JsonNode idParam = params.get(0);
		assertEquals("id", idParam.path("name").asText());
		assertEquals("path", idParam.path("in").asText());
		assertTrue(idParam.path("required").asBoolean(), "id required=true");
		assertTrue(idParam.path("description").asText().contains("query id"), "description 注明有效入参 query id");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 6 键行；空形态 data 数组
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MembersWhitelistInfoSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersWhitelistInfoRow"), "data 引用白名单行");
		JsonNode row = schemas.path("MembersWhitelistInfoRow");
		assertEquals(6, row.path("properties").size(), "行恒 6 键");
		for (String k : new String[] {"whitelist_id", "company_id", "mobile", "name", "created", "updated"}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}
		JsonNode emptyData = schemas.path("MembersWhitelistInfoEmptyEnvelope").path("properties").path("data");
		assertEquals("array", emptyData.path("type").asText(), "空形态 data 为数组");

		// 200 oneOf 4：成功行 + 空形态 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MembersWhitelistInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersWhitelistInfoEmptyEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersWhitelistInfoActivatedFailEnvelope"));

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