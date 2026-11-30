package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.employeepurchase.api.admin.v1.ActivityController;
import cn.shopex.ecshopx.employeepurchase.service.ActivityCreateService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityInfoService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemDeleteService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemListService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemsExportFacadeService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityQrcodeExportFacadeService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityScanStatsExportFacadeService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityUsersService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseAdminActivityListService;
import cn.shopex.ecshopx.employeepurchase.service.passphrase.ActivityEnterpriseBehaviorStatsService;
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

/** #607 获取员工内购活动详情（GET）：live /v3/api-docs/admin 校验 AdminBearer、activityId path（request hidden、无 requestBody）、成功 data 多分支联合行（36 键）、200 oneOf 3（成功 + Dingo 422 + @Activated 失败）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = ActivityInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ActivityInfoSpecTest {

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
		ActivityController activityController() {
			return new ActivityController(
					Mockito.mock(ActivityCreateService.class),
					Mockito.mock(EmployeePurchaseActivityItemListService.class),
					Mockito.mock(EmployeePurchaseActivityUsersService.class),
					Mockito.mock(EmployeePurchaseActivityInfoService.class),
					Mockito.mock(EmployeePurchaseActivityItemDeleteService.class),
					Mockito.mock(EmployeePurchaseAdminActivityListService.class),
					Mockito.mock(ActivityEnterpriseBehaviorStatsService.class),
					Mockito.mock(EmployeePurchaseActivityScanStatsExportFacadeService.class),
					Mockito.mock(EmployeePurchaseActivityQrcodeExportFacadeService.class),
					Mockito.mock(EmployeePurchaseActivityItemsExportFacadeService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void activityInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/employeepurchase/activity/{activityId}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("employeepurchase.activity.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-员工内购活动"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// activityId path（request hidden）；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 activityId 一个 path 参数");
		assertEquals("activityId", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 多分支联合行（36 键）
		JsonNode data = schemas.path("ActivityInfoSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("ActivityInfoRow"), "data 引用活动详情行");
		assertEquals(36, schemas.path("ActivityInfoRow").path("properties").size(), "活动详情行恒 36 键");
		assertTrue(schemas.path("ActivityInfoRow").path("properties").has("status_desc"), "status_desc 键");
		assertTrue(schemas.path("ActivityInfoRow").path("properties").has("purchase_mode"), "新契约键");
		assertTrue(schemas.path("ActivityInfoRow").path("properties").has("passphrase_enterprises"), "旧契约键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("ActivityInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("ActivityInfoActivatedFailEnvelope"));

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