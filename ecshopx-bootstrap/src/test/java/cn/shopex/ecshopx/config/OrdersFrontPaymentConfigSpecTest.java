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
 * ECX-11429 获取支付参数（GET /api/v1/h5app/wxapp/payment/config）：live /v3/api-docs/front 校验
 * 方法级 FrontAuth 覆盖类级 FrontNoAuth（分组默认 FrontToken）、14 query 参数（pay_type 必填枚举）、无 requestBody、
 * data allOf 复用 OrdersPaymentData、200 oneOf×3（成功/嵌入 400/嵌入 422）、401/403/500。
 */
@SpringBootTest(
		classes = OrdersFrontPaymentConfigSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontPaymentConfigSpecTest {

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
	void ordersFrontPaymentConfigOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/payment/config").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.payment.config", op.path("operationId").asText());
		assertEquals("获取支付参数", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-支付"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "方法级 FrontAuth → 分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		JsonNode params = op.path("parameters");
		assertEquals(14, params.size(), "14 query 参数");
		boolean payTypeRequired = false;
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			if ("pay_type".equals(p.path("name").asText())) {
				payTypeRequired = p.path("required").asBoolean();
				assertTrue(p.path("schema").path("enum").toString().contains("hfpay"));
			}
		}
		assertTrue(payTypeRequired, "pay_type 必填");
		assertTrue(params.toString().contains("poiid"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(31, schemas.path("OrdersPaymentData").path("properties").size(), "通道并集 31 键（复用后台）");
		assertTrue(schemas.path("OrdersFrontPaymentConfigSuccessEnvelope").path("properties").path("data")
				.toString().contains("OrdersPaymentData"));
		assertEquals(2, schemas.path("OrdersFrontPaymentConfigParam400Data").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontPaymentConfigBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentConfigSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentConfigParam400Envelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontPaymentConfigBizFailEnvelope"));

		JsonNode examples200 =
				op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples200.has("success-deposit"), "deposit 本地完结形态");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}