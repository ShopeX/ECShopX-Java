package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.goods.MarketingActivityCatalogAccess;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.promotions.api.front.v1.MarketingActivityController;
import cn.shopex.ecshopx.promotions.service.MarketingActivityItemListService;
import cn.shopex.ecshopx.promotions.service.PlusPriceBuyItemListService;
import cn.shopex.ecshopx.promotions.service.SkuValidMarketingActivityService;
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
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 满促商品（GET /api/v1/h5app/wxapp/promotion/fullpromotion/getitemlist）：
 * live /v3/api-docs/front 校验 类级 @FrontNoAuth → security=[]、5 个 query（marketing_id 必填语义）、
 * data 基础 3 键 + 全店分支 3 键 + cur、行含 SKU/规格/标签/药品/活动字段、
 * 200 oneOf×2（成功/嵌入 422）、401/500 且无 403/422。
 */
@SpringBootTest(
		classes = PromotionsFrontMarketingActivitySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontMarketingActivitySpecTest {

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
		MarketingActivityController promotionsFrontV1MarketingActivity() {
			return new MarketingActivityController(
					Mockito.mock(MarketingActivityItemListService.class),
					Mockito.mock(CompanyDefaultCurrencyService.class),
					Mockito.mock(MessageSource.class),
					Mockito.mock(MarketingActivityCatalogAccess.class),
					Mockito.mock(SkuValidMarketingActivityService.class),
					Mockito.mock(PlusPriceBuyItemListService.class),
					new LangueProperties(),
					Mockito.mock(CompanyLanguageResolver.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontMarketingActivityOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/fullpromotion/getitemlist").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.fullpromotion.getitemlist", op.path("operationId").asText());
		assertEquals("满促商品", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-营销活动"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");
		assertFalse(op.toString().contains("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(5, params.size());
		Set<String> names = new LinkedHashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			names.add(p.path("name").asText());
			if ("marketing_id".equals(p.path("name").asText())) {
				assertTrue(p.path("required").asBoolean(), "marketing_id 必填语义");
			}
		}
		assertEquals(
				Set.of("marketing_id", "page", "pageSize", "appid", "company_id"), names);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("total_count", "list", "activity", "newFilter", "select_tags_list", "brand_list", "cur"),
				fieldNames(schemas.path("PromotionsFrontMarketingItemListData").path("properties")),
				"data 3 基础键 + 全店分支 3 键 + cur");
		assertTrue(
				schemas.path("PromotionsFrontMarketingItemListData").path("properties")
						.path("newFilter").path("description").asText().contains("条件键"));

		Set<String> rowKeys =
				fieldNames(schemas.path("PromotionsFrontMarketingItemRow").path("properties"));
		assertTrue(
				rowKeys.containsAll(
						Set.of(
								"item_id", "company_id", "item_name", "approve_status", "store", "price",
								"pics", "market_price", "brief", "item_type", "nospec", "goods_id",
								"item_category", "type", "crossborder_tax_rate", "taxstrategy_id",
								"taxation_num", "origincountry_id", "is_medicine", "is_prescription",
								"special_type", "brand_logo", "distributor_id", "is_gift", "start_num",
								"default_item_id", "logistics_store")),
				"SKU 基础 27 键齐备");
		assertTrue(
				rowKeys.containsAll(
						Set.of("item_spec", "item_spec_desc", "type_labels", "medicine_data")),
				"富化键齐备");
		assertTrue(
				rowKeys.containsAll(
						Set.of(
								"medicine_type", "common_name", "dosage", "spec", "packing_spec",
								"manufacturer", "approval_number", "unit", "medicine_is_prescription",
								"special_common_name", "special_spec", "medicine_audit_status",
								"medicine_audit_reason", "medicine_item_type", "use_tip", "symptom",
								"max_num")),
				"药品 17 条件键齐备");
		assertTrue(
				rowKeys.containsAll(
						Set.of(
								"marketing_id", "marketing_type", "promotion_tag", "start_time",
								"end_time", "is_show", "item_brief", "status")),
				"活动合并字段齐备");
		JsonNode rowProps = schemas.path("PromotionsFrontMarketingItemRow").path("properties");
		assertEquals("boolean", rowProps.path("nospec").path("type").asText(), "nospec 归一布尔");
		assertEquals("boolean", rowProps.path("status").path("type").asText(), "行 status 写死布尔");
		assertEquals("string", rowProps.path("company_id").path("type").asText(), "company_id 被活动值覆盖为字符串");

		assertEquals(
				Set.of("item_id", "spec_id", "spec_value_id", "spec_name", "spec_custom_value_name",
						"spec_value_name", "item_image_url", "spec_image_url"),
				fieldNames(schemas.path("PromotionsFrontMarketingItemSpec").path("properties")),
				"规格 8 键");
		assertEquals(
				Set.of("itemId", "labelId", "labelName", "labelPrice", "numType", "num",
						"isNotLimitNum", "limitTime", "companyId", "created", "updated"),
				fieldNames(schemas.path("PromotionsFrontMarketingItemTypeLabel").path("properties")),
				"类型标签 11 键 camelCase");
		assertEquals(
				Set.of("max_num", "is_prescription"),
				fieldNames(schemas.path("PromotionsFrontMarketingItemMedicineData").path("properties")));
		assertEquals(
				Set.of("id", "company_id", "currency", "title", "symbol", "rate", "is_default", "use_platform"),
				fieldNames(schemas.path("PromotionsFrontMarketingItemCur").path("properties")),
				"cur 8 键");

		Set<String> actKeys =
				fieldNames(schemas.path("PromotionsFrontMarketingActivity").path("properties"));
		assertTrue(actKeys.containsAll(Set.of("status", "last_seconds", "timeBackgroundColor", "source_id")));
		assertEquals(41, actKeys.size(), "活动 39 固定键 + status + last_seconds");
		assertEquals(3, schemas.path("PromotionsFrontMarketingActivity").path("properties")
				.path("status").path("enum").size());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, okContent.path("schema").path("oneOf").size());
		assertEquals(3, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 不检查 disabled");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp1"), "operation 不得含自动占位键");

		// 同控制器的 SKU 营销（1935）
		JsonNode skuOp = root.path("paths").path("/api/v1/h5app/wxapp/promotion/getskumarketing").path("get");
		assertFalse(skuOp.isMissingNode(), "SKU营销 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.getskumarketing", skuOp.path("operationId").asText());
		assertEquals("SKU营销", skuOp.path("summary").asText());
		assertTrue(skuOp.path("security").isArray() && skuOp.path("security").isEmpty(), "security=[]");
		assertTrue(skuOp.path("requestBody").isMissingNode());
		Set<String> skuParams = new LinkedHashSet<>();
		for (JsonNode p : skuOp.path("parameters")) {
			assertFalse(p.path("required").asBoolean());
			skuParams.add(p.path("name").asText());
		}
		assertEquals(Set.of("item_id", "appid", "company_id"), skuParams);
		assertEquals(
				Set.of("promotion_activity"),
				fieldNames(schemas.path("PromotionsFrontSkuMarketingData").path("properties")),
				"data 恒 1 键");
		assertTrue(schemas.path("PromotionsFrontSkuMarketingData").path("properties")
				.path("promotion_activity").path("description").asText().contains("null"));
		Set<String> skuRowKeys =
				fieldNames(schemas.path("PromotionsFrontSkuMarketingActivityRow").path("properties"));
		assertTrue(skuRowKeys.containsAll(Set.of(
				"marketing_id", "marketing_type", "items", "member_grade", "condition_rules",
				"status", "last_seconds", "usedCount", "gifts", "giftsItemLists", "plusitems",
				"timeBackgroundColor", "source_id")));
		assertTrue(schemas.path("PromotionsFrontSkuMarketingActivityRow").path("properties")
				.path("items").path("description").asText().contains("动态键"));
		assertTrue(skuRowKeys.contains("usedCount"));
		assertEquals(3, schemas.path("PromotionsFrontSkuMarketingActivityRow").path("properties")
				.path("status").path("enum").size());
		assertTrue(
				fieldNames(schemas.path("PromotionsFrontSkuMarketingGiftGroup").path("properties"))
						.containsAll(Set.of("price", "gift_item", "gift_num", "gift", "filter_full")));
		assertTrue(skuOp.path("responses").path("422").isMissingNode());
		assertFalse(skuOp.toString().contains("additionalProp1"));

		// 同控制器的加价购商品（1948）
		JsonNode ppOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/pluspricebuy/getItemList").path("get");
		assertFalse(ppOp.isMissingNode(), "加价购 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.pluspricebuy.getItemList", ppOp.path("operationId").asText());
		assertEquals("加价购商品", ppOp.path("summary").asText());
		assertTrue(ppOp.path("security").get(0).has("FrontToken"), "方法级 FrontAuth → 分组默认");
		assertTrue(ppOp.path("requestBody").isMissingNode());
		Set<String> ppParams = new LinkedHashSet<>();
		for (JsonNode p : ppOp.path("parameters")) {
			assertFalse(p.path("required").asBoolean());
			ppParams.add(p.path("name").asText());
		}
		assertEquals(Set.of("marketing_id", "page", "pageSize"), ppParams);
		assertEquals(
				Set.of("list", "total_count", "promotion_activity", "cur"),
				fieldNames(schemas.path("PromotionsFrontPlusPriceBuyData").path("properties")),
				"data 恒 4 键");
		Set<String> ppRow =
				fieldNames(schemas.path("PromotionsFrontPlusPriceBuyRow").path("properties"));
		assertTrue(ppRow.containsAll(Set.of(
				"id", "marketing_id", "item_id", "price", "gift_num", "without_return",
				"is_checked", "plus_price", "nospec", "logistics_store", "filter_full")));
		JsonNode ppRowProps = schemas.path("PromotionsFrontPlusPriceBuyRow").path("properties");
		assertEquals("string", ppRowProps.path("id").path("type").asText(), "PHP 线格式字符串化");
		assertEquals("boolean", ppRowProps.path("without_return").path("type").asText(), "布尔键保持");
		assertEquals("integer", ppRowProps.path("gift_num").path("type").asText(), "gift_num 保持原值");
		assertEquals(
				"string",
				schemas.path("PromotionsFrontPlusPriceBuyActivity").path("properties")
						.path("start_time").path("type").asText());
		assertEquals(
				"integer",
				schemas.path("PromotionsFrontPlusPriceBuyActivity").path("properties")
						.path("left_time").path("type").asText());
		assertEquals(2, ppOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertFalse(ppOp.path("responses").path("403").isMissingNode());
		assertTrue(ppOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(ppOp.toString().contains("additionalProp1"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}