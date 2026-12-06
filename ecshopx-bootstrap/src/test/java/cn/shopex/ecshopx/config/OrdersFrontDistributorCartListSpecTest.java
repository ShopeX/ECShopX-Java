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
 * ECX-11429 分销商购物车（GET /api/v1/h5app/wxapp/cart/list，@FrontNoAuth）：live /v3/api-docs/front 校验
 * security=[]（公开覆盖）、13 参数（含可选 Authorization/authorizer-appid header、items 数组 schema）、
 * GET 无 requestBody、data 恒 2 键 + 条件 crossborder_show、块 allOf 复用 + 重算合计覆写、
 * 200 oneOf 成功/嵌入 422、401（401001/401002 双 example）、500。
 */
@SpringBootTest(
		classes = OrdersFrontDistributorCartListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontDistributorCartListSpecTest {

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
	void ordersFrontDistributorCartListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/cart/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.cart.list", op.path("operationId").asText());
		assertEquals("分销商购物车", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "@FrontNoAuth 公开，security=[]");

		java.util.Set<String> paramNames = new java.util.HashSet<>();
		op.path("parameters").forEach(p -> {
			paramNames.add(p.path("name").asText() + ":" + p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "全部可选");
		});
		assertEquals(java.util.Set.of(
				"shop_id:query", "distributor_id:query", "shop_type:query", "cart_type:query",
				"iscrossborder:query", "isShopScreen:query", "isNostores:query", "user_device:query",
				"items:query", "company_id:query", "appid:query",
				"Authorization:header", "authorizer-appid:header"), paramNames);
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(3, schemas.path("OrdersFrontDistributorCartListData").path("properties").size(),
				"data 恒 2 键 + 条件 crossborder_show");
		assertEquals(4, schemas.path("OrdersFrontDistributorCartOfflineItem").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontDistributorCartListBizFailData").path("properties").size());

		JsonNode block = schemas.path("OrdersFrontDistributorCartShopBlock");
		assertTrue(block.toString().contains("OrdersFrontCartShopBlock"), "块 allOf 复用基础");
		JsonNode blockProps = block.path("allOf").path(1).path("properties");
		assertEquals(9, blockProps.size(), "重算合计覆写 9 键");
		assertEquals("string", blockProps.path("total_fee").path("type").asText(), "total_fee 恒字符串");

		// items 参数为数组 schema（元素 $ref 离线行）
		JsonNode itemsParam = null;
		for (JsonNode p : op.path("parameters")) {
			if ("items".equals(p.path("name").asText())) itemsParam = p;
		}
		assertFalse(itemsParam == null);
		assertEquals("array", itemsParam.path("schema").path("type").asText());
		assertTrue(itemsParam.path("schema").path("items").path("$ref").asText()
				.contains("OrdersFrontDistributorCartOfflineItem"));

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontDistributorCartListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontDistributorCartListBizFailEnvelope"));

		JsonNode resp401 = op.path("responses").path("401");
		assertTrue(resp401.path("content").path("application/json").path("schema").toString()
				.contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(resp401.toString().contains("401002"), "禁用 JWT 401002 example");
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 拦截器不写 403（禁用走 401/401002）");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(block.toString().contains("additionalProp"));
	}
}