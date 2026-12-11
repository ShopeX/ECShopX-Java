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
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleAdminRefundDepositService;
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
import cn.shopex.ecshopx.orders.service.localdelivery.LocalDeliveryBusinessReceiptService;
import cn.shopex.ecshopx.orders.service.localdelivery.LocalDeliveryConfirmGoodsService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.orders.service.userinvoice.UserOrderInvoiceAdminGetInvoiceListService;
import cn.shopex.ecshopx.orders.service.userinvoice.UserOrderInvoiceAdminSetInvoiceService;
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

/** #949 订单详情（GET /order/{order_id}）：live /v3/api-docs/admin 校验 AdminBearer、1 path + 1 query（x-datapass-block）、GET 无 requestBody、data 8 键上限、orderInfo 163 / item 78 / trade 51 camel / distributor 77 / saleDist 77 / profit 30 / aftersales 40+23 / cancel 9 / community 18 / app_info 9 / delivery_log 5 / salesperson 5 / pos 7、200 oneOf 3（含嵌入 500 example）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersOrderDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersOrderDetailSpecTest {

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

	private static void assertKeys(JsonNode schemas, String name, int expected) {
		JsonNode node = schemas.path(name);
		assertFalse(node.isMissingNode(), name + " schema 应存在");
		assertEquals(expected, node.path("properties").size(), name + " 恒 " + expected + " 键");
	}

	@Test
	void ordersOrderDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/order/{order_id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("order.info.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 1 path（order_id 必填）+ 1 query（x-datapass-block 可选）；request hidden；GET 无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 2, "恒 2 个参数（path+query）");
		boolean sawPath = false;
		boolean sawQuery = false;
		for (JsonNode p : params) {
			if ("path".equals(p.path("in").asText()) && "order_id".equals(p.path("name").asText())) {
				sawPath = true;
				assertTrue(p.path("required").asBoolean(), "path 必填");
			}
			if ("query".equals(p.path("in").asText()) && "x-datapass-block".equals(p.path("name").asText())) {
				sawQuery = true;
				assertFalse(p.path("required").asBoolean(), "遮罩开关可选");
			}
		}
		assertTrue(sawPath && sawQuery, "path order_id 与 query x-datapass-block 均须存在");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不输出 requestBody");

		// 全树键数（parity 终态）
		JsonNode schemas = root.path("components").path("schemas");
		assertKeys(schemas, "OrdersOrderDetailData", 8);
		assertKeys(schemas, "OrdersOrderDetailOrderInfo", 163);
		assertKeys(schemas, "OrdersOrderDetailItem", 78);
		assertKeys(schemas, "OrdersOrderDetailTradeRow", 51);
		assertKeys(schemas, "OrdersOrderDetailDistributorInfo", 77);
		assertKeys(schemas, "OrdersOrderDetailSaleDistributorInfo", 77);
		assertKeys(schemas, "OrdersOrderDetailProfit", 30);
		assertKeys(schemas, "OrdersOrderDetailAftersalesRow", 40);
		assertKeys(schemas, "OrdersOrderDetailAftersalesDetailRow", 23);
		assertKeys(schemas, "OrdersOrderDetailCancelData", 9);
		assertKeys(schemas, "OrdersOrderDetailCommunityActivity", 18);
		assertKeys(schemas, "OrdersOrderDetailAfterSaleInfo", 2);
		assertKeys(schemas, "OrdersOrderDetailAppInfo", 9);
		assertKeys(schemas, "OrdersOrderDetailDeliveryLogEntry", 5);
		assertKeys(schemas, "OrdersOrderDetailSalespersonInfo", 5);
		assertKeys(schemas, "OrdersOrderDetailPosStoreAccountInfo", 7);
		assertKeys(schemas, "OrdersOrderDetailSellerInfo", 5);

		// trade camelCase 终态代表键
		JsonNode trade = schemas.path("OrdersOrderDetailTradeRow").path("properties");
		assertTrue(trade.has("tradeId") && trade.has("payDate") && trade.has("merchantId"), "camel 重写键存在");
		assertFalse(trade.has("trade_id"), "snake 键不应残留");

		// 200 oneOf 3：成功 + Dingo 业务失败（422/500 嵌入）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersOrderDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersOrderDetailActivatedFailEnvelope"));
		JsonNode examples200 =
				op.path("responses").path("200").path("content").path("application/json").path("examples");
		JsonNode failOrder500 = examples200.path("fail-order-500").path("value");
		assertTrue(
				failOrder500.path("data").path("status_code").asInt() == 500
						|| failOrder500.asText().contains("\"status_code\":500"),
				"订单行查无嵌入 500 example");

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
