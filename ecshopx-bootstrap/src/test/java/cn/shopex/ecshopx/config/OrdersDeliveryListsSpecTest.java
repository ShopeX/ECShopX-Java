package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.DeliveryController;
import cn.shopex.ecshopx.orders.service.admin.AdminDeliveryListsService;
import cn.shopex.ecshopx.orders.service.admin.AdminDeliveryProcessLogListService;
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

/** #935 发货单列表（GET /delivery/lists）：live /v3/api-docs/admin 校验 AdminBearer、1 个 query 参数 order_id（optional 三态；request hidden）、无 requestBody、成功 data 行数组（行 18 键含条件 supplier_name、delivery_time 字符串）、200 oneOf 2（成功 + @Activated，无业务 422）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersDeliveryListsSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersDeliveryListsSpecTest {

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
		DeliveryController deliveryController() {
			return new DeliveryController(
					Mockito.mock(AdminDeliveryListsService.class),
					Mockito.mock(AdminDeliveryProcessLogListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersDeliveryListsOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/delivery/lists").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("order.delivery.lists", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-发货单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 1 个 query 参数 order_id（optional）；request hidden；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 query order_id 一个参数");
		assertEquals("order_id", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertFalse(params.get(0).path("required").asBoolean(), "order_id optional（三态语义）");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 行数组，行 18 键（17 恒在 + 条件 supplier_name）
		JsonNode data = schemas.path("OrdersDeliveryListsSuccessEnvelope").path("properties").path("data");
		assertEquals("array", data.path("type").asText(), "data 为行数组");
		assertTrue(data.path("items").path("$ref").asText().contains("OrdersDeliveryListsRow"), "元素引用发货单行");
		JsonNode row = schemas.path("OrdersDeliveryListsRow");
		assertEquals(18, row.path("properties").size(), "行 18 键（17 恒在 + supplier_name 条件）");
		for (String k : new String[] {"orders_delivery_id", "company_id", "supplier_id", "order_id", "user_id",
				"delivery_corp", "delivery_corp_name", "delivery_code", "delivery_time", "delivery_corp_source",
				"receiver_mobile", "package_type", "created", "updated", "self_delivery_operator_id",
				"delivery_remark", "delivery_pics", "supplier_name"}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}
		assertEquals("string", row.path("properties").path("delivery_time").path("type").asText(), "delivery_time 格式化字符串");
		assertTrue(row.path("properties").path("supplier_name").path("description").asText().contains("条件键"),
				"supplier_name 条件键已注明");

		// 200 oneOf 2：成功 + @Activated 失败（无业务 422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("OrdersDeliveryListsSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersDeliveryListsActivatedFailEnvelope"));
		assertFalse(oneOf200.toString().contains("CompanysBizFailEnvelope"), "无业务 422 形态");

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422");
	}
}