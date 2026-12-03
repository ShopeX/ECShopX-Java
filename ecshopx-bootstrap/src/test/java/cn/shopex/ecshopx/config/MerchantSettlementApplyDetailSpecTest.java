package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.merchant.api.admin.v1.MerchantSettlementApplyController;
import cn.shopex.ecshopx.merchant.port.MerchantShopRoutePermissionPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorDatapassApplyPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyAuditParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyAuditService;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyDetailQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyListParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyListQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyListRequestParamsResolver;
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

/** #898 商户入驻申请详情（GET /merchant/settlement/apply/{id}）：live /v3/api-docs/admin 校验 AdminBearer、3 参数（path id required + query x-datapass-block + header X-Datapass-Block）、无 requestBody、行 31 属性（类目节点复用 MerchantDetailGetCategoryNode 5 键）、200 oneOf 4（403/422 嵌入 + activated 500）、真实 401（单 schema 双形态）/403/500、无真实 400/422。 */
@SpringBootTest(
		classes = MerchantSettlementApplyDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantSettlementApplyDetailSpecTest {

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
		MerchantSettlementApplyController merchantSettlementApplyController() {
			return new MerchantSettlementApplyController(
					new ObjectMapper(),
					Mockito.mock(ShopOperatorCompanyActivation.class),
					Mockito.mock(ShopOperatorLogsWrite.class),
					Mockito.mock(MerchantShopRoutePermissionPort.class),
					Mockito.mock(MerchantSettlementApplyListRequestParamsResolver.class),
					Mockito.mock(MerchantSettlementApplyListParamValidator.class),
					Mockito.mock(MerchantSettlementApplyListQueryService.class),
					Mockito.mock(MerchantSettlementApplyAuditParamValidator.class),
					Mockito.mock(MerchantSettlementApplyAuditService.class),
					Mockito.mock(ShopOperatorDatapassApplyPort.class),
					Mockito.mock(MerchantSettlementApplyDetailQueryService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void merchantSettlementApplyDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/settlement/apply/{id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("merchant.settlement.apply.detail", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户入驻申请"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 3 参数：path id required；query x-datapass-block；header X-Datapass-Block（均可选）；Accept-Language 未使用不出现
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "3 个参数");
		for (JsonNode p : params) {
			String name = p.path("name").asText();
			String in = p.path("in").asText();
			switch (name) {
				case "id" -> {
					assertEquals("path", in);
					assertTrue(p.path("required").asBoolean(), "id required=true");
				}
				case "x-datapass-block" -> {
					assertEquals("query", in);
					assertFalse(p.path("required").asBoolean(), "x-datapass-block 可选");
				}
				case "X-Datapass-Block" -> {
					assertEquals("header", in);
					assertFalse(p.path("required").asBoolean(), "X-Datapass-Block 可选");
				}
				default -> throw new AssertionError("意外参数: " + name);
			}
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功行 31 属性（27 基础 + 3 类目 + datapass_block）；类目节点复用 5 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data =
				schemas.path("MerchantSettlementApplyDetailSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MerchantSettlementApplyDetailRow"), "data 引用详情行");
		JsonNode row = schemas.path("MerchantSettlementApplyDetailRow");
		assertEquals(31, row.path("properties").size(), "行 31 属性");
		JsonNode selection = row.path("properties").path("main_category_selection");
		assertEquals("array", selection.path("type").asText());
		assertTrue(selection.path("items").path("$ref").asText().contains("MerchantDetailGetCategoryNode"), "类目节点复用");
		assertEquals(5, schemas.path("MerchantDetailGetCategoryNode").path("properties").size(), "类目节点恒 5 键");
		assertTrue(row.path("properties").has("datapass_block"), "datapass_block 键存在");
		assertTrue(row.path("properties").has("audit_status"), "audit_status 键存在");

		// 200 oneOf 4：成功 + 业务失败（422）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MerchantSettlementApplyDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantSettlementApplyDetailActivatedFailEnvelope"));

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