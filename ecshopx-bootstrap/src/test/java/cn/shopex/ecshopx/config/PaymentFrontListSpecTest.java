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
 * ECX-11429 支付列表（GET /api/v1/h5app/wxapp/trade/payment/list）：live /v3/api-docs/front 校验
 * 公开面 security=[]、8 可选参数、无 requestBody、
 * data=支付方式行数组（2 固定键 + 条件 pay_channel）、200 单成功信封、401（401001/401002）/500、无 403/422。
 */
@SpringBootTest(
		classes = PaymentFrontListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PaymentFrontListSpecTest {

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
	void paymentFrontListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/trade/payment/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.trade.payment.list", op.path("operationId").asText());
		assertEquals("支付列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-支付方式"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		JsonNode params = op.path("parameters");
		assertEquals(8, params.size(), "platform/order_type/country_code/distributor_id + 匿名链 4");
		for (JsonNode p : params) {
			assertFalse(p.path("required").asBoolean(), "均可选");
		}
		assertTrue(params.toString().contains("distributor_id"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(3, schemas.path("PaymentFrontListRow").path("properties").size(), "行 2 固定 + 条件 pay_channel");
		assertEquals("array", schemas.path("PaymentFrontListSuccessEnvelope").path("properties")
				.path("data").path("type").asText(), "data 为行数组");

		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.path("$ref").asText().contains("PaymentFrontListSuccessEnvelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("success-empty"), "空数组形态");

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