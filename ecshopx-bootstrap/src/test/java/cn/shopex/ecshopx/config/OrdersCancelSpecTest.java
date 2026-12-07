package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.orders.api.admin.v1.OrderController;
import cn.shopex.ecshopx.orders.service.admin.AdminCancelDeliveryStaffService;
import cn.shopex.ecshopx.orders.service.admin.AdminConfirmDeliveryPackagService;
import cn.shopex.ecshopx.orders.service.admin.AdminConfirmDeliveryStaffService;
import cn.shopex.ecshopx.orders.service.admin.AdminDeliveryTrackerPullService;
import cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderConfirmReceiptService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderCancelInfoService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderCancelService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderConfirmCancelService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderDeliveryService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderDetailService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderListService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderMarkDownService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderProcessLogListService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderQrWriteoffService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderSetInvoicedService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateDeliveryOldService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateDeliveryService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateInvoiceNumberService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderUpdateRemarksService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderValiditySettingSetService;
import cn.shopex.ecshopx.orders.service.admin.AdminOrderWriteoffService;
import cn.shopex.ecshopx.orders.service.admin.AdminProcessDrugOrdersService;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleAdminRefundDepositService;
import cn.shopex.ecshopx.orders.service.localdelivery.LocalDeliveryBusinessReceiptService;
import cn.shopex.ecshopx.orders.service.localdelivery.LocalDeliveryConfirmGoodsService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.orders.service.userinvoice.UserOrderInvoiceAdminGetInvoiceListService;
import cn.shopex.ecshopx.orders.service.userinvoice.UserOrderInvoiceAdminSetInvoiceService;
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

/** #950 取消订单（POST /order/{order_id}/cancel）：live /v3/api-docs/admin 校验 AdminBearer、path order_id（required）+ query cancel_reason/other_reason（optional 通道）+ 操作级 requestBody（2 键，cancel_reason 必填；request/body hidden）、成功 data oneOf 整单 21 键/部分 7 键、200 oneOf 3（422 嵌入 + activated 500）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersCancelSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersCancelSpecTest {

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
		OrderController orderController() {
			return new OrderController(
					Mockito.mock(UserOrderInvoiceAdminSetInvoiceService.class),
					Mockito.mock(UserOrderInvoiceAdminGetInvoiceListService.class),
					Mockito.mock(LocalDeliveryBusinessReceiptService.class),
					Mockito.mock(LocalDeliveryConfirmGoodsService.class),
					Mockito.mock(AdminNormalOrderConfirmReceiptService.class),
					Mockito.mock(AdminOrderDeliveryService.class),
					Mockito.mock(AdminOrderSetInvoicedService.class),
					Mockito.mock(AdminOrderUpdateInvoiceNumberService.class),
					Mockito.mock(AdminOrderMarkDownService.class),
					Mockito.mock(AdminOrderProcessLogListService.class),
					Mockito.mock(AdminCancelDeliveryStaffService.class),
					Mockito.mock(AdminConfirmDeliveryPackagService.class),
					Mockito.mock(AdminConfirmDeliveryStaffService.class),
					Mockito.mock(AdminOrderCancelService.class),
					Mockito.mock(AdminOrderConfirmCancelService.class),
					Mockito.mock(AdminProcessDrugOrdersService.class),
					Mockito.mock(AdminOrderValiditySettingSetService.class),
					Mockito.mock(OrderValiditySettingRedisReadService.class),
					Mockito.mock(AdminOrderQrWriteoffService.class),
					Mockito.mock(AdminOrderWriteoffService.class),
					Mockito.mock(AdminOrderUpdateDeliveryService.class),
					Mockito.mock(AdminOrderUpdateDeliveryOldService.class),
					Mockito.mock(AdminOrderUpdateRemarksService.class),
					Mockito.mock(AdminDeliveryTrackerPullService.class),
					Mockito.mock(AdminOrderCancelInfoService.class),
					Mockito.mock(AdminOrderDetailService.class),
					Mockito.mock(AdminOrderListService.class),
					Mockito.mock(OrderPresaleAdminRefundDepositService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersCancelOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/{order_id}/cancel").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("order.cancel", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// path order_id（required）+ query cancel_reason/other_reason（optional 通道）；request/body hidden
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "path order_id + query cancel_reason/other_reason 共 3 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			names.add(p.path("in").asText() + ":" + p.path("name").asText());
			if ("path".equals(p.path("in").asText())) {
				assertEquals("order_id", p.path("name").asText());
				assertTrue(p.path("required").asBoolean(), "path order_id 必填");
			} else {
				assertFalse(p.path("required").asBoolean(), "query 通道 optional（body 可承载）");
			}
		}
		assertEquals(Set.of("path:order_id", "query:cancel_reason", "query:other_reason"), names);

		// 操作级 requestBody（required=false，query/form 可承载），2 键 cancel_reason 必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertFalse(rb.path("required").asBoolean(), "requestBody required=false（query/form 通道可省 body）");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersCancelBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersCancelBody");
		assertEquals(2, body.path("properties").size(), "body 恒 2 键");
		Set<String> required = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			required.add(r.asText());
		}
		assertEquals(Set.of("cancel_reason"), required, "cancel_reason 必填");

		// 成功 data oneOf 两形态：整单 21 键 / 部分 7 键
		JsonNode data = schemas.path("OrdersCancelSuccessEnvelope").path("properties").path("data");
		JsonNode dataOneOf = data.path("oneOf");
		assertEquals(2, dataOneOf.size(), "data oneOf 整单/部分两形态");
		assertTrue(dataOneOf.toString().contains("OrdersCancelFullData"));
		assertTrue(dataOneOf.toString().contains("OrdersCancelPartialData"));

		JsonNode full = schemas.path("OrdersCancelFullData");
		assertEquals(21, full.path("properties").size(), "整单取消 data 恒 21 键");
		for (String k : new String[] {"cancel_id", "order_id", "company_id", "shop_id", "user_id",
				"distributor_id", "order_type", "total_fee", "progress", "cancel_from", "cancel_reason",
				"shop_reject_reason", "refund_status", "create_time", "update_time", "fee_type",
				"fee_rate", "fee_symbol", "point", "pay_type", "supplier_id"}) {
			assertTrue(full.path("properties").has(k), "整单 data 含 " + k);
		}
		assertEquals("string", full.path("properties").path("order_id").path("type").asText(), "order_id 字符串");
		assertEquals("string", full.path("properties").path("total_fee").path("type").asText(), "total_fee 字符串（分）");
		assertEquals("integer", full.path("properties").path("shop_id").path("type").asText(), "shop_id 数字");
		assertEquals("integer", full.path("properties").path("fee_rate").path("type").asText(), "fee_rate Math.round 整数");
		assertEquals("integer", full.path("properties").path("progress").path("type").asText());

		JsonNode partial = schemas.path("OrdersCancelPartialData");
		assertEquals(7, partial.path("properties").size(), "部分取消 data 恒 7 键");
		for (String k : new String[] {"aftersales_bn", "company_id", "order_id", "user_id",
				"refund_fee", "refund_point", "supplier_id"}) {
			assertTrue(partial.path("properties").has(k), "部分 data 含 " + k);
		}
		assertEquals("integer", partial.path("properties").path("aftersales_bn").path("type").asText());
		assertEquals("integer", partial.path("properties").path("refund_fee").path("type").asText());

		// 200 oneOf 3：成功 + Dingo 业务失败（422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersCancelSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersCancelActivatedFailEnvelope"));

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