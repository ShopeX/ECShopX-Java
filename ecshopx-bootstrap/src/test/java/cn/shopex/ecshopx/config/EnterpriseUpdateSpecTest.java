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

/** #638 更新企业（PUT，path enterpriseId + FlexibleBody）：live /v3/api-docs/admin 校验 AdminBearer、enterpriseId path + 操作级 requestBody（复用 EnterpriseCreateBody 12 键、4 键必填、request/body hidden）、成功 data 即企业行（复用 EnterpriseCreateRow 19 键）、200 oneOf 3、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EnterpriseUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EnterpriseUpdateSpecTest {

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
	void enterpriseUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/enterprise/{enterpriseId}").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("employeepurchase.enterprise.update", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-企业"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// enterpriseId path（request/body hidden）；操作级 requestBody 存在
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 enterpriseId 一个 path 参数（request/body hidden）");
		assertEquals("enterpriseId", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		JsonNode reqBody = op.path("requestBody").path("content").path("application/json").path("schema");
		assertTrue(reqBody.path("$ref").asText().contains("EnterpriseCreateBody"), "操作级 requestBody 复用添加企业 body doc");

		JsonNode schemas = root.path("components").path("schemas");
		// body：12 键，4 键必填
		JsonNode body = schemas.path("EnterpriseCreateBody");
		assertEquals(12, body.path("properties").size(), "body 恒 12 键");
		Set<String> bodyRequired = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			bodyRequired.add(r.asText());
		}
		assertEquals(Set.of("name", "enterprise_sn", "auth_type", "sort"), bodyRequired, "4 键恒必填");

		// 成功 data 即企业行（复用 EnterpriseCreateRow，19 键）
		JsonNode data = schemas.path("EnterpriseUpdateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EnterpriseCreateRow"), "data 复用企业行 schema");
		assertEquals(19, schemas.path("EnterpriseCreateRow").path("properties").size(), "企业行恒 19 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EnterpriseUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EnterpriseUpdateActivatedFailEnvelope"));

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