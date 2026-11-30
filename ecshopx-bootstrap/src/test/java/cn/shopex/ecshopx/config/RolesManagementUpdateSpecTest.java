package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.companys.api.admin.v1.RolesController;
import cn.shopex.ecshopx.companys.service.roles.DataRoleCreateService;
import cn.shopex.ecshopx.companys.service.roles.DataRoleDeleteService;
import cn.shopex.ecshopx.companys.service.roles.DataRoleUpdateService;
import cn.shopex.ecshopx.companys.service.roles.RolesManagementDetailService;
import cn.shopex.ecshopx.companys.service.roles.RolesManagementListService;
import cn.shopex.ecshopx.companys.service.roles.RolesPermissionQueryService;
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

/** #439 更新企业员工角色：live /v3/api-docs/admin 校验 AdminBearer、path+query role_id 双通道、requestBody 4 键、data 行数组 8 键。 */
@SpringBootTest(
		classes = RolesManagementUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class RolesManagementUpdateSpecTest {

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
		RolesController rolesController() {
			return new RolesController(
					Mockito.mock(DataRoleCreateService.class),
					Mockito.mock(DataRoleDeleteService.class),
					Mockito.mock(DataRoleUpdateService.class),
					Mockito.mock(LangueProperties.class),
					Mockito.mock(RolesPermissionQueryService.class),
					Mockito.mock(RolesManagementListService.class),
					Mockito.mock(RolesManagementDetailService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void rolesManagementUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/roles/management/{role_id}").path("patch");
		assertFalse(op.isMissingNode(), "PATCH operation 应存在");
		assertEquals("companys.roles.management.update", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 参数：path role_id 必填 + query role_id + query role_source（DTO hidden）
		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "应有 path role_id、query role_id、query role_source");
		boolean hasPathId = false;
		boolean hasQueryId = false;
		boolean hasQuerySource = false;
		for (JsonNode p : params) {
			String name = p.path("name").asText();
			String in = p.path("in").asText();
			if ("role_id".equals(name) && "path".equals(in)) {
				hasPathId = true;
				assertTrue(p.path("required").asBoolean(), "path role_id 必填");
			}
			if ("role_id".equals(name) && "query".equals(in)) hasQueryId = true;
			if ("role_source".equals(name) && "query".equals(in)) hasQuerySource = true;
		}
		assertTrue(hasPathId && hasQueryId && hasQuerySource, "三个参数均须声明");

		// 操作级 requestBody：4 键，permission 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "requestBody required=true");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysRolesManagementUpdateBody"));
		JsonNode body = root.path("components").path("schemas").path("CompanysRolesManagementUpdateBody");
		assertEquals(4, body.path("properties").size(), "请求体恒 4 键");
		assertTrue(body.path("properties").has("role_id") && body.path("properties").has("role_name")
				&& body.path("properties").has("role_source") && body.path("properties").has("permission"));
		assertEquals(1, body.path("required").size(), "仅 permission 无条件必填");
		assertEquals("permission", body.path("required").get(0).asText());

		// 成功 data：行数组，行恒 8 键
		JsonNode envelope = root.path("components").path("schemas").path("CompanysRolesManagementUpdateSuccessEnvelope");
		JsonNode data = envelope.path("properties").path("data");
		assertEquals("array", data.path("type").asText());
		assertTrue(data.path("items").toString().contains("CompanysRolesManagementUpdateRow"));
		JsonNode row = root.path("components").path("schemas").path("CompanysRolesManagementUpdateRow");
		assertEquals(8, row.path("properties").size(), "行恒 8 键");

		// 200 oneOf 含成功信封、@Activated 失败信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysRolesManagementUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysRolesManagementUpdateActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态 + 403 标准信封 + 500
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}