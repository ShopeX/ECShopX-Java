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

/** #904 商户类型列表（GET /merchant/type/list）：live /v3/api-docs/admin 校验 AdminBearer、5 参数（4 query + 1 header，均可选）、无 requestBody、data 直接为树数组（行 12 属性，children 自引用 ref）、200 oneOf 3（403 嵌入 + activated 500；无 422 业务路径）、真实 401（单 schema 双形态）/403/500、无真实 400/422。 */
@SpringBootTest(
		classes = MerchantTypeListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantTypeListSpecTest {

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
	void merchantTypeListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/type/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("merchant.type.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户设置"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 5 参数：4 query + 1 header，均可选
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 5, "5 个参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			String name = p.path("name").asText();
			String in = p.path("in").asText();
			assertFalse(p.path("required").asBoolean(), name + " 可选");
			if ("Accept-Language".equals(name)) {
				assertEquals("header", in);
			} else {
				assertEquals("query", in, name + " 应为 query");
				queryNames.add(name);
			}
		}
		assertEquals(
				Set.of("sort_order_by", "is_show_children", "name", "country_code"),
				queryNames,
				"4 个 query 参数齐全");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 直接为树数组；行 12 属性；children 自引用 ref
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MerchantTypeListSuccessEnvelope").path("properties").path("data");
		assertEquals("array", data.path("type").asText(), "data 直接为数组");
		assertTrue(data.path("items").path("$ref").asText().contains("MerchantTypeListRow"), "data 元素引用行");
		JsonNode row = schemas.path("MerchantTypeListRow");
		assertEquals(12, row.path("properties").size(), "行 12 属性");
		JsonNode children = row.path("properties").path("children");
		assertEquals("array", children.path("type").asText());
		assertTrue(children.path("items").path("$ref").asText().contains("MerchantTypeListRow"), "children 自引用 ref");
		assertEquals("integer", row.path("properties").path("is_show").path("type").asText(), "is_show 为整数 1/0");

		// 200 oneOf 3：成功 + Forbidden Dingo（403）+ @Activated 失败（本端点无 422 业务路径）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MerchantTypeListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantTypeListActivatedFailEnvelope"));

		// 真实 401 单 schema 双形态（unauthorized=false 缺省）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("MerchantAuthFailEnvelope"), "401 双形态单 schema");

		// 真实 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("MerchantAuthForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}