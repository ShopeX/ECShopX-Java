package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.DistributorDataController;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.distributordata.AdminDistributorDataReadService;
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

/** #504 获取商城门店统计数据：live /v3/api-docs/admin 校验 AdminBearer、5 query（page/pageSize Integer 余 String）、Dingo 仅 data 信封双形态（单门店行 16 键 + total_count / 聚合行 13 键无 total_count）、200 oneOf 5、400 双形态、401 双形态。 */
@SpringBootTest(
		classes = DistributorDataSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributorDataSpecTest {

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
		DistributorDataController distributorDataController() {
			return new DistributorDataController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DatacubeShopRoutePermissionService.class),
					Mockito.mock(AdminDistributorDataReadService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributorDataOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/datacube/distributordata").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("datacube.distributor.data", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据立方门店统计"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 5 个 query 参数，均可选；page/pageSize integer，其余 string
		JsonNode params = op.path("parameters");
		assertEquals(5, params.size(), "应有 5 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 应可选");
			String name = p.path("name").asText();
			String expectedType = ("page".equals(name) || "pageSize".equals(name)) ? "integer" : "string";
			assertEquals(expectedType, p.path("schema").path("type").asText(), name + " 类型");
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");

		// 单门店分支：Dingo 仅 data；data 恒 2 键；行恒 16 键
		JsonNode singleEnvelope = schemas.path("DatacubeDistributorDataSingleSuccessEnvelope");
		assertEquals(1, singleEnvelope.path("properties").size(), "Dingo 信封仅 data 键");
		JsonNode singleData = schemas.path("DatacubeDistributorDataSingleData").path("properties");
		assertEquals(2, singleData.size(), "单门店 data 恒 2 键");
		assertTrue(singleData.has("total_count") && singleData.has("list"));
		JsonNode singleRow = schemas.path("DatacubeDistributorDataSingleRow").path("properties");
		assertEquals(16, singleRow.size(), "单门店行恒 16 键");
		assertTrue(singleRow.has("distributor_id") && singleRow.has("gmv_point_count")
				&& singleRow.has("merchant_id"));

		// 聚合分支：data 恒 1 键 list（无 total_count）；行恒 13 键
		JsonNode aggData = schemas.path("DatacubeDistributorDataAggregatedData").path("properties");
		assertEquals(1, aggData.size(), "聚合 data 恒 1 键");
		assertTrue(aggData.has("list"));
		assertFalse(aggData.has("total_count"), "聚合分支无 total_count");
		JsonNode aggRow = schemas.path("DatacubeDistributorDataAggregatedRow").path("properties");
		assertEquals(13, aggRow.size(), "聚合行恒 13 键");
		assertTrue(aggRow.has("count_date") && aggRow.has("company_id") && aggRow.has("member_count"));
		assertFalse(aggRow.has("distributor_id"), "聚合行无 distributor_id");

		// 200 oneOf 5：单门店 + 聚合 + @Activated 失败 + 嵌入 403 + 业务 422
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(5, oneOf200.size(), "200 oneOf 恒 5 形态");
		assertTrue(oneOf200.toString().contains("DatacubeDistributorDataSingleSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeDistributorDataAggregatedSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeDistributorDataActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataForbiddenEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 400 双形态：参数类型错误 + 日期格式无效
		JsonNode oneOf400 =
				op.path("responses").path("400").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf400.size(), "400 oneOf 恒 2 形态");
		assertTrue(oneOf400.toString().contains("CompanysParamTypeMismatchEnvelope"));
		assertTrue(oneOf400.toString().contains("DatacubeCompanyDataDateBadRequestEnvelope"));

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("DatacubeCompanyDataUnauthorizedPlainEnvelope"));

		// 403 标准信封 + 500
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}