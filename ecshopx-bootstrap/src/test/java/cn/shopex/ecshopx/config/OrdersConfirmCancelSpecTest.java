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

/** #952 确认取消审核（POST /order/{order_id}/confirmcancel）：live /v3/api-docs/admin 校验 AdminBearer、path order_id（required）+ query check_cancel/shop_reject_reason/order_type/refund_bn（optional 通道）+ 操作级 requestBody（4 键，check_cancel 必填；request/body hidden）、成功 data 22 键（21 键取消单视图 + 条件 action）、200 oneOf 3（422 嵌入 + activated 500）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersConfirmCancelSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersConfirmCancelSpecTest {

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
	void ordersConfirmCancelOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/{order_id}/confirmcancel").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("order.confirmCancel", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// path order_id（required）+ query 4 键（optional 通道）；request/body hidden
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 5, "path order_id + query 4 键共 5 参数");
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
		assertEquals(
				Set.of("path:order_id", "query:check_cancel", "query:shop_reject_reason",
						"query:order_type", "query:refund_bn"),
				names);

		// 操作级 requestBody（required=false，query/form 可承载），4 键 check_cancel 必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertFalse(rb.path("required").asBoolean(), "requestBody required=false（query/form 通道可省 body）");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersConfirmCancelBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersConfirmCancelBody");
		assertEquals(4, body.path("properties").size(), "body 恒 4 键");
		Set<String> required = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			required.add(r.asText());
		}
		assertEquals(Set.of("check_cancel"), required, "check_cancel 必填");

		// 成功 data 22 键（21 键取消单视图 + 条件 action）
		JsonNode data = schemas.path("OrdersConfirmCancelSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersConfirmCancelData"), "data 引用取消单视图");
		JsonNode dataDoc = schemas.path("OrdersConfirmCancelData");
		assertEquals(22, dataDoc.path("properties").size(), "data 22 键（含条件 action）");
		for (String k : new String[] {"cancel_id", "order_id", "company_id", "supplier_id", "shop_id",
				"user_id", "distributor_id", "order_type", "total_fee", "progress", "cancel_from",
				"cancel_reason", "shop_reject_reason", "refund_status", "create_time", "update_time",
				"fee_type", "fee_rate", "fee_symbol", "point", "pay_type", "action"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}
		assertEquals("string", dataDoc.path("properties").path("order_id").path("type").asText(), "order_id 字符串");
		assertEquals("integer", dataDoc.path("properties").path("cancel_id").path("type").asText(), "cancel_id 数字");
		assertEquals("integer", dataDoc.path("properties").path("total_fee").path("type").asText(), "total_fee 数字（分）");
		assertEquals("number", dataDoc.path("properties").path("fee_rate").path("type").asText(), "fee_rate 浮点原值");
		assertTrue(dataDoc.path("properties").path("action").path("description").asText().contains("仅同意"),
				"action 仅同意抽象分支返回");

		// 拒绝形态 example（21 键无 action）
		JsonNode examples = op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertFalse(examples.path("success-reject").path("value").path("data").has("action"), "拒绝 example 无 action");
		assertEquals("pass_refund", examples.path("success-pass").path("value").path("data").path("action").asText());

		// 200 oneOf 3：成功 + Dingo 业务失败（422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersConfirmCancelSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersConfirmCancelActivatedFailEnvelope"));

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