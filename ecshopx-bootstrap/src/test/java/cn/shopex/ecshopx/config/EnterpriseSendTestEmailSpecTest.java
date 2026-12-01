package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.employeepurchase.api.admin.v1.EnterpriseController;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseCreateService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseDeleteService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseInfoService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseListService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseQrcodeService;
import cn.shopex.ecshopx.employeepurchase.service.EnterpriseSendTestEmailService;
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

/** #640 发送测试邮件（POST FlexibleBody）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（enterprise_id/email 均必填、request/body hidden 无可见参数）、成功 data 1 键 status（boolean）、200 oneOf 3、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EnterpriseSendTestEmailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EnterpriseSendTestEmailSpecTest {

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
		EnterpriseController enterpriseController() {
			return new EnterpriseController(
					Mockito.mock(EnterpriseCreateService.class),
					Mockito.mock(EnterpriseSendTestEmailService.class),
					Mockito.mock(EnterpriseListService.class),
					Mockito.mock(EnterpriseQrcodeService.class),
					Mockito.mock(EnterpriseInfoService.class),
					Mockito.mock(EnterpriseDeleteService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void enterpriseSendTestEmailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/enterprise/sendtestemail").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("employeepurchase.enterprise.sendtestemail", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-企业"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body hidden → 无可见参数；操作级 requestBody 存在
		assertEquals(0, op.path("parameters").size(), "request/body hidden，无可见参数");
		JsonNode reqBody = op.path("requestBody").path("content").path("application/json").path("schema");
		assertTrue(reqBody.path("$ref").asText().contains("EnterpriseSendTestEmailBody"), "操作级 requestBody 引用 body doc");

		JsonNode schemas = root.path("components").path("schemas");
		// body：2 键均必填
		JsonNode body = schemas.path("EnterpriseSendTestEmailBody");
		assertEquals(2, body.path("properties").size(), "body 恒 2 键");
		assertTrue(body.path("properties").has("enterprise_id") && body.path("properties").has("email"));
		Set<String> bodyRequired = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			bodyRequired.add(r.asText());
		}
		assertEquals(Set.of("enterprise_id", "email"), bodyRequired, "两键均必填");

		// 成功 data 恒 1 键 status（boolean）
		JsonNode data = schemas.path("EnterpriseSendTestEmailSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EnterpriseSendTestEmailData"), "data 引用发送结果");
		JsonNode dataDoc = schemas.path("EnterpriseSendTestEmailData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", dataDoc.path("properties").path("status").path("type").asText(), "status 为 boolean");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EnterpriseSendTestEmailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EnterpriseSendTestEmailActivatedFailEnvelope"));

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}