package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.mcp.McpModuleConfiguration;
import cn.shopex.ecshopx.orders.api.front.v1.WxappTradeRateController;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateAddRateService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRatePraiseCheckService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRatePraiseNumService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRatePraiseService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRatePraiseStatusService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateReplyListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateReplyRateService;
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
 * ECX-11429 评价详情（GET /api/v1/h5app/wxapp/order/rate/detail/{rate_id}）：live /v3/api-docs/front 校验
 * 公开面 security=[]（@FrontNoAuth）、path rate_id 必填 + 匿名链 4 可选参数、无 requestBody、
 * data 双形态（24 键详情 / 查无 5 键兜底）、200 oneOf 成功/兜底/嵌入 400、401（401001/401002）/500、无 403。
 */
@SpringBootTest(
		classes = OrdersFrontRateListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontRateListSpecTest {

	@Configuration
	@EnableAutoConfiguration(
			exclude = {
				DataSourceAutoConfiguration.class,
				DataSourceTransactionManagerAutoConfiguration.class,
				HibernateJpaAutoConfiguration.class,
				SecurityAutoConfiguration.class,
				UserDetailsServiceAutoConfiguration.class,
				McpModuleConfiguration.class
			})
	@Import(OpenApiConfig.class)
	static class MiniConfig {
		@Bean
		WxappTradeRateController ordersFrontV1WxappTradeRate() {
			return new WxappTradeRateController(
					Mockito.mock(WxappTradeRateAddRateService.class),
					Mockito.mock(WxappTradeRateDetailService.class),
					Mockito.mock(WxappTradeRateListService.class),
					Mockito.mock(WxappTradeRatePraiseService.class),
					Mockito.mock(WxappTradeRatePraiseCheckService.class),
					Mockito.mock(WxappTradeRatePraiseNumService.class),
					Mockito.mock(WxappTradeRatePraiseStatusService.class),
					Mockito.mock(WxappTradeRateReplyRateService.class),
					Mockito.mock(WxappTradeRateReplyListService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontRateListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/order/rate/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.order.rate.list", op.path("operationId").asText());
		assertEquals("评价列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-评价"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		JsonNode params = op.path("parameters");
		assertEquals(11, params.size(), "item_id/page/pageSize/order_type/sort/has_pic/lexicon_id + 匿名链 4");
		assertEquals("item_id", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean());
		assertTrue(params.toString().contains("authorizer-appid"));
		assertTrue(params.toString().contains("order_type"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(2, schemas.path("OrdersFrontRateListData").path("properties").size(), "data 恒 total_count/list");
		assertEquals(24, schemas.path("OrdersFrontRateListRow").path("properties").size(), "行 24 键");
		assertTrue(schemas.path("OrdersFrontRateListRow").path("properties").has("is_top"));
		assertEquals(1, schemas.path("OrdersFrontRateListReply").path("properties").size(), "reply 恒 total_count");
		assertEquals("array", schemas.path("OrdersFrontRateListEmptyArray").path("type").asText(), "空数组形态");
		assertEquals(2, schemas.path("OrdersFrontRateListParam400Data").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontRateListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontRateListEmptyEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontRateListParam400Envelope"));

		JsonNode examples200 =
				op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples200.has("success-empty"), "商品查无 [] 形态");
		assertTrue(examples200.has("fail-param"), "嵌入 400 形态");

		JsonNode r401 = op.path("responses").path("401");
		assertTrue(r401.path("content").path("application/json").path("schema").toString()
				.contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(r401.path("content").path("application/json").path("examples").has("disabled"), "禁用 JWT 401002");
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 无真实 403");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败信封");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		JsonNode summary = root.path("paths").path("/api/v1/h5app/wxapp/order/rate/summary").path("get");
		assertFalse(summary.isMissingNode(), "GET /rate/summary 应存在");
		assertEquals("h5app.wxapp.order.rate.summary", summary.path("operationId").asText());
		assertTrue(summary.path("security").isArray() && summary.path("security").isEmpty());
	}
}