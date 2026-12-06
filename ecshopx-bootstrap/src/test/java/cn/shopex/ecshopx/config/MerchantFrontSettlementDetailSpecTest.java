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
 * ECX-11429 商户入驻详情（GET /api/v1/h5app/wxapp/merchant/settlementapply/detail）：live /v3/api-docs/front 校验
 * FrontToken、无入参、data 恒 30 键（27 基础+3 类目富化）、200 oneOf、401、500。
 */
@SpringBootTest(
		classes = MerchantFrontSettlementDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantFrontSettlementDetailSpecTest {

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
	void merchantFrontSettlementDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/merchant/settlementapply/detail").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.merchant.settlementapply.detail", op.path("operationId").asText());
		assertEquals("商户入驻详情", op.path("summary").asText());
		assertTrue(op.path("security").toString().contains("FrontToken"), "应为 FrontToken");

		assertTrue(op.path("requestBody").isMissingNode());
		assertEquals(0, op.path("parameters").size(), "无入参");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode row = schemas.path("MerchantFrontSettlementDetailRow");
		assertEquals(30, row.path("properties").size(), "详情行恒 30 键");
		for (String k : new String[] {"id", "mobile", "contact_mobile", "legal_cert_id", "card_id_mask", "bank_mobile",
				"main_category_selection", "main_category_names", "main_category_resolved_level3_ids"}) {
			assertFalse(row.path("properties").path(k).isMissingNode(), "行应含 " + k);
		}
		assertEquals(2, schemas.path("MerchantFrontSettlementDetailBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("MerchantFrontSettlementDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantFrontSettlementDetailBizFailEnvelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MerchantFrontUnauthorizedPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(row.toString().contains("additionalProp"));
	}
}
