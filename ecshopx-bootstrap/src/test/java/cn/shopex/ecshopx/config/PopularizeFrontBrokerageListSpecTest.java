package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.popularize.api.front.v1.BrokerageController;
import cn.shopex.ecshopx.popularize.mapper.PromoterWithdrawalHfpayGateMapper;
import cn.shopex.ecshopx.popularize.service.BrokerageShareQrcodeService;
import cn.shopex.ecshopx.popularize.service.PopularizeCashWithdrawalListReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeH5BrokerageCountReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeH5BrokerageListReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeH5SecondBrokerageReadService;
import cn.shopex.ecshopx.popularize.service.PopularizeH5TaskBrokerageLogsBuyerWechatEnrichService;
import cn.shopex.ecshopx.popularize.service.PopularizePromoterCashWithdrawalApplyService;
import cn.shopex.ecshopx.popularize.service.PopularizeTaskBrokerageCountListQueryService;
import cn.shopex.ecshopx.popularize.service.PopularizeTaskBrokerageLogsListReadService;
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
 * ECX-11429 佣金列表（GET /api/v1/h5app/wxapp/promoter/brokerages）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、7 个 query（含被忽略的 shopName/mobile/order_id）、无 requestBody、
 * data oneOf 双形态（{close,noClose} / 单段）、行 22 声明键、detail 5 固定键 + 2 条件键、
 * rebate_detail 动态键指向 7 键明细、200/401/403/500 且无 422。
 */
@SpringBootTest(
		classes = PopularizeFrontBrokerageListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PopularizeFrontBrokerageListSpecTest {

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
		BrokerageController popularizeFrontV1Brokerage() {
			return new BrokerageController(
					Mockito.mock(PopularizePromoterCashWithdrawalApplyService.class),
					Mockito.mock(PromoterWithdrawalHfpayGateMapper.class),
					Mockito.mock(BrokerageShareQrcodeService.class),
					Mockito.mock(PopularizeH5BrokerageCountReadService.class),
					Mockito.mock(PopularizeH5BrokerageListReadService.class),
					Mockito.mock(PopularizeH5SecondBrokerageReadService.class),
					Mockito.mock(PopularizeCashWithdrawalListReadService.class),
					Mockito.mock(PopularizeTaskBrokerageCountListQueryService.class),
					Mockito.mock(PopularizeTaskBrokerageLogsListReadService.class),
					Mockito.mock(PopularizeH5TaskBrokerageLogsBuyerWechatEnrichService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void popularizeFrontBrokerageListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promoter/brokerages").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promoter.brokerages", op.path("operationId").asText());
		assertEquals("佣金列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-推广佣金"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(7, params.size(), "7 个 query（HttpServletRequest 隐藏）");
		Set<String> paramNames = new LinkedHashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "全部可选");
			paramNames.add(p.path("name").asText());
		}
		assertEquals(
				Set.of("brokerage_source", "page", "pageSize", "shopName", "mobile", "order_id", "close_type"),
				paramNames);

		JsonNode schemas = root.path("components").path("schemas");

		JsonNode dataSchema =
				schemas.path("PopularizeFrontBrokerageListSuccessEnvelope").path("properties").path("data");
		assertEquals(2, dataSchema.path("oneOf").size(), "data 双形态");
		assertTrue(dataSchema.toString().contains("PopularizeFrontBrokerageListBoth"));
		assertTrue(dataSchema.toString().contains("PopularizeFrontBrokerageSegment"));
		assertEquals(
				Set.of("close", "noClose"),
				fieldNames(schemas.path("PopularizeFrontBrokerageListBoth").path("properties")));
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PopularizeFrontBrokerageSegment").path("properties")));

		assertEquals(
				Set.of(
						"id", "brokerage_type", "order_id", "user_id", "buy_user_id", "source", "order_type",
						"company_id", "price", "is_close", "plan_close_time", "plan_close_date",
						"commission_type", "rebate", "rebate_point", "detail", "created", "created_date",
						"username", "mobile", "nickname", "headimgurl"),
				fieldNames(schemas.path("PopularizeFrontBrokerageRow").path("properties")),
				"行 22 声明键（17 基础 + 5 条件）");
		JsonNode rowProps = schemas.path("PopularizeFrontBrokerageRow").path("properties");
		assertEquals("boolean", rowProps.path("is_close").path("type").asText());
		assertEquals("string", rowProps.path("rebate_point").path("type").asText(), "rebate_point 字符串列");
		assertTrue(rowProps.path("detail").path("$ref").asText()
				.endsWith("PopularizeFrontBrokerageDetail"));

		assertEquals(
				Set.of("ratio_type", "ratio", "total_fee", "cost_fee", "rebate_detail", "remarks", "origin_detail"),
				fieldNames(schemas.path("PopularizeFrontBrokerageDetail").path("properties")),
				"detail 5 固定键 + 2 冲负条件键");
		JsonNode rebateDetail = schemas.path("PopularizeFrontBrokerageRebateDetail");
		assertTrue(
				rebateDetail.path("additionalProperties").path("$ref").asText()
						.endsWith("PopularizeFrontBrokerageRebateDetailItem"),
				"动态键（商品 ID）指向明细 schema");
		assertTrue(rebateDetail.path("description").asText().contains("1001"), "动态键须给真实样例");
		assertEquals(
				Set.of("item_id", "cost_fee", "total_fee", "item_num", "rebate", "item_ratio", "desc"),
				fieldNames(schemas.path("PopularizeFrontBrokerageRebateDetailItem").path("properties")),
				"明细恒 7 键");

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertTrue(okContent.path("schema").path("$ref").asText()
				.endsWith("PopularizeFrontBrokerageListSuccessEnvelope"));
		assertEquals(3, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败分支");

		assertFalse(op.toString().contains("additionalProp1"), "operation 不得含自动占位键");
		assertFalse(okContent.path("examples").toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}