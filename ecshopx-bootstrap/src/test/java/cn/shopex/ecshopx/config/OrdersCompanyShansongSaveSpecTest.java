package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.CompanyRelShansongController;
import cn.shopex.ecshopx.orders.service.companyrelshansong.CompanyRelShansongAdminSaveService;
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

/** #927 保存闪送配置（POST /company/shansong/info）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（6 键全必填；request/body hidden）、成功 data 10 键（online/freight_type/is_open 布尔，无 business_list）、200 oneOf 3（成功 + 嵌入 422 + @Activated）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCompanyShansongSaveSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCompanyShansongSaveSpecTest {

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
		CompanyRelShansongController companyRelShansongController() {
			return new CompanyRelShansongController(Mockito.mock(CompanyRelShansongAdminSaveService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersCompanyShansongSaveOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/company/shansong/info").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("company.shansong.info.save", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-公司闪送"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 操作级 requestBody，6 键全必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertTrue(rb.path("required").asBoolean(), "requestBody required=true");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersCompanyShansongSaveBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersCompanyShansongSaveBody");
		assertEquals(6, body.path("properties").size(), "body 恒 6 键");
		for (String k : new String[] {"shop_id", "client_id", "app_secret", "online", "freight_type", "is_open"}) {
			assertTrue(body.path("properties").has(k), "body 含 " + k);
		}
		Set<String> required = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			required.add(r.asText());
		}
		assertEquals(Set.of("shop_id", "client_id", "app_secret", "online", "freight_type", "is_open"), required, "6 键全必填");

		// 无显式 parameters（request/body hidden）
		JsonNode params = op.path("parameters");
		assertTrue(params.isMissingNode() || params.isEmpty(), "无显式 parameters");

		// 成功 data 10 键，布尔三键，无 business_list
		JsonNode data = schemas.path("OrdersCompanyShansongSaveSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersCompanyShansongSaveData"), "data 引用配置行");
		JsonNode dataDoc = schemas.path("OrdersCompanyShansongSaveData");
		assertEquals(10, dataDoc.path("properties").size(), "data 恒 10 键");
		for (String k : new String[] {"id", "company_id", "shop_id", "client_id", "app_secret",
				"online", "freight_type", "is_open", "created", "updated"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}
		assertFalse(dataDoc.path("properties").has("business_list"), "保存响应无 business_list");
		for (String k : new String[] {"online", "freight_type", "is_open"}) {
			assertEquals("boolean", dataDoc.path("properties").path(k).path("type").asText(), k + " 为布尔");
		}

		// 200 oneOf 3：成功 + Dingo 业务失败（嵌入 422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersCompanyShansongSaveSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCompanyShansongSaveActivatedFailEnvelope"));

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