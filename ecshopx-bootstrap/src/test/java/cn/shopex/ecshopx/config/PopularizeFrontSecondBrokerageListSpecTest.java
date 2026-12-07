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
 * ECX-11429 B级业绩（GET /api/v1/h5app/wxapp/promoter/second/brokerages）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、5 个 query（page/pageSize/promoter_user_id 必填）、无 requestBody、
 * data oneOf 双形态、info 恒 8 键、200 oneOf×2（成功/嵌入 422）、401/403/500。
 */
@SpringBootTest(
		classes = PopularizeFrontSecondBrokerageListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PopularizeFrontSecondBrokerageListSpecTest {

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
	void popularizeFrontSecondBrokerageListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promoter/second/brokerages").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promoter.second.brokerages", op.path("operationId").asText());
		assertEquals("B级业绩", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-推广佣金"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(5, params.size());
		Set<String> required = new LinkedHashSet<>();
		Set<String> optional = new LinkedHashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			(p.path("required").asBoolean() ? required : optional).add(p.path("name").asText());
		}
		assertEquals(Set.of("promoter_user_id", "page", "pageSize"), required, "三个必填");
		assertEquals(Set.of("brokerage_source", "close_type"), optional);

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataSchema =
				schemas.path("PopularizeFrontSecondBrokerageListSuccessEnvelope").path("properties").path("data");
		assertEquals(2, dataSchema.path("oneOf").size(), "data 双形态");
		assertTrue(dataSchema.toString().contains("PopularizeFrontSecondBrokerageBoth"));
		assertTrue(dataSchema.toString().contains("PopularizeFrontBrokerageSegment"));
		assertEquals(
				Set.of("close", "noClose", "info"),
				fieldNames(schemas.path("PopularizeFrontSecondBrokerageBoth").path("properties")));

		JsonNode infoProps = schemas.path("PopularizeFrontSecondBrokerageInfo").path("properties");
		assertEquals(
				Set.of(
						"promoter_mobile", "itemTotalPrice", "rebateTotal", "cashWithdrawalRebate",
						"freezeCashWithdrawalRebate", "hasbeenCashWithdrawalRebate", "noCloseRebate",
						"pointTotal"),
				fieldNames(infoProps),
				"info 恒 8 键");
		assertEquals("string", infoProps.path("promoter_mobile").path("type").asText());
		assertTrue(infoProps.path("promoter_mobile").path("description").asText().contains("不脱敏"));
		assertTrue(
				infoProps.path("hasbeenCashWithdrawalRebate").path("description").asText().contains("可为负"));

		assertEquals(
				2, schemas.path("PopularizeFrontSecondBrokerageParamFailData").path("properties").size());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		JsonNode oneOf200 = okContent.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PopularizeFrontSecondBrokerageListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PopularizeFrontSecondBrokerageParamFailEnvelope"));
		assertEquals(4, okContent.path("examples").size());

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