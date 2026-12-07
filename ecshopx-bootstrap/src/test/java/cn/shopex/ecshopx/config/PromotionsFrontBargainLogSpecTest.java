package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.UserBargainsController;
import cn.shopex.ecshopx.promotions.service.bargain.UserBargainCreateBargainLogService;
import cn.shopex.ecshopx.promotions.service.bargain.UserBargainCreateUserBargainService;
import cn.shopex.ecshopx.promotions.service.bargain.UserBargainFriendWxaCodeService;
import cn.shopex.ecshopx.promotions.service.bargain.UserBargainGetUserBargainService;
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
 * ECX-11429 砍价助力（POST /api/v1/h5app/wxapp/promotion/bargainlog）：live /v3/api-docs/front 校验
 * 方法级 @FrontAuth → 分组默认 FrontToken、操作级 requestBody 2 键（@FlexibleBody Map 隐藏）、
 * data 恒 12 键、200 oneOf×2（成功/嵌入 422）、401/403/500。
 */
@SpringBootTest(
		classes = PromotionsFrontBargainLogSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontBargainLogSpecTest {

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
		UserBargainsController promotionsFrontV1UserBargains() {
			return new UserBargainsController(
					Mockito.mock(UserBargainCreateBargainLogService.class),
					Mockito.mock(UserBargainCreateUserBargainService.class),
					Mockito.mock(UserBargainFriendWxaCodeService.class),
					Mockito.mock(UserBargainGetUserBargainService.class),
					Mockito.mock(MessageSource.class),
					new LangueProperties(),
					Mockito.mock(CompanyLanguageResolver.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontBargainLogOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotion/bargainlog").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.promotion.bargainlog", op.path("operationId").asText());
		assertEquals("砍价助力", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-砍价"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(
				op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode reqContent = op.path("requestBody").path("content");
		assertEquals(1, reqContent.size(), "requestBody 仅 application/json");
		assertTrue(reqContent.path("application/json").path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontBargainLogBody"));
		assertFalse(op.path("requestBody").path("required").asBoolean());
		assertEquals(
				Set.of("bargain_id", "user_id"),
				fieldNames(schemas.path("PromotionsFrontBargainLogBody").path("properties")),
				"请求体 2 业务键");
		assertTrue(
				schemas.path("PromotionsFrontBargainLogBody").path("properties")
						.path("user_id").path("description").asText().contains("被助力"),
				"user_id 须说明是被助力发起人");
		assertEquals(2, reqContent.path("application/json").path("examples").size());

		assertEquals(
				Set.of(
						"bargain_log_id", "company_id", "authorizer_appid", "wxa_appid", "bargain_id",
						"user_id", "open_id", "nickname", "headimgurl", "cutdown_num", "created", "updated"),
				fieldNames(schemas.path("PromotionsFrontBargainLogRow").path("properties")),
				"data 恒 12 键");
		assertEquals(
				2, schemas.path("PromotionsFrontBargainLogBizFailData").path("properties").size());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		JsonNode oneOf200 = okContent.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PromotionsFrontBargainLogSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PromotionsFrontBargainLogBizFailEnvelope"));
		assertEquals(4, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的砍价详情（1959）：类级 @FrontNoAuth → security=[]
		JsonNode detailOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/userbargain").path("get");
		assertFalse(detailOp.isMissingNode(), "砍价详情 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.userbargain.get", detailOp.path("operationId").asText());
		assertEquals("砍价详情", detailOp.path("summary").asText());
		assertTrue(detailOp.path("security").isArray());
		assertEquals(0, detailOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(detailOp.path("requestBody").isMissingNode(), "GET 无 requestBody");

		Set<String> detailQuery = new LinkedHashSet<>();
		Set<String> detailHeader = new LinkedHashSet<>();
		Set<String> detailRequired = new LinkedHashSet<>();
		for (JsonNode p : detailOp.path("parameters")) {
			("header".equals(p.path("in").asText()) ? detailHeader : detailQuery).add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				detailRequired.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("bargain_id", "user_id", "has_order", "appid", "company_id"), detailQuery);
		assertEquals(Set.of("authorizer-appid", "Accept-Language"), detailHeader);
		assertEquals(Set.of("bargain_id"), detailRequired);

		assertEquals(
				Set.of("bargain_info", "user_bargain_info", "user_info", "bargain_log", "bargain_order"),
				fieldNames(schemas.path("PromotionsFrontUserBargainDetailData").path("properties")));
		assertEquals(24, schemas.path("PromotionsFrontUserBargainInfo").path("properties").size());
		assertTrue(schemas.path("PromotionsFrontUserBargainInfo").path("properties")
				.path("left_micro_second").path("description").asText().contains("已过期为负"));
		JsonNode ubRow = schemas.path("PromotionsFrontUserBargainRow").path("properties");
		assertEquals(14, ubRow.size());
		assertEquals("integer", ubRow.path("mkt_price").path("type").asText(), "详情保持原生数值，不转字符串");
		assertEquals("boolean", ubRow.path("is_ordered").path("type").asText());
		assertEquals(12, schemas.path("PromotionsFrontUserBargainWechatUser").path("properties").size());
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PromotionsFrontUserBargainLogPage").path("properties")));
		assertTrue(schemas.path("PromotionsFrontUserBargainLogPage").path("properties")
				.path("list").path("description").asText().contains("条件键"));
		assertEquals(
				Set.of("order_id", "order_status"),
				fieldNames(schemas.path("PromotionsFrontUserBargainOrderSnapshot").path("properties")));
		assertEquals(38, schemas.path("PromotionsFrontUserBargainOrder").path("properties").size());
		assertEquals(3, schemas.path("PromotionsFrontUserBargainDetailData").path("properties")
				.path("bargain_order").path("oneOf").size(), "布尔 false / 2 键快照 / 38 键订单");
		assertTrue(schemas.path("PromotionsFrontUserBargainDetailData").path("properties")
				.path("bargain_order").path("oneOf").toString().contains("boolean"));
		assertEquals(
				2, schemas.path("PromotionsFrontUserBargainDetailBizFailData").path("properties").size());

		JsonNode detailOk = detailOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, detailOk.path("schema").path("oneOf").size());
		assertEquals(6, detailOk.path("examples").size());
		assertFalse(detailOp.path("responses").path("401").isMissingNode());
		assertFalse(detailOp.path("responses").path("500").isMissingNode());
		assertTrue(detailOp.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(detailOp.path("responses").path("400").isMissingNode(), "类级 badRequest=NONE 且本方法不抛 BadRequest");
		assertTrue(detailOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(detailOp.toString().contains("additionalProp"));

		// 同控制器的参与砍价 POST（1960）：方法级 @FrontAuth + 操作级 requestBody
		JsonNode createOp =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/userbargain").path("post");
		assertFalse(createOp.isMissingNode(), "参与砍价 POST operation 应存在");
		assertEquals("h5app.wxapp.promotion.userbargain.post", createOp.path("operationId").asText());
		assertEquals("参与砍价", createOp.path("summary").asText());
		assertTrue(createOp.path("security").isArray() && createOp.path("security").size() == 1);
		assertTrue(createOp.path("security").get(0).has("FrontToken"), "方法级 @FrontAuth 覆盖类级 @FrontNoAuth");

		JsonNode createRb = createOp.path("requestBody");
		assertFalse(createRb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertFalse(createRb.path("required").asBoolean(), "required=false");
		assertEquals(Set.of("application/json"), fieldNames(createRb.path("content")));
		assertTrue(createRb.path("content").path("application/json").path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontUserBargainCreateBody"));
		assertEquals(
				Set.of("bargain_id"),
				fieldNames(schemas.path("PromotionsFrontUserBargainCreateBody").path("properties")));
		Set<String> createQuery = new LinkedHashSet<>();
		for (JsonNode p : createOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			createQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("bargain_id"), createQuery, "双通道等价 query");

		JsonNode createRow = schemas.path("PromotionsFrontUserBargainCreateRow").path("properties");
		assertEquals(14, createRow.size());
		assertEquals("string", createRow.path("company_id").path("type").asText(), "POST 字符串化");
		assertEquals("string", createRow.path("mkt_price").path("type").asText());
		assertEquals("string", createRow.path("created").path("type").asText());
		assertEquals("boolean", createRow.path("is_ordered").path("type").asText(), "is_ordered 仍为布尔");
		assertEquals(
				2, schemas.path("PromotionsFrontUserBargainCreateBizFailData").path("properties").size());

		JsonNode createOk = createOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, createOk.path("schema").path("oneOf").size());
		assertEquals(5, createOk.path("examples").size());
		assertFalse(createOp.path("responses").path("401").isMissingNode());
		assertFalse(createOp.path("responses").path("403").isMissingNode());
		assertFalse(createOp.path("responses").path("500").isMissingNode());
		assertTrue(createOp.path("responses").path("400").isMissingNode(), "类级 badRequest=NONE 且不抛 BadRequest");
		assertTrue(createOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(createOp.path("description").asText().contains("幂等"));
		assertFalse(createOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}