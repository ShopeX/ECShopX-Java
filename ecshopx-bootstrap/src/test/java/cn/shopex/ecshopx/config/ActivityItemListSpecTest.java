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

/** #619 获取活动商品列表（GET）：live /v3/api-docs/admin 校验 AdminBearer、9 query 参数（request hidden、无 requestBody、main_cat_id 数组）、成功 data 2 键 total_count/list、头行 25 键（含 spec_items/total_item_spec/item_spec_desc）、spec_items 元素 23 键（无 spec_items/total_item_spec）、200 oneOf 3、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = ActivityItemListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ActivityItemListSpecTest {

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
	void activityItemListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/employeepurchase/activity/items").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("employeepurchase.activity.items.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-员工内购活动"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；9 个 query 参数（request hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(9, params.size(), "应 9 个 query 参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), "全部为 query");
			queryNames.add(p.path("name").asText());
			if ("main_cat_id".equals(p.path("name").asText())) {
				assertEquals("array", p.path("schema").path("type").asText(), "main_cat_id 为数组");
			}
		}
		assertTrue(queryNames.containsAll(Set.of(
				"activity_id", "page", "pageSize", "main_cat_id", "category",
				"item_name", "item_bn", "shelf_status", "distributor_id")), "9 个 query 键齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 2 键 total_count + list
		JsonNode data = schemas.path("ActivityItemListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("ActivityItemListData"), "data 引用列表数据");
		JsonNode dataDoc = schemas.path("ActivityItemListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertTrue(dataDoc.path("properties").has("total_count") && dataDoc.path("properties").has("list"));
		JsonNode list = dataDoc.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("ActivityItemListRow"), "list 元素引用头行");

		// 头行 25 键（继承 23 + spec_items + total_item_spec）
		JsonNode row = schemas.path("ActivityItemListRow");
		assertEquals(25, row.path("properties").size(), "头行恒 25 键");
		assertTrue(row.path("properties").has("spec_items"), "头行含 spec_items");
		assertTrue(row.path("properties").has("total_item_spec"), "头行含 total_item_spec");
		assertTrue(row.path("properties").has("item_spec_desc"), "头行含 item_spec_desc");
		assertTrue(row.path("properties").has("item_id") && row.path("properties").has("activity_price"), "头行含基础列");
		JsonNode specItems = row.path("properties").path("spec_items");
		assertEquals("array", specItems.path("type").asText());
		assertTrue(specItems.path("items").path("$ref").asText().contains("ActivityItemListSpecItem"), "spec_items 元素引用子行");

		// 子行 23 键（22 基础 + item_spec_desc），不含 spec_items/total_item_spec
		JsonNode specItem = schemas.path("ActivityItemListSpecItem");
		assertEquals(23, specItem.path("properties").size(), "子行恒 23 键");
		assertFalse(specItem.path("properties").has("spec_items"), "子行不含 spec_items");
		assertFalse(specItem.path("properties").has("total_item_spec"), "子行不含 total_item_spec");
		assertTrue(specItem.path("properties").has("item_spec_desc"), "子行含 item_spec_desc");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("ActivityItemListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("ActivityItemListActivatedFailEnvelope"));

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