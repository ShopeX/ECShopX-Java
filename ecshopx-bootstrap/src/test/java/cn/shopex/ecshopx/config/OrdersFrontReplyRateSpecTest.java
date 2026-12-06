package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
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
 * ECX-11429 评价回复（POST /api/v1/h5app/wxapp/order/replyRate）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、操作级 requestBody 三 mediaType（rate_id/content/operator_id 3 键 2 必填）、
 * data 恒 10 键新建回复行（seller/buyer 双分支）、
 * 200 oneOf 成功/嵌入 400/嵌入 422、401/403（拦截器禁用）/500。
 */
@SpringBootTest(
		classes = OrdersFrontReplyRateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontReplyRateSpecTest {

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
	void ordersFrontReplyRateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/order/replyRate").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.order.replyRate", op.path("operationId").asText());
		assertEquals("评价回复", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-评价"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode requestBody = op.path("requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "rate_id/content 必填 → requestBody required");
		JsonNode content = requestBody.path("content");
		assertEquals(3, content.size(), "三 mediaType");
		assertTrue(content.path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFrontReplyRateBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFrontReplyRateBody");
		assertEquals(3, body.path("properties").size(), "body rate_id/content/operator_id");
		assertEquals(2, body.path("required").size(), "rate_id/content 必填");
		assertTrue(body.toString().contains("operator_id"), "operator_id 键存在");

		assertEquals(10, schemas.path("OrdersFrontReplyRateData").path("properties").size(), "回复行 10 键");
		assertEquals(2, schemas.path("OrdersFrontReplyRateParam400Data").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontReplyRateBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontReplyRateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontReplyRateParam400Envelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontReplyRateBizFailEnvelope"));

		JsonNode examples200 =
				op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples200.has("success-buyer"), "buyer 分支形态");
		assertTrue(examples200.has("success-seller"), "seller 分支形态");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}