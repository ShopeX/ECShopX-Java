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

/** #581 获取店铺白名单（GET）：live /v3/api-docs/admin 校验 AdminBearer、8 query 参数（request hidden、无 requestBody）、成功 data 2 键（list 行 7 键 + distributor_info 3 键、total_count 字符串）、200 oneOf 2（成功 + Dingo 422）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionWhiteListGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionWhiteListGetSpecTest {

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
	void distributionWhiteListGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distributor/whitelist/get").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.whitelist.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销白名单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET：无 requestBody；8 query 参数（request hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(8, params.size(), "应 8 个 query 参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), "全部为 query");
			queryNames.add(p.path("name").asText());
		}
		assertTrue(queryNames.contains("page"), "page");
		assertTrue(queryNames.contains("page_size"), "page_size");
		assertTrue(queryNames.contains("pageSize"), "pageSize 别名");
		assertTrue(queryNames.contains("search_mobile"), "search_mobile");
		assertTrue(queryNames.contains("mobile"), "mobile");
		assertTrue(queryNames.contains("username"), "username");
		assertTrue(queryNames.contains("shop_code"), "shop_code");
		assertTrue(queryNames.contains("distributor_id"), "distributor_id");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 2 键 list/total_count，total_count 为字符串
		JsonNode getData = schemas.path("DistributionWhiteListGetData");
		assertEquals(2, getData.path("properties").size(), "data 恒 2 键");
		assertEquals("string", getData.path("properties").path("total_count").path("type").asText(),
				"total_count 应为字符串");
		JsonNode listProp = getData.path("properties").path("list");
		assertEquals("array", listProp.path("type").asText(), "list 应为数组");
		assertTrue(listProp.path("items").path("$ref").asText().contains("DistributionWhiteListGetRow"),
				"list 元素应引用白名单行");

		// 行恒 7 键；distributor_info 元素 3 键
		JsonNode row = schemas.path("DistributionWhiteListGetRow");
		assertEquals(7, row.path("properties").size(), "行恒 7 键");
		JsonNode distInfo = row.path("properties").path("distributor_info");
		assertEquals("array", distInfo.path("type").asText(), "distributor_info 应为数组");
		assertTrue(distInfo.path("items").path("$ref").asText().contains("DistributionWhiteListGetDistributorInfo"),
				"distributor_info 元素引用");
		assertEquals(3, schemas.path("DistributionWhiteListGetDistributorInfo").path("properties").size(),
				"distributor_info 元素恒 3 键");

		// 200 oneOf 2：成功 + Dingo 业务失败（422 page 格式）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("DistributionWhiteListGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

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