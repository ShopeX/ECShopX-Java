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
 * ECX-11429 猜你喜欢商品列表（GET /api/v1/h5app/wxapp/pointsmall/lovely/goods/items）：live /v3/api-docs/front 校验
 * 公开面 security=[]、item_id 必填 + 5 可选、无 requestBody、
 * data 恒 4 键（行复用 PointsmallFrontItemsNormalRow）、200 oneOf×2（成功/嵌入 422 errors）、401/500、无 403。
 */
@SpringBootTest(
		classes = PointsmallFrontLovelyListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PointsmallFrontLovelyListSpecTest {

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
	void pointsmallFrontLovelyListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/pointsmall/lovely/goods/items").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.pointsmall.lovely.goods.items", op.path("operationId").asText());
		assertEquals("猜你喜欢商品列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-积分商城商品"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开面 security=[]");

		JsonNode params = op.path("parameters");
		assertEquals(6, params.size(), "item_id + country_code + 匿名链 4");
		assertEquals("item_id", params.get(0).path("name").asText());
		assertTrue(params.get(0).path("required").asBoolean());
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(4, schemas.path("PointsmallFrontLovelyListData").path("properties").size(), "data 恒 4 键");
		assertTrue(schemas.path("PointsmallFrontLovelyListData").path("properties").path("list")
				.path("items").path("$ref").asText().contains("PointsmallFrontItemsNormalRow"));
		assertEquals(3, schemas.path("PointsmallFrontLovelyListParam422Data").path("properties").size(), "校验信封含 errors");

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PointsmallFrontLovelyListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PointsmallFrontLovelyListParam422Envelope"));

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