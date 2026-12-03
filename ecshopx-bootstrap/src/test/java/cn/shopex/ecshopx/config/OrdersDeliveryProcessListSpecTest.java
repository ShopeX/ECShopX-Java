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

/** #936 订单物流日志（GET /delivery/process/list）：live /v3/api-docs/admin 校验 AdminBearer、query order_id 业务必填（request hidden）、无 requestBody、成功 data 恒 2 键（delivery_list 复用行 schema + logs 节点恒 5 键）、200 oneOf 3（422 嵌入 + activated 500）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersDeliveryProcessListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersDeliveryProcessListSpecTest {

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
	void ordersDeliveryProcessListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/delivery/process/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("delivery.process.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-发货单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 1 个 query 参数 order_id（业务必填）；request hidden；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 query order_id 一个参数");
		assertEquals("order_id", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "order_id 业务必填");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 2 键
		JsonNode data = schemas.path("OrdersDeliveryProcessListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersDeliveryProcessListData"), "data 引用结果对象");
		JsonNode dataDoc = schemas.path("OrdersDeliveryProcessListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		JsonNode deliveryList = dataDoc.path("properties").path("delivery_list");
		assertEquals("array", deliveryList.path("type").asText());
		assertTrue(deliveryList.path("items").path("$ref").asText().contains("OrdersDeliveryListsRow"), "delivery_list 复用发货单行");
		JsonNode logs = dataDoc.path("properties").path("logs");
		assertEquals("array", logs.path("type").asText());
		assertTrue(logs.path("items").path("$ref").asText().contains("OrdersDeliveryProcessLogNode"), "logs 引用时间线节点");

		// 时间线节点恒 5 键
		JsonNode node = schemas.path("OrdersDeliveryProcessLogNode");
		assertEquals(5, node.path("properties").size(), "节点恒 5 键");
		assertEquals("integer", node.path("properties").path("time").path("type").asText());
		assertEquals("string", node.path("properties").path("msg").path("type").asText());
		assertEquals("integer", node.path("properties").path("level").path("type").asText());
		assertEquals("string", node.path("properties").path("delivery_remark").path("type").asText());
		assertEquals("array", node.path("properties").path("pics").path("type").asText());

		// 200 oneOf 3：成功 + Dingo 业务失败（422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersDeliveryProcessListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersDeliveryProcessListActivatedFailEnvelope"));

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}