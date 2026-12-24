package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.WxappOrderController;
import cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutCashierViewService;
import cn.shopex.ecshopx.orders.service.epidemic.OrderEpidemicRegisterFrontDelService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappEpidemicRegisterInfoService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappEpidemicRegisterMixedCatsService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappFrontSelfDeliveryMutationService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappGroupOrderDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappGroupOrderListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappNormalOrderConfirmReceiptService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOfflinePaymentUpdateVoucherService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOfflinePaymentUploadVoucherService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderBindUserOrderService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCancelService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCountOrderAndRightsLogService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCountOrdersService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderCreateService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDeliveryService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDetailNewService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderFreightFeeService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderJsPayConfigService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderOfflineBackaccountService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderPickupCodeService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderTrackerPullService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappOrderZitiQrCodeService;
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

/**
 * ECX-11429 运费优惠信息（POST /api/v1/h5app/wxapp/getFreightFee，@FrontNoAuth）：live /v3/api-docs/front 校验
 * security=[]（公开覆盖）、操作级 requestBody 三 mediaType 同 schema（37 键 + items 行 10 键）、
 * data oneOf 三形态（预览 allOf OrdersCheckoutData + 差量 / 阻断 block / 会员卡订单）、
 * 200 oneOf 成功/嵌入 422/嵌入 400、401（401001/401002）、500、无 403。
 */
@SpringBootTest(
		classes = OrdersFrontFreightFeeSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontFreightFeeSpecTest {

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
		WxappOrderController ordersFrontV1WxappOrder() {
			return new WxappOrderController(
					Mockito.mock(OrderEpidemicRegisterFrontDelService.class),
					Mockito.mock(WxappOfflinePaymentUploadVoucherService.class),
					Mockito.mock(WxappOfflinePaymentUpdateVoucherService.class),
					Mockito.mock(WxappOrderBindUserOrderService.class),
					Mockito.mock(WxappOrderCreateService.class),
					Mockito.mock(WxappOrderFreightFeeService.class),
					Mockito.mock(WxappOrderCancelService.class),
					Mockito.mock(WxappFrontSelfDeliveryMutationService.class),
					Mockito.mock(WxappNormalOrderConfirmReceiptService.class),
					Mockito.mock(WxappOrderDeliveryService.class),
					Mockito.mock(WxappOrderJsPayConfigService.class),
					Mockito.mock(WxappOrderDetailService.class),
					Mockito.mock(WxappOrderDetailNewService.class),
					Mockito.mock(WxappOrderListService.class),
					Mockito.mock(WxappOrderPickupCodeService.class),
					Mockito.mock(WxappOrderCountOrderAndRightsLogService.class),
					Mockito.mock(WxappEpidemicRegisterInfoService.class),
					Mockito.mock(WxappEpidemicRegisterMixedCatsService.class),
					Mockito.mock(WxappOrderCountOrdersService.class),
					Mockito.mock(WxappGroupOrderListService.class),
					Mockito.mock(WxappGroupOrderDetailService.class),
					Mockito.mock(WxappOrderOfflineBackaccountService.class),
					Mockito.mock(WxappOrderTrackerPullService.class),
					Mockito.mock(WxappOrderZitiQrCodeService.class),
					Mockito.mock(OrderCheckoutCashierViewService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontFreightFeeOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/getFreightFee").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.getFreightFee", op.path("operationId").asText());
		assertEquals("运费优惠信息", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "@FrontNoAuth 公开，security=[]");

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "操作级 requestBody");
		JsonNode content = requestBody.path("content");
		assertEquals(3, content.size(), "三 mediaType");
		assertTrue(content.path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFrontFreightFeeBody"));
		assertTrue(content.has("application/x-www-form-urlencoded"));
		assertTrue(content.has("multipart/form-data"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFrontFreightFeeBody");
		assertEquals(37, body.path("properties").size(), "body 37 键");
		assertEquals(10, schemas.path("OrdersFrontFreightFeeItem").path("properties").size());

		JsonNode preview = schemas.path("OrdersFrontFreightFeePreviewData");
		assertTrue(preview.toString().contains("OrdersCheckoutData"), "预览 allOf 复用 admin 结算基础");
		JsonNode previewProps = preview.path("allOf").path(1).path("properties");
		assertEquals(26, previewProps.size(), "预览差量/覆写 26 键");
		assertTrue(previewProps.has("logistics_items"));
		assertTrue(previewProps.has("invoice_status"));
		assertTrue(previewProps.has("order_type_slug"));
		assertEquals(17, schemas.path("OrdersFrontFreightFeeBlockData").path("properties").size());
		assertEquals(51, schemas.path("OrdersFrontFreightFeeMembercardData").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontFreightFeeBizFailData").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontFreightFeeParam400Data").path("properties").size());

		JsonNode dataOneOf = schemas.path("OrdersFrontFreightFeeSuccessEnvelope").path("properties")
				.path("data").path("oneOf");
		assertEquals(3, dataOneOf.size(), "data oneOf 预览/阻断/会员卡");

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontFreightFeeSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontFreightFeeBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontFreightFeeParam400Envelope"));

		JsonNode resp401 = op.path("responses").path("401");
		assertTrue(resp401.path("content").path("application/json").path("schema").toString()
				.contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(resp401.toString().contains("401002"), "禁用 JWT 401002 example");
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "FrontNoAuth 无 403（禁用走 401/401002）");
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400（嵌入 200）");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(preview.toString().contains("additionalProp1"));
	}
}