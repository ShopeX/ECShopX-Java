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

/** #438 获取角色详情：live /v3/api-docs/admin 校验 AdminBearer、path role_id、data 单行 9 键（无 permission_tree）/[] 退化。 */
@SpringBootTest(
		classes = RolesManagementInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class RolesManagementInfoSpecTest {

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
	void rolesManagementInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/roles/management/{role_id}");
		JsonNode op = path.path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("companys.roles.management.info", op.path("operationId").asText());
		assertFalse(path.path("delete").isMissingNode(), "同路径 DELETE operation 不受影响");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 1 个必填 path 参数 role_id，无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 role_id 一个 path 参数");
		assertEquals("role_id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "path 参数必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 信封 data：oneOf 含单行 schema；行恒 9 键且无 permission_tree
		JsonNode envelope = root.path("components").path("schemas").path("CompanysRolesManagementInfoSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString().contains("CompanysRolesManagementInfoRow"));
		JsonNode row = root.path("components").path("schemas").path("CompanysRolesManagementInfoRow");
		assertEquals(9, row.path("properties").size(), "行恒 9 键");
		assertFalse(row.path("properties").has("permission_tree"), "详情行无 permission_tree");
		assertTrue(row.path("properties").has("role_name_lang") && row.path("properties").has("permission"));

		// 200 oneOf 含成功信封、@Activated 失败信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysRolesManagementInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysRolesManagementInfoActivatedFailEnvelope"));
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