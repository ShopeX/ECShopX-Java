package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.InvoiceController;
import cn.shopex.ecshopx.orders.service.invoice.BaiwangInvoiceSettingService;
import cn.shopex.ecshopx.orders.service.invoice.InvoiceResendEmailService;
import cn.shopex.ecshopx.orders.service.invoice.InvoiceRetryFailedService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceDetailService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceListService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceLogListService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceProtocolService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceSettingService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceUpdateService;
import cn.shopex.ecshopx.companys.service.setting.InvoiceSettingRedisService;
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

/** #970 订单发票列表（GET /order/invoice/list）：live /v3/api-docs/admin 校验 AdminBearer、query 15 键（optional，含 camelCase pageSize）、request hidden、无 body、成功 data 恒 2 键 {list,total_count}（全局总数；行 41 键、invoice_items 行 19 键）、200 oneOf 2（成功 + activated 500；无业务 422）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersInvoiceListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersInvoiceListSpecTest {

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
		InvoiceController invoiceController() {
			return new InvoiceController(
					Mockito.mock(BaiwangInvoiceSettingService.class),
					Mockito.mock(OrderInvoiceProtocolService.class),
					Mockito.mock(InvoiceResendEmailService.class),
					Mockito.mock(InvoiceRetryFailedService.class),
					Mockito.mock(OrderInvoiceSettingService.class),
					Mockito.mock(InvoiceSettingRedisService.class),
					Mockito.mock(OrderInvoiceUpdateService.class),
					Mockito.mock(OrderInvoiceDetailService.class),
					Mockito.mock(OrderInvoiceListService.class),
					Mockito.mock(OrderInvoiceLogListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersInvoiceListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/invoice/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("get.invoice.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单发票"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// query 15 键（optional）；request hidden；GET 无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 15, "query 15 键共 15 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "query 均 optional");
			names.add(p.path("name").asText());
		}
		assertEquals(
				Set.of("page", "pageSize", "regionauth_id", "order_id", "mobile", "invoice_type_code",
						"invoice_apply_bn", "company_title", "invoice_source", "invoice_status",
						"start_time", "end_time", "distributor_id", "user_card_code", "email"),
				names);
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 2 键 {list,total_count}（全局总数）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("OrdersInvoiceListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersInvoiceListData"), "data 引用列表结果");
		JsonNode dataDoc = schemas.path("OrdersInvoiceListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertEquals("array", dataDoc.path("properties").path("list").path("type").asText(), "list 数组");
		assertTrue(dataDoc.path("properties").path("list").path("items").path("$ref").asText()
				.contains("OrdersInvoiceListRow"), "list 元素引用行视图");
		assertTrue(dataDoc.path("properties").path("total_count").path("description").asText().contains("全局总数"),
				"total_count 应说明为全局总数");

		// 行恒 41 键（36 列 + 5 新增富化键；user_card_code 为覆写）；invoice_items 行 19 键
		JsonNode row = schemas.path("OrdersInvoiceListRow");
		assertEquals(41, row.path("properties").size(), "行恒 41 键");
		for (String k : new String[] {"invoice_items", "regionauth_name", "user_mobile", "user_card_code",
				"distributor_name", "order_holder"}) {
			assertTrue(row.path("properties").has(k), "行含富化键 " + k);
		}
		assertTrue(row.path("properties").path("invoice_items").path("items").path("$ref").asText()
				.contains("OrdersInvoiceListItemRow"), "invoice_items 引用商品行视图");
		assertEquals(19, schemas.path("OrdersInvoiceListItemRow").path("properties").size(), "商品行恒 19 键");

		// 200 oneOf 2：成功 + @Activated 失败（本端点无业务 422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态（无业务 422）");
		assertTrue(oneOf200.toString().contains("OrdersInvoiceListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersInvoiceListActivatedFailEnvelope"));

		// 401 双形态（unauthorized=true → 包装 401001）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 真实 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}