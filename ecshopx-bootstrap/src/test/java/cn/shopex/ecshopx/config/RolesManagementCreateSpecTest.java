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

/** #436 创建企业员工角色：live /v3/api-docs/admin 校验 AdminBearer、requestBody 3 键（2 必填）、query role_source、data 恒 8 键。 */
@SpringBootTest(
		classes = RolesManagementCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class RolesManagementCreateSpecTest {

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
	void rolesManagementCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/roles/management");
		JsonNode op = path.path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("companys.roles.management.create", op.path("operationId").asText());
		assertFalse(path.path("get").isMissingNode(), "同路径 GET 列表 operation 不受影响");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 参数：仅 query role_source（DTO hidden）
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 role_source 一个 query 参数");
		assertEquals("role_source", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());

		// 操作级 requestBody：3 键，role_name/permission 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "requestBody required=true");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysRolesManagementCreateBody"));
		JsonNode body = root.path("components").path("schemas").path("CompanysRolesManagementCreateBody");
		assertEquals(3, body.path("properties").size(), "请求体恒 3 键");
		assertTrue(body.path("properties").has("role_name") && body.path("properties").has("role_source")
				&& body.path("properties").has("permission"));
		JsonNode required = body.path("required");
		assertEquals(2, required.size(), "role_name/permission 必填");
		java.util.Set<String> reqNames = new java.util.HashSet<>();
		for (JsonNode r : required) reqNames.add(r.asText());
		assertTrue(reqNames.contains("role_name") && reqNames.contains("permission"));

		// 成功 data：恒 8 键
		JsonNode data = root.path("components").path("schemas").path("CompanysRolesManagementCreateData");
		assertEquals(8, data.path("properties").size(), "data 恒 8 键");
		assertTrue(data.path("properties").has("role_id") && data.path("properties").has("permission")
				&& data.path("properties").has("created") && data.path("properties").has("updated"));

		// 200 oneOf 含成功信封、@Activated 失败信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysRolesManagementCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysRolesManagementCreateActivatedFailEnvelope"));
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