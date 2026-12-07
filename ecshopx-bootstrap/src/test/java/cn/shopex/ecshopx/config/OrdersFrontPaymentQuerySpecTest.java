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
 * ECX-11429 支付结果查询（POST /api/v1/h5app/wxapp/payment/query）：live /v3/api-docs/front 校验
 * 公开面 security=[]（类级 @FrontNoAuth）、操作级 requestBody 三 mediaType（trade_id 必填 1 键）、
 * data 5 键条件建模（已 SUCCESS 2 键 / 渠道 4-5 键）、200 oneOf×3、401（401001/401002）/500、无 403。
 */
@SpringBootTest(
		classes = OrdersFrontPaymentQuerySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontPaymentQuerySpecTest {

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
	void ordersFrontPaymentQueryOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/payment/query").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.payment.query", op.path("operationId").asText());
		assertEquals("支付结果查询", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-支付"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode requestBody = op.path("requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "trade_id 必填 → requestBody required");
		JsonNode content = requestBody.path("content");
		assertEquals(3, content.size(), "三 mediaType");
		assertTrue(content.path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFrontPaymentQueryBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFrontPaymentQueryBody");
		assertEquals(1, body.path("properties").size(), "body 仅 trade_id");
		assertEquals(1, body.path("required").size());
		assertEquals(5, schemas.path("OrdersFrontPaymentQueryData").path("properties").size(), "查询结果 5 键条件建模");
		assertEquals(2, schemas.path("OrdersFrontPaymentQueryParam400Data").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontPaymentQueryBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentQuerySuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentQueryParam400Envelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentQueryBizFailEnvelope"));

		JsonNode examples200 =
				op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples200.has("success-done"), "已 SUCCESS 2 键形态");
		assertTrue(examples200.has("success-paying"), "USERPAYING 形态");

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