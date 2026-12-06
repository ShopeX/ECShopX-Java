package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.WxappPaymentController;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappPaymentService;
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

/**
 * ECX-11429 发起支付（POST /api/v1/h5app/wxapp/payment）：live /v3/api-docs/front 校验
 * 公开面 security=[]（类级 @FrontNoAuth）、操作级 requestBody 三 mediaType（12 用户键 1 必填）、
 * data allOf 复用后台 OrdersPaymentData 31 键 + logistics_items 差量；CZ 充值信封（trade_info 2 键 + order_type=recharge）、
 * 200 oneOf×4（成功/充值/嵌入 400/嵌入 422）、401（401001/401002）/500、无 403。
 */
@SpringBootTest(
		classes = OrdersFrontPaymentSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontPaymentSpecTest {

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
		WxappPaymentController ordersFrontV1WxappPayment() {
			return new WxappPaymentController(Mockito.mock(WxappPaymentService.class), new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontPaymentOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/payment").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.payment", op.path("operationId").asText());
		assertEquals("发起支付", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-支付"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode requestBody = op.path("requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "order_id 必填 → requestBody required");
		JsonNode content = requestBody.path("content");
		assertEquals(3, content.size(), "三 mediaType");
		assertTrue(content.path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFrontPaymentBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFrontPaymentBody");
		assertEquals(12, body.path("properties").size(), "body 12 用户键");
		assertEquals(1, body.path("required").size(), "order_id 必填");

		assertEquals(31, schemas.path("OrdersPaymentData").path("properties").size(), "支付通道并集 31 键（复用后台）");
		JsonNode dataNode = schemas.path("OrdersFrontPaymentSuccessEnvelope").path("properties").path("data");
		assertTrue(dataNode.toString().contains("OrdersPaymentData"), "data 引用/合并通道并集组件");
		assertTrue(schemas.path("OrdersFrontPaymentData").path("properties").has("logistics_items"),
				"logistics_items 差量说明组件");

		assertEquals(10, schemas.path("OrdersFrontPaymentRechargeData").path("properties").size(), "充值并集 10 键");
		assertEquals(2, schemas.path("OrdersFrontPaymentRechargeTradeInfo").path("properties").size(), "充值 trade_info 2 键");
		assertEquals(2, schemas.path("OrdersFrontPaymentParam400Data").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontPaymentBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentRechargeEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentParam400Envelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentBizFailEnvelope"));

		JsonNode examples200 =
				op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples200.has("success-recharge"), "CZ 充值形态");
		assertTrue(examples200.has("fail-prescription"), "嵌入 422 形态");

		JsonNode r401 = op.path("responses").path("401");
		assertTrue(r401.path("content").path("application/json").path("schema").toString()
				.contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(r401.path("content").path("application/json").path("examples").has("disabled"), "禁用 JWT 401002");
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 无真实 403");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}