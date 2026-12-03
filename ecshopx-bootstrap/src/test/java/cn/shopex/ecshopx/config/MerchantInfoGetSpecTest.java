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

/** #893 商户信息（GET /merchant/info）：live /v3/api-docs/admin 校验 AdminBearer、仅 header Accept-Language（可选）、无 requestBody、行 31 属性（无 datapass_block；类目节点复用 MerchantDetailGetCategoryNode 5 键）、200 oneOf 4（403/422 嵌入 + activated 500）、真实 400/401（单 schema 双形态）/403/500、无 422 路径。 */
@SpringBootTest(
		classes = MerchantInfoGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantInfoGetSpecTest {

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
	void merchantInfoGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/info").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("merchant.info.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 1 个 header 参数 Accept-Language（可选）；request/acceptLanguage hidden；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 Accept-Language 一个参数");
		assertEquals("Accept-Language", params.get(0).path("name").asText());
		assertEquals("header", params.get(0).path("in").asText());
		assertFalse(params.get(0).path("required").asBoolean(), "Accept-Language 可选");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功行 31 属性（26 基础 + 2 条件 + 3 类目）；无 datapass_block；类目节点复用 5 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MerchantInfoGetSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MerchantInfoGetRow"), "data 引用信息行");
		JsonNode row = schemas.path("MerchantInfoGetRow");
		assertEquals(31, row.path("properties").size(), "行 31 属性");
		assertFalse(row.path("properties").has("datapass_block"), "无 datapass_block 键");
		JsonNode selection = row.path("properties").path("main_category_selection");
		assertEquals("array", selection.path("type").asText());
		assertTrue(selection.path("items").path("$ref").asText().contains("MerchantDetailGetCategoryNode"), "类目节点复用");
		assertEquals(5, schemas.path("MerchantDetailGetCategoryNode").path("properties").size(), "类目节点恒 5 键");
		assertTrue(row.path("properties").has("mobile"), "条件键 mobile 已文档化");
		assertTrue(row.path("properties").has("contact_mobile"), "条件键 contact_mobile 已文档化");

		// 200 oneOf 4：成功 + 业务失败（422）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MerchantInfoGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantInfoGetActivatedFailEnvelope"));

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