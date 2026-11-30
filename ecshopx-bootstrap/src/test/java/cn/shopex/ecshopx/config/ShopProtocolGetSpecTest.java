package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.api.admin.v1.ProtocolController;
import cn.shopex.ecshopx.companys.service.protocol.ShopProtocolSetService;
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

/** #455 获取协议信息：live /v3/api-docs/admin 校验 AdminBearer、type/country_code 可选 query、data 8 可能键、draft 恒有双形态、失败信封。 */
@SpringBootTest(
		classes = ShopProtocolGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ShopProtocolGetSpecTest {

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
		ProtocolController protocolController() {
			return new ProtocolController(Mockito.mock(ShopProtocolSetService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void shopProtocolGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/shops/protocol");
		JsonNode op = path.path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("shops.protocol.get", op.path("operationId").asText());
		assertFalse(path.path("put").isMissingNode(), "同路径 PUT operation 不受影响");
		assertTrue(op.path("tags").toString().contains("管理端-店铺协议"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 两个可选 query 参数：type / country_code；HttpServletRequest hidden
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "应仅 type 与 country_code 两个参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 应可选");
		}
		assertTrue(params.toString().contains("\"type\"") && params.toString().contains("\"country_code\""));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// data：8 个写侧证实的可能键，各引用协议行组件
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("CompanysShopProtocolGetSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString().contains("CompanysShopProtocolGetData"));
		JsonNode props = schemas.path("CompanysShopProtocolGetData").path("properties");
		assertEquals(8, props.size(), "data 应列 8 个可能键");
		String[] keys = {
			"member_register", "privacy", "member_logout", "member_logout_config",
			"member_register_draft", "privacy_draft", "member_logout_draft", "member_logout_config_draft"
		};
		for (String key : keys) {
			assertTrue(props.has(key), "data 应含 " + key);
			assertTrue(props.path(key).toString().contains("CompanysShopProtocolRow"),
					key + " 应引用协议行组件");
		}
		JsonNode dataSchema = schemas.path("CompanysShopProtocolGetData");
		assertTrue(dataSchema.path("required").isMissingNode() || dataSchema.path("required").isEmpty(),
				"8 键均非恒有");

		// 协议行组件：9 键；draft 恒有，oneOf 草稿对象/空数组
		JsonNode row = schemas.path("CompanysShopProtocolRow").path("properties");
		assertEquals(9, row.size(), "协议行组件恒 9 键");
		assertTrue(row.has("type") && row.has("title") && row.has("content") && row.has("update_date")
				&& row.has("take_effect_date") && row.has("update_time") && row.has("digest")
				&& row.has("new_rights") && row.has("draft"));
		JsonNode draftOneOf = row.path("draft").path("oneOf");
		assertTrue(draftOneOf.toString().contains("CompanysShopProtocolDraft"), "draft oneOf 应含草稿对象");
		assertTrue(draftOneOf.toString().contains("CompanysShopProtocolEmptyArray"), "draft oneOf 应含空数组");
		assertEquals("array", schemas.path("CompanysShopProtocolEmptyArray").path("type").asText());
		assertEquals(6, schemas.path("CompanysShopProtocolDraft").path("properties").size(), "草稿行恒 6 键");

		// 200 oneOf：成功 + @Activated 失败（读路径无 422 业务失败）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("CompanysShopProtocolGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysShopProtocolGetActivatedFailEnvelope"));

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