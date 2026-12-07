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

/** #962 自配送员确认（POST /order/deliverystaff/confirm）：live /v3/api-docs/admin 校验 AdminBearer、query order_id/self_delivery_operator_id（optional，query 优先）+ 操作级 requestBody（body 通道 2 键均必填；request/body hidden）、成功 data 恒 1 键 status=true、200 oneOf 3（422 嵌入 + activated 500）、401 oneOf 2、真实 403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersDeliveryStaffConfirmSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersDeliveryStaffConfirmSpecTest {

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
	void ordersDeliveryStaffConfirmOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/deliverystaff/confirm").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("order.deliverystaff.confirm", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// query 2 键（optional，query 优先）；request/body hidden
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 2, "query order_id/self_delivery_operator_id 共 2 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "query 通道 optional（body 可承载）");
			names.add(p.path("name").asText());
		}
		assertEquals(Set.of("order_id", "self_delivery_operator_id"), names);

		// 操作级 requestBody（required=false，query 优先可省），2 键均必填
		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "POST 应有操作级 requestBody");
		assertFalse(rb.path("required").asBoolean(), "requestBody required=false（query 优先可省 body）");
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersDeliveryStaffConfirmBody"), "body 引用文档 schema");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersDeliveryStaffConfirmBody");
		assertEquals(2, body.path("properties").size(), "body 恒 2 键");
		Set<String> required = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			required.add(r.asText());
		}
		assertEquals(Set.of("order_id", "self_delivery_operator_id"), required, "body 通道两键必填");

		// 成功 data 恒 1 键 status=true
		JsonNode data = schemas.path("OrdersDeliveryStaffConfirmSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersDeliveryStaffConfirmData"), "data 引用分配结果");
		JsonNode dataDoc = schemas.path("OrdersDeliveryStaffConfirmData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", dataDoc.path("properties").path("status").path("type").asText(), "status 布尔");

		// 200 oneOf 3：成功 + Dingo 业务失败（422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersDeliveryStaffConfirmSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersDeliveryStaffConfirmActivatedFailEnvelope"));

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