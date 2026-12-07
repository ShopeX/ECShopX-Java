package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.popularize.api.front.v1.PromoterController;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.popularize.service.PopularizeSettingSaveService;
import cn.shopex.ecshopx.popularize.service.PromoterChangePromoterService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontChildrenPromoterListService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontGetPromoterGoodsService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontGetPromoterInfoService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontGetPromoterQrcodeService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontIndexCountService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontNewQrcodePngService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontPromoterChildrenListService;
import cn.shopex.ecshopx.popularize.service.PromoterFrontQrcodePngService;
import cn.shopex.ecshopx.popularize.service.PromoterRelGoodsService;
import cn.shopex.ecshopx.popularize.service.PromoterUpdateInfoService;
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
 * ECX-11429 下级列表（GET /api/v1/h5app/wxapp/promoter/children）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、7 个 query（含被忽略的 userName/mobile/shopName）、无 requestBody、
 * data oneOf 三 schema（三段/双段/单段）、行 23 声明键、200 oneOf×2（成功/嵌入 400）、401/403/500。
 */
@SpringBootTest(
		classes = PopularizeFrontPromoterChildrenListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PopularizeFrontPromoterChildrenListSpecTest {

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
		PromoterController popularizeFrontV1Promoter() {
			return new PromoterController(
					Mockito.mock(PromoterChangePromoterService.class),
					Mockito.mock(PromoterRelGoodsService.class),
					Mockito.mock(PromoterUpdateInfoService.class),
					Mockito.mock(PromoterFrontChildrenPromoterListService.class),
					Mockito.mock(PromoterFrontPromoterChildrenListService.class),
					Mockito.mock(PopularizeSettingSaveService.class),
					Mockito.mock(MemberAccountService.class),
					Mockito.mock(PromoterFrontIndexCountService.class),
					Mockito.mock(PromoterFrontGetPromoterInfoService.class),
					Mockito.mock(PromoterFrontGetPromoterGoodsService.class),
					Mockito.mock(PromoterFrontNewQrcodePngService.class),
					Mockito.mock(PromoterFrontGetPromoterQrcodeService.class),
					Mockito.mock(PromoterFrontQrcodePngService.class),
					new LangueProperties(),
					false);
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void popularizeFrontPromoterChildrenListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promoter/children").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promoter.children", op.path("operationId").asText());
		assertEquals("下级列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-推广员"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(7, params.size(), "7 个 query（HttpServletRequest 隐藏）");
		Set<String> paramNames = new LinkedHashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "全部可选");
			paramNames.add(p.path("name").asText());
		}
		assertEquals(
				Set.of("page", "pageSize", "buy_type", "isBuy", "userName", "mobile", "shopName"),
				paramNames);

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataSchema =
				schemas.path("PopularizeFrontPromoterChildrenListSuccessEnvelope").path("properties").path("data");
		assertEquals(3, dataSchema.path("oneOf").size(), "data 三 schema 覆盖四形态");
		assertTrue(dataSchema.toString().contains("PopularizeFrontPromoterChildrenAll"));
		assertTrue(dataSchema.toString().contains("PopularizeFrontPromoterChildrenPair"));
		assertTrue(dataSchema.toString().contains("PopularizeFrontPromoterChildrenSegment"));
		assertEquals(
				Set.of("buy", "not_buy", "all"),
				fieldNames(schemas.path("PopularizeFrontPromoterChildrenAll").path("properties")));
		assertEquals(
				Set.of("buy", "not_buy"),
				fieldNames(schemas.path("PopularizeFrontPromoterChildrenPair").path("properties")));
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PopularizeFrontPromoterChildrenSegment").path("properties")));

		assertEquals(
				Set.of(
						"username", "mobile", "relationship_depth", "id", "promoter_id", "company_id",
						"user_id", "pid", "grade_level", "shop_status", "is_promoter", "disabled",
						"is_buy", "created", "identity_id", "pmobile", "children_count", "bind_date",
						"promoter_grade_name", "is_open_promoter_grade", "nickname", "headimgurl",
						"region_mobile", "identity_name"),
				fieldNames(schemas.path("PopularizeFrontPromoterChildrenRow").path("properties")),
				"行 23 声明键（22 基础 + 条件 identity_name）");
		JsonNode rowProps = schemas.path("PopularizeFrontPromoterChildrenRow").path("properties");
		assertEquals("integer", rowProps.path("promoter_id").path("type").asText(), "promoter_id 为 Long");
		assertEquals(
				"string", rowProps.path("is_open_promoter_grade").path("type").asText(), "开关为字符串");

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		JsonNode oneOf200 = okContent.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PopularizeFrontPromoterChildrenListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PopularizeFrontChildrenPromoterListParam400Envelope"));
		assertEquals(4, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400（嵌入 200）");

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