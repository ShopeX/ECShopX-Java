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
 * ECX-11429 更新推广员（PUT /api/v1/h5app/wxapp/promoter）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、操作级 requestBody 6 键（@FlexibleBody Map 参数隐藏、无残留 query 参数）、
 * data 三形态（空数组 / {status:true} / {total_count,list}）、行 25 键、
 * 200 oneOf×2（成功/嵌入 422）、401/403/500。
 */
@SpringBootTest(
		classes = PopularizeFrontUpdatePromoterSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PopularizeFrontUpdatePromoterSpecTest {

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
	void popularizeFrontUpdatePromoterOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promoter").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("h5app.wxapp.promoter.put", op.path("operationId").asText());
		assertEquals("更新推广员", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-推广员"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(
				op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏，无残留参数");

		JsonNode schemas = root.path("components").path("schemas");

		JsonNode reqContent = op.path("requestBody").path("content");
		assertEquals(1, reqContent.size(), "requestBody 仅 application/json");
		assertTrue(reqContent.has("application/json"));
		assertTrue(
				reqContent.path("application/json").path("schema").path("$ref").asText()
						.endsWith("PopularizeFrontUpdatePromoterBody"),
				"操作级 requestBody 指向文档 schema");
		assertFalse(op.path("requestBody").path("required").asBoolean(), "required=false");
		assertEquals(
				Set.of("alipay_name", "brief", "shop_pic", "alipay_account", "shop_name", "shop_status"),
				fieldNames(schemas.path("PopularizeFrontUpdatePromoterBody").path("properties")),
				"请求体 6 键");

		JsonNode dataSchema =
				schemas.path("PopularizeFrontUpdatePromoterSuccessEnvelope").path("properties").path("data");
		assertEquals("array", dataSchema.path("type").asText(), "data 可为空数组");
		assertEquals(2, dataSchema.path("items").path("oneOf").size(), "data 对象两形态");
		assertTrue(dataSchema.path("items").toString().contains("PopularizeFrontUpdatePromoterShopOnlyData"));
		assertTrue(dataSchema.path("items").toString().contains("PopularizeFrontUpdatePromoterPatchData"));
		assertEquals(
				"boolean",
				schemas.path("PopularizeFrontUpdatePromoterShopOnlyData").path("properties")
						.path("status").path("type").asText(),
				"status 布尔");

		JsonNode patchProps = schemas.path("PopularizeFrontUpdatePromoterPatchData").path("properties");
		assertEquals(Set.of("total_count", "list"), fieldNames(patchProps));
		assertEquals("integer", patchProps.path("total_count").path("type").asText());
		JsonNode listItems = patchProps.path("list").path("items");
		assertEquals(2, listItems.path("oneOf").size(), "list 元素：行 | 布尔 true");
		assertTrue(listItems.toString().contains("PopularizeFrontUpdatePromoterRow"));
		assertEquals(
				"boolean",
				listItems.path("oneOf").get(1).path("type").asText(),
				"回读无行时元素为布尔 true");

		assertEquals(
				Set.of(
						"id", "promoter_id", "company_id", "user_id", "identity_id", "is_subordinates",
						"pid", "pmobile", "pname", "shop_name", "alipay_name", "brief", "shop_pic",
						"alipay_account", "grade_level", "is_promoter", "shop_status", "reason",
						"disabled", "is_buy", "promoter_name", "regions_id", "address", "created", "updated"),
				fieldNames(schemas.path("PopularizeFrontUpdatePromoterRow").path("properties")),
				"行 25 键");
		assertEquals(
				"string",
				schemas.path("PopularizeFrontUpdatePromoterRow").path("properties")
						.path("promoter_id").path("type").asText(),
				"promoter_id 字符串");

		assertEquals(
				2,
				schemas.path("PopularizeFrontUpdatePromoterBizFailData").path("properties").size());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		JsonNode oneOf200 = okContent.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PopularizeFrontUpdatePromoterSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PopularizeFrontUpdatePromoterBizFailEnvelope"));
		assertEquals(5, okContent.path("examples").size(), "200 五个真实样例");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(okContent.path("examples").toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}