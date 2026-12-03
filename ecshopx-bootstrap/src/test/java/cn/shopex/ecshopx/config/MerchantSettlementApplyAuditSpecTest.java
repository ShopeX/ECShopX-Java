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

/** #899 审核商户入驻申请（POST /merchant/settlement/apply/audit）：live /v3/api-docs/admin 校验 AdminBearer、仅 header Accept-Language（可选，审核通过时生效）、操作级 requestBody（4 键）、成功 data 恒 1 键 status、200 oneOf 4（403/422 嵌入 + activated 500）、真实 401（单 schema 双形态）/403/500、无真实 400/422。 */
@SpringBootTest(
		classes = MerchantSettlementApplyAuditSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantSettlementApplyAuditSpecTest {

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
	void merchantSettlementApplyAuditOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/settlement/apply/audit").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("merchant.settlement.apply.audit", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户入驻申请"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 1 个 header 参数 Accept-Language（可选）；request/acceptLanguage hidden
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 Accept-Language 一个参数");
		assertEquals("Accept-Language", params.get(0).path("name").asText());
		assertEquals("header", params.get(0).path("in").asText());
		assertFalse(params.get(0).path("required").asBoolean(), "Accept-Language 可选");

		// 操作级 requestBody：application/json，4 键
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "requestBody 应存在");
		assertTrue(requestBody.path("required").asBoolean(), "requestBody required=true");
		JsonNode bodySchema =
				requestBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("MerchantSettlementApplyAuditBody"), "body 引用文档 schema");
		JsonNode body = root.path("components").path("schemas").path("MerchantSettlementApplyAuditBody");
		assertEquals(4, body.path("properties").size(), "body 恒 4 键");
		assertTrue(body.path("properties").has("id"), "id 键存在");
		assertTrue(body.path("properties").has("audit_status"), "audit_status 键存在");
		assertTrue(body.path("properties").has("audit_goods"), "audit_goods 键存在");
		assertTrue(body.path("properties").has("audit_memo"), "audit_memo 键存在");

		// 成功 data 恒 1 键 status（Boolean）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data =
				schemas.path("MerchantSettlementApplyAuditSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MerchantSettlementApplyAuditData"), "data 引用审核结果");
		JsonNode auditData = schemas.path("MerchantSettlementApplyAuditData");
		assertEquals(1, auditData.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", auditData.path("properties").path("status").path("type").asText());

		// 200 oneOf 4：成功 + 业务失败（422）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MerchantSettlementApplyAuditSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantSettlementApplyAuditActivatedFailEnvelope"));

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