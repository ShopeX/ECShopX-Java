package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.DeliveryController;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappDeliveryInfoService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappDeliveryListsService;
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
 * ECX-11429 发货单列表（GET /api/v1/h5app/wxapp/delivery/lists）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、1 可选 query order_id、GET 无 requestBody、
 * data 恒 {delivery_num,list} 2 键 + 行 8 键 + pic 行 1 键、200 单 schema（无业务失败）、401/403/500。
 */
@SpringBootTest(
		classes = OrdersFrontDeliveryListsSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontDeliveryListsSpecTest {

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
		DeliveryController ordersFrontV1Delivery() {
			return new DeliveryController(
					Mockito.mock(WxappDeliveryListsService.class),
					Mockito.mock(WxappDeliveryInfoService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontDeliveryListsOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/delivery/lists").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.delivery.lists", op.path("operationId").asText());
		assertEquals("发货单列表", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		java.util.Set<String> paramNames = new java.util.HashSet<>();
		op.path("parameters").forEach(p -> {
			paramNames.add(p.path("name").asText() + ":" + p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "order_id 可选");
		});
		assertEquals(java.util.Set.of("order_id:query"), paramNames);
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(2, schemas.path("OrdersFrontDeliveryListsData").path("properties").size(), "data 恒 2 键");
		assertEquals(8, schemas.path("OrdersFrontDeliveryListRow").path("properties").size(), "行恒 8 键");
		assertEquals(1, schemas.path("OrdersFrontDeliveryPic").path("properties").size(), "pic 行恒 1 键");

		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.path("$ref").asText().contains("OrdersFrontDeliveryListsSuccessEnvelope"),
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