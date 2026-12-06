package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.CartController;
import cn.shopex.ecshopx.orders.port.WxappCartAddPort;
import cn.shopex.ecshopx.orders.port.WxappCartListPort;
import cn.shopex.ecshopx.orders.port.WxappCheckPlusItemPort;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappBatchUpdateCartNumService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappDeleteCartDataService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappUpdateCartCheckStatusService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappUpdateCartItemPromotionService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappUpdateCartNumService;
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
 * ECX-11429 批量删购物车（DELETE /api/v1/h5app/wxapp/cartdelbat）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、操作级 requestBody（application/json，cart_id_list/buy_user_id 2 键均可选）、
 * data 恒 {status:true} 1 键、无业务失败信封（无 400/422）、401/403/500。
 */
@SpringBootTest(
		classes = OrdersFrontCartDelBatSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontCartDelBatSpecTest {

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
		CartController ordersFrontV1Cart() {
			return new CartController(
					Mockito.mock(WxappCartAddPort.class),
					Mockito.mock(WxappCartListPort.class),
					Mockito.mock(WxappCheckPlusItemPort.class),
					Mockito.mock(WxappBatchUpdateCartNumService.class),
					Mockito.mock(WxappDeleteCartDataService.class),
					Mockito.mock(WxappUpdateCartCheckStatusService.class),
					Mockito.mock(WxappUpdateCartItemPromotionService.class),
					Mockito.mock(WxappUpdateCartNumService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontCartDelBatOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/cartdelbat").path("delete");
		assertFalse(op.isMissingNode(), "DELETE operation 应存在");
		assertEquals("h5app.wxapp.cartdelbat", op.path("operationId").asText());
		assertEquals("批量删购物车", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "DELETE 操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "body 可省略");
		JsonNode content = requestBody.path("content");
		assertEquals(1, content.size(), "仅 application/json");
		assertTrue(content.path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFrontCartDelBatBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFrontCartDelBatBody");
		assertEquals(2, body.path("properties").size(), "body 2 键");
		assertTrue(body.path("properties").has("cart_id_list"));
		assertTrue(body.path("properties").has("buy_user_id"));
		assertTrue(body.path("required").isMissingNode(), "2 键均可选");
		assertEquals(1, schemas.path("OrdersFrontCartDelBatData").path("properties").size(), "data 恒 1 键");

		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.path("$ref").asText().contains("OrdersFrontCartDelBatSuccessEnvelope"),
				"无业务失败分支，200 单 schema");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode());

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}