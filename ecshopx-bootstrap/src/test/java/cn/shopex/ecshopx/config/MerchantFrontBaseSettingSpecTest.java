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
 * ECX-11429 获取商户基础设置（GET /api/v1/h5app/wxapp/merchant/basesetting）：live /v3/api-docs/front 校验
 * 公开面 security=[]、无入参、data 恒 3 键子集、401 标准 ApiResult（非 Dingo）、500。
 */
@SpringBootTest(
		classes = MerchantFrontBaseSettingSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantFrontBaseSettingSpecTest {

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
	void merchantFrontBaseSettingOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/merchant/basesetting").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.merchant.basesetting", op.path("operationId").asText());
		assertEquals("获取商户基础设置", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-商户"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");

		assertTrue(op.path("requestBody").isMissingNode());
		assertEquals(0, op.path("parameters").size(), "无入参");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataDoc = schemas.path("MerchantFrontBaseSettingData");
		assertEquals(3, dataDoc.path("properties").size(), "data 恒 3 键子集");
		assertEquals("string", dataDoc.path("properties").path("display_on_pc").path("type").asText());
		assertEquals("array", dataDoc.path("properties").path("settled_type").path("type").asText());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MerchantFrontUnauthorizedPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode());

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(schemas.path("MerchantFrontBaseSettingSuccessEnvelope").toString().contains("additionalProp"));
		assertFalse(dataDoc.toString().contains("additionalProp"));
	}
}
