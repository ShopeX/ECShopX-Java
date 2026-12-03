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

/** #891 商户详情（GET /merchant/detail/{id}）：live /v3/api-docs/admin 校验 AdminBearer、5 参数（path id required + query action/x-datapass-block + header Accept-Language/X-Datapass-Block）、无 requestBody、行 32 属性（类目节点 5 键）、200 oneOf 4（403/422 嵌入 + activated 500）、真实 400/401（单 schema 双形态）/403/500、无 422 路径。 */
@SpringBootTest(
		classes = MerchantDetailGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantDetailGetSpecTest {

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
	void merchantDetailGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/detail/{id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("merchant.detail.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 5 参数：path id required；query action/x-datapass-block；header Accept-Language/X-Datapass-Block（均可选）
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 5, "5 个参数");
		for (JsonNode p : params) {
			String name = p.path("name").asText();
			String in = p.path("in").asText();
			switch (name) {
				case "id" -> {
					assertEquals("path", in);
					assertTrue(p.path("required").asBoolean(), "id required=true");
				}
				case "action", "x-datapass-block" -> {
					assertEquals("query", in);
					assertFalse(p.path("required").asBoolean(), name + " 可选");
				}
				case "Accept-Language", "X-Datapass-Block" -> {
					assertEquals("header", in);
					assertFalse(p.path("required").asBoolean(), name + " 可选");
				}
				default -> throw new AssertionError("意外参数: " + name);
			}
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功行 32 属性（26 基础 + 2 条件 + 3 类目 + datapass_block）；类目节点 5 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MerchantDetailGetSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MerchantDetailGetRow"), "data 引用详情行");
		JsonNode row = schemas.path("MerchantDetailGetRow");
		assertEquals(32, row.path("properties").size(), "行 32 属性");
		JsonNode selection = row.path("properties").path("main_category_selection");
		assertEquals("array", selection.path("type").asText());
		assertTrue(selection.path("items").path("$ref").asText().contains("MerchantDetailGetCategoryNode"));
		JsonNode node = schemas.path("MerchantDetailGetCategoryNode");
		assertEquals(5, node.path("properties").size(), "类目节点恒 5 键");
		assertEquals("array", row.path("properties").path("main_category_names").path("type").asText());
		assertEquals("array", row.path("properties").path("main_category_resolved_level3_ids").path("type").asText());
		assertTrue(row.path("properties").has("datapass_block"), "datapass_block 键存在");
		assertTrue(row.path("properties").has("mobile"), "条件键 mobile 已文档化");
		assertTrue(row.path("properties").has("contact_mobile"), "条件键 contact_mobile 已文档化");

		// 200 oneOf 4：成功 + 业务失败（422）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MerchantDetailGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantDetailGetActivatedFailEnvelope"));

		// 真实 400（badRequest=NONE）
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("MerchantBadRequestPlainEnvelope"));

		// 真实 401 单 schema 双形态（unauthorized=false 缺省 → 标准 ApiResult 形态并入）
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