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

/** #872 更新白名单（POST /members/whitelist/{id}）：live /v3/api-docs/admin 校验 AdminBearer、path id 唯一显式参数、操作级 requestBody（1 键 name 必填；request/body hidden）、成功 data 6 键行（mobile 密文/name 明文）、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersWhitelistUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersWhitelistUpdateSpecTest {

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
	void membersWhitelistUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/members/whitelist/{id}").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("member.whitelist.update", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员白名单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一显式参数：path id（request/body hidden）
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path id 一个显式参数");
		JsonNode idParam = params.get(0);
		assertEquals("id", idParam.path("name").asText());
		assertEquals("path", idParam.path("in").asText());
		assertTrue(idParam.path("required").asBoolean(), "id required=true");

		// 操作级 requestBody，1 键 name 必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "requestBody required=true");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("MembersWhitelistUpdateBody"), "body 引用文档 schema");
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MembersWhitelistUpdateBody");
		assertEquals(1, body.path("properties").size(), "body 恒 1 键");
		assertTrue(body.path("properties").has("name"), "body 含 name");
		assertTrue(body.path("required").toString().contains("name"), "name 必填");

		// 成功 data 6 键行
		JsonNode data = schemas.path("MembersWhitelistUpdateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersWhitelistUpdateRow"), "data 引用更新行");
		JsonNode row = schemas.path("MembersWhitelistUpdateRow");
		assertEquals(6, row.path("properties").size(), "行恒 6 键");
		for (String k : new String[] {"whitelist_id", "company_id", "mobile", "name", "created", "updated"}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MembersWhitelistUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersWhitelistUpdateActivatedFailEnvelope"));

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