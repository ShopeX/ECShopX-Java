package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.onecode.api.admin.v1.ThingsController;
import cn.shopex.ecshopx.onecode.service.OneCodeShopOperatorContextGate;
import cn.shopex.ecshopx.onecode.service.ThingsAddService;
import cn.shopex.ecshopx.onecode.service.ThingsDeleteService;
import cn.shopex.ecshopx.onecode.service.ThingsDetailService;
import cn.shopex.ecshopx.onecode.service.ThingsListService;
import cn.shopex.ecshopx.onecode.service.ThingsUpdateService;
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

/** #911 获取物品列表（GET /onecode/things）：live /v3/api-docs/admin 校验 AdminBearer、3 query 参数（page/pageSize required〔1～50〕、thing_name 可选精确匹配）、无 requestBody、data 恒 2 键（行恒 10 键，price 整数分）、200 oneOf 3（403/422 嵌入）、真实 401（单 schema 双形态）/403/422（oneOf 2：分页校验 + Activated PLAIN）/500、无真实 400。 */
@SpringBootTest(
		classes = OneCodeThingsListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OneCodeThingsListSpecTest {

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
		ThingsController thingsController() {
			return new ThingsController(
					Mockito.mock(ThingsAddService.class),
					Mockito.mock(ThingsDeleteService.class),
					Mockito.mock(ThingsUpdateService.class),
					Mockito.mock(ThingsListService.class),
					Mockito.mock(ThingsDetailService.class),
					Mockito.mock(OneCodeShopOperatorContextGate.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void oneCodeThingsListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/onecode/things").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("onecode.things.lists", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-一物一码物品"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 3 query 参数：page/pageSize required；thing_name 可选
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "3 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			if ("page".equals(name) || "pageSize".equals(name)) {
				assertTrue(p.path("required").asBoolean(), name + " required=true");
			} else {
				assertEquals("thing_name", name);
				assertFalse(p.path("required").asBoolean(), "thing_name 可选");
			}
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 2 键；行恒 10 键；price 整数（分）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("OneCodeThingsListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OneCodeThingsListData"), "data 引用列表数据");
		JsonNode listData = schemas.path("OneCodeThingsListData");
		assertEquals(2, listData.path("properties").size(), "data 恒 2 键");
		assertEquals("integer", listData.path("properties").path("total_count").path("type").asText());
		JsonNode list = listData.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("OneCodeThingsListRow"), "list 元素引用行");
		JsonNode row = schemas.path("OneCodeThingsListRow");
		assertEquals(10, row.path("properties").size(), "行恒 10 键");
		assertEquals("integer", row.path("properties").path("price").path("type").asText(), "price 为整数（分）");

		// 200 oneOf 3：成功 + Forbidden Dingo（403）+ BadRequest Dingo（422 嵌入）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OneCodeThingsListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OneCodeForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("OneCodeBizFailDingoEnvelope"));

		// 真实 401 单 schema 双形态（unauthorized=false 缺省）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("OneCodeAuthFailEnvelope"), "401 双形态单 schema");

		// 真实 403 拦截器
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("OneCodeAuthForbiddenPlainEnvelope"));

		// 真实 422 oneOf 2：分页校验 PLAIN + Activated PLAIN
		JsonNode oneOf422 =
				op.path("responses").path("422").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf422.size(), "422 oneOf 恒 2 形态");
		assertTrue(oneOf422.toString().contains("OneCodeThingsListValidationPlainEnvelope"));
		assertTrue(oneOf422.toString().contains("OneCodeThingsListActivatedFailEnvelope"));

		// 500；无真实 400
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
	}
}