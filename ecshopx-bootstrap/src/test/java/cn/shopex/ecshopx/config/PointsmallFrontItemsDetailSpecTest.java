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
 * ECX-11429 积分商城商品详情（GET /api/v1/h5app/wxapp/pointsmall/goods/items/{item_id}）：live /v3/api-docs/front 校验
 * 公开面 security=[]、path item_id 必填 + 7 可选、无 requestBody、
 * data allOf 后台 PointsmallItemsDetailData + H5 差量 7 键；{item_id:0} 兜底信封、
 * 200 oneOf×3、401/500、无 403。
 */
@SpringBootTest(
		classes = PointsmallFrontItemsDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PointsmallFrontItemsDetailSpecTest {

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
	void pointsmallFrontItemsDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/pointsmall/goods/items/{item_id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.pointsmall.goods.items.detail", op.path("operationId").asText());
		assertEquals("商品详情", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-积分商城商品"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		JsonNode params = op.path("parameters");
		assertEquals(8, params.size(), "path item_id + 7 可选");
		assertEquals("item_id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean());
		assertTrue(params.toString().contains("goods_id"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(78, schemas.path("PointsmallItemsDetailData").path("properties").size(), "基底 78 键（复用后台）");
		assertTrue(schemas.path("PointsmallFrontItemsDetailSuccessEnvelope").path("properties").path("data")
				.toString().contains("PointsmallItemsDetailData"));
		assertEquals(7, schemas.path("PointsmallFrontItemsDetailDiff").path("properties").size(), "H5 差量 7 键");
		assertEquals(1, schemas.path("PointsmallFrontItemsDetailZeroData").path("properties").size(), "兜底 1 键");
		assertEquals(2, schemas.path("PointsmallFrontItemsDetailBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PointsmallFrontItemsDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PointsmallFrontItemsDetailZeroEnvelope"));
		assertTrue(oneOf200.toString().contains("PointsmallFrontItemsDetailBizFailEnvelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("success-zero"), "兜底形态");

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