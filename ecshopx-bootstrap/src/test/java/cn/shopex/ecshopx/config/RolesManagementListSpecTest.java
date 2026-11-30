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

/** #435 获取角色列表：live /v3/api-docs/admin 校验 AdminBearer、6 个 query、data 2 键行 10 键、permission_tree 复用权限节点。 */
@SpringBootTest(
		classes = RolesManagementListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class RolesManagementListSpecTest {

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
	void rolesManagementListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/roles/management").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.roles.management.list", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET：6 个可选 query，无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(6, params.size(), "应有 6 个 query 参数");
		java.util.Set<String> names = new java.util.HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), "query 参数均可选");
			names.add(p.path("name").asText());
		}
		assertTrue(names.containsAll(java.util.List.of(
				"page", "pageSize", "role_id", "role_name", "role_source", "is_decode_permission")),
				"6 个 query 参数均须声明");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 成功 data：恒 2 键；行 10 键（9 固定 + permission_tree）
		JsonNode data = root.path("components").path("schemas").path("CompanysRolesManagementListData");
		assertEquals(2, data.path("properties").size(), "data 恒 2 键");
		assertTrue(data.path("properties").path("list").path("items").toString()
				.contains("CompanysRolesManagementListRow"));
		JsonNode row = root.path("components").path("schemas").path("CompanysRolesManagementListRow");
		assertEquals(10, row.path("properties").size(), "行 9 固定键 + 条件 permission_tree");
		assertTrue(row.path("properties").has("role_name_lang") && row.path("properties").has("permission")
				&& row.path("properties").has("permission_tree"));
		assertTrue(row.path("properties").path("permission_tree").path("items").toString()
				.contains("CompanysPermissionMenuNode"), "permission_tree 节点复用权限菜单树 schema");

		// 200 oneOf 含成功信封、@Activated 失败信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysRolesManagementListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysRolesManagementListActivatedFailEnvelope"));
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