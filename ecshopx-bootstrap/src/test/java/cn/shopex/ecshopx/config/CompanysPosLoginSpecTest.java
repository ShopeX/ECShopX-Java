package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.auth.PosJwtIssuerPort;
import cn.shopex.ecshopx.companys.api.pos.v1.PosAuthController;
import cn.shopex.ecshopx.companys.service.posauth.PosAuthService;
import cn.shopex.ecshopx.companys.service.posauth.PosMeService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Iterator;
import java.util.LinkedHashSet;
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
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 POS 账号登录（POST /api/v1/pos/auth/login）：live **默认** /v3/api-docs 校验
 * （api.pos 包不属于 admin/front/openapi 分组）、两键请求体双 mediaType、data 8 键、
 * 全部鉴权失败为真实 401 且透传业务文案、空 body 为嵌入 422。
 */
@SpringBootTest(
		classes = CompanysPosLoginSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class CompanysPosLoginSpecTest {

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
		PosAuthController companysPosV1PosAuth() {
			return new PosAuthController(
					Mockito.mock(PosAuthService.class),
					Mockito.mock(PosJwtIssuerPort.class),
					Mockito.mock(PosMeService.class),
					Mockito.mock(MessageSource.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void companysPosLoginOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/pos/auth/login").path("post");
		assertFalse(op.isMissingNode(), "POS 登录 POST operation 应存在于默认规格");
		assertEquals("pos.auth.login", op.path("operationId").asText());
		assertEquals("POS账号登录", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("POS-账号鉴权"));
		assertTrue(op.path("security").isMissingNode() || op.path("security").size() == 0,
				"公开端点：默认规格不追加分组鉴权");

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "@FlexibleBody 默认 required=true");
		assertEquals(
				Set.of("application/json", "application/x-www-form-urlencoded"),
				fieldNames(rb.path("content")));

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("employee_no", "password"),
				fieldNames(schemas.path("CompanysPosLoginBody").path("properties")));
		assertTrue(schemas.path("CompanysPosLoginBody").path("properties")
				.path("password").path("description").asText().contains("不 trim"));

		JsonNode data = schemas.path("CompanysPosLoginData").path("properties");
		assertEquals(8, data.size(), "token/id/employee_no/name/role/company_id/distributor_id/status");
		assertFalse(data.has("mobile") && data.has("email"));
		assertEquals(3, data.path("role").path("enum").size());
		assertTrue(data.path("status").path("description").asText().contains("恒 enabled"));
		assertEquals(
				7,
				schemas.path("CompanysPosUnauthorized401Data").path("properties")
						.path("message").path("enum").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(2, ok.path("examples").size());
		JsonNode unauthorized = op.path("responses").path("401");
		assertFalse(unauthorized.isMissingNode(), "鉴权失败为真实 401");
		assertEquals(3, unauthorized.path("content").path("application/json").path("examples").size());
		assertTrue(op.path("responses").path("422").isMissingNode(), "空 body 为嵌入 422");
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("不属于 admin/front/openapi 任一分组"));
		assertTrue(op.path("description").asText().contains("is_valid ∈ {true,false,1,0} 均可登录"));
		assertTrue(op.path("description").asText().contains("query 参数同样参与"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// POS 端点不应出现在 front / admin 分组
		for (String group : new String[] {"front", "admin"}) {
			String grouped =
					mockMvc
							.perform(get("/v3/api-docs/" + group))
							.andExpect(status().isOk())
							.andReturn()
							.getResponse()
							.getContentAsString();
			JsonNode g = new ObjectMapper().readTree(grouped);
			assertTrue(
					g.path("paths").path("/api/v1/pos/auth/login").isMissingNode(),
					"api.pos 不属于 " + group + " 分组");
		}

		// 同控制器的 POS 登出（2071）：header 鉴权、data.status 布尔、401 双信封
		JsonNode loOp = root.path("paths").path("/api/v1/pos/auth/logout").path("post");
		assertFalse(loOp.isMissingNode(), "POS 登出 POST operation 应存在");
		assertEquals("pos.auth.logout", loOp.path("operationId").asText());
		assertEquals("POS账号登出", loOp.path("summary").asText());
		assertTrue(loOp.path("requestBody").isMissingNode(), "登出无请求体");
		assertEquals(1, loOp.path("parameters").size());
		JsonNode authParam = loOp.path("parameters").get(0);
		assertEquals("Authorization", authParam.path("name").asText());
		assertEquals("header", authParam.path("in").asText());
		assertTrue(authParam.path("required").asBoolean());

		JsonNode loData = schemas.path("CompanysPosLogoutData").path("properties");
		assertEquals(Set.of("status"), fieldNames(loData));
		assertEquals("boolean", loData.path("status").path("type").asText());
		assertEquals(
				Set.of("message", "status_code"),
				fieldNames(schemas.path("CompanysPosFilter401Data").path("properties")),
				"过滤器 401 无 code 字段");

		JsonNode loOk = loOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(loOk.path("schema").path("$ref").asText().endsWith("CompanysPosLogoutSuccessEnvelope"));
		JsonNode lo401 = loOp.path("responses").path("401").path("content").path("application/json");
		assertEquals(2, lo401.path("schema").path("oneOf").size(), "过滤器信封 与 处理器信封");
		assertEquals(2, lo401.path("examples").size());
		assertFalse(loOp.path("responses").path("500").isMissingNode());
		assertTrue(loOp.path("description").asText().contains("加入 POS JWT 黑名单"));
		assertTrue(loOp.path("description").asText().contains("会话仍有效"));
		assertFalse(loOp.toString().contains("additionalProp"));

		// 同控制器的 POS 角色权限（2072）：data 14 键，permissions 8 布尔 + doc_policy 2 键
		JsonNode meOp = root.path("paths").path("/api/v1/pos/auth/me").path("get");
		assertFalse(meOp.isMissingNode(), "POS 角色权限 GET operation 应存在");
		assertEquals("pos.auth.me", meOp.path("operationId").asText());
		assertEquals("POS账号角色及权限", meOp.path("summary").asText());
		assertTrue(meOp.path("requestBody").isMissingNode());
		assertEquals(1, meOp.path("parameters").size());
		assertEquals("header", meOp.path("parameters").get(0).path("in").asText());
		assertEquals("Authorization", meOp.path("parameters").get(0).path("name").asText());

		JsonNode meData = schemas.path("CompanysPosMeData").path("properties");
		assertEquals(14, meData.size());
		assertTrue(meData.has("mobile") && meData.has("email"), "me 返回 mobile/email");
		assertTrue(meData.path("shop_code").path("description").asText().contains("空串"));
		assertEquals(3, meData.path("role").path("enum").size());
		JsonNode perms = schemas.path("CompanysPosMePermissions").path("properties");
		assertEquals(8, perms.size());
		assertEquals("boolean", perms.path("cashier").path("type").asText());
		assertTrue(perms.path("store_setting").path("description").asText().contains("仅 store_manager"));
		JsonNode policy = schemas.path("CompanysPosMeDocPolicy").path("properties");
		assertEquals(Set.of("view", "operate"), fieldNames(policy));
		assertEquals(2, policy.path("operate").path("enum").size());

		JsonNode meOk = meOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(meOk.path("schema").path("$ref").asText().endsWith("CompanysPosMeSuccessEnvelope"));
		assertEquals(2, meOk.path("examples").size());
		assertEquals(
				2,
				meOp.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf").size());
		assertFalse(meOp.path("responses").path("500").isMissingNode());
		assertTrue(meOp.path("description").asText().contains("permissions 恒 8 个布尔键"));
		assertFalse(meOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}