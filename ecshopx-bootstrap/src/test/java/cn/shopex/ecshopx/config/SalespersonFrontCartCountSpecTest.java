package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.service.salesperson.SalespersonCartDataListFacade;
import cn.shopex.ecshopx.salesperson.api.front.v1.SalespersonCartController;
import cn.shopex.ecshopx.salesperson.service.SalesPromotionsCreateService;
import cn.shopex.ecshopx.salesperson.service.SalespersonCartAddDataService;
import cn.shopex.ecshopx.salesperson.service.SalespersonCartCheckStatusService;
import cn.shopex.ecshopx.salesperson.service.SalespersonCartCountService;
import cn.shopex.ecshopx.salesperson.service.SalespersonScanCodeAddCartService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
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
 * ECX-11429 导购购物车数量（GET /api/v1/h5app/wxapp/salesperson/cartcount）：live /v3/api-docs/front 校验
 * 类级 @QywxSalespersonAuth → security=[]、仅两个 header 入参、**外层只有 data 无 code/msg**、
 * data 恒 2 键、账号无效为嵌入 422、鉴权失败为真实 401。
 */
@SpringBootTest(
		classes = SalespersonFrontCartCountSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SalespersonFrontCartCountSpecTest {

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
		SalespersonCartController salespersonCartFrontV1() {
			return new SalespersonCartController(
					Mockito.mock(SalespersonScanCodeAddCartService.class),
					Mockito.mock(SalespersonCartCheckStatusService.class),
					Mockito.mock(SalespersonCartCountService.class),
					Mockito.mock(SalespersonCartAddDataService.class),
					Mockito.mock(SalespersonCartDataListFacade.class),
					Mockito.mock(SalesPromotionsCreateService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void salespersonFrontCartCountOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/cartcount").path("get");
		assertFalse(op.isMissingNode(), "购物车数量 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.cartcount", op.path("operationId").asText());
		assertEquals("获取购物车数量", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-导购购物车"));

		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "类级 @QywxSalespersonAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode());

		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("header", p.path("in").asText(), "本端点只有 header 入参");
			header.add(p.path("name").asText());
		}
		assertEquals(Set.of("x-wxapp-session", "salesperson-type"), header);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontCartCountSuccessEnvelope").path("properties")),
				"外层只有 data");
		JsonNode data = schemas.path("SalespersonFrontCartCountData").path("properties");
		assertEquals(Set.of("cart_count", "item_count"), fieldNames(data));
		assertEquals("integer", data.path("cart_count").path("type").asText());
		assertEquals("integer", data.path("item_count").path("type").asText());
		assertTrue(data.path("cart_count").path("description").asText().contains("不过滤选中状态"));
		assertTrue(data.path("item_count").path("description").asText().contains("NULL → 0"));
		assertEquals(
				2, schemas.path("SalespersonFrontCartCountBizFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontCartCountParamFailData").path("properties").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("SalespersonFrontQywxAuth401Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(op.path("description").asText().contains("会话原值与库表写回值分别校验"));
		assertTrue(op.path("description").asText().contains("无 code/msg"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的购物车新增（1977）：GET 但写库，只读 query
		JsonNode addOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/cartdataadd").path("get");
		assertFalse(addOp.isMissingNode(), "购物车新增 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.cartdataadd", addOp.path("operationId").asText());
		assertEquals("导购员购物车新增", addOp.path("summary").asText());
		assertTrue(addOp.path("security").isArray());
		assertEquals(0, addOp.path("security").size());
		assertTrue(addOp.path("requestBody").isMissingNode(), "不解析 JSON body");

		Set<String> addQuery = new LinkedHashSet<>();
		Set<String> addRequired = new LinkedHashSet<>();
		String numDefault = null;
		for (JsonNode p : addOp.path("parameters")) {
			if ("query".equals(p.path("in").asText())) {
				addQuery.add(p.path("name").asText());
				if (p.path("required").asBoolean()) {
					addRequired.add(p.path("name").asText());
				}
				if ("num".equals(p.path("name").asText())) {
					numDefault = p.path("schema").path("default").asText();
				}
			}
		}
		assertEquals(Set.of("item_id", "num", "is_checked", "is_accumulate"), addQuery);
		assertEquals(Set.of("item_id"), addRequired);
		assertEquals("0", numDefault, "num 缺省 0（触发删除语义）");

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontCartAddSuccessEnvelope").path("properties")));
		JsonNode addData = schemas.path("SalespersonFrontCartAddData").path("properties");
		assertEquals(9, addData.size());
		assertTrue(addData.has("cart_id") && addData.has("special_type"));
		assertTrue(addData.path("package_items").path("description").asText().contains("恒空串"));
		assertEquals(
				2, schemas.path("SalespersonFrontCartAddBizFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontCartAddParamFailData").path("properties").size());

		JsonNode addOk = addOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, addOk.path("schema").path("oneOf").size());
		assertEquals(5, addOk.path("examples").size());
		assertFalse(addOp.path("responses").path("401").isMissingNode());
		assertFalse(addOp.path("responses").path("500").isMissingNode());
		assertTrue(addOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(addOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(addOp.path("description").asText().contains("副作用（GET 但有写）"));
		assertTrue(addOp.path("description").asText().contains("不解析 JSON body"));
		assertFalse(addOp.toString().contains("additionalProp"));

		// 同控制器的购物车列表（1978）：店铺桶结构
		JsonNode listOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/cartdatalist").path("get");
		assertFalse(listOp.isMissingNode(), "购物车列表 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.cartdatalist", listOp.path("operationId").asText());
		assertEquals("获取导购员购物车", listOp.path("summary").asText());
		assertTrue(listOp.path("security").isArray());
		assertEquals(0, listOp.path("security").size());
		assertTrue(listOp.path("requestBody").isMissingNode());

		Set<String> listQuery = new LinkedHashSet<>();
		for (JsonNode p : listOp.path("parameters")) {
			if ("query".equals(p.path("in").asText())) {
				assertFalse(p.path("required").asBoolean());
				listQuery.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("user_id"), listQuery, "只读 user_id 一个 query 键");

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontCartListSuccessEnvelope").path("properties")));
		assertEquals(
				Set.of("valid_cart", "invalid_cart", "is_check_store"),
				fieldNames(schemas.path("SalespersonFrontCartListData").path("properties")));
		assertTrue(schemas.path("SalespersonFrontCartListData").path("properties")
				.path("is_check_store").path("description").asText().contains("条件键"));
		assertEquals(25, schemas.path("SalespersonFrontCartListShop").path("properties").size(),
				"24 键 + 条件 sales_promotion_id（结算链路）");
		assertTrue(schemas.path("SalespersonFrontCartListShop").path("properties")
				.path("list").path("items").path("$ref").asText().endsWith("SalespersonFrontCartListLine"));
		assertEquals(11, schemas.path("SalespersonFrontCartListInvalidRow").path("properties").size());
		JsonNode line = schemas.path("SalespersonFrontCartListLine").path("properties");
		assertEquals(44, line.size(), "37 固定键 + 7 条件键");
		assertFalse(line.has("info"), "活动 info 不并入行");
		assertFalse(line.has("groups_list"), "活动 groups_list 不并入行");
		assertTrue(line.has("activity_type") && line.has("list"));
		assertTrue(line.path("is_prescription").path("description").asText().contains("条件键"));
		assertEquals(
				2, schemas.path("SalespersonFrontCartListBizFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontCartListParamFailData").path("properties").size());

		JsonNode listOk = listOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, listOk.path("schema").path("oneOf").size());
		assertEquals(4, listOk.path("examples").size());
		assertFalse(listOp.path("responses").path("401").isMissingNode());
		assertFalse(listOp.path("responses").path("500").isMissingNode());
		assertTrue(listOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(listOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(listOp.path("description").asText().contains("副作用（GET 但有写）"));
		assertTrue(listOp.path("description").asText().contains("不抛「购物车为空」"));
		assertFalse(listOp.toString().contains("additionalProp"));

		// 同控制器的修改选中状态（1979）：PUT + 操作级 requestBody
		JsonNode checkOp =
				root.path("paths").path("/api/v1/h5app/wxapp/salesperson/cartupdate/checkstatus").path("put");
		assertFalse(checkOp.isMissingNode(), "修改选中状态 PUT operation 应存在");
		assertEquals("h5app.wxapp.salesperson.cartupdate.checkstatus", checkOp.path("operationId").asText());
		assertEquals("修改购物车选中状态", checkOp.path("summary").asText());
		assertTrue(checkOp.path("security").isArray());
		assertEquals(0, checkOp.path("security").size());

		JsonNode checkRb = checkOp.path("requestBody");
		assertFalse(checkRb.isMissingNode());
		assertFalse(checkRb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(checkRb.path("content")));
		assertTrue(checkRb.path("content").path("application/json").path("schema").path("$ref").asText()
				.endsWith("SalespersonFrontCartCheckStatusBody"));
		assertEquals(
				Set.of("cart_id", "is_checked"),
				fieldNames(schemas.path("SalespersonFrontCartCheckStatusBody").path("properties")));
		assertTrue(schemas.path("SalespersonFrontCartCheckStatusBody").path("properties")
				.path("cart_id").path("description").asText().contains("数组"));

		Set<String> checkQuery = new LinkedHashSet<>();
		for (JsonNode p : checkOp.path("parameters")) {
			if ("query".equals(p.path("in").asText())) {
				assertFalse(p.path("required").asBoolean());
				checkQuery.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("cart_id", "is_checked"), checkQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontCartCheckStatusSuccessEnvelope").path("properties")));
		assertEquals(
				Set.of("status"),
				fieldNames(schemas.path("SalespersonFrontCartCheckStatusData").path("properties")));
		assertEquals("boolean", schemas.path("SalespersonFrontCartCheckStatusData").path("properties")
				.path("status").path("type").asText());
		assertEquals(
				2, schemas.path("SalespersonFrontCartCheckStatusBizFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontCartCheckStatusParamFailData").path("properties").size());

		JsonNode checkOk = checkOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, checkOk.path("schema").path("oneOf").size());
		assertEquals(4, checkOk.path("examples").size());
		assertFalse(checkOp.path("responses").path("401").isMissingNode());
		assertFalse(checkOp.path("responses").path("500").isMissingNode());
		assertTrue(checkOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(checkOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(checkOp.path("description").asText().contains("不校验 salesperson_id 归属"));
		assertTrue(checkOp.path("description").asText().contains("未命中任何行也返回 true"));
		assertFalse(checkOp.toString().contains("additionalProp"));

		// 同控制器的导购员促销单（1987）：结算链路 + 标准 ApiResult
		JsonNode spOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/salesPromotion").path("get");
		assertFalse(spOp.isMissingNode(), "促销单 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.salespromotion", spOp.path("operationId").asText());
		assertEquals("获取导购员促销单", spOp.path("summary").asText());
		assertTrue(spOp.path("security").isArray());
		assertEquals(0, spOp.path("security").size());
		assertTrue(spOp.path("requestBody").isMissingNode());
		for (JsonNode p : spOp.path("parameters")) {
			assertEquals("header", p.path("in").asText(), "无业务 query 入参");
		}

		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("SalespersonFrontSalesPromotionSuccessEnvelope").path("properties")),
				"本端点是标准 ApiResult");
		assertEquals(
				Set.of("valid_cart", "invalid_cart", "is_check_store"),
				fieldNames(schemas.path("SalespersonFrontSalesPromotionData").path("properties")));
		assertTrue(schemas.path("SalespersonFrontSalesPromotionData").path("properties")
				.path("valid_cart").path("items").path("$ref").asText()
				.endsWith("SalespersonFrontCartListShop"), "复用店铺桶");
		JsonNode shop = schemas.path("SalespersonFrontCartListShop").path("properties");
		assertEquals(25, shop.size(), "24 键 + 条件 sales_promotion_id");
		assertTrue(shop.path("sales_promotion_id").path("description").asText().contains("条件键"));
		assertEquals(
				2, schemas.path("SalespersonFrontSalesPromotionBizFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontSalesPromotionParamFailData").path("properties").size());

		JsonNode spOk = spOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, spOk.path("schema").path("oneOf").size());
		assertEquals(4, spOk.path("examples").size());
		assertFalse(spOp.path("responses").path("401").isMissingNode());
		assertFalse(spOp.path("responses").path("500").isMissingNode());
		assertTrue(spOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(spOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(spOp.path("description").asText().contains("只取 is_checked=true 的行"));
		assertTrue(spOp.path("description").asText().contains("幂等 upsert 促销单"));
		assertFalse(spOp.toString().contains("additionalProp"));

		// 同控制器的扫码加购（1988）
		JsonNode scOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/scancodeAddcart").path("post");
		assertFalse(scOp.isMissingNode(), "扫码加购 POST operation 应存在");
		assertEquals("h5app.wxapp.salesperson.scancodeaddcart", scOp.path("operationId").asText());
		assertEquals("扫条形码加入购物车", scOp.path("summary").asText());
		assertTrue(scOp.path("security").isArray());
		assertEquals(0, scOp.path("security").size());

		JsonNode scRb = scOp.path("requestBody");
		assertFalse(scRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(scRb.path("content")));
		assertEquals(
				Set.of("barcode"),
				fieldNames(schemas.path("SalespersonFrontScancodeAddcartBody").path("properties")));

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontScancodeAddcartSuccessEnvelope").path("properties")),
				"外层只有 data");
		JsonNode scData = schemas.path("SalespersonFrontScancodeAddcartData").path("properties");
		assertEquals(Set.of("status", "msg"), fieldNames(scData), "业务文案在 data.msg");
		assertEquals("boolean", scData.path("status").path("type").asText());
		assertEquals(2, scData.path("msg").path("enum").size());
		assertEquals(
				2, schemas.path("SalespersonFrontScancodeAddcartBizFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontScancodeAddcartParamFailData").path("properties").size());

		JsonNode scOk = scOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, scOk.path("schema").path("oneOf").size());
		assertEquals(4, scOk.path("examples").size());
		assertFalse(scOp.path("responses").path("401").isMissingNode());
		assertFalse(scOp.path("responses").path("500").isMissingNode());
		assertTrue(scOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(scOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(scOp.path("description").asText().contains("num 固定 1"));
		assertFalse(scOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}