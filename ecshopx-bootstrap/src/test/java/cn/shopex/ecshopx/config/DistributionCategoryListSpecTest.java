package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.distribution.api.admin.v1.DistributorCategoryController;
import cn.shopex.ecshopx.distribution.service.DistributorCategoryService;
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

/** #548 获取店铺分类列表：live /v3/api-docs/admin 校验 AdminBearer、3 query（page/pageSize Integer 必填 + category_name 可选）、无 requestBody、标准 ApiResult data 恒 2 键（行 6 键）、200 oneOf 2（成功 + 嵌入 422 校验）、401 双形态（Dingo + 平铺）、403 平铺、500、无真实 400/422（类级无 @DingoResponse）。 */
@SpringBootTest(
		classes = DistributionCategoryListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionCategoryListSpecTest {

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
		DistributorCategoryController distributorCategoryController() {
			return new DistributorCategoryController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DistributorCategoryService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionCategoryListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distributor/category").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.category.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-店铺分类"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 3 个 query：page/pageSize Integer 必填，category_name String 可选；HttpServletRequest hidden；无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "应有 3 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			boolean isInt = "page".equals(name) || "pageSize".equals(name);
			assertEquals(isInt ? "integer" : "string", p.path("schema").path("type").asText(), name + " 类型");
			assertEquals(isInt, p.path("required").asBoolean(false), name + " 必填性");
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功标准 ApiResult：data 恒 2 键 total_count + list
		JsonNode dataProps = schemas.path("DistributionCategoryListData").path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("total_count"));
		assertTrue(dataProps.has("list"));
		// 行恒 6 键
		JsonNode rowProps = schemas.path("DistributionCategoryListRow").path("properties");
		assertEquals(6, rowProps.size(), "店铺分类行恒 6 键");
		assertTrue(rowProps.has("category_id"));
		assertTrue(rowProps.has("category_code"));
		assertTrue(rowProps.has("updated"));

		// 200 oneOf 2：成功 + 嵌入 422 校验失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("DistributionCategoryListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器平铺（类级无 @DingoResponse）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("DistributionCategoryUnauthorizedPlainEnvelope"));

		// 403 平铺 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（校验走 200 嵌入）");
	}
}