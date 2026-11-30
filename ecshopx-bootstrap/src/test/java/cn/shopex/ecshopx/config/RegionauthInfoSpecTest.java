package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.api.admin.v1.RegionauthController;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthCreateService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthDelService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthDetailService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthEnableService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthListService;
import cn.shopex.ecshopx.companys.service.regionauth.RegionauthUpdateService;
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

/** #431 地区权限详情：live /v3/api-docs/admin 校验 AdminBearer、path id 必填、data 单行 6 键（复用列表行）、@Activated 失败信封。 */
@SpringBootTest(
		classes = RegionauthInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class RegionauthInfoSpecTest {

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
		RegionauthController regionauthController() {
			return new RegionauthController(
					Mockito.mock(RegionauthCreateService.class),
					Mockito.mock(RegionauthEnableService.class),
					Mockito.mock(RegionauthUpdateService.class),
					Mockito.mock(RegionauthDelService.class),
					Mockito.mock(RegionauthListService.class),
					Mockito.mock(RegionauthDetailService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void regionauthInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		// springdoc 输出路径剥离正则约束
		JsonNode op = root.path("paths").path("/api/v1/regionauth/{id}").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.regionauth.info", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 1 个必填 path 参数 id，无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 id 一个 path 参数");
		assertEquals("id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "path 参数必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 成功 data：单行对象 ref 列表行 schema（恒 6 键）
		JsonNode envelope = root.path("components").path("schemas").path("CompanysRegionauthInfoSuccessEnvelope");
		JsonNode data = envelope.path("properties").path("data");
		assertTrue(data.toString().contains("CompanysRegionauthListRow"), "data 应复用列表行 schema");
		JsonNode row = root.path("components").path("schemas").path("CompanysRegionauthListRow");
		assertEquals(6, row.path("properties").size(), "行恒 6 键");

		// 200 oneOf 含成功信封、@Activated 失败信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysRegionauthInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysRegionauthInfoActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态 + 403 标准信封 + 500
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}