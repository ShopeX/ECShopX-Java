package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.espier.api.admin.v1.AddressController;
import cn.shopex.ecshopx.espier.service.address.EspierAddressTreeApplicationService;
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

/** #643 获取地址（GET，无入参）：live /v3/api-docs/admin 校验 AdminBearer、无参数无 requestBody、成功 data 地址树数组（节点 6 键、children 递归 $ref）、200 oneOf 2（成功 + @Activated 失败）、401 单 Dingo 形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierAddressSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierAddressSpecTest {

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
		AddressController addressController() {
			return new AddressController(Mockito.mock(EspierAddressTreeApplicationService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void espierAddressOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/address").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("espier.address.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-地址"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无入参；GET 无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		assertEquals(0, op.path("parameters").size(), "无入参");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 为地址树数组
		JsonNode data = schemas.path("EspierAddressSuccessEnvelope").path("properties").path("data");
		assertEquals("array", data.path("type").asText(), "data 为数组");
		assertTrue(data.path("items").path("$ref").asText().contains("EspierAddressNode"), "data 元素引用地址节点");

		// 节点 6 键，children 递归 $ref
		JsonNode node = schemas.path("EspierAddressNode");
		assertEquals(6, node.path("properties").size(), "地址节点恒 6 键");
		assertTrue(node.path("properties").has("id") && node.path("properties").has("value")
				&& node.path("properties").has("label") && node.path("properties").has("parent_id")
				&& node.path("properties").has("path") && node.path("properties").has("children"));
		JsonNode children = node.path("properties").path("children");
		assertEquals("array", children.path("type").asText(), "children 为数组");
		assertTrue(children.path("items").path("$ref").asText().contains("EspierAddressNode"), "children 递归引用地址节点");

		// 200 oneOf 2：成功 + @Activated 失败（本方法无业务校验失败）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("EspierAddressSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierAddressActivatedFailEnvelope"));

		// 401 单 Dingo 形态（本方法不抛 UnauthorizedException）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 为 Dingo 信封");
		assertFalse(schema401.toString().contains("CompanysAuthFailWrappedEnvelope"), "无包装 401001 形态");

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422");
	}
}