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
 * ECX-11429 推广员首页（GET /api/v1/h5app/wxapp/promoter/index）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、无参数/无 requestBody、data 恒 12 键且全部 integer、
 * 200 oneOf×2（成功/嵌入 422）、401/403/500 且无真实 422。
 */
@SpringBootTest(
		classes = PopularizeFrontPromoterIndexSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PopularizeFrontPromoterIndexSpecTest {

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
	void popularizeFrontPromoterIndexOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promoter/index").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promoter.index", op.path("operationId").asText());
		assertEquals("推广员首页", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-推广员"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(
				op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode(), "无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataProps = schemas.path("PopularizeFrontPromoterIndexData").path("properties");
		Set<String> keys = fieldNames(dataProps);
		assertEquals(
				Set.of(
						"promoter_order_count", "promoter_grade_order_count", "itemTotalPrice",
						"cashWithdrawalRebate", "noCloseRebate", "rebateTotal",
						"freezeCashWithdrawalRebate", "taskBrokerageItemTotalFee",
						"taskBrokerageItemTotalPoint", "isbuy_promoter", "notbuy_promoter", "pointTotal"),
				keys,
				"data 恒 12 键");
		for (String key : keys) {
			assertEquals("integer", dataProps.path(key).path("type").asText(), key + " 为整数");
		}

		assertEquals(
				2, schemas.path("PopularizeFrontPromoterIndexBizFailData").path("properties").size());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		JsonNode oneOf200 = okContent.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PopularizeFrontPromoterIndexSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PopularizeFrontPromoterIndexBizFailEnvelope"));
		assertEquals(3, okContent.path("examples").size());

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