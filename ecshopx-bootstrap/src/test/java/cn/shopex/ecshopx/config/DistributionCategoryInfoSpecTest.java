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

/** #551 获取店铺分类详情：live /v3/api-docs/admin 校验 AdminBearer、categoryId path（String 必填）、无 requestBody、成功 data oneOf 2（6 键行 + 空数组）、401 双形态、403 平铺、500、无真实 400/422（非法 id/不存在 → data=[]）。 */
@SpringBootTest(
		classes = DistributionCategoryInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionCategoryInfoSpecTest {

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
	void distributionCategoryInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distributor/category/{categoryId}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.category.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-店铺分类"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 categoryId 一个 path 参数（String 必填）；request hidden；无 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 categoryId 一个 path 参数");
		assertEquals("categoryId", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(false), "path 必填");
		assertEquals("string", params.get(0).path("schema").path("type").asText());
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data oneOf 2：6 键行 + 空数组
		JsonNode dataOneOf =
				schemas.path("DistributionCategoryInfoSuccessEnvelope").path("properties").path("data").path("oneOf");
		assertEquals(2, dataOneOf.size(), "data oneOf 恒 2 形态");
		assertTrue(dataOneOf.toString().contains("DistributionCategoryListRow"), "应含 6 键行");
		assertTrue(dataOneOf.toString().contains("DistributionCategoryInfoEmptyArray"), "应含空数组形态");
		assertEquals(6, schemas.path("DistributionCategoryListRow").path("properties").size(), "分类行恒 6 键");
		assertFalse(schemas.path("DistributionCategoryInfoEmptyArray").isMissingNode(), "空数组 schema 应存在");

		// 200 单一成功信封（data 内部 oneOf）
		assertTrue(op.path("responses").path("200").path("content").path("application/json")
				.path("schema").toString().contains("DistributionCategoryInfoSuccessEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器平铺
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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422（非法 id/不存在 → data=[]）");
	}
}