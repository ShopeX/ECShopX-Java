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
 * ECX-11429 预存款支付（POST /api/v1/h5app/wxapp/payment_deposit）：live /v3/api-docs/front 校验
 * 方法级 @FrontAuth 覆盖类级 FrontNoAuth（分组默认 FrontToken）、占位端点无参数/无 requestBody、
 * 200 空 body（无 content schema）、401/403（拦截器）。
 */
@SpringBootTest(
		classes = OrdersFrontPaymentDepositSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontPaymentDepositSpecTest {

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
	void ordersFrontPaymentDepositOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/payment_deposit").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.payment_deposit", op.path("operationId").asText());
		assertEquals("预存款支付", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-支付"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "方法级 FrontAuth → 分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode(), "无 requestBody");

		JsonNode r200 = op.path("responses").path("200");
		assertFalse(r200.isMissingNode());
		assertTrue(r200.path("content").isMissingNode() || r200.path("content").isEmpty(), "200 空 body 无 content");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}