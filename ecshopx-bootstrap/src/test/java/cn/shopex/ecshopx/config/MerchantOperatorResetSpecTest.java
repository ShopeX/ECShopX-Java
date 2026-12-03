package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.dispatch.MerchantResetPasswordNoticeDispatchPublisher;
import cn.shopex.ecshopx.merchant.api.admin.v1.MerchantOperatorController;
import cn.shopex.ecshopx.merchant.port.MerchantOperatorPasswordResetPort;
import cn.shopex.ecshopx.merchant.port.MerchantShopRoutePermissionPort;
import cn.shopex.ecshopx.merchant.port.OperatorAccountPasswordUpdatePort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorDatapassApplyPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.merchant.service.MerchantListRequestParamsResolver;
import cn.shopex.ecshopx.merchant.service.MerchantOperatorListParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantOperatorListQueryService;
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

/** #897 平台重置商户密码（PUT /merchant/operator/{id}）：live /v3/api-docs/admin 校验 AdminBearer、path id required、无 requestBody、成功 data 恒 1 键 status、200 oneOf 4（403/422 嵌入 + activated 500）、真实 401（单 schema 双形态）/403/500、无真实 400/422。 */
@SpringBootTest(
		classes = MerchantOperatorResetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantOperatorResetSpecTest {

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
		MerchantOperatorController merchantOperatorController() {
			return new MerchantOperatorController(
					new ObjectMapper(),
					Mockito.mock(ShopOperatorCompanyActivation.class),
					Mockito.mock(MerchantShopRoutePermissionPort.class),
					Mockito.mock(ShopOperatorDatapassApplyPort.class),
					Mockito.mock(MerchantListRequestParamsResolver.class),
					Mockito.mock(MerchantOperatorListParamValidator.class),
					Mockito.mock(MerchantOperatorListQueryService.class),
					Mockito.mock(OperatorAccountPasswordUpdatePort.class),
					Mockito.mock(MerchantOperatorPasswordResetPort.class),
					Mockito.mock(MerchantResetPasswordNoticeDispatchPublisher.class),
					Mockito.mock(ShopOperatorLogsWrite.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void merchantOperatorResetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/operator/{id}").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("merchant.operator.update", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户账号"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 1 个 path 参数 id（required）；request/id hidden；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path id 一个参数");
		assertEquals("id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "id required=true");
		assertTrue(op.path("requestBody").isMissingNode(), "无 requestBody");

		// 成功 data 恒 1 键 status（Boolean）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MerchantOperatorResetSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MerchantOperatorResetData"), "data 引用重置结果");
		JsonNode resetData = schemas.path("MerchantOperatorResetData");
		assertEquals(1, resetData.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", resetData.path("properties").path("status").path("type").asText());

		// 200 oneOf 4：成功 + 业务失败（422）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MerchantOperatorResetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantOperatorResetActivatedFailEnvelope"));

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