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
 * ECX-11429 推广码PNG（GET /api/v1/h5app/wxapp/promoter/qrcode.png）：live /v3/api-docs/front 校验
 * 方法级 @FrontNoAuth → security=[]、10 个 query（含 scene 组装分支参数）、无 requestBody、
 * 200 双 content（image/png binary + application/json 失败 oneOf×2）、401/500 且无 403/422。
 */
@SpringBootTest(
		classes = PopularizeFrontQrcodePngSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PopularizeFrontQrcodePngSpecTest {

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
	void popularizeFrontQrcodePngOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promoter/qrcode.png").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.promoter.qrcode.png", op.path("operationId").asText());
		assertEquals("推广码PNG", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-推广员"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");
		assertFalse(op.toString().contains("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(10, params.size(), "10 个 query");
		Set<String> paramNames = new LinkedHashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			paramNames.add(p.path("name").asText());
		}
		assertEquals(
				Set.of(
						"appid", "uid", "user_id", "dtid", "qr", "prescription_order_id",
						"path", "page", "order_id", "company_id"),
				paramNames);

		JsonNode okContent = op.path("responses").path("200").path("content");
		assertEquals(2, okContent.size(), "200 双 content");
		JsonNode png = okContent.path("image/png").path("schema");
		assertEquals("string", png.path("type").asText());
		assertEquals("binary", png.path("format").asText());

		JsonNode failSchema = okContent.path("application/json").path("schema").path("oneOf");
		assertEquals(2, failSchema.size());
		assertTrue(failSchema.toString().contains("PopularizeFrontQrcodePngParamFailEnvelope"));
		assertTrue(failSchema.toString().contains("PopularizeFrontQrcodePngBizFailEnvelope"));
		assertEquals(4, okContent.path("application/json").path("examples").size());

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(2, schemas.path("PopularizeFrontQrcodePngParamFailData").path("properties").size());
		assertEquals(2, schemas.path("PopularizeFrontQrcodePngBizFailData").path("properties").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 不检查 disabled，无 403");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}