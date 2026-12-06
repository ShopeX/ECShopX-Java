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
 * ECX-11429 商家登录（POST /api/v1/h5app/wxapp/merchant/login）：live /v3/api-docs/front 校验
 * 公开面 security=[]、操作级 requestBody（3 键，mobile/vcode 必填）、200 oneOf 双 schema（{data:{token}} 无 code/msg + 422）、500。
 */
@SpringBootTest(
		classes = MerchantFrontLoginSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantFrontLoginSpecTest {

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
	void merchantFrontLoginOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/merchant/login").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.merchant.login", op.path("operationId").asText());
		assertEquals("商家登录", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");

		assertEquals(0, op.path("parameters").size(), "request/origin/body hidden");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode());
		assertTrue(reqBody.path("content").path("application/json").path("schema")
				.path("$ref").asText().contains("MerchantFrontLoginBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MerchantFrontLoginBody");
		assertEquals(3, body.path("properties").size(), "body 恒 3 键");
		java.util.Set<String> required = new java.util.HashSet<>();
		body.path("required").forEach(n -> required.add(n.asText()));
		assertEquals(java.util.Set.of("mobile", "vcode"), required);

		JsonNode envelope = schemas.path("MerchantFrontLoginSuccessEnvelope");
		assertTrue(envelope.path("properties").path("code").isMissingNode(), "成功信封无 code 键");
		assertEquals(1, envelope.path("properties").size(), "恒仅 data");
		assertEquals(1, schemas.path("MerchantFrontLoginData").path("properties").size(), "data 恒 1 键 token");
		assertEquals(2, schemas.path("MerchantFrontLoginBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("MerchantFrontLoginSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantFrontLoginBizFailEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("401").isMissingNode(), "无 401 面（拦截器不介入）");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(body.toString().contains("additionalProp"));
		assertFalse(envelope.toString().contains("additionalProp"));
	}
}
