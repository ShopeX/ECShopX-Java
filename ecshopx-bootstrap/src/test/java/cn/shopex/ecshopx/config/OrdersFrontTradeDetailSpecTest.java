package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.PaymentController;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappPaymentTradeDetailService;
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
 * ECX-11429 支付单详情（GET /api/v1/h5app/wxapp/trade/detail）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken（类级 @FrontAuth）、trade_id 必填唯一参数、无 requestBody、
 * data allOf 复用后台 OrdersListTradeRow 50 键 + 4 键类型差量；查无 [] 信封、
 * 200 oneOf×3（成功/空数组/嵌入 400）、401/403/500。
 */
@SpringBootTest(
		classes = OrdersFrontTradeDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontTradeDetailSpecTest {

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
		PaymentController ordersFrontV1Payment() {
			return new PaymentController(Mockito.mock(WxappPaymentTradeDetailService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontTradeDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/trade/detail").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.trade.detail", op.path("operationId").asText());
		assertEquals("支付单详情", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-支付单"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 trade_id");
		assertEquals("trade_id", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean());
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(50, schemas.path("OrdersListTradeRow").path("properties").size(), "基底 50 键（复用后台）");
		JsonNode dataNode = schemas.path("OrdersFrontTradeDetailSuccessEnvelope").path("properties").path("data");
		assertTrue(dataNode.toString().contains("OrdersListTradeRow"), "data allOf 引用基底");
		JsonNode diff = schemas.path("OrdersFrontTradeDetailData").path("properties");
		assertEquals(4, diff.size(), "类型差量 4 键");
		assertEquals("integer", diff.path("time_start").path("type").asText(), "time_start Long");
		assertEquals("array", schemas.path("OrdersFrontTradeDetailEmptyArray").path("type").asText(), "空数组形态");
		assertEquals(2, schemas.path("OrdersFrontTradeDetailParam400Data").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontTradeDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontTradeDetailEmptyEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontTradeDetailParam400Envelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("success-empty"), "查无 [] 形态");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败信封");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}