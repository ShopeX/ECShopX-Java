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

/** #902 更新商户类型（PUT /merchant/type/{id}）：live /v3/api-docs/admin 校验 AdminBearer、2 参数（path id required + header Accept-Language）、操作级 requestBody（4 可选键）、成功 data 恒 1 键 status、200 oneOf 4（403/422 嵌入 + activated 500）、真实 400（无效的类型ID）/401（单 schema 双形态）/403/500、无 422 路径。 */
@SpringBootTest(
		classes = MerchantTypeUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantTypeUpdateSpecTest {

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
	void merchantTypeUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/type/{id}").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("merchant.type.update", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户设置"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 2 参数：path id required；header Accept-Language 可选
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 2, "2 个参数");
		for (JsonNode p : params) {
			String name = p.path("name").asText();
			if ("id".equals(name)) {
				assertEquals("path", p.path("in").asText());
				assertTrue(p.path("required").asBoolean(), "id required=true");
			} else if ("Accept-Language".equals(name)) {
				assertEquals("header", p.path("in").asText());
				assertFalse(p.path("required").asBoolean(), "Accept-Language 可选");
			} else {
				throw new AssertionError("意外参数: " + name);
			}
		}

		// 操作级 requestBody：application/json，4 可选键
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "requestBody 应存在");
		JsonNode bodySchema =
				requestBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("MerchantTypeUpdateBody"), "body 引用文档 schema");
		JsonNode body = root.path("components").path("schemas").path("MerchantTypeUpdateBody");
		assertEquals(4, body.path("properties").size(), "body 恒 4 键");
		assertTrue(body.path("properties").has("name"), "name 键存在");
		assertTrue(body.path("properties").has("sort"), "sort 键存在");
		assertTrue(body.path("properties").has("parent_id"), "parent_id 键存在");
		assertTrue(body.path("properties").has("is_show"), "is_show 键存在");

		// 成功 data 恒 1 键 status（Boolean）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MerchantTypeUpdateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MerchantTypeUpdateData"), "data 引用更新结果");
		JsonNode updateData = schemas.path("MerchantTypeUpdateData");
		assertEquals(1, updateData.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", updateData.path("properties").path("status").path("type").asText());

		// 200 oneOf 4：成功 + 业务失败（422）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MerchantTypeUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantTypeUpdateActivatedFailEnvelope"));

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