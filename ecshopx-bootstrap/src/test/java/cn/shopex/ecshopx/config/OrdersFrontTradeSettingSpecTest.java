package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.TradeSettingController;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeSettingGetSettingService;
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
 * ECX-11429 交易配置（GET /api/v1/h5app/wxapp/trade/setting）：live /v3/api-docs/front 校验
 * 公开面 security=[]（类级 @FrontNoAuth）、匿名链 4 可选参数、无 requestBody、
 * data 双形态（is_open+is_recharge_status / 仅 is_recharge_status）、
 * 200 oneOf×2、401（401001/401002）/500、无 403/422。
 */
@SpringBootTest(
		classes = OrdersFrontTradeSettingSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontTradeSettingSpecTest {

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
		TradeSettingController ordersFrontV1TradeSetting() {
			return new TradeSettingController(Mockito.mock(WxappTradeSettingGetSettingService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontTradeSettingOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/trade/setting").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.trade.setting", op.path("operationId").asText());
		assertEquals("交易配置", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-交易配置"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		JsonNode params = op.path("parameters");
		assertEquals(4, params.size(), "匿名链 4 可选");
		for (JsonNode p : params) {
			assertFalse(p.path("required").asBoolean());
		}
		assertTrue(params.toString().contains("authorizer-appid"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(2, schemas.path("OrdersFrontTradeSettingData").path("properties").size(), "配置 2 固定键");
		assertEquals(1, schemas.path("OrdersFrontTradeSettingRechargeOnlyData").path("properties").size(), "缺失形态 1 键");

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontTradeSettingSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontTradeSettingRechargeOnlyEnvelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("success-recharge-only"), "缺失形态");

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