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

/** #637 获取企业详情（GET）：live /v3/api-docs/admin 校验 AdminBearer、enterpriseId path（request hidden、无 requestBody）、成功 data oneOf 2（企业行 19 键 / 空数组）、200 oneOf 3、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EnterpriseInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EnterpriseInfoSpecTest {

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
	void enterpriseInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/enterprise/{enterpriseId}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("employeepurchase.enterprise.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-企业"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// enterpriseId path（request hidden）；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 enterpriseId 一个 path 参数");
		assertEquals("enterpriseId", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data oneOf 2（企业行 / 空数组）
		JsonNode data = schemas.path("EnterpriseInfoSuccessEnvelope").path("properties").path("data");
		JsonNode dataOneOf = data.path("oneOf");
		assertEquals(2, dataOneOf.size(), "data oneOf 恒 2 形态（对象 / []）");
		assertTrue(dataOneOf.toString().contains("EnterpriseInfoRow"), "data 含企业行");
		assertTrue(dataOneOf.toString().contains("EnterpriseInfoEmptyArray"), "data 含空数组");
		JsonNode row = schemas.path("EnterpriseInfoRow");
		assertEquals(19, row.path("properties").size(), "企业行恒 19 键（14 基础 + 5 SMTP）");
		assertTrue(row.path("properties").has("id") && row.path("properties").has("email_password"));
		assertEquals("array", schemas.path("EnterpriseInfoEmptyArray").path("type").asText(), "空数组形态为 array");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EnterpriseInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EnterpriseInfoActivatedFailEnvelope"));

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