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

/** #922 创建公司物流（POST /company/logistics/create）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（5 键，corp_id/corp_name/corp_code/kuaidi_code 必填；request/body hidden）、成功 data 8 键、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCompanyLogisticsCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCompanyLogisticsCreateSpecTest {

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
	void ordersCompanyLogisticsCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/company/logistics/create").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("company.logistics.create", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-公司物流"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 操作级 requestBody，5 键，4 必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "requestBody required=true");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersCompanyLogisticsCreateBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersCompanyLogisticsCreateBody");
		assertEquals(5, body.path("properties").size(), "body 恒 5 键");
		for (String k : new String[] {"corp_id", "corp_name", "corp_code", "kuaidi_code", "distributor_id"}) {
			assertTrue(body.path("properties").has(k), "body 含 " + k);
		}
		Set<String> required = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			required.add(r.asText());
		}
		assertEquals(Set.of("corp_id", "corp_name", "corp_code", "kuaidi_code"), required, "4 键必填");

		// 无显式 parameters（request/body hidden）
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式 parameters");

		// 成功 data 8 键
		JsonNode data = schemas.path("OrdersCompanyLogisticsCreateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCompanyLogisticsCreateData"), "data 引用关联行");
		JsonNode dataDoc = schemas.path("OrdersCompanyLogisticsCreateData");
		assertEquals(8, dataDoc.path("properties").size(), "data 恒 8 键");
		for (String k : new String[] {"id", "corp_id", "company_id", "corp_code", "kuaidi_code",
				"corp_name", "distributor_id", "supplier_id"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersCompanyLogisticsCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCompanyLogisticsCreateActivatedFailEnvelope"));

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