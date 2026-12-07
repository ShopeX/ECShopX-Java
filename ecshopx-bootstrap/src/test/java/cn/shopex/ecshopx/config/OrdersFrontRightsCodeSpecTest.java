package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.RightsController;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsCodeService;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.RightsFrontWxappGetRightsLogListService;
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
 * ECX-11429 核销码（GET /api/v1/h5app/wxapp/rightscode/{rights_id}）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、path rights_id 必填唯一参数、无 requestBody、
 * 成功为裸 4 键 Map（无 ApiResult 包装）、200 oneOf 成功/嵌入 422（含 BadRequest 422 覆写）、401/403/500。
 */
@SpringBootTest(
		classes = OrdersFrontRightsCodeSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontRightsCodeSpecTest {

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
		RightsController ordersFrontV1Rights() {
			return new RightsController(
					Mockito.mock(RightsFrontWxappGetRightsListService.class),
					Mockito.mock(RightsFrontWxappGetRightsDetailService.class),
					Mockito.mock(RightsFrontWxappGetRightsLogListService.class),
					Mockito.mock(RightsFrontWxappGetRightsCodeService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontRightsCodeOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/rightscode/{rights_id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.rightscode", op.path("operationId").asText());
		assertEquals("核销码", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-权益"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 path rights_id");
		assertEquals("rights_id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean());
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(4, schemas.path("OrdersFrontRightsCodeSuccess").path("properties").size(), "裸 4 键");
		assertTrue(schemas.path("OrdersFrontRightsCodeSuccess").path("properties").has("_ignore_data"));
		assertTrue(schemas.path("OrdersFrontRightsCodeSuccess").path("properties").path("code").path("description")
				.asText().contains("16"), "16 位码注明");
		assertEquals(2, schemas.path("OrdersFrontRightsCodeBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontRightsCodeSuccess"));
		assertTrue(oneOf200.toString().contains("OrdersFrontRightsCodeBizFailEnvelope"));
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("examples").has("fail-param"), "BadRequest 422 覆写形态");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "path 校验嵌入 422 覆写，无 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}