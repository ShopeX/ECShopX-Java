package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.NormalOrderController;
import cn.shopex.ecshopx.orders.service.normal.shopadmin.NormalOrderAdminCheckoutService;
import cn.shopex.ecshopx.orders.service.normal.shopadmin.NormalOrderAdminCreateUserOrderService;
import cn.shopex.ecshopx.orders.service.normal.shopadmin.NormalOrderAdminPaymentQueryService;
import cn.shopex.ecshopx.orders.service.normal.shopadmin.NormalOrderAdminPaymentService;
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

/** #960 代客下单（POST /order/create）：live /v3/api-docs/admin 校验 AdminBearer、request/body hidden、操作级 requestBody（17 键均可选；items 从操作员购物车重建）、成功 data 恒 27 键延迟建单快照（order_id/company_id 数字、total_fee String、items 复用 OrdersCheckoutItemRow）、200 oneOf 3（422 嵌入 + activated 500）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCreateSpecTest {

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
		NormalOrderController normalOrderController() {
			return new NormalOrderController(
					Mockito.mock(NormalOrderAdminCreateUserOrderService.class),
					Mockito.mock(NormalOrderAdminCheckoutService.class),
					Mockito.mock(NormalOrderAdminPaymentService.class),
					Mockito.mock(NormalOrderAdminPaymentQueryService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/create").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("order.create", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-代客订单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body hidden：无显式参数
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "request/body hidden，无显式参数");

		// 操作级 requestBody（required=false），17 键均可选
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertFalse(rb.path("required").asBoolean(), "requestBody required=false（query/form 通道可省 body）");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersCreateBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersCreateBody");
		assertEquals(17, body.path("properties").size(), "body 恒 17 键");
		assertTrue(body.path("required").isMissingNode() || body.path("required").isEmpty(), "17 键均可选");
		assertTrue(body.path("properties").path("markdown").toString().contains("OrdersCheckoutMarkdown"),
				"markdown 复用结算改价 schema");

		// 成功 data 恒 27 键延迟建单快照
		JsonNode data = schemas.path("OrdersCreateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCreateData"), "data 引用延迟建单快照");
		JsonNode dataDoc = schemas.path("OrdersCreateData");
		assertEquals(27, dataDoc.path("properties").size(), "data 恒 27 键");
		for (String k : new String[] {"order_id", "company_id", "order_status", "pay_status",
				"discount_fee", "discount_info", "items", "item_fee", "market_fee", "auto_cancel_time",
				"mobile", "title", "order_class", "order_type", "total_fee", "pay_type", "receipt_type",
				"point_fee", "point_use", "operator_id", "salesman_id", "distributor_id",
				"wxa_appid", "authorizer_appid", "order_source", "promotion", "source_from"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}
		assertEquals("integer", dataDoc.path("properties").path("order_id").path("type").asText(), "order_id 数字");
		assertEquals("integer", dataDoc.path("properties").path("company_id").path("type").asText(), "company_id 数字");
		assertEquals("string", dataDoc.path("properties").path("total_fee").path("type").asText(), "total_fee String（分）");
		assertEquals("string", dataDoc.path("properties").path("operator_id").path("type").asText(), "operator_id String");
		assertEquals("array", dataDoc.path("properties").path("items").path("type").asText(), "items 数组");
		assertTrue(dataDoc.path("properties").path("items").path("items").path("$ref").asText()
				.contains("OrdersCheckoutItemRow"), "items 行复用结算行视图");

		// 200 oneOf 3：成功 + Dingo 业务失败（422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCreateActivatedFailEnvelope"));

		// 401 双形态（unauthorized=true → 包装 401001）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 真实 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}