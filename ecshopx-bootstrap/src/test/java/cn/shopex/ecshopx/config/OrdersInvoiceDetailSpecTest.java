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

/** #969 订单发票详情（GET /order/invoice/info/{id}）：live /v3/api-docs/admin 校验 AdminBearer、path id（required）、无 query/body、成功 data 恒 41 键（invoice_items 行 22 键、invoices 票据 4 键、refundDetail oneOf 对象/空数组）、200 oneOf 2（成功 + 422 嵌入；本方法无 @Activated）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersInvoiceDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersInvoiceDetailSpecTest {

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
	void ordersInvoiceDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/invoice/info/{id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("order.invoice.info.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单发票"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 path id（required）；request hidden；无 query/body
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path id 一个参数");
		assertEquals("id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "path id 必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 41 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("OrdersInvoiceDetailSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersInvoiceDetailData"), "data 引用详情视图");
		JsonNode dataDoc = schemas.path("OrdersInvoiceDetailData");
		assertEquals(41, dataDoc.path("properties").size(), "data 恒 41 键");
		for (String k : new String[] {"id", "invoice_apply_bn", "user_id", "company_id", "regionauth_id", "order_id",
				"invoice_type", "company_title", "company_tax_number", "company_address", "company_telephone",
				"bank_name", "bank_account", "email", "mobile", "invoice_status", "try_times", "invoice_amount",
				"invoice_file_url", "invoice_file_url_red", "invoice_method", "invoice_source", "remark", "is_oms",
				"create_time", "update_time", "invoice_type_code", "end_time", "close_aftersales_time",
				"query_content", "red_content", "serial_no", "red_serial_no", "red_apply_bn", "order_shop_id",
				"user_card_code", "user_mobile", "refundDetail", "refund_fee", "invoices", "invoice_items"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}

		// invoice_items 行 22 键；invoices 票据 4 键
		assertTrue(dataDoc.path("properties").path("invoice_items").path("items").path("$ref").asText()
				.contains("OrdersInvoiceDetailItemRow"), "invoice_items 引用行视图");
		assertEquals(22, schemas.path("OrdersInvoiceDetailItemRow").path("properties").size(), "行恒 22 键");
		assertTrue(dataDoc.path("properties").path("invoices").path("items").path("$ref").asText()
				.contains("OrdersInvoiceDetailTicket"), "invoices 引用票据视图");
		assertEquals(4, schemas.path("OrdersInvoiceDetailTicket").path("properties").size(), "票据恒 4 键");

		// refundDetail oneOf 对象/空数组；动态键 map 以 description + example 表达
		JsonNode rdOneOf = dataDoc.path("properties").path("refundDetail").path("oneOf");
		assertEquals(2, rdOneOf.size(), "refundDetail oneOf 对象/空数组两形态");
		assertTrue(rdOneOf.toString().contains("OrdersInvoiceDetailRefundDetail"));
		assertTrue(rdOneOf.toString().contains("OrdersInvoiceDetailRefundDetailEmptyArray"));
		JsonNode rd = schemas.path("OrdersInvoiceDetailRefundDetail");
		assertEquals(2, rd.path("properties").size(), "refundDetail 恒 2 键");
		assertTrue(rd.path("properties").path("itemRefundFee").path("example").toString().contains("refund_fee"),
				"itemRefundFee example 为真实键样例");
		assertTrue(rd.path("properties").path("itemsAftersales").path("example").toString().contains("aftersales_bn"),
				"itemsAftersales example 为真实键样例");

		// 200 oneOf 2：成功 + Dingo 业务失败（422）；本方法无 @Activated
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态（无 @Activated）");
		assertTrue(oneOf200.toString().contains("OrdersInvoiceDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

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