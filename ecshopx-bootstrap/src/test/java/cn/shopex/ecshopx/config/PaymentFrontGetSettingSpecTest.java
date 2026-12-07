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
 * ECX-11429 支付配置（GET /api/v1/h5app/wxapp/trade/payment/get_setting）：live /v3/api-docs/front 校验
 * 公开面 security=[]（类级 @FrontNoAuth）、6 参数（pay_type 必填枚举 offline_pay）、无 requestBody、
 * data 双形态（5 键复用 PaymentSettingOfflineData / []）、200 oneOf×3、401（401001/401002）/500、无 403。
 */
@SpringBootTest(
		classes = PaymentFrontGetSettingSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PaymentFrontGetSettingSpecTest {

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
	void paymentFrontGetSettingOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/trade/payment/get_setting").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.trade.payment.get_setting", op.path("operationId").asText());
		assertEquals("支付配置", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-支付方式"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		JsonNode params = op.path("parameters");
		assertEquals(6, params.size(), "pay_type/country_code + 匿名链 4");
		boolean payTypeRequired = false;
		for (JsonNode p : params) {
			if ("pay_type".equals(p.path("name").asText())) {
				payTypeRequired = p.path("required").asBoolean();
				assertTrue(p.path("schema").path("enum").toString().contains("offline_pay"));
			}
		}
		assertTrue(payTypeRequired, "pay_type 必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(5, schemas.path("PaymentSettingOfflineData").path("properties").size(), "配置 5 键（复用后台）");
		assertTrue(schemas.path("PaymentFrontGetSettingSuccessEnvelope").path("properties").path("data")
				.path("$ref").asText().contains("PaymentSettingOfflineData"));
		assertEquals("array", schemas.path("PaymentFrontGetSettingEmptyArray").path("type").asText(), "空数组形态");
		assertEquals(2, schemas.path("PaymentFrontGetSettingParam400Data").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PaymentFrontGetSettingSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PaymentFrontGetSettingEmptyEnvelope"));
		assertTrue(oneOf200.toString().contains("PaymentFrontGetSettingParam400Envelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("success-empty"), "未配置 [] 形态");

		JsonNode r401 = op.path("responses").path("401");
		assertTrue(r401.path("content").path("application/json").path("schema").toString()
				.contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(r401.path("content").path("application/json").path("examples").has("disabled"), "禁用 JWT 401002");
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 无真实 403");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败信封");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}