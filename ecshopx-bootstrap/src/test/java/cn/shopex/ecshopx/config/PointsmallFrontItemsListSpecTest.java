package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.pointsmall.api.front.v1.ItemsController;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsFrontDetailService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsFrontListService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
 * ECX-11429 积分商城商品列表（GET /api/v1/h5app/wxapp/pointsmall/goods/items）：live /v3/api-docs/front 校验
 * 公开面 security=[]、21 参数（page/pageSize 必填）、无 requestBody、
 * data total_count/list/cur/brand_list/tdk_data（行双分支 allOf 后台基底）、
 * 200 oneOf×2（成功/嵌入 422 errors 展开）、401/500、无 403。
 */
@SpringBootTest(
		classes = PointsmallFrontItemsListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PointsmallFrontItemsListSpecTest {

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
		ItemsController pointsmallItemsFrontV1() {
			return new ItemsController(
					Mockito.mock(PointsmallItemsFrontListService.class),
					Mockito.mock(PointsmallItemsFrontDetailService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void pointsmallFrontItemsListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/pointsmall/goods/items").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.pointsmall.goods.items", op.path("operationId").asText());
		assertEquals("商品列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-积分商城商品"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		JsonNode params = op.path("parameters");
		assertEquals(21, params.size(), "17 业务 + 匿名链 4");
		int requiredCount = 0;
		for (JsonNode p : params) {
			if (p.path("required").asBoolean()) {
				requiredCount++;
			}
		}
		assertEquals(2, requiredCount, "page/pageSize 必填");
		assertTrue(params.toString().contains("goodsSort"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(5, schemas.path("PointsmallFrontItemsListData").path("properties").size(), "data 5 声明键");
		JsonNode listItems = schemas.path("PointsmallFrontItemsListData").path("properties").path("list").path("items");
		assertEquals(2, listItems.path("oneOf").size(), "行双分支 oneOf");
		assertTrue(listItems.path("oneOf").toString().contains("PointsmallFrontItemsSkuRow"));
		assertEquals(66, schemas.path("PointsmallItemsListNormalRow").path("properties").size(), "默认基底 66 键（复用后台）");
		assertEquals(69, schemas.path("PointsmallItemsListSkuRow").path("properties").size(), "SKU 基底 69 键（复用后台）");
		assertEquals(8, schemas.path("PointsmallFrontCur").path("properties").size(), "cur 8 声明键");
		assertEquals(6, schemas.path("PointsmallFrontBrandRow").path("properties").size(), "品牌行 6 键");
		assertEquals(3, schemas.path("PointsmallFrontItemsListParam422Data").path("properties").size(), "校验信封含 errors");
		assertTrue(schemas.path("PointsmallFrontItemsListParam422Data").path("properties").path("errors")
				.path("example").toString().contains("validation"));

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PointsmallFrontItemsListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PointsmallFrontItemsListParam422Envelope"));

		JsonNode r401 = op.path("responses").path("401");
		assertTrue(r401.path("content").path("application/json").path("schema").toString()
				.contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(r401.path("content").path("application/json").path("examples").has("disabled"), "禁用 JWT 401002");
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 无真实 403");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}