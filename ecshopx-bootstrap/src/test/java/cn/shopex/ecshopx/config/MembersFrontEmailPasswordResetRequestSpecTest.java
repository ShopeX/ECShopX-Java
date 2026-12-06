package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.members.api.front.v1.MemberEmailFrontController;
import cn.shopex.ecshopx.members.mapper.MembersMapper;
import cn.shopex.ecshopx.members.service.admin.AdminMemberRegisterSettingService;
import cn.shopex.ecshopx.members.service.email.MailSettingActivationBaseUrlResolver;
import cn.shopex.ecshopx.members.service.email.MemberEmailActivationService;
import cn.shopex.ecshopx.members.service.email.MemberEmailRegisterService;
import cn.shopex.ecshopx.members.service.email.MemberEmailVerificationService;
import cn.shopex.ecshopx.members.service.email.MemberPasswordPolicyService;
import cn.shopex.ecshopx.members.service.email.MemberPasswordResetService;
import cn.shopex.ecshopx.members.service.h5.H5LoginRequestAssembler;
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

/**
 * ECX-11429 重置密码请求（POST /api/v1/h5app/wxapp/member/email/password/reset-request）：live /v3/api-docs/front 校验
 * 公开面 security=[]、操作级 requestBody（3 键，email 必填）、200 oneOf 双 schema（防枚举统一文案）、401 Dingo、500。
 */
@SpringBootTest(
		classes = MembersFrontEmailPasswordResetRequestSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersFrontEmailPasswordResetRequestSpecTest {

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
		MemberEmailFrontController memberEmailFrontController() {
			return new MemberEmailFrontController(
					Mockito.mock(H5LoginRequestAssembler.class),
					Mockito.mock(AdminMemberRegisterSettingService.class),
					Mockito.mock(MemberEmailVerificationService.class),
					Mockito.mock(MemberEmailActivationService.class),
					Mockito.mock(MailSettingActivationBaseUrlResolver.class),
					Mockito.mock(MemberEmailRegisterService.class),
					Mockito.mock(MemberPasswordResetService.class),
					Mockito.mock(MemberPasswordPolicyService.class),
					Mockito.mock(MembersMapper.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersFrontEmailPasswordResetRequestOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/member/email/password/reset-request").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.members.email.password.resetrequest", op.path("operationId").asText());
		assertEquals("重置密码请求", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-会员邮箱"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]");

		assertEquals(0, op.path("parameters").size(), "request/body hidden");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode());
		assertTrue(reqBody.path("content").path("application/json").path("schema")
				.path("$ref").asText().contains("MembersFrontEmailPasswordResetRequestBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("MembersFrontEmailPasswordResetRequestBody");
		assertEquals(3, body.path("properties").size(), "body 恒 3 键");
		Set<String> required = new HashSet<>();
		body.path("required").forEach(n -> required.add(n.asText()));
		assertEquals(Set.of("email"), required);

		JsonNode dataDoc = schemas.path("MembersFrontEmailPasswordResetRequestData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键 message");
		JsonNode bizData = schemas.path("MembersFrontEmailPasswordResetRequestBizFailData");
		assertEquals(2, bizData.path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("MembersFrontEmailPasswordResetRequestSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersFrontEmailPasswordResetRequestBizFailEnvelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		for (String name :
				new String[] {
					"MembersFrontEmailPasswordResetRequestBody",
					"MembersFrontEmailPasswordResetRequestSuccessEnvelope",
					"MembersFrontEmailPasswordResetRequestData",
					"MembersFrontEmailPasswordResetRequestBizFailEnvelope",
					"MembersFrontEmailPasswordResetRequestBizFailData"
				}) {
			assertFalse(schemas.path(name).toString().contains("additionalProp"), name + " 不得含占位键");
		}
	}
}
