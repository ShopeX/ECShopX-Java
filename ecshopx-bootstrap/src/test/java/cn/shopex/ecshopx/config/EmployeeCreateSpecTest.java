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

/** #601 添加企业员工（POST）：live /v3/api-docs/admin 校验 AdminBearer、0 显式参数（request/body hidden）+ 操作级 requestBody（8 键，name/enterprise_id 必填）、成功 data 15 键行、200 oneOf 3（成功 + Dingo 422/403 + @Activated 失败）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EmployeeCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EmployeeCreateSpecTest {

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
	void employeeCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/employee").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("employeepurchase.employee.create", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-企业员工"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body hidden → 无显式参数；操作级 requestBody 存在
		assertEquals(0, op.path("parameters").size(), "request/body hidden，应无显式参数");
		assertFalse(op.path("requestBody").isMissingNode(), "应有操作级 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("EmployeeCreateBody");
		assertEquals(8, body.path("properties").size(), "请求体恒 8 键");
		Set<String> requiredKeys = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			requiredKeys.add(r.asText());
		}
		assertTrue(requiredKeys.contains("name"), "name 必填");
		assertTrue(requiredKeys.contains("enterprise_id"), "enterprise_id 必填");
		assertFalse(requiredKeys.contains("mobile"), "mobile 可选");

		// 成功 data 15 键行
		JsonNode data = schemas.path("EmployeeCreateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EmployeeCreateRow"), "data 引用员工行");
		assertEquals(15, schemas.path("EmployeeCreateRow").path("properties").size(), "员工行恒 15 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EmployeeCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EmployeeCreateActivatedFailEnvelope"));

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