package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.promotions.api.front.v1.PackagePromotionsController;
import cn.shopex.ecshopx.promotions.service.PackagePromotionFrontPackageInfoService;
import cn.shopex.ecshopx.promotions.service.PackagePromotionFrontPackageListService;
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
 * ECX-11429 组合商品列表（GET /api/v1/h5app/wxapp/promotions/package）：live /v3/api-docs/front 校验
 * 类级 @FrontNoAuth → security=[]、data 恒 2 键、行 19 键、valid_grade 为字符串数组、
 * status/package_status 恒定值说明、无业务失败信封（item_id 无效为静默空页）。
 */
@SpringBootTest(
		classes = PromotionsFrontPackageListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontPackageListSpecTest {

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
		PackagePromotionsController promotionsFrontV1PackagePromotions() {
			return new PackagePromotionsController(
					Mockito.mock(PackagePromotionFrontPackageListService.class),
					Mockito.mock(PackagePromotionFrontPackageInfoService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontPackageListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotions/package").path("get");
		assertFalse(op.isMissingNode(), "组合商品列表 GET operation 应存在");
		assertEquals("h5app.wxapp.promotions.package.list", op.path("operationId").asText());
		assertEquals("组合商品列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-组合商品"));

		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "类级 @FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertFalse(p.path("required").asBoolean(), "全部入参可选（item_id 无效为静默空页）");
			("header".equals(p.path("in").asText()) ? header : query).add(p.path("name").asText());
		}
		assertEquals(Set.of("item_id", "page", "pageSize", "distributor_id", "appid", "company_id"), query);
		assertEquals(Set.of("authorizer-appid"), header);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PromotionsFrontPackageListData").path("properties")));
		JsonNode row = schemas.path("PromotionsFrontPackageListRow").path("properties");
		assertEquals(19, row.size());
		assertEquals("array", row.path("valid_grade").path("type").asText());
		assertEquals("string", row.path("valid_grade").path("items").path("type").asText());
		assertEquals(1, row.path("package_status").path("enum").size(), "恒 AGREE");
		assertTrue(row.path("status").path("description").asText().contains("恒 ongoing"));
		assertTrue(row.path("source_id").path("description").asText().contains("null → 0"));

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertTrue(ok.path("schema").path("$ref").asText()
				.endsWith("PromotionsFrontPackageListSuccessEnvelope"), "无失败信封，单一成功 schema");
		assertTrue(ok.path("schema").path("oneOf").isMissingNode());
		assertEquals(2, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "本方法不抛 BadRequest");
		assertTrue(op.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无业务失败分支");
		assertTrue(op.path("description").asText().contains("静默返回空页"));
		assertTrue(op.path("description").asText().contains("自动改用不限门店重查"));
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