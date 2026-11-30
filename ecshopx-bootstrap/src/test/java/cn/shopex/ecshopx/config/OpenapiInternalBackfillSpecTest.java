package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.openapi.OpenapiCompanyInfoPort;
import cn.shopex.ecshopx.openapi.thirdapi.v1.CompanyController;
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

/**
 * backfill 冒烟：openapi internal 端点（#1 ecx.company.info）操作级 requestBody 生效，
 * 且空 @SecurityRequirements 使 security: []（internal 免 sign，不沿用 OpenapiSign 默认）。
 */
@SpringBootTest(
		classes = OpenapiInternalBackfillSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OpenapiInternalBackfillSpecTest {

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
		CompanyController companyController() {
			return new CompanyController(Mockito.mock(OpenapiCompanyInfoPort.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void companyInfoOperationLevelBodyAndEmptySecurity() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/openapi"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/openapi/internal/v1/ecx.company.info").path("post");
		// 操作级 requestBody 生效（参数级桥梁会被 springdoc 丢弃）
		JsonNode content = op.path("requestBody").path("content");
		assertTrue(content.has("application/json"), "requestBody 应含 application/json");
		assertEquals(
				"#/components/schemas/EcxCompanyInfoBody",
				content.path("application/json").path("schema").path("$ref").asText());
		// internal 免 sign：security 为空数组，不沿用分组默认 OpenapiSign
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "internal 端点 security 应为 []");
		// query 通道保留
		boolean hasCountryCodeQuery = false;
		for (JsonNode p : op.path("parameters")) {
			if ("country_code".equals(p.path("name").asText())
					&& "query".equals(p.path("in").asText())) {
				hasCountryCodeQuery = true;
			}
		}
		assertTrue(hasCountryCodeQuery, "country_code query 参数应保留");
	}
}