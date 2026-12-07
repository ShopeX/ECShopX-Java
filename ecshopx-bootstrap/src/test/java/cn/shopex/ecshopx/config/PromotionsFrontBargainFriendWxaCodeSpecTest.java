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
 * ECX-11429 砍价分享码（GET /api/v1/h5app/wxapp/promotion/bargainfriendwxappcode）：live /v3/api-docs/front 校验
 * 方法级 @FrontAuth 覆盖类级 @FrontNoAuth → 分组默认 FrontToken、仅 bargain_id 必填 query、无 requestBody、
 * data 恒 1 键 base64Image、200 oneOf×4（成功/字段校验/参数/微信侧）、401/403/500。
 */
@SpringBootTest(
		classes = PromotionsFrontBargainFriendWxaCodeSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontBargainFriendWxaCodeSpecTest {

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
	void promotionsFrontBargainFriendWxaCodeOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/h5app/wxapp/promotion/bargainfriendwxappcode").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.bargainfriendwxappcode", op.path("operationId").asText());
		assertEquals("砍价分享码", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-砍价"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "方法级 FrontAuth → 分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 bargain_id");
		assertEquals("bargain_id", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "bargain_id 必填");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataProps = schemas.path("PromotionsFrontBargainFriendWxaCodeData").path("properties");
		assertEquals(Set.of("base64Image"), fieldNames(dataProps), "data 恒 1 键");
		assertEquals("string", dataProps.path("base64Image").path("type").asText());
		assertTrue(dataProps.path("base64Image").path("description").asText().contains("image/jpg"));

		JsonNode fieldFail =
				schemas.path("PromotionsFrontBargainFriendWxaCodeFieldFailData").path("properties");
		assertEquals(Set.of("message", "errors", "status_code"), fieldNames(fieldFail), "字段失败含 errors");
		assertEquals("object", fieldFail.path("errors").path("type").asText());
		assertEquals(
				Set.of("message", "status_code"),
				fieldNames(schemas.path("PromotionsFrontBargainFriendWxaCodeParamFailData").path("properties")),
				"参数失败无 errors");
		assertEquals(
				Set.of("message", "status_code"),
				fieldNames(schemas.path("PromotionsFrontBargainFriendWxaCodeBizFailData").path("properties")));

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(4, okContent.path("schema").path("oneOf").size());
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