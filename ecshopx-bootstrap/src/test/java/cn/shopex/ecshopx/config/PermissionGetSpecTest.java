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

/** #423 获取权限详情：live /v3/api-docs/admin 校验 AdminBearer 默认鉴权、2 个可选 query、节点 21 键自引用 ref、401/403 形态。 */
@SpringBootTest(
		classes = PermissionGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PermissionGetSpecTest {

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
	void permissionGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/permission").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.permission.get", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer（不做空覆盖）
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET：2 个可选 query（version / country_code），无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "应有 version 与 country_code 两个 query 参数");
		boolean hasVersion = false;
		boolean hasCountryCode = false;
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), "query 参数均可选");
			if ("version".equals(p.path("name").asText())) hasVersion = true;
			if ("country_code".equals(p.path("name").asText())) hasCountryCode = true;
		}
		assertTrue(hasVersion && hasCountryCode, "version 与 country_code 均须声明");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 节点 schema：21 键；children 自引用以 ref 表达（非 Java 自引用）
		JsonNode node = root.path("components").path("schemas").path("CompanysPermissionMenuNode");
		JsonNode nodeProps = node.path("properties");
		assertEquals(21, nodeProps.size(), "节点恒 21 键（含条件键）");
		assertTrue(nodeProps.has("shopmenu_id") && nodeProps.has("name_lang") && nodeProps.has("level")
				&& nodeProps.has("children") && nodeProps.has("isChildrenMenu")
				&& nodeProps.has("menu_type") && nodeProps.has("is_super"));
		assertTrue(nodeProps.path("children").path("items").toString().contains("CompanysPermissionMenuNode"),
				"children items 应 ref 自身 schema");
		assertEquals("object", nodeProps.path("name_lang").path("type").asText());
		assertEquals("string", nodeProps.path("name_lang").path("additionalProperties").path("type").asText());
		assertEquals("array", nodeProps.path("menu_type").path("type").asText());

		// 信封 data：数组，items ref 节点
		JsonNode envelope = root.path("components").path("schemas").path("CompanysPermissionGetSuccessEnvelope");
		JsonNode data = envelope.path("properties").path("data");
		assertEquals("array", data.path("type").asText());
		assertTrue(data.path("items").toString().contains("CompanysPermissionMenuNode"));

		// 200 oneOf 含成功信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysPermissionGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态（Dingo 无 code / 包装 401001）+ 403 标准信封 + 500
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