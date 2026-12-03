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

/** #923 公司启用物流（GET /company/logistics/list）：live /v3/api-docs/admin 校验 AdminBearer、3 query 参数均可选（request hidden，无 requestBody）、成功 data 2 键 total_count/list（异构行 14 键，corp_id/id 多态）、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCompanyLogisticsListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCompanyLogisticsListSpecTest {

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
	void ordersCompanyLogisticsListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/company/logistics/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("company.logistics.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-公司物流"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；3 query 参数均可选
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "应 3 个 query 参数");
		Set<String> expected = new HashSet<>(Set.of("distributor_id", "corp_name", "status"));
		Set<String> seen = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "query 参数均可选");
			seen.add(p.path("name").asText());
		}
		assertEquals(expected, seen, "3 个 query 参数齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 2 键 total_count + list
		JsonNode data = schemas.path("OrdersCompanyLogisticsListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCompanyLogisticsListData"), "data 引用列表结果");
		JsonNode dataDoc = schemas.path("OrdersCompanyLogisticsListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertEquals("integer", dataDoc.path("properties").path("total_count").path("type").asText());
		JsonNode list = dataDoc.path("properties").path("list");
		assertEquals("array", list.path("type").asText(), "list 为数组");
		assertTrue(list.path("items").path("$ref").asText().contains("OrdersCompanyLogisticsListRow"), "list 元素引用物流行");

		// 异构行 14 键
		JsonNode row = schemas.path("OrdersCompanyLogisticsListRow");
		assertEquals(14, row.path("properties").size(), "物流行 14 键（异构并集）");
		for (String k : new String[] {"corp_id", "corp_code", "kuaidi_code", "full_name", "corp_name",
				"order_sort", "custom", "created", "updated", "phone", "logo", "id", "company_id", "is_enable"}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersCompanyLogisticsListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCompanyLogisticsListActivatedFailEnvelope"));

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