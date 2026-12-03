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

/** #900 商户入驻申请列表（GET /merchant/settlement/apply/list）：live /v3/api-docs/admin 校验 AdminBearer、6 query 参数（page/page_size required；time_start 数组）、无 requestBody、data 恒 2 键 list/count（无 datapass_block；行恒 26 键）、200 oneOf 4（403/422 嵌入 + activated 500）、真实 401（单 schema 双形态）/403/500、无真实 400/422。 */
@SpringBootTest(
		classes = MerchantSettlementApplyListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantSettlementApplyListSpecTest {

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
	void merchantSettlementApplyListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/settlement/apply/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("merchant.settlement.apply.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户入驻申请"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 6 query 参数；page/page_size required；time_start 数组
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 6, "6 个 query 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			names.add(name);
			if ("page".equals(name) || "page_size".equals(name)) {
				assertTrue(p.path("required").asBoolean(), name + " required=true");
			} else {
				assertFalse(p.path("required").asBoolean(), name + " 可选");
			}
			if ("time_start".equals(name)) {
				assertEquals("array", p.path("schema").path("type").asText(), "time_start 为数组");
			}
		}
		assertEquals(
				Set.of("page", "page_size", "audit_status", "merchant_name", "settled_type", "time_start"),
				names,
				"6 个 query 参数齐全");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 2 键 list/count；行恒 26 键；无 datapass_block/total_count
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data =
				schemas.path("MerchantSettlementApplyListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MerchantSettlementApplyListData"), "data 引用列表数据");
		JsonNode listData = schemas.path("MerchantSettlementApplyListData");
		assertEquals(2, listData.path("properties").size(), "data 恒 2 键");
		assertTrue(listData.path("properties").has("count"), "count 键存在");
		assertFalse(listData.path("properties").has("total_count"), "无 total_count 键");
		assertFalse(listData.path("properties").has("datapass_block"), "无 datapass_block 键");
		JsonNode list = listData.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("MerchantSettlementApplyListRow"), "list 元素引用行");
		JsonNode row = schemas.path("MerchantSettlementApplyListRow");
		assertEquals(26, row.path("properties").size(), "行恒 26 键");

		// 200 oneOf 4：成功 + 业务失败（422）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MerchantSettlementApplyListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantSettlementApplyListActivatedFailEnvelope"));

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