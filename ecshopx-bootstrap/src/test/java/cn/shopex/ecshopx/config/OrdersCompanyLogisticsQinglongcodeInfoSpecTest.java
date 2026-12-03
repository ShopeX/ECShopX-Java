package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.CompanyRelLogisticsController;
import cn.shopex.ecshopx.orders.service.companyrellogistics.CompanyRelLogisticsAdminCreateService;
import cn.shopex.ecshopx.orders.service.companyrellogistics.CompanyRelLogisticsAdminDeleteService;
import cn.shopex.ecshopx.orders.service.companyrellogistics.CompanyRelLogisticsAdminListService;
import cn.shopex.ecshopx.orders.service.companyrellogistics.CompanyRelLogisticsTradeListService;
import cn.shopex.ecshopx.orders.service.kdniao.KdniaoQinglongSettingAdminService;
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

/** #924 青龙编码（GET /company/logistics/qinglongcode）：live /v3/api-docs/admin 校验 AdminBearer、无入参（request hidden，无 requestBody/parameters）、成功 data 1 键 qinglong_code 字符串、200 oneOf 2（成功 + @Activated，无业务 422）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCompanyLogisticsQinglongcodeInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCompanyLogisticsQinglongcodeInfoSpecTest {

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
		CompanyRelLogisticsController companyRelLogisticsController() {
			return new CompanyRelLogisticsController(
					Mockito.mock(CompanyRelLogisticsAdminCreateService.class),
					Mockito.mock(CompanyRelLogisticsAdminDeleteService.class),
					Mockito.mock(CompanyRelLogisticsAdminListService.class),
					Mockito.mock(CompanyRelLogisticsTradeListService.class),
					Mockito.mock(KdniaoQinglongSettingAdminService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersCompanyLogisticsQinglongcodeInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/company/logistics/qinglongcode").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("company.logistics.qinglongcode.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-公司物流"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无显式入参
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式入参（request hidden）");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 1 键 qinglong_code 字符串
		JsonNode data = schemas.path("OrdersCompanyLogisticsQinglongcodeInfoSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCompanyLogisticsQinglongcodeInfoData"), "data 引用编码结果");
		JsonNode dataDoc = schemas.path("OrdersCompanyLogisticsQinglongcodeInfoData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertEquals("string", dataDoc.path("properties").path("qinglong_code").path("type").asText(), "qinglong_code 为字符串");

		// 200 oneOf 2：成功 + @Activated 失败（无业务 422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("OrdersCompanyLogisticsQinglongcodeInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCompanyLogisticsQinglongcodeInfoActivatedFailEnvelope"));
		assertFalse(oneOf200.toString().contains("CompanysBizFailEnvelope"), "无业务 422 形态");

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422");
	}
}