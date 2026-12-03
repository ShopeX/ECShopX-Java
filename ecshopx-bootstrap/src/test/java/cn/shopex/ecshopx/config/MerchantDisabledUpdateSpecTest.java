package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.merchant.api.admin.v1.MerchantController;
import cn.shopex.ecshopx.merchant.port.MerchantShopRoutePermissionPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorDatapassApplyPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.merchant.service.MerchantAuditGoodsUpdateService;
import cn.shopex.ecshopx.merchant.service.MerchantCreateService;
import cn.shopex.ecshopx.merchant.service.MerchantDetailQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantDisabledUpdateService;
import cn.shopex.ecshopx.merchant.service.MerchantListParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantListQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantListRequestParamsResolver;
import cn.shopex.ecshopx.merchant.service.MerchantUpdateMerchantService;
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

/** #892 修改商户禁用状态（POST /merchant/disabled/update/{id}）：live /v3/api-docs/admin 校验 AdminBearer、path id required、操作级 requestBody（仅 disabled 1 键）、成功 data 恒 1 键 status、200 oneOf 4（403/422 嵌入 + activated 500）、真实 400/401（单 schema 双形态）/403/500、无 422 路径。 */
@SpringBootTest(
		classes = MerchantDisabledUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantDisabledUpdateSpecTest {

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
		MerchantController merchantController() {
			return new MerchantController(
					new ObjectMapper(),
					Mockito.mock(ShopOperatorCompanyActivation.class),
					Mockito.mock(MerchantCreateService.class),
					Mockito.mock(MerchantAuditGoodsUpdateService.class),
					Mockito.mock(MerchantDisabledUpdateService.class),
					Mockito.mock(MerchantUpdateMerchantService.class),
					Mockito.mock(ShopOperatorLogsWrite.class),
					Mockito.mock(ShopOperatorDatapassApplyPort.class),
					Mockito.mock(MerchantShopRoutePermissionPort.class),
					Mockito.mock(MerchantListRequestParamsResolver.class),
					Mockito.mock(MerchantListParamValidator.class),
					Mockito.mock(MerchantListQueryService.class),
					Mockito.mock(MerchantDetailQueryService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void merchantDisabledUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/disabled/update/{id}").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("merchant.disabled.update", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 1 个 path 参数 id（required）；request hidden
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path id 一个参数");
		assertEquals("id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "id required=true");

		// 操作级 requestBody：application/json，仅 disabled 1 键
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "requestBody 应存在");
		assertTrue(requestBody.path("required").asBoolean(), "requestBody required=true");
		JsonNode bodySchema =
				requestBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("MerchantDisabledUpdateBody"), "body 引用文档 schema");
		JsonNode body = root.path("components").path("schemas").path("MerchantDisabledUpdateBody");
		assertEquals(1, body.path("properties").size(), "body 仅 1 键");
		assertTrue(body.path("properties").has("disabled"), "disabled 键存在");

		// 成功 data 恒 1 键 status（Boolean）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MerchantDisabledUpdateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MerchantDisabledUpdateData"), "data 引用更新结果");
		JsonNode updateData = schemas.path("MerchantDisabledUpdateData");
		assertEquals(1, updateData.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", updateData.path("properties").path("status").path("type").asText());

		// 200 oneOf 4：成功 + 业务失败（422）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MerchantDisabledUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantDisabledUpdateActivatedFailEnvelope"));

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