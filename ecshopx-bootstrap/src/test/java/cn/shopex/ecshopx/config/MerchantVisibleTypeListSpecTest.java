package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.merchant.api.admin.v1.MerchantSettingController;
import cn.shopex.ecshopx.merchant.port.MerchantShopRoutePermissionPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.merchant.service.MerchantBaseSettingQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantBaseSettingSaveService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeCreateService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeDeleteService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeListQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeUpdateService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeVisibleListQueryService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashSet;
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

/** #905 可见商户类型列表（GET /merchant/visibletype/list）：live /v3/api-docs/admin 校验 AdminBearer、2 query 参数（parent_id/name 均可选）、无 requestBody、data 直接为扁平数组（行恒 10 键，无 children/cur_level）、200 oneOf 3（403 嵌入 + activated 500；无 422 业务路径）、真实 400（无效的 parent_id）/401（单 schema 双形态）/403/500、无 422 路径。 */
@SpringBootTest(
		classes = MerchantVisibleTypeListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantVisibleTypeListSpecTest {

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
		MerchantSettingController merchantSettingController() {
			return new MerchantSettingController(
					new ObjectMapper(),
					Mockito.mock(ShopOperatorCompanyActivation.class),
					Mockito.mock(MerchantTypeCreateService.class),
					Mockito.mock(MerchantTypeUpdateService.class),
					Mockito.mock(MerchantTypeDeleteService.class),
					Mockito.mock(MerchantBaseSettingSaveService.class),
					Mockito.mock(MerchantBaseSettingQueryService.class),
					Mockito.mock(ShopOperatorLogsWrite.class),
					Mockito.mock(MerchantShopRoutePermissionPort.class),
					Mockito.mock(MerchantTypeListQueryService.class),
					Mockito.mock(MerchantTypeVisibleListQueryService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void merchantVisibleTypeListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/visibletype/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("merchant.visibletype.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户设置"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 2 query 参数（parent_id/name），均可选
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 2, "2 个 query 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			names.add(p.path("name").asText());
			assertFalse(p.path("required").asBoolean(), p.path("name").asText() + " 可选");
		}
		assertEquals(Set.of("parent_id", "name"), names, "parent_id/name 齐全");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 直接为扁平数组；行恒 10 键；无 children/cur_level
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MerchantVisibleTypeListSuccessEnvelope").path("properties").path("data");
		assertEquals("array", data.path("type").asText(), "data 直接为数组");
		assertTrue(data.path("items").path("$ref").asText().contains("MerchantVisibleTypeListRow"), "data 元素引用行");
		JsonNode row = schemas.path("MerchantVisibleTypeListRow");
		assertEquals(10, row.path("properties").size(), "行恒 10 键");
		assertFalse(row.path("properties").has("children"), "无 children 键");
		assertFalse(row.path("properties").has("cur_level"), "无 cur_level 键");
		assertEquals("integer", row.path("properties").path("is_show").path("type").asText(), "is_show 为整数 1/0");

		// 200 oneOf 3：成功 + Forbidden Dingo（403）+ @Activated 失败（本端点无 422 业务路径）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MerchantVisibleTypeListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantVisibleTypeListActivatedFailEnvelope"));

		// 真实 400（badRequest=NONE）
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("MerchantBadRequestPlainEnvelope"));

		// 真实 401 单 schema 双形态（unauthorized=false 缺省）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("MerchantAuthFailEnvelope"), "401 双形态单 schema");

		// 真实 403 拦截器 + 500；无 422 路径
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("MerchantAuthForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}