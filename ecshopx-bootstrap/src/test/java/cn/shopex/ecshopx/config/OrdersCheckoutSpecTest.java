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

/** #918 购物车结算（POST /api/v1/checkout）：live /v3/api-docs/admin 校验 AdminBearer、request/body hidden（无可见参数）、操作级 requestBody OrdersCheckoutBody 17 键、data OrdersCheckoutData 99 键（items 行 61 / point_rule 14 / 嵌套 3+3+3+7）、200 oneOf 3（422 嵌入 + activated 500）、401 oneOf 2（unauthorized=true 包装 401001）、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCheckoutSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCheckoutSpecTest {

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
	void ordersCheckoutOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/checkout").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("order.checkout", op.path("operationId").asText());
		assertEquals("购物车结算", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("管理端-代客订单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body 均 hidden → 无可见参数；body 走操作级 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "request/body hidden，无可见参数");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode(), "操作级 requestBody 应存在");
		JsonNode bodyContent = reqBody.path("content").path("application/json");
		assertTrue(
				bodyContent.path("schema").path("$ref").asText().contains("OrdersCheckoutBody"),
				"requestBody 引用 OrdersCheckoutBody");

		JsonNode schemas = root.path("components").path("schemas");
		// 请求体 17 键（items 不在请求中——购物车重建）
		JsonNode body = schemas.path("OrdersCheckoutBody");
		assertEquals(17, body.path("properties").size(), "请求体 17 个生效键");
		assertTrue(body.path("properties").path("markdown").path("$ref").asText()
				.contains("OrdersCheckoutMarkdown"), "markdown 引用改价 schema");
		assertFalse(body.path("properties").has("items"), "items 不从请求读取");
		assertEquals(4, schemas.path("OrdersCheckoutMarkdown").path("properties").size());
		assertEquals(3, schemas.path("OrdersCheckoutMarkdownItem").path("properties").size());

		// 成功信封 data → OrdersCheckoutData 99 键
		JsonNode data = schemas.path("OrdersCheckoutSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCheckoutData"), "data 引用订单预览");
		JsonNode od = schemas.path("OrdersCheckoutData");
		assertEquals(99, od.path("properties").size(), "od 99 键（固定 + 条件）");
		assertTrue(od.path("properties").path("items").path("items").path("$ref").asText()
				.contains("OrdersCheckoutItemRow"), "items 行引用");
		assertEquals(61, schemas.path("OrdersCheckoutItemRow").path("properties").size(), "行 61 键");
		assertTrue(od.path("properties").path("point_rule").path("$ref").asText()
				.contains("OrdersCheckoutPointRule"), "point_rule 引用");
		assertEquals(14, schemas.path("OrdersCheckoutPointRule").path("properties").size());
		assertEquals(3, schemas.path("OrdersCheckoutSalespersonInfo").path("properties").size());
		assertEquals(3, schemas.path("OrdersCheckoutDeductPointRule").path("properties").size());
		assertEquals(3, schemas.path("OrdersCheckoutPointUpvaluation").path("properties").size());
		assertEquals(7, schemas.path("OrdersCheckoutCouponInfo").path("properties").size());
		// 移除键不得出现
		assertFalse(od.path("properties").has("order_type_slug"), "order_type_slug 已移除");
		assertFalse(od.path("properties").has("promotion"), "promotion 已移除");
		assertFalse(od.path("properties").has("items_promotion"), "items_promotion 已移除");
		assertFalse(od.path("properties").has("max_point_ziti"), "max_point_ziti 已移除");

		// 200 oneOf 3：成功 + Dingo 业务失败（422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersCheckoutSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCheckoutActivatedFailEnvelope"));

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}