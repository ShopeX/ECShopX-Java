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
 * ECX-11429 任务佣金日志（GET /api/v1/h5app/wxapp/promoter/taskBrokerage/logs）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、6 个 query（page/pageSize 必填）、无 requestBody、
 * data 恒 2 键、行 18 声明键（含 username/avatar）、200 oneOf×2（成功/嵌入 422）、401/403/500。
 */
@SpringBootTest(
		classes = PopularizeFrontTaskBrokerageLogsSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PopularizeFrontTaskBrokerageLogsSpecTest {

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
	void popularizeFrontTaskBrokerageLogsOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promoter/taskBrokerage/logs").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promoter.taskbrokerage.logs", op.path("operationId").asText());
		assertEquals("任务佣金日志", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-推广佣金"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(6, params.size());
		Set<String> required = new LinkedHashSet<>();
		Set<String> optional = new LinkedHashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			(p.path("required").asBoolean() ? required : optional).add(p.path("name").asText());
		}
		assertEquals(Set.of("page", "pageSize"), required);
		assertEquals(Set.of("status", "plan_date", "time_start", "time_end"), optional);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PopularizeFrontTaskBrokerageLogsData").path("properties")),
				"data 恒 2 键");
		Set<String> rowKeys =
				fieldNames(schemas.path("PopularizeFrontTaskBrokerageLogsRow").path("properties"));
		assertEquals(
				Set.of(
						"id", "item_id", "user_id", "order_id", "buy_user_id", "company_id", "item_name",
						"item_spec_desc", "price", "num", "status", "plan_date", "created", "updated",
						"promoter_mobile", "buy_mobile", "username", "avatar"),
				rowKeys,
				"行 18 声明键");
		JsonNode rowProps = schemas.path("PopularizeFrontTaskBrokerageLogsRow").path("properties");
		assertTrue(rowProps.path("promoter_mobile").path("description").asText().contains("不脱敏"));
		assertTrue(rowProps.path("username").path("description").asText().contains("条件键"));
		assertEquals(3, rowProps.path("status").path("enum").size());

		assertEquals(
				2, schemas.path("PopularizeFrontTaskBrokerageLogsParamFailData").path("properties").size());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		JsonNode oneOf200 = okContent.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PopularizeFrontTaskBrokerageLogsSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PopularizeFrontTaskBrokerageLogsParamFailEnvelope"));
		assertEquals(3, okContent.path("examples").size());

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