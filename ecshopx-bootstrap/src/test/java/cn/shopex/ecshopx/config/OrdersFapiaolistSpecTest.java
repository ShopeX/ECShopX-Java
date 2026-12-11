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

/** #939 发票列表（GET /fapiaolist）：live /v3/api-docs/admin 校验 AdminBearer、6 个 optional query、无 requestBody、data 恒 2 键、行 11 键（orderInfo 三态注明 + 硬编码字面量）、orderInfo 153 键（items 79/spec 8/dada 15/ziti 12/app_info 8/purchase 10）、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersFapiaolistSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFapiaolistSpecTest {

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
	void ordersFapiaolistOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/fapiaolist").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("invoice.list.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-订单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 6 个 optional query；request hidden；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 6, "恒 6 个 query 参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), p.path("name").asText() + " optional");
		}

		JsonNode schemas = root.path("components").path("schemas");
		// data 恒 2 键
		JsonNode data = schemas.path("OrdersFapiaolistSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersFapiaolistData"), "data 引用结果对象");
		JsonNode dataDoc = schemas.path("OrdersFapiaolistData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		JsonNode list = dataDoc.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("OrdersFapiaolistRow"), "元素引用发票行");

		// 行 11 键（10 固定 + fapiaoinfo 证实透传键）
		JsonNode row = schemas.path("OrdersFapiaolistRow");
		assertEquals(11, row.path("properties").size(), "行 11 键");
		assertTrue(row.path("properties").path("orderInfo").path("$ref").asText().contains("OrdersFapiaolistOrderInfo"),
				"orderInfo 引用详情树");
		assertTrue(row.path("properties").path("orderInfo").path("description").asText().contains("三态"), "orderInfo 三态注明");
		assertEquals("电子发票", row.path("properties").path("type_hz").path("example").asText(), "type_hz 硬编码");
		assertEquals("李健", row.path("properties").path("user_name").path("example").asText(), "user_name 硬编码");

		// orderInfo 153 键
		JsonNode orderInfo = schemas.path("OrdersFapiaolistOrderInfo");
		assertEquals(153, orderInfo.path("properties").size(), "orderInfo 恒 153 键");
		assertTrue(orderInfo.path("properties").path("items").path("items").path("$ref").asText()
				.contains("OrdersFapiaolistItem"), "items 引用商品行");
		assertTrue(orderInfo.path("properties").path("app_info").path("$ref").asText()
				.contains("OrdersFapiaolistAppInfo"), "app_info 引用");
		assertTrue(orderInfo.path("properties").path("dada").path("$ref").asText()
				.contains("OrdersFapiaolistDada"), "dada 引用");

		// 子树键数
		assertEquals(79, schemas.path("OrdersFapiaolistItem").path("properties").size(), "商品行 79 键");
		assertEquals(8, schemas.path("OrdersFapiaolistItemSpec").path("properties").size(), "规格 8 键");
		assertEquals(15, schemas.path("OrdersFapiaolistDada").path("properties").size(), "dada 15 键");
		assertEquals(12, schemas.path("OrdersFapiaolistZiti").path("properties").size(), "ziti 12 键");
		assertEquals(8, schemas.path("OrdersFapiaolistAppInfo").path("properties").size(), "app_info 8 键");
		assertEquals(10, schemas.path("OrdersFapiaolistPurchase").path("properties").size(), "企业购 10 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersFapiaolistSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFapiaolistActivatedFailEnvelope"));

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