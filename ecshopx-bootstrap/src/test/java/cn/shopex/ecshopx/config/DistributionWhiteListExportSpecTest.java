package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.distribution.api.admin.v1.DistributorWhiteListController;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListAddService;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListDeleteService;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListListService;
import cn.shopex.ecshopx.distribution.service.export.DistributorWhiteListExportService;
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

/** #580 导出白名单（GET 双通道）：live /v3/api-docs/admin 校验 AdminBearer、5 query + 1 header 参数（request/body hidden、无 GET requestBody）、成功 data 1 键 status、200 单一成功信封（服务吞异常无 Dingo 业务失败）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionWhiteListExportSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionWhiteListExportSpecTest {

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
		DistributorWhiteListController distributorWhiteListController() {
			return new DistributorWhiteListController(
					Mockito.mock(DistributorWhiteListAddService.class),
					Mockito.mock(DistributorWhiteListExportService.class),
					Mockito.mock(DistributorWhiteListListService.class),
					Mockito.mock(DistributorWhiteListDeleteService.class),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionWhiteListExportOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distributor/whitelist/export").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.whitelist.export", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销白名单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 双通道：无 requestBody；5 query + 1 header（request/body hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(6, params.size(), "应 5 query + 1 header 参数");
		Set<String> queryNames = new HashSet<>();
		Set<String> headerNames = new HashSet<>();
		for (JsonNode p : params) {
			if ("query".equals(p.path("in").asText())) {
				queryNames.add(p.path("name").asText());
			} else if ("header".equals(p.path("in").asText())) {
				headerNames.add(p.path("name").asText());
			}
		}
		assertTrue(queryNames.contains("search_mobile"), "search_mobile query");
		assertTrue(queryNames.contains("mobile"), "mobile query");
		assertTrue(queryNames.contains("username"), "username query");
		assertTrue(queryNames.contains("shop_code"), "shop_code query");
		assertTrue(queryNames.contains("distributor_id"), "distributor_id query");
		assertTrue(headerNames.contains("x-datapass-block"), "x-datapass-block header");

		// 成功 data 恒 1 键 status
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode expData =
				schemas.path("DistributionWhiteListExportSuccessEnvelope").path("properties").path("data");
		assertTrue(expData.path("$ref").asText().contains("DistributionWhiteListExportData"), "data 应引用导出结果");
		assertEquals(1, schemas.path("DistributionWhiteListExportData").path("properties").size(), "data 恒 1 键");
		assertTrue(schemas.path("DistributionWhiteListExportData").path("properties").has("status"), "data.status");

		// 200 单一成功信封（服务吞异常，无 Dingo 业务失败 oneOf）
		JsonNode schema200 =
				op.path("responses").path("200").path("content").path("application/json").path("schema");
		assertTrue(schema200.path("$ref").asText().contains("DistributionWhiteListExportSuccessEnvelope"),
				"200 应引用导出成功信封");
		assertTrue(schema200.path("oneOf").isMissingNode(), "200 无 oneOf（无业务失败形态）");

		// 401 双形态：过滤器 Dingo + 控制器包装（unauthorized=true）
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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422");
	}
}