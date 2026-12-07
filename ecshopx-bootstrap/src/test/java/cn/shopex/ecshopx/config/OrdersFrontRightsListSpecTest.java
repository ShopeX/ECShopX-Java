package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.RightsController;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsCodeService;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsLogListService;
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
 * ECX-11429 权益列表（GET /api/v1/h5app/wxapp/rights）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken（类级 @FrontAuth）、page/pageSize 必填 + valid 可选共 3 参数、无 requestBody、
 * data {total_count,list}（行 allOf 后台 OrdersRightsListRow 21 声明键 + order_id String 覆写）、
 * 早退 {list:[],total_count:[]} 信封、200 oneOf×3、401/403/500。
 */
@SpringBootTest(
		classes = OrdersFrontRightsListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontRightsListSpecTest {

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
		RightsController ordersFrontV1Rights() {
			return new RightsController(
					Mockito.mock(RightsFrontWxappGetRightsListService.class),
					Mockito.mock(RightsFrontWxappGetRightsDetailService.class),
					Mockito.mock(RightsFrontWxappGetRightsLogListService.class),
					Mockito.mock(RightsFrontWxappGetRightsCodeService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontRightsListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/rights").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.rights", op.path("operationId").asText());
		assertEquals("权益列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-权益"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "page/pageSize/valid");
		int requiredCount = 0;
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			if (p.path("required").asBoolean()) {
				requiredCount++;
			}
		}
		assertEquals(2, requiredCount, "page/pageSize 必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(2, schemas.path("OrdersFrontRightsListData").path("properties").size(), "data 恒 total_count/list");
		JsonNode row = schemas.path("OrdersFrontRightsListRow");
		JsonNode allOf = row.path("allOf");
		assertEquals(2, allOf.size(), "allOf 基底 + order_id 覆写段");
		assertTrue(allOf.get(0).path("$ref").asText().contains("OrdersRightsListRow"));
		assertEquals(21, schemas.path("OrdersRightsListRow").path("properties").size(), "基底 21 声明键（复用后台）");
		assertEquals("string", allOf.get(1).path("properties").path("order_id").path("type").asText(), "order_id String 覆写");

		assertEquals(2, schemas.path("OrdersFrontRightsListEarlyEmptyData").path("properties").size(), "早退 2 键");
		assertEquals("array", schemas.path("OrdersFrontRightsListEarlyEmptyData").path("properties")
				.path("total_count").path("type").asText(), "早退 total_count 空数组");
		assertEquals(2, schemas.path("OrdersFrontRightsListParam400Data").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontRightsListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontRightsListEarlyEmptyEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontRightsListParam400Envelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("success-early-empty"), "早退形态");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}