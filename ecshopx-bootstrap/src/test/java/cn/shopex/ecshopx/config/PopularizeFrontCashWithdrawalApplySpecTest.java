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
 * ECX-11429 佣金提现（POST /api/v1/h5app/wxapp/promoter/cash_withdrawal）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、操作级 requestBody 2 键（@FlexibleBody Map 隐藏、无残留参数）、
 * data 直接为 13 键提现行（无 created_date）、200 oneOf×2（成功/嵌入 422）、401/403/500 且无真实 422。
 */
@SpringBootTest(
		classes = PopularizeFrontCashWithdrawalApplySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PopularizeFrontCashWithdrawalApplySpecTest {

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
	void popularizeFrontCashWithdrawalApplyOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promoter/cash_withdrawal").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.promoter.cash_withdrawal.post", op.path("operationId").asText());
		assertEquals("佣金提现", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-推广佣金"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(
				op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode reqContent = op.path("requestBody").path("content");
		assertEquals(1, reqContent.size(), "requestBody 仅 application/json");
		assertTrue(
				reqContent.path("application/json").path("schema").path("$ref").asText()
						.endsWith("PopularizeFrontCashWithdrawalApplyBody"));
		assertFalse(op.path("requestBody").path("required").asBoolean(), "required=false");
		assertEquals(
				Set.of("money", "pay_type"),
				fieldNames(schemas.path("PopularizeFrontCashWithdrawalApplyBody").path("properties")),
				"请求体 2 键");
		assertEquals(3, reqContent.path("application/json").path("examples").size());

		Set<String> rowKeys =
				fieldNames(schemas.path("PopularizeFrontCashWithdrawalApplyRow").path("properties"));
		assertEquals(
				Set.of(
						"id", "company_id", "user_id", "account_name", "pay_account", "mobile", "money",
						"status", "remarks", "pay_type", "wxa_appid", "created", "updated"),
				rowKeys,
				"data 直接为 13 键行");
		assertFalse(rowKeys.contains("created_date"), "本端无 created_date（区别于提现列表）");
		assertTrue(
				schemas.path("PopularizeFrontCashWithdrawalApplySuccessEnvelope")
						.path("properties").path("data").path("$ref").asText()
						.endsWith("PopularizeFrontCashWithdrawalApplyRow"),
				"data 直接是行，无 total_count/list 包裹");

		assertEquals(
				2, schemas.path("PopularizeFrontCashWithdrawalApplyBizFailData").path("properties").size());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		JsonNode oneOf200 = okContent.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PopularizeFrontCashWithdrawalApplySuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PopularizeFrontCashWithdrawalApplyBizFailEnvelope"));
		assertEquals(5, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}