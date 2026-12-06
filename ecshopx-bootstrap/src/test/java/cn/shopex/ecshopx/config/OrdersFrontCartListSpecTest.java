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
 * ECX-11429 购物车列表（GET /api/v1/h5app/wxapp/cart）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、3 query 参数（shop_id/distributor_id/shop_type 全可选）、
 * 行基础 25 键 + 富化键、店铺块基础 2 键 + distributor 19/pointsmall 15 富化键、
 * data 恒 3 键 + drug 分支 3 金额键、200 oneOf 成功/嵌入 422、401/403/500，无 GET requestBody。
 */
@SpringBootTest(
		classes = OrdersFrontCartListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontCartListSpecTest {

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
	void ordersFrontCartListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/cart").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.cart.get", op.path("operationId").asText());
		assertEquals("购物车列表", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		java.util.Set<String> paramNames = new java.util.HashSet<>();
		op.path("parameters").forEach(p -> {
			paramNames.add(p.path("name").asText() + ":" + p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "3 个 query 全可选");
		});
		assertEquals(java.util.Set.of("shop_id:query", "distributor_id:query", "shop_type:query"), paramNames);
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(25, schemas.path("OrdersFrontCartLineBase").path("properties").size(), "行基础恒 25 键");
		assertEquals(6, schemas.path("OrdersFrontCartListData").path("properties").size(),
				"data 恒 3 键 + drug 分支 3 金额键");
		assertEquals(23, schemas.path("OrdersFrontCartShopBlock").path("properties").size(),
				"店铺块 2 基础 + distributor 19（含共用 is_ziti/is_delivery）+ pointsmall 独有 member_discount/vipgrade_guide_title");
		assertEquals(2, schemas.path("OrdersFrontCartListBizFailData").path("properties").size());
		assertEquals(15, schemas.path("OrdersFrontCartPackageChild").path("properties").size());
		assertEquals(9, schemas.path("OrdersFrontCartLimitedTimeSaleAct").path("properties").size());
		assertEquals(8, schemas.path("OrdersFrontCartLimitedBuy").path("properties").size());
		assertEquals(5, schemas.path("OrdersFrontCartActivityInfoRow").path("properties").size());
		assertEquals(6, schemas.path("OrdersFrontCartPromotionTag").path("properties").size());
		assertEquals(8, schemas.path("OrdersFrontCartSkuSpec").path("properties").size());
		assertEquals(11, schemas.path("OrdersFrontCartSkuTypeLabel").path("properties").size());

		// 行富化 schema：allOf [$ref 基础, {properties 条件键}]
		JsonNode line = schemas.path("OrdersFrontCartLine");
		assertTrue(line.toString().contains("OrdersFrontCartLineBase"), "行 allOf 基础 25 键");
		JsonNode lineProps = line.path("allOf").path(1).path("properties");
		assertEquals(44, lineProps.size(), "行条件富化 44 键");
		assertTrue(lineProps.has("total_fee"));
		assertTrue(lineProps.has("member_price"));
		assertTrue(lineProps.has("packages"));
		assertTrue(lineProps.has("limitedTimeSaleAct"));
		assertFalse(line.toString().contains("iscrossborder"), "本端点 iscrossborder=0 不出现");

		// 赠品 SKU 行 allOf 复用 members toRow 103 键
		assertTrue(schemas.path("OrdersFrontCartMarketingGiftSkuRow").toString()
				.contains("MembersFrontBrowseHistoryItemRow"));
		assertTrue(schemas.path("OrdersFrontCartGiftItem").toString().contains("OrdersFrontCartMarketingGiftSkuRow"));
		assertTrue(schemas.path("OrdersFrontCartGiftItem").path("allOf").path(1).path("properties").has("original_gift_num"));
		assertTrue(schemas.path("OrdersFrontCartPlusBuyItem").path("allOf").path(1).path("properties").has("plus_price"));

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontCartListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontCartListBizFailEnvelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(schemas.path("OrdersFrontCartShopBlock").toString().contains("additionalProp"));
		assertFalse(schemas.path("OrdersFrontCartPlusBuyActivity").toString().contains("additionalProp1"));
	}
}