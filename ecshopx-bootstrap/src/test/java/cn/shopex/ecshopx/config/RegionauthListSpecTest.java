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

/** #429 地区权限列表：live /v3/api-docs/admin 校验 AdminBearer、4 个可选 query、data 2 键行 6 键、400 类型错误与 @Activated 信封。 */
@SpringBootTest(
		classes = RegionauthListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class RegionauthListSpecTest {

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
	void regionauthListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/regionauth").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.regionauth.list", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET：4 个可选 query，无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(4, params.size(), "应有 4 个 query 参数");
		boolean hasPage = false;
		boolean hasPageSize = false;
		boolean hasRegionauthId = false;
		boolean hasState = false;
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), "query 参数均可选");
			switch (p.path("name").asText()) {
				case "page" -> hasPage = true;
				case "pageSize" -> hasPageSize = true;
				case "regionauth_id" -> hasRegionauthId = true;
				case "state" -> hasState = true;
				default -> { }
			}
		}
		assertTrue(hasPage && hasPageSize && hasRegionauthId && hasState, "4 个 query 参数均须声明");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 成功 data：恒 2 键；list items ref 行 schema；行恒 6 键
		JsonNode data = root.path("components").path("schemas").path("CompanysRegionauthListData");
		JsonNode dataProps = data.path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("total_count") && dataProps.has("list"));
		assertEquals("array", dataProps.path("list").path("type").asText());
		assertTrue(dataProps.path("list").path("items").toString().contains("CompanysRegionauthListRow"));
		JsonNode row = root.path("components").path("schemas").path("CompanysRegionauthListRow");
		assertEquals(6, row.path("properties").size(), "行恒 6 键");
		assertTrue(row.path("properties").has("regionauth_id") && row.path("properties").has("regionauth_name")
				&& row.path("properties").has("state") && row.path("properties").has("company_id")
				&& row.path("properties").has("created") && row.path("properties").has("updated"));

		// 200 oneOf 含成功信封、@Activated 失败信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysRegionauthListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysRegionauthListActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 400 类型错误标准信封 + 401 双形态 + 403 标准信封 + 500
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("CompanysRegionauthListParamTypeFailEnvelope"));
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