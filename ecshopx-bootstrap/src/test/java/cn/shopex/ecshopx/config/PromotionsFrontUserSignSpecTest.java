package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.promotions.api.front.v1.UserSignController;
import cn.shopex.ecshopx.promotions.service.usersign.UserSignFrontSignInService;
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
 * ECX-11429 用户签到（POST /api/v1/h5app/wxapp/sign）：live /v3/api-docs/front 校验
 * 类级 @FrontAuth → 分组默认 FrontToken、无入参无 requestBody、
 * 两种成功形态（命中规则无 data 键 / 未命中 data={}）、嵌入 400 与 422、401/403/500。
 */
@SpringBootTest(
		classes = PromotionsFrontUserSignSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontUserSignSpecTest {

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
		UserSignController promotionsFrontV1UserSign() {
			return new UserSignController(Mockito.mock(UserSignFrontSignInService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontUserSignOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/sign").path("post");
		assertFalse(op.isMissingNode(), "用户签到 POST operation 应存在");
		assertEquals("h5app.wxapp.sign.post", op.path("operationId").asText());
		assertEquals("用户签到", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-用户签到"));

		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"), "类级 @FrontAuth 沿用分组默认");
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode(), "无 body");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("code", "msg"),
				fieldNames(schemas.path("PromotionsFrontUserSignRewardedSuccessEnvelope").path("properties")),
				"命中规则时 data 键被 NON_NULL 省略");
		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("PromotionsFrontUserSignNoRuleSuccessEnvelope").path("properties")));
		assertTrue(schemas.path("PromotionsFrontUserSignEmptyData").path("properties").isMissingNode()
				|| schemas.path("PromotionsFrontUserSignEmptyData").path("properties").isEmpty(), "空对象无键");
		assertEquals(
				2, schemas.path("PromotionsFrontUserSignParamFailData").path("properties").size());
		assertEquals(
				2, schemas.path("PromotionsFrontUserSignBizFailData").path("properties").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(4, ok.path("schema").path("oneOf").size(), "两种成功 + 400 + 422");
		assertEquals(5, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(op.path("description").asText().contains("不带 company_id"));
		assertTrue(op.path("description").asText().contains("任何失败都回滚签到记录"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的签到周列表（1967）：与 POST /sign 同实现，GET 但写库
		JsonNode weeklyOp = root.path("paths").path("/api/v1/h5app/wxapp/sign/weekly/list").path("get");
		assertFalse(weeklyOp.isMissingNode(), "签到周列表 GET operation 应存在");
		assertEquals("h5app.wxapp.sign.weekly.list", weeklyOp.path("operationId").asText());
		assertEquals("签到周列表", weeklyOp.path("summary").asText());
		assertTrue(weeklyOp.path("security").get(0).has("FrontToken"));
		assertTrue(weeklyOp.path("parameters").isMissingNode() || weeklyOp.path("parameters").isEmpty());
		assertTrue(weeklyOp.path("requestBody").isMissingNode());
		assertTrue(weeklyOp.path("description").asText().contains("不是只读接口"));
		assertTrue(weeklyOp.path("description").asText().contains("副作用（GET 但有写"));

		JsonNode weeklyOk = weeklyOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(4, weeklyOk.path("schema").path("oneOf").size());
		assertTrue(weeklyOk.path("schema").path("oneOf").toString()
				.contains("PromotionsFrontUserSignRewardedSuccessEnvelope"), "复用签到成功信封");
		assertTrue(weeklyOk.path("schema").path("oneOf").toString()
				.contains("PromotionsFrontUserSignNoRuleSuccessEnvelope"));
		assertEquals(4, weeklyOk.path("examples").size());
		assertFalse(weeklyOp.path("responses").path("401").isMissingNode());
		assertFalse(weeklyOp.path("responses").path("403").isMissingNode());
		assertFalse(weeklyOp.path("responses").path("500").isMissingNode());
		assertTrue(weeklyOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(weeklyOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(weeklyOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}