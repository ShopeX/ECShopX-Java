package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.TurntableController;
import cn.shopex.ecshopx.promotions.service.TurntableFrontDrawResultService;
import cn.shopex.ecshopx.promotions.service.TurntableFrontJoinTurntableService;
import cn.shopex.ecshopx.promotions.service.TurntableFrontLuckyDrawActInfoService;
import cn.shopex.ecshopx.promotions.service.TurntableFrontLuckyDrawLogService;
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
 * ECX-11429 大转盘活动数据（GET /getLuckyDrawData）与抽奖记录（GET /getLuckyDrawLog）：
 * live /v3/api-docs/front 校验 前者 security=[]、data 18 键、奖项脱敏；
 * 后者分组默认 FrontToken、data 直接为数组、行 13 键、status 仅 SUCCESS/GRANT_FAILED、page/page_size 被忽略。
 */
@SpringBootTest(
		classes = PromotionsFrontTurntableSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontTurntableSpecTest {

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
		TurntableController promotionsFrontV1Turntable() {
			return new TurntableController(
					Mockito.mock(TurntableFrontLuckyDrawActInfoService.class),
					Mockito.mock(TurntableFrontLuckyDrawLogService.class),
					Mockito.mock(TurntableFrontJoinTurntableService.class),
					Mockito.mock(TurntableFrontDrawResultService.class),
					new LangueProperties(),
					Mockito.mock(MessageSource.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontTurntableOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotion/getLuckyDrawData").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.getLuckyDrawData", op.path("operationId").asText());
		assertEquals("获取大转盘活动数据", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-大转盘"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");
		assertFalse(op.toString().contains("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 id");
		assertEquals("id", params.get(0).path("name").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "id 必填语义");

		JsonNode schemas = root.path("components").path("schemas");
		Set<String> dataKeys =
				fieldNames(schemas.path("PromotionsFrontLuckyDrawData").path("properties"));
		assertEquals(
				Set.of(
						"id", "company_id", "begin_time", "end_time", "cost_value", "activity_type",
						"activity_name", "activity_template_config", "intro", "limit_total", "limit_day",
						"status", "remain_total", "remain_day", "limit_total_unlimited",
						"limit_day_unlimited", "prize_data", "user_info"),
				dataKeys,
				"data 恒 18 键");
		JsonNode dataProps = schemas.path("PromotionsFrontLuckyDrawData").path("properties");
		assertEquals(3, dataProps.path("status").path("enum").size());
		assertTrue(dataProps.path("remain_total").path("description").asText().contains("null"));
		assertTrue(dataProps.path("user_info").path("description").asText().contains("空数组"));

		Set<String> prizeKeys =
				fieldNames(schemas.path("PromotionsFrontLuckyDrawPrize").path("properties"));
		assertEquals(
				Set.of("prize_id", "prizeId", "sort", "sector_index", "name", "prize_title",
						"type", "prize_type", "value", "prize_value", "backgroundColor", "image"),
				prizeKeys,
				"奖项 12 声明键");
		for (String stripped : Set.of("probability", "prize_probability", "dailyStock", "daily_stock", "stock")) {
			assertFalse(prizeKeys.contains(stripped), "不得暴露 " + stripped);
		}
		assertEquals(
				Set.of("user_id", "company_id", "point"),
				fieldNames(schemas.path("PromotionsFrontLuckyDrawUserInfo").path("properties")));

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, okContent.path("schema").path("oneOf").size());
		assertEquals(4, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 不检查 disabled");
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的抽奖记录（1933）
		JsonNode logOp = root.path("paths").path("/api/v1/h5app/wxapp/promotion/getLuckyDrawLog").path("get");
		assertFalse(logOp.isMissingNode(), "抽奖记录 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.getLuckyDrawLog", logOp.path("operationId").asText());
		assertEquals("获取大转盘抽奖记录", logOp.path("summary").asText());
		assertTrue(logOp.path("security").get(0).has("FrontToken"), "类级 FrontAuth → 分组默认");
		assertTrue(logOp.path("requestBody").isMissingNode());
		Set<String> logParams = new LinkedHashSet<>();
		for (JsonNode p : logOp.path("parameters")) {
			logParams.add(p.path("name").asText());
			if ("id".equals(p.path("name").asText())) {
				assertTrue(p.path("required").asBoolean());
			} else {
				assertTrue(p.path("description").asText().contains("忽略"), "page/page_size 须标注被忽略");
			}
		}
		assertEquals(Set.of("id", "page", "page_size"), logParams);
		JsonNode logData = schemas.path("PromotionsFrontLuckyDrawLogSuccessEnvelope").path("properties").path("data");
		assertEquals("array", logData.path("type").asText(), "data 直接为数组");
		Set<String> logRowKeys =
				fieldNames(schemas.path("PromotionsFrontLuckyDrawLogRow").path("properties"));
		assertEquals(
				Set.of("id", "company_id", "user_id", "prize_title", "prize_type", "prize_value",
						"prize_id", "status", "request_id", "sector_index", "created", "updated", "act_id"),
				logRowKeys,
				"记录行 13 键");
		assertEquals(2, schemas.path("PromotionsFrontLuckyDrawLogRow").path("properties")
				.path("status").path("enum").size(), "仅 SUCCESS/GRANT_FAILED");
		assertEquals(
				2, schemas.path("PromotionsFrontLuckyDrawLogParamFailData").path("properties").size());
		assertEquals(2, logOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertFalse(logOp.path("responses").path("403").isMissingNode());
		assertTrue(logOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(logOp.toString().contains("additionalProp"));

		// 同控制器的登录赠送次数占位端点（1937）
		JsonNode stubOp = root.path("paths").path("/api/v1/h5app/wxapp/promotion/loginaddtimes").path("get");
		assertFalse(stubOp.isMissingNode(), "占位 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.loginaddtimes", stubOp.path("operationId").asText());
		assertEquals("用户登陆赠送抽奖次数", stubOp.path("summary").asText());
		assertTrue(stubOp.path("security").get(0).has("FrontToken"));
		assertTrue(stubOp.path("parameters").isMissingNode() || stubOp.path("parameters").isEmpty(), "无入参");
		assertTrue(stubOp.path("requestBody").isMissingNode());
		assertTrue(stubOp.path("responses").path("200").path("content").isMissingNode(), "200 空响应体，无 content");
		assertFalse(stubOp.path("responses").path("401").isMissingNode());
		assertFalse(stubOp.path("responses").path("403").isMissingNode());
		assertTrue(stubOp.path("responses").path("422").isMissingNode());
		assertFalse(stubOp.toString().contains("additionalProp"));

		// 同控制器的参与大转盘 GET 兼容入口（1955）
		JsonNode joinOp = root.path("paths").path("/api/v1/h5app/wxapp/promotion/turntable").path("get");
		assertFalse(joinOp.isMissingNode(), "参与大转盘 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.turntable.get", joinOp.path("operationId").asText());
		assertEquals("参与大转盘(兼容)", joinOp.path("summary").asText());
		assertTrue(joinOp.path("security").isArray() && joinOp.path("security").size() == 1);
		assertTrue(joinOp.path("security").get(0).has("FrontToken"), "类级 @FrontAuth 沿用分组默认");
		assertTrue(joinOp.path("requestBody").isMissingNode(), "GET 无 requestBody");

		Set<String> joinRequired = new LinkedHashSet<>();
		for (JsonNode p : joinOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertTrue(p.path("required").asBoolean(), "activity_id / requestId 均必填语义");
			joinRequired.add(p.path("name").asText());
		}
		assertEquals(Set.of("activity_id", "requestId"), joinRequired, "GET 分支不认 id / request_id 别名");

		JsonNode joinData = schemas.path("PromotionsFrontTurntableJoinData").path("properties");
		assertEquals(
				Set.of(
						"activityId", "recordId", "requestId", "status", "prizeId", "sectorIndex",
						"prizeType", "prizeTitle", "costPoints", "remainPoints", "isWin", "messageCode"),
				fieldNames(joinData));
		assertEquals(4, joinData.path("status").path("enum").size(), "含 PROCESSING");
		assertTrue(joinData.path("status").path("description").asText().contains("只有 4 键"));
		assertTrue(joinData.path("remainPoints").path("description").asText().contains("条件键"));
		assertTrue(joinData.path("messageCode").path("description").asText().contains("条件键"));
		assertEquals("boolean", joinData.path("isWin").path("type").asText());
		assertEquals("string", joinData.path("prizeId").path("type").asText());
		assertEquals(4, joinData.path("prizeType").path("enum").size());
		assertEquals(
				2, schemas.path("PromotionsFrontTurntableJoinParamFailData").path("properties").size());
		assertEquals(
				2, schemas.path("PromotionsFrontTurntableJoinBizFailData").path("properties").size());

		assertEquals(3, joinOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertEquals(7, joinOp.path("responses").path("200").path("content")
				.path("application/json").path("examples").size());
		assertFalse(joinOp.path("responses").path("401").isMissingNode());
		assertFalse(joinOp.path("responses").path("403").isMissingNode());
		assertFalse(joinOp.path("responses").path("500").isMissingNode());
		assertTrue(joinOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(joinOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(joinOp.path("description").asText().contains("副作用（GET 但有写）"));
		assertFalse(joinOp.toString().contains("additionalProp"));

		// 同控制器的参与大转盘 POST 入口（1956）：@FlexibleBody 操作级 requestBody
		JsonNode postOp = root.path("paths").path("/api/v1/h5app/wxapp/promotion/turntable").path("post");
		assertFalse(postOp.isMissingNode(), "参与大转盘 POST operation 应存在");
		assertEquals("h5app.wxapp.promotion.turntable.post", postOp.path("operationId").asText());
		assertEquals("参与大转盘", postOp.path("summary").asText());
		assertTrue(postOp.path("security").get(0).has("FrontToken"));

		JsonNode rb = postOp.path("requestBody");
		assertFalse(rb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertFalse(rb.path("required").asBoolean(), "required=false");
		JsonNode rbContent = rb.path("content");
		assertEquals(Set.of("application/json"), fieldNames(rbContent), "不得残留 multipart/form 通道");
		assertTrue(rbContent.path("application/json").path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontTurntableJoinBody"));
		assertEquals(2, rbContent.path("application/json").path("examples").size());
		assertEquals(
				Set.of("activity_id", "id", "requestId", "request_id"),
				fieldNames(schemas.path("PromotionsFrontTurntableJoinBody").path("properties")));

		Set<String> postQuery = new LinkedHashSet<>();
		for (JsonNode p : postOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "query 通道均可选");
			postQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("activity_id", "id", "requestId", "request_id"), postQuery, "双通道等价 query");

		// 与 GET 复用同一组响应 schema
		assertTrue(postOp.path("responses").path("200").path("content").path("application/json")
				.path("schema").path("oneOf").toString().contains("PromotionsFrontTurntableJoinSuccessEnvelope"));
		assertEquals(3, postOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf").size());
		assertEquals(7, postOp.path("responses").path("200").path("content")
				.path("application/json").path("examples").size());
		assertFalse(postOp.path("responses").path("401").isMissingNode());
		assertFalse(postOp.path("responses").path("403").isMissingNode());
		assertFalse(postOp.path("responses").path("500").isMissingNode());
		assertTrue(postOp.path("responses").path("400").isMissingNode(), "required=false，非法 JSON 不产生真实 400");
		assertTrue(postOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(postOp.path("description").asText().contains("body 覆盖同名 query"));
		assertFalse(postOp.toString().contains("additionalProp"));

		// 同控制器的抽奖结果查询（1957）：只读，复用抽奖响应 schema
		JsonNode resultOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/turntable/result").path("get");
		assertFalse(resultOp.isMissingNode(), "抽奖结果查询 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.turntable.result", resultOp.path("operationId").asText());
		assertEquals("抽奖结果查询", resultOp.path("summary").asText());
		assertTrue(resultOp.path("security").get(0).has("FrontToken"));
		assertTrue(resultOp.path("requestBody").isMissingNode());

		Set<String> resultQuery = new LinkedHashSet<>();
		for (JsonNode p : resultOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "二者至少给一个，单独均可选");
			resultQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("requestId", "recordId"), resultQuery);
		assertTrue(resultOp.path("description").asText().contains("不回退 requestId"));
		assertTrue(resultOp.path("description").asText().contains("本端点只读"));

		JsonNode resultOneOf = resultOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf");
		assertEquals(3, resultOneOf.size());
		assertTrue(resultOneOf.toString().contains("PromotionsFrontTurntableJoinSuccessEnvelope"), "复用抽奖成功信封");
		assertTrue(resultOneOf.toString().contains("PromotionsFrontTurntableResultParamFailEnvelope"));
		assertTrue(resultOneOf.toString().contains("PromotionsFrontTurntableJoinBizFailEnvelope"));
		assertEquals(5, resultOp.path("responses").path("200").path("content")
				.path("application/json").path("examples").size());
		assertEquals(
				2, schemas.path("PromotionsFrontTurntableResultParamFailData").path("properties").size());
		assertFalse(resultOp.path("responses").path("401").isMissingNode());
		assertFalse(resultOp.path("responses").path("403").isMissingNode());
		assertFalse(resultOp.path("responses").path("500").isMissingNode());
		assertTrue(resultOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(resultOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(resultOp.toString().contains("additionalProp"));

		// 同控制器的大转盘配置占位端点（1958）
		JsonNode cfgOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/turntableconfig").path("get");
		assertFalse(cfgOp.isMissingNode(), "配置占位 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.turntableconfig", cfgOp.path("operationId").asText());
		assertEquals("获取大转盘配置", cfgOp.path("summary").asText());
		assertTrue(cfgOp.path("security").isArray() && cfgOp.path("security").size() == 1);
		assertTrue(cfgOp.path("security").get(0).has("FrontToken"), "类级 @FrontAuth，无方法级覆盖");
		assertTrue(cfgOp.path("parameters").isMissingNode() || cfgOp.path("parameters").isEmpty(), "无入参");
		assertTrue(cfgOp.path("requestBody").isMissingNode());
		assertTrue(cfgOp.path("responses").path("200").path("content").isMissingNode(), "200 空响应体，无 content");
		assertFalse(cfgOp.path("responses").path("401").isMissingNode());
		assertFalse(cfgOp.path("responses").path("403").isMissingNode());
		assertTrue(cfgOp.path("responses").path("422").isMissingNode(), "占位实现无业务失败");
		assertTrue(cfgOp.path("responses").path("500").isMissingNode(), "方法体不抛异常");
		assertTrue(cfgOp.path("description").asText().contains("占位实现"));
		assertFalse(cfgOp.toString().contains("additionalProp"));

		// promotiontest 兼容入口（1965）：与 /promotion/getLuckyDrawData 同实现、同响应 schema
		JsonNode testOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotiontest/turntableconfig").path("get");
		assertFalse(testOp.isMissingNode(), "promotiontest GET operation 应存在");
		assertEquals("h5app.wxapp.promotiontest.turntableconfig", testOp.path("operationId").asText());
		assertEquals("获取大转盘活动数据（promotiontest）", testOp.path("summary").asText());
		assertTrue(testOp.path("security").isArray());
		assertEquals(0, testOp.path("security").size(), "方法级 @FrontNoAuth → security=[]");
		assertTrue(testOp.path("requestBody").isMissingNode());
		assertEquals(1, testOp.path("parameters").size());
		assertEquals("id", testOp.path("parameters").get(0).path("name").asText());
		assertTrue(testOp.path("parameters").get(0).path("required").asBoolean(), "id 必填语义");
		assertTrue(testOp.path("description").asText().contains("完全同一实现"));

		JsonNode testOneOf = testOp.path("responses").path("200").path("content")
				.path("application/json").path("schema").path("oneOf");
		assertEquals(3, testOneOf.size());
		assertTrue(testOneOf.toString().contains("PromotionsFrontLuckyDrawDataSuccessEnvelope"), "复用活动数据信封");
		assertTrue(testOneOf.toString().contains("PromotionsFrontLuckyDrawDataParamFailEnvelope"));
		assertTrue(testOneOf.toString().contains("PromotionsFrontLuckyDrawDataBizFailEnvelope"));
		assertEquals(4, testOp.path("responses").path("200").path("content")
				.path("application/json").path("examples").size());
		assertFalse(testOp.path("responses").path("401").isMissingNode());
		assertFalse(testOp.path("responses").path("500").isMissingNode());
		assertTrue(testOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(testOp.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(testOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(testOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}