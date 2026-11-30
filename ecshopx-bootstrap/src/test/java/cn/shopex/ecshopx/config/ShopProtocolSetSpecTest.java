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

/** #456 更新协议信息：live /v3/api-docs/admin 校验 AdminBearer、requestBody data 必填数组 + 行 type 必填、data 恒 status、422/失败信封。 */
@SpringBootTest(
		classes = ShopProtocolSetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ShopProtocolSetSpecTest {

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
	void shopProtocolSetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/shops/protocol");
		JsonNode op = path.path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("shops.protocol.put", op.path("operationId").asText());
		assertEquals("shops.protocol.get", path.path("get").path("operationId").asText(),
				"同路径 GET operation 不受影响");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody Map hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：2 键，data 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "requestBody required 应为 false 或缺省");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysShopProtocolSetBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysShopProtocolSetBody");
		assertEquals(2, body.path("properties").size(), "请求体恒 2 键");
		assertTrue(body.path("properties").has("country_code") && body.path("properties").has("data"));
		assertTrue(body.path("required").toString().contains("data"), "data 应必填");

		// data：数组，元素引用协议行组件
		JsonNode dataProp = body.path("properties").path("data");
		assertEquals("array", dataProp.path("type").asText(), "data 应为数组");
		assertTrue(dataProp.path("items").toString().contains("CompanysShopProtocolSetRow"),
				"data 元素应引用协议行组件");

		// 协议行组件：7 键，type 必填
		JsonNode row = schemas.path("CompanysShopProtocolSetRow");
		assertEquals(7, row.path("properties").size(), "协议行组件恒 7 键");
		assertTrue(row.path("properties").has("type") && row.path("properties").has("title")
				&& row.path("properties").has("content") && row.path("properties").has("update_date")
				&& row.path("properties").has("take_effect_date") && row.path("properties").has("new_rights")
				&& row.path("properties").has("save_type"));
		assertTrue(row.path("required").toString().contains("type"), "行内 type 应必填");

		// 成功 data：恒 1 键 status
		JsonNode envelope = schemas.path("CompanysShopProtocolSetSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString().contains("CompanysShopProtocolSetData"));
		JsonNode dataProps = schemas.path("CompanysShopProtocolSetData").path("properties");
		assertEquals(1, dataProps.size(), "data 恒 1 键");
		assertTrue(dataProps.has("status"));

		// 200 oneOf：成功 + @Activated 失败 + 业务 422 信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysShopProtocolSetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysShopProtocolSetActivatedFailEnvelope"));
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
