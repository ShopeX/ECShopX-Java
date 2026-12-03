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

/** #921 删除公司物流（DELETE /company/logistics/{id}）：live /v3/api-docs/admin 校验 AdminBearer、1 path id 必填 + 1 query distributor_id 可选缺省 0（request hidden，无 requestBody）、成功 HTTP 200 空响应体（ResponseEntity<Void>，200 oneOf 仅 2 失败信封 BizFail+ActivatedFail，无成功信封）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCompanyLogisticsDeleteSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCompanyLogisticsDeleteSpecTest {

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
	void ordersCompanyLogisticsDeleteOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/company/logistics/{id}").path("delete");
		assertFalse(op.isMissingNode(), "DELETE operation 应存在");
		assertEquals("company.logistics.delete", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-公司物流"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无 requestBody；1 path id + 1 query distributor_id
		assertTrue(op.path("requestBody").isMissingNode(), "DELETE 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "应 2 个参数");
		boolean hasPath = false;
		boolean hasQuery = false;
		for (JsonNode p : params) {
			if ("path".equals(p.path("in").asText()) && "id".equals(p.path("name").asText())) {
				hasPath = true;
				assertTrue(p.path("required").asBoolean(), "id 必填");
			}
			if ("query".equals(p.path("in").asText()) && "distributor_id".equals(p.path("name").asText())) {
				hasQuery = true;
				assertFalse(p.path("required").asBoolean(), "distributor_id 可选");
			}
		}
		assertTrue(hasPath && hasQuery, "path id + query distributor_id 齐全");

		// 200 oneOf 2：仅失败信封（成功为空响应体，无成功信封）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 失败形态");
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCompanyLogisticsDeleteActivatedFailEnvelope"));
		assertFalse(oneOf200.toString().contains("SuccessEnvelope"), "成功为空体，无成功信封");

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