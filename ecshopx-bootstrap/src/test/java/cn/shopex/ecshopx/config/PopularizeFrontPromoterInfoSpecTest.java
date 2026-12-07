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
 * ECX-11429 推广员信息（GET /api/v1/h5app/wxapp/promoter/info）：live /v3/api-docs/front 校验
 * 方法级 @FrontNoAuth → security=[]、4 个 query、无 requestBody、
 * data 为「空数组 / 宽行对象」联合、宽行含会员宽切片与推广员键、parent_info/selfInfo/parentInfo 嵌套、
 * 200/401/500 且无 403/422。
 */
@SpringBootTest(
		classes = PopularizeFrontPromoterInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PopularizeFrontPromoterInfoSpecTest {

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
	void popularizeFrontPromoterInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promoter/info").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promoter.info", op.path("operationId").asText());
		assertEquals("推广员信息", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-推广员"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");
		assertFalse(op.toString().contains("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(4, params.size());
		Set<String> paramNames = new LinkedHashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			paramNames.add(p.path("name").asText());
		}
		assertEquals(Set.of("user_id", "country_code", "appid", "company_id"), paramNames);

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataSchema =
				schemas.path("PopularizeFrontPromoterInfoSuccessEnvelope").path("properties").path("data");
		assertEquals("array", dataSchema.path("type").asText(), "data 可为空数组");
		assertTrue(dataSchema.path("items").path("$ref").asText()
				.endsWith("PopularizeFrontPromoterInfoData"));

		Set<String> rowKeys =
				fieldNames(schemas.path("PopularizeFrontPromoterInfoData").path("properties"));
		assertTrue(
				rowKeys.containsAll(
						Set.of(
								"user_id", "company_id", "grade_id", "mobile", "region_mobile",
								"mobile_country_code", "password", "user_card_code", "offline_card_code",
								"authorizer_appid", "wxa_appid", "inviter_id", "source_from", "source_id",
								"monitor_id", "latest_source_id", "latest_monitor_id", "remarks", "created",
								"created_year", "created_month", "created_day", "updated", "disabled",
								"use_point", "third_data", "alipay_appid", "fp_salesperson", "has_fp",
								"reg_distributor", "reg_salesperson", "is_become_friend", "op_distributor",
								"username", "sex", "created_date")),
				"会员宽切片 36 键齐备");
		assertTrue(
				rowKeys.containsAll(
						Set.of(
								"id", "promoter_id", "identity_id", "is_subordinates", "pid", "pmobile",
								"pname", "shop_name", "alipay_name", "brief", "shop_pic", "alipay_account",
								"grade_level", "is_promoter", "shop_status", "reason", "is_buy",
								"promoter_name", "regions_id", "address", "nickname", "headimgurl",
								"children_count", "bind_date", "promoter_grade_name",
								"is_open_promoter_grade", "identity_name", "parent_info")),
				"推广员行与富化键齐备");
		assertTrue(
				rowKeys.containsAll(
						Set.of(
								"selfInfo", "parentInfo", "isOpenShop", "isOpenPopularize",
								"headquarters_logo", "isOpenPromoterInformation", "shop_img", "banner_img",
								"share_title", "share_des", "applets_share_img", "h5_share_img",
								"qrcode_bg_img", "is_valid", "type_promoter", "promoter_qrcode_bg_img",
								"is_show_promoter_qrcode", "child_promoter_num", "show_child_promoter")),
				"配置与标志键齐备");

		JsonNode rowProps = schemas.path("PopularizeFrontPromoterInfoData").path("properties");
		assertEquals("string", rowProps.path("user_id").path("type").asText(), "user_id 字符串化");
		assertEquals("string", rowProps.path("updated").path("type").asText(), "updated 字符串化");
		assertTrue(rowProps.path("parent_info").path("$ref").asText()
				.endsWith("PopularizeFrontPromoterInfoParent"));
		assertTrue(rowProps.path("selfInfo").path("$ref").asText()
				.endsWith("PopularizeFrontPromoterInfoSelfNested"));
		assertTrue(rowProps.path("parentInfo").path("$ref").asText()
				.endsWith("PopularizeFrontPromoterInfoParentNested"));
		assertEquals(
				Set.of("user_id", "is_valid"),
				fieldNames(schemas.path("PopularizeFrontPromoterInfoSelfNested").path("properties")));
		assertEquals(
				Set.of("user_id", "is_valid"),
				fieldNames(schemas.path("PopularizeFrontPromoterInfoParentNested").path("properties")));
		assertTrue(
				fieldNames(schemas.path("PopularizeFrontPromoterInfoParent").path("properties"))
						.containsAll(Set.of("mobile", "region_mobile", "username", "nickname")),
				"parent_info 空壳 4 键在 schema 中");

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		assertTrue(okContent.path("schema").path("$ref").asText()
				.endsWith("PopularizeFrontPromoterInfoSuccessEnvelope"));
		assertEquals(3, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 不检查 disabled，无 403");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败分支");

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