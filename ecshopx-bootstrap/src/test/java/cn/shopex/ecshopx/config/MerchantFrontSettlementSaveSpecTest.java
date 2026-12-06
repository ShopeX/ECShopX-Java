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
 * ECX-11429 保存商户入驻信息（POST /api/v1/h5app/wxapp/merchant/settlementapply/{step}）：live /v3/api-docs/front 校验
 * FrontToken、path step + 操作级 requestBody（18 键按 step 分支）、200 oneOf（{data:{status:true}} + 422）、401、500。
 */
@SpringBootTest(
		classes = MerchantFrontSettlementSaveSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantFrontSettlementSaveSpecTest {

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
	void merchantFrontSettlementSaveOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/merchant/settlementapply/{step}").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.merchant.settlementapply.save", op.path("operationId").asText());
		assertEquals("保存商户入驻信息", op.path("summary").asText());
		assertTrue(op.path("security").toString().contains("FrontToken"), "应为 FrontToken");

		assertEquals(1, op.path("parameters").size());
		assertEquals("step", op.path("parameters").get(0).path("name").asText());
		assertEquals("path", op.path("parameters").get(0).path("in").asText());

		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode());
		assertTrue(reqBody.path("content").path("application/json").path("schema")
				.path("$ref").asText().contains("MerchantFrontSettlementSaveBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MerchantFrontSettlementSaveBody");
		assertEquals(18, body.path("properties").size(), "body 18 键（step1 2 + step2 15 + step3 1）");
		for (String k : new String[] {"settled_type", "main_category_selection", "contact_mobile", "bank_acct_type", "submit"}) {
			assertFalse(body.path("properties").path(k).isMissingNode(), "body 应含 " + k);
		}

		JsonNode envelope = schemas.path("MerchantFrontSettlementSaveSuccessEnvelope");
		assertTrue(envelope.path("properties").path("code").isMissingNode(), "无 code 键");
		assertEquals(1, schemas.path("MerchantFrontSettlementSaveData").path("properties").size());
		assertEquals(2, schemas.path("MerchantFrontSettlementSaveBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("MerchantFrontSettlementSaveSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantFrontSettlementSaveBizFailEnvelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MerchantFrontUnauthorizedPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(body.toString().contains("additionalProp"));
		assertFalse(envelope.toString().contains("additionalProp"));
	}
}
