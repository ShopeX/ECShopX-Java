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
 * ECX-11429 购物车行挂促销（PUT /api/v1/h5app/wxapp/cartupdate/promotion）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、操作级 requestBody 三 mediaType 同 schema（cart_id/activity_id 必填 + shop_type）、
 * data 恒 {status:true} 1 键、200 oneOf 成功/嵌入 422、401/403/500。
 */
@SpringBootTest(
		classes = OrdersFrontCartPromotionSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontCartPromotionSpecTest {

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
	void ordersFrontCartPromotionOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/cartupdate/promotion").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("h5app.wxapp.cartupdate.promotion", op.path("operationId").asText());
		assertEquals("促销", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode requestBody = op.path("requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "cart_id/activity_id 必填 → requestBody required");
		JsonNode content = requestBody.path("content");
		assertEquals(3, content.size(), "三 mediaType");
		assertTrue(content.path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFrontCartPromotionBody"));
		assertTrue(content.has("application/x-www-form-urlencoded"));
		assertTrue(content.has("multipart/form-data"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFrontCartPromotionBody");
		assertEquals(3, body.path("properties").size(), "body 3 键");
		assertTrue(body.path("required").toString().contains("cart_id"));
		assertTrue(body.path("required").toString().contains("activity_id"));
		assertEquals(1, schemas.path("OrdersFrontCartPromotionData").path("properties").size(), "data 恒 1 键");
		assertEquals(2, schemas.path("OrdersFrontCartPromotionBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontCartPromotionSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontCartPromotionBizFailEnvelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}