package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.payment.api.front.v1.PaymentController;
import cn.shopex.ecshopx.common.payment.FrontWithdrawPayTypeListPort;
import cn.shopex.ecshopx.payment.service.AlipayH5SyncReturnService;
import cn.shopex.ecshopx.payment.service.admin.HfpayVersionStatusService;
import cn.shopex.ecshopx.payment.service.admin.PaymentSettingInputResolver;
import cn.shopex.ecshopx.payment.service.front.FrontPaymentSettingReadService;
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
 * ECX-11429 支付宝结果页（GET /api/v1/h5app/wxapp/trade/payment/alipay/result）：live /v3/api-docs/front 校验
 * 公开面 security=[]（类级 @FrontNoAuth）、7 参数（out_trade_no/sign/sign_type 必填）、无 requestBody、
 * data 恒 {status}、200 oneOf×3（成功/嵌入 400/嵌入 422）、401（401001/401002）/500、无 403。
 */
@SpringBootTest(
		classes = PaymentFrontAlipayResultSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PaymentFrontAlipayResultSpecTest {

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
		PaymentController paymentFrontV1Payment() {
			return new PaymentController(
					Mockito.mock(AlipayH5SyncReturnService.class),
					Mockito.mock(FrontPaymentSettingReadService.class),
					Mockito.mock(HfpayVersionStatusService.class),
					Mockito.mock(PaymentSettingInputResolver.class),
					new ObjectMapper(),
					Mockito.mock(FrontWithdrawPayTypeListPort.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void paymentFrontAlipayResultOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/trade/payment/alipay/result").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.trade.payment.alipay.result", op.path("operationId").asText());
		assertEquals("支付宝结果页", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-支付方式"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		JsonNode params = op.path("parameters");
		assertEquals(7, params.size(), "out_trade_no/charset/sign/sign_type + 匿名链 3");
		int requiredCount = 0;
		for (JsonNode p : params) {
			if (p.path("required").asBoolean()) {
				requiredCount++;
			}
		}
		assertEquals(3, requiredCount, "out_trade_no/sign/sign_type 必填");
		assertTrue(params.toString().contains("out_trade_no"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(1, schemas.path("PaymentFrontAlipayResultData").path("properties").size(), "data 恒 status 1 键");
		assertEquals(2, schemas.path("PaymentFrontAlipayResultParam400Data").path("properties").size());
		assertEquals(2, schemas.path("PaymentFrontAlipayResultBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PaymentFrontAlipayResultSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PaymentFrontAlipayResultParam400Envelope"));
		assertTrue(oneOf200.toString().contains("PaymentFrontAlipayResultBizFailEnvelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("success-paying"), "查单原样形态");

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