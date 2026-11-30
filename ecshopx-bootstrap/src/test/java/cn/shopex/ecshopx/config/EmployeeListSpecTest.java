package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.employeepurchase.api.admin.v1.EmployeeController;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeCreateService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeDetailService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeeListService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseEmployeeExportFacadeService;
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

/** #632 获取企业员工列表（GET）：live /v3/api-docs/admin 校验 AdminBearer、9 query 参数（含 x-datapass-block、request hidden、无 requestBody）、成功 data 3 键 total_count/list/datapass_block、员工行 19 键、200 oneOf 3、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EmployeeListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EmployeeListSpecTest {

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
		EmployeeController employeeController() {
			return new EmployeeController(
					Mockito.mock(EmployeeCreateService.class),
					Mockito.mock(EmployeeListService.class),
					Mockito.mock(EmployeePurchaseEmployeeExportFacadeService.class),
					Mockito.mock(EmployeeDetailService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void employeeListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/employees").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("employeepurchase.employee.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-企业员工"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；9 个 query 参数（request hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(9, params.size(), "应 9 个 query 参数（含 x-datapass-block）");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), "全部为 query");
			queryNames.add(p.path("name").asText());
		}
		assertTrue(queryNames.containsAll(Set.of(
				"page", "pageSize", "mobile", "account", "email", "member_mobile",
				"enterprise_id", "distributor_id", "x-datapass-block")), "9 个 query 键齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 3 键 total_count + list + datapass_block
		JsonNode data = schemas.path("EmployeeListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EmployeeListData"), "data 引用列表数据");
		JsonNode dataDoc = schemas.path("EmployeeListData");
		assertEquals(3, dataDoc.path("properties").size(), "data 恒 3 键");
		assertTrue(dataDoc.path("properties").has("total_count") && dataDoc.path("properties").has("list")
				&& dataDoc.path("properties").has("datapass_block"));
		JsonNode list = dataDoc.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("EmployeeListRow"), "list 元素引用员工行");

		// 员工行 19 键
		JsonNode row = schemas.path("EmployeeListRow");
		assertEquals(19, row.path("properties").size(), "员工行恒 19 键");
		assertTrue(row.path("properties").has("id") && row.path("properties").has("name")
				&& row.path("properties").has("distributor_name") && row.path("properties").has("auth_type"));
		assertEquals("boolean", row.path("properties").path("disabled").path("type").asText(), "disabled 为 boolean");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EmployeeListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EmployeeListActivatedFailEnvelope"));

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