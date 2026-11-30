package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.CompanyDataController;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.companydata.AdminCompanyDataReadService;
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

/** #501 获取商城统计数据：live /v3/api-docs/admin 校验 AdminBearer、6 query（page/pageSize 忽略 + start/end/order_class/act_id 隐式）、Dingo 仅 data 信封（商城行 12 键 / merchant 行 15 键）、200 oneOf 5、400 双形态（类型错误/日期格式）、401 双形态。 */
@SpringBootTest(
		classes = CompanyDataSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class CompanyDataSpecTest {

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
		CompanyDataController companyDataController() {
			return new CompanyDataController(
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DatacubeShopRoutePermissionService.class),
					Mockito.mock(AdminCompanyDataReadService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void companyDataOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/datacube/companydata").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("datacube.company.data", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据立方商城统计"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 6 个 query 参数（page/pageSize Integer + start/end/order_class/act_id String），均可选
		JsonNode params = op.path("parameters");
		assertEquals(6, params.size(), "应有 6 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 应可选");
		}
		String ps = params.toString();
		assertTrue(ps.contains("page") && ps.contains("pageSize") && ps.contains("start")
				&& ps.contains("end") && ps.contains("order_class") && ps.contains("act_id"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功 Dingo 信封仅 data 键（无 code/msg）；商城分支 data 恒 2 键、行 12 键
		JsonNode companyEnvelope = schemas.path("DatacubeCompanyDataCompanySuccessEnvelope");
		assertEquals(1, companyEnvelope.path("properties").size(), "Dingo 信封仅 data 键");
		assertTrue(companyEnvelope.path("properties").has("data"));
		JsonNode companyData = schemas.path("DatacubeCompanyDataCompanyData").path("properties");
		assertEquals(2, companyData.size(), "data 恒 2 键");
		assertTrue(companyData.has("total_count") && companyData.has("list"));
		JsonNode companyRow = schemas.path("DatacubeCompanyDataCompanyRow").path("properties");
		assertEquals(12, companyRow.size(), "商城行恒 12 键");
		assertTrue(companyRow.has("id") && companyRow.has("count_date") && companyRow.has("company_id")
				&& companyRow.has("member_count") && companyRow.has("aftersales_count")
				&& companyRow.has("refunded_count") && companyRow.has("amount_payed_count")
				&& companyRow.has("order_count") && companyRow.has("order_payed_count")
				&& companyRow.has("gmv_count") && companyRow.has("order_class") && companyRow.has("act_id"));

		// merchant 分支行 15 键
		JsonNode merchantRow = schemas.path("DatacubeCompanyDataMerchantRow").path("properties");
		assertEquals(15, merchantRow.size(), "merchant 行恒 15 键");
		assertTrue(merchantRow.has("amount_point_payed_count") && merchantRow.has("order_point_count")
				&& merchantRow.has("order_point_payed_count") && merchantRow.has("gmv_point_count")
				&& merchantRow.has("merchant_id"));

		// 200 oneOf 5：商城成功 + merchant 成功 + @Activated 失败 + 嵌入 403 + 业务 422
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(5, oneOf200.size(), "200 oneOf 恒 5 形态");
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataCompanySuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataMerchantSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DatacubeCompanyDataForbiddenEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 400 双形态：参数类型错误 + 日期格式无效
		JsonNode oneOf400 =
				op.path("responses").path("400").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf400.size(), "400 oneOf 恒 2 形态");
		assertTrue(oneOf400.toString().contains("CompanysParamTypeMismatchEnvelope"));
		assertTrue(oneOf400.toString().contains("DatacubeCompanyDataDateBadRequestEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器原文 ApiResult 401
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