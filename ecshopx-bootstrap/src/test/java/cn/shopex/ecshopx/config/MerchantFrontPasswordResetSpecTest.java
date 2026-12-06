package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.merchant.api.front.v1.MerchantController;
import cn.shopex.ecshopx.merchant.service.MerchantBaseSettingQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantTypeVisibleListQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyDetailQueryService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantSettlementApplyMemberResolveService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantSettlementApplyProgressService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantWxappLoginService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantWxappPasswordResetService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantWxappSettlementApplyAuditstatusService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantWxappSettlementApplySaveService;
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

/**
 * ECX-11429 重置商户登录密码（POST /api/v1/h5app/wxapp/merchant/password/reset）：live /v3/api-docs/front 校验
 * FrontToken 分组默认（会员 JWT）、无业务入参（body hidden）、200 oneOf（{data:{mobile,password}}/[] + 422）、401、500。
 */
@SpringBootTest(
		classes = MerchantFrontPasswordResetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantFrontPasswordResetSpecTest {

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
		MerchantController merchantFrontController() {
			return new MerchantController(
					Mockito.mock(MerchantWxappLoginService.class),
					Mockito.mock(MerchantWxappPasswordResetService.class),
					Mockito.mock(MerchantWxappSettlementApplySaveService.class),
					Mockito.mock(MerchantBaseSettingQueryService.class),
					Mockito.mock(MerchantWxappSettlementApplyAuditstatusService.class),
					Mockito.mock(MerchantSettlementApplyDetailQueryService.class),
					Mockito.mock(MerchantSettlementApplyProgressService.class),
					Mockito.mock(MerchantSettlementApplyMemberResolveService.class),
					Mockito.mock(MerchantTypeVisibleListQueryService.class),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void merchantFrontPasswordResetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/merchant/password/reset").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.merchant.password.reset", op.path("operationId").asText());
		assertEquals("重置商户登录密码", op.path("summary").asText());
		assertTrue(op.path("security").toString().contains("FrontToken"), "应为 FrontToken");

		assertEquals(0, op.path("parameters").size(), "request/body hidden");
		assertTrue(op.path("requestBody").isMissingNode(), "body 被忽略，无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("MerchantFrontPasswordResetSuccessEnvelope");
		assertTrue(envelope.path("properties").path("code").isMissingNode(), "无 code 键");
		assertTrue(envelope.path("properties").path("data").path("oneOf").toString()
				.contains("MerchantFrontPasswordResetData"), "data oneOf（另形态 []）");
		JsonNode dataDoc = schemas.path("MerchantFrontPasswordResetData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 mobile/password 2 键");
		assertEquals(2, schemas.path("MerchantFrontPasswordResetBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("MerchantFrontPasswordResetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantFrontPasswordResetBizFailEnvelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MerchantFrontUnauthorizedPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(dataDoc.toString().contains("additionalProp"));
		assertFalse(envelope.toString().contains("additionalProp"));
	}
}
