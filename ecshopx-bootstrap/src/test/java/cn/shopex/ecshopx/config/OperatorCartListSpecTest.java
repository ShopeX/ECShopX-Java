package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.operatorcart.OperatorCartCouponPreviewFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartDataListFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartFastBuyFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartPointPreviewFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartScanBarcodeFacade;
import cn.shopex.ecshopx.companys.api.admin.v1.OperatorCartController;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartAddDataService;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartDeleteDataService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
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

/** #391 获取管理员购物车：live /v3/api-docs/admin 校验 GET 6 参数、shop 桶/行/失效行/促销对象键集与默认 AdminBearer。 */
@SpringBootTest(
		classes = OperatorCartListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorCartListSpecTest {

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
		OperatorCartController operatorCartController() {
			return new OperatorCartController(
					Mockito.mock(OperatorCartAddDataService.class),
					Mockito.mock(OperatorCartScanBarcodeFacade.class),
					Mockito.mock(OperatorCartDataListFacade.class),
					Mockito.mock(OperatorCartDeleteDataService.class),
					Mockito.mock(OperatorCartFastBuyFacade.class),
					Mockito.mock(OperatorCartCouponPreviewFacade.class),
					Mockito.mock(OperatorCartPointPreviewFacade.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void cartListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/cartdatalist").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.cartdata.list", op.path("operationId").asText());

		// GET 无 requestBody；HttpServletRequest hidden
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 6 参数：4 显式 query + country_code query + Accept-Language header（操作级声明）
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 6, "应有 6 个参数，实际：" + params.size());
		int query = 0;
		int header = 0;
		for (JsonNode p : params) {
			String name = p.path("name").asText();
			String in = p.path("in").asText();
			if ("Accept-Language".equals(name)) {
				assertEquals("header", in);
				header++;
			} else {
				assertEquals("query", in, name + " 应为 query");
				assertTrue(
						name.equals("user_id") || name.equals("distributor_id")
								|| name.equals("coupon_discount") || name.equals("point_use")
								|| name.equals("country_code"),
						"未知参数：" + name);
				query++;
			}
			assertFalse(p.path("required").asBoolean(false), name + " 可选");
		}
		assertEquals(5, query);
		assertEquals(1, header);

		// 200 oneOf：成功信封 + 422 业务失败信封 + @Activated 失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorCartListSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysOperatorCartListActivatedFailEnvelope"));

		// data 3 键
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorCartListData");
		assertEquals(3, data.path("properties").size(), "data 恒 3 键");
		assertTrue(data.path("properties").has("valid_cart")
				&& data.path("properties").has("invalid_cart")
				&& data.path("properties").has("is_check_store"));

		// shop 桶 41 键（基础 24 + 券 2 + 积分 15）
		JsonNode shop = root.path("components").path("schemas").path("CompanysOperatorCartListShop");
		JsonNode shopProps = shop.path("properties");
		assertEquals(41, shopProps.size(), "shop 桶 41 键，实际：" + shopProps.size());
		assertTrue(shopProps.has("list") && shopProps.has("coupon_info") && shopProps.has("user_point")
				&& shopProps.has("deduct_point_rule") && shopProps.has("pointupvaluation")
				&& shopProps.has("gift_activity") && shopProps.has("before_point_deduction_total_fee"));

		// 行 60 键
		JsonNode row = root.path("components").path("schemas").path("CompanysOperatorCartListRow");
		JsonNode rowProps = row.path("properties");
		assertEquals(60, rowProps.size(), "行 60 键，实际：" + rowProps.size());
		assertTrue(rowProps.has("cart_id") && rowProps.has("total_fee") && rowProps.has("promotion_activity")
				&& rowProps.has("limitedTimeSaleAct") && rowProps.has("member_price")
				&& rowProps.has("share_points") && rowProps.has("coupon_discount")
				&& rowProps.has("discount_info") && rowProps.has("promotions")
				&& rowProps.has("activity_info") && rowProps.has("list") && rowProps.has("activity_type"));

		// 失效行 11 键
		JsonNode invalid = root.path("components").path("schemas").path("CompanysOperatorCartListInvalidRow");
		assertEquals(11, invalid.path("properties").size(), "失效行 11 键");

		// 营销活动对象 42 键（buildActivityRow 去 items）
		JsonNode promotion = root.path("components").path("schemas").path("CompanysOperatorCartListPromotion");
		JsonNode promoProps = promotion.path("properties");
		assertEquals(42, promoProps.size(), "促销对象 42 键，实际：" + promoProps.size());
		assertTrue(promoProps.has("marketing_id") && promoProps.has("condition_rules")
				&& promoProps.has("status") && promoProps.has("usedCount"));
		assertFalse(promoProps.has("items"), "activityCopy 去除 items");

		// 嵌套组件齐备
		for (String name : new String[] {
				"CompanysOperatorCartListCouponInfo", "CompanysOperatorCartListDeductPointRule",
				"CompanysOperatorCartListPointUpvaluation", "CompanysOperatorCartListUsedActivity",
				"CompanysOperatorCartListActivityGrouping", "CompanysOperatorCartListPromotionTag",
				"CompanysOperatorCartListActivityInfo", "CompanysOperatorCartListLimitedTimeSaleAct"}) {
			assertFalse(root.path("components").path("schemas").path(name).isMissingNode(),
					"缺少组件：" + name);
		}

		// 失败响应齐备
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());

		// admin 默认 AdminBearer（类级 @AdminAuth，无覆盖）
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1);
		assertTrue(security.get(0).has("AdminBearer"));
	}
}