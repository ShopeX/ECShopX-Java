package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.promotions.api.front.v1.PackagePromotionsController;
import cn.shopex.ecshopx.promotions.service.PackagePromotionFrontPackageInfoService;
import cn.shopex.ecshopx.promotions.service.PackagePromotionFrontPackageListService;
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
 * ECX-11429 组合商品列表（GET /api/v1/h5app/wxapp/promotions/package）：live /v3/api-docs/front 校验
 * 类级 @FrontNoAuth → security=[]、data 恒 2 键、行 19 键、valid_grade 为字符串数组、
 * status/package_status 恒定值说明、无业务失败信封（item_id 无效为静默空页）。
 */
@SpringBootTest(
		classes = PromotionsFrontPackageListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontPackageListSpecTest {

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
		PackagePromotionsController promotionsFrontV1PackagePromotions() {
			return new PackagePromotionsController(
					Mockito.mock(PackagePromotionFrontPackageListService.class),
					Mockito.mock(PackagePromotionFrontPackageInfoService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontPackageListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotions/package").path("get");
		assertFalse(op.isMissingNode(), "组合商品列表 GET operation 应存在");
		assertEquals("h5app.wxapp.promotions.package.list", op.path("operationId").asText());
		assertEquals("组合商品列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-组合商品"));

		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "类级 @FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertFalse(p.path("required").asBoolean(), "全部入参可选（item_id 无效为静默空页）");
			("header".equals(p.path("in").asText()) ? header : query).add(p.path("name").asText());
		}
		assertEquals(Set.of("item_id", "page", "pageSize", "distributor_id", "appid", "company_id"), query);
		assertEquals(Set.of("authorizer-appid"), header);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PromotionsFrontPackageListData").path("properties")));
		JsonNode row = schemas.path("PromotionsFrontPackageListRow").path("properties");
		assertEquals(19, row.size());
		assertEquals("array", row.path("valid_grade").path("type").asText());
		assertEquals("string", row.path("valid_grade").path("items").path("type").asText());
		assertEquals(1, row.path("package_status").path("enum").size(), "恒 AGREE");
		assertTrue(row.path("status").path("description").asText().contains("恒 ongoing"));
		assertTrue(row.path("source_id").path("description").asText().contains("null → 0"));

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertTrue(ok.path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontPackageListSuccessEnvelope"), "无失败信封，单一成功 schema");
		assertTrue(ok.path("schema").path("oneOf").isMissingNode());
		assertEquals(2, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "本方法不抛 BadRequest");
		assertTrue(op.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败分支");
		assertTrue(op.path("description").asText().contains("静默返回空页"));
		assertTrue(op.path("description").asText().contains("自动改用不限门店重查"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的组合商品详情（1963）
		JsonNode infoOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotions/package/{packageId}").path("get");
		assertFalse(infoOp.isMissingNode(), "组合商品详情 GET operation 应存在");
		assertEquals("h5app.wxapp.promotions.package.info", infoOp.path("operationId").asText());
		assertEquals("组合商品详情", infoOp.path("summary").asText());
		assertTrue(infoOp.path("security").isArray());
		assertEquals(0, infoOp.path("security").size(), "类级 @FrontNoAuth → security=[]");
		assertTrue(infoOp.path("requestBody").isMissingNode());

		Set<String> infoPath = new LinkedHashSet<>();
		Set<String> infoQuery = new LinkedHashSet<>();
		Set<String> infoHeader = new LinkedHashSet<>();
		for (JsonNode p : infoOp.path("parameters")) {
			String in = p.path("in").asText();
			switch (in) {
				case "path" -> {
					assertTrue(p.path("required").asBoolean(), "path 参数必填");
					infoPath.add(p.path("name").asText());
				}
				case "header" -> infoHeader.add(p.path("name").asText());
				default -> infoQuery.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("packageId"), infoPath);
		assertEquals(Set.of("appid", "company_id"), infoQuery);
		assertEquals(Set.of("authorizer-appid"), infoHeader);

		JsonNode infoData = schemas.path("PromotionsFrontPackageInfoData").path("properties");
		assertEquals(22, infoData.size(), "活动 18 键 + mainItem + 两个价格映射 + itemLists");
		assertTrue(infoData.has("mainItem") && infoData.has("itemLists"));
		assertTrue(infoData.has("main_package_price") && infoData.has("package_price"));
		assertEquals(5, infoData.path("package_status").path("enum").size(), "详情不过滤审核状态");
		assertEquals("integer", infoData.path("main_item_price").path("type").asText(), "详情 null → 0 且为 Integer");
		assertTrue(infoData.path("main_package_price").path("description").asText().contains("动态键"));
		assertTrue(infoData.path("package_price").path("description").asText().contains("仅在 SKU 命中时写入"));
		assertTrue(infoData.path("mainItem").path("$ref").asText().endsWith("PromotionsFrontPackageItemDetail"));
		assertTrue(infoData.path("itemLists").path("items").path("$ref").asText()
				.endsWith("PromotionsFrontPackageItemDetail"));

		JsonNode detail = schemas.path("PromotionsFrontPackageItemDetail").path("properties");
		assertEquals(131, detail.size(), "基础 109 + 详情 17 + 条件 4 + package_price");
		for (String stripped : new String[] {
				"promotion_activity", "activity_price", "tagList", "operator_name", "distributor_name",
				"item_holder", "supplier_name", "gross_profit_rate", "commission_ratio",
				"itemMainCatName", "itemCatName", "item_cat_id", "data_source"}) {
			assertFalse(detail.has(stripped), "wire service 已剔除 " + stripped);
		}
		assertFalse(detail.has("item_params_list"), "本路径不经过 ItemsDetailAttributeIdsEnricher");
		assertFalse(detail.has("item_spec_list"));
		assertEquals("array", detail.path("brand_logo").path("type").asText(), "wire 归一为数组");
		assertEquals("array", detail.path("spec_pics").path("type").asText());
		assertEquals("array", detail.path("item_spec_desc").path("type").asText(), "详情覆盖为规格定义数组");
		assertEquals("array", detail.path("item_category").path("type").asText(), "详情覆盖为分类 ID 数组");
		assertTrue(detail.path("point_num").path("description").asText().contains("删除该键"));
		assertTrue(detail.has("package_price"));
		assertEquals(18, schemas.path("PromotionsFrontPackageItemSpecRow").path("properties").size());
		assertEquals(8, schemas.path("PromotionsFrontPackageItemSpecEntry").path("properties").size());
		assertEquals(4, schemas.path("PromotionsFrontPackageItemSpecDesc").path("properties").size());
		assertEquals(5, schemas.path("PromotionsFrontPackageItemSpecValue").path("properties").size());
		assertEquals(4, schemas.path("PromotionsFrontPackageItemParam").path("properties").size());
		assertEquals(27, schemas.path("PromotionsFrontPackageItemCategoryNode").path("properties").size());
		assertEquals(
				2, schemas.path("PromotionsFrontPackageInfoBizFailData").path("properties").size());

		JsonNode infoOk = infoOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, infoOk.path("schema").path("oneOf").size());
		assertEquals(3, infoOk.path("examples").size());
		assertFalse(infoOp.path("responses").path("401").isMissingNode());
		assertFalse(infoOp.path("responses").path("500").isMissingNode());
		assertTrue(infoOp.path("responses").path("400").isMissingNode());
		assertTrue(infoOp.path("responses").path("403").isMissingNode());
		assertTrue(infoOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(infoOp.path("description").asText().contains("详情不过滤 package_status 与时间窗"));
		assertFalse(infoOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}