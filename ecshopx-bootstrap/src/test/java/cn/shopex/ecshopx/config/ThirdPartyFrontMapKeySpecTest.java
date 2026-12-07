package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.thirdparty.api.front.v1.MapController;
import cn.shopex.ecshopx.thirdparty.service.map.MapFrontKeyService;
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
 * ECX-11429 地图 Key（GET /api/v1/h5app/wxapp/third_party/map/key）：live /v3/api-docs/front 校验
 * @FrontNoAuth → security=[]、type 仅影响缓存键、data 恒 3 键且无配置时全 null、
 * 缓存异常为嵌入 422、company 缺失为真实 401。
 */
@SpringBootTest(
		classes = ThirdPartyFrontMapKeySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ThirdPartyFrontMapKeySpecTest {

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
		MapController thirdPartyFrontV1Map() {
			return new MapController(Mockito.mock(MapFrontKeyService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void thirdPartyFrontMapKeyOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/third_party/map/key").path("get");
		assertFalse(op.isMissingNode(), "地图 Key GET operation 应存在");
		assertEquals("h5app.wxapp.third_party.map.key", op.path("operationId").asText());
		assertEquals("地图Key", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-第三方地图"));
		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode());

		assertEquals(1, op.path("parameters").size());
		JsonNode typeParam = op.path("parameters").get(0);
		assertEquals("type", typeParam.path("name").asText());
		assertEquals("query", typeParam.path("in").asText());
		assertFalse(typeParam.path("required").asBoolean());
		assertEquals("amap", typeParam.path("schema").path("default").asText());
		assertTrue(typeParam.path("description").asText().contains("仅用于拼缓存键"));

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("ThirdPartyFrontMapKeySuccessEnvelope").path("properties")));
		JsonNode data = schemas.path("ThirdPartyFrontMapKeyData").path("properties");
		assertEquals(Set.of("type", "key", "is_default"), fieldNames(data));
		assertEquals("integer", data.path("is_default").path("type").asText(), "0/1 整数而非布尔");
		assertEquals(2, data.path("is_default").path("enum").size());
		assertTrue(data.path("key").path("description").asText().contains("无配置 → null"));
		assertEquals(
				2, schemas.path("ThirdPartyFrontMapKeyBizFailData").path("properties").size());
		assertEquals(
				Set.of("message", "code", "status_code"),
				fieldNames(schemas.path("ThirdPartyFrontUnauthorized401Data").path("properties")));

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(3, ok.path("examples").size());
		assertTrue(op.path("responses").path("400").isMissingNode(), "本方法不抛 BadRequest");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("会 INSERT 一条 map_config"), "须写明 GET 写副作用");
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