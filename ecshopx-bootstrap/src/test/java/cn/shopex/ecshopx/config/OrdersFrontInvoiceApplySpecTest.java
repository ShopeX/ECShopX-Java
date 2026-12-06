package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.UserInvoiceController;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserInvoiceCreateService;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserInvoiceProtocolService;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserInvoiceResendEmailService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceDetailService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceListService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceSettingService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceUpdateService;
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
 * ECX-11429 申请发票（POST /api/v1/h5app/wxapp/order/invoice/apply）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、操作级 requestBody 三 mediaType（13 用户键 + invoice_item 元素 2 键）、
 * data 双形态（单订单 36 列对象 / 多订单 36 列数组，复用后台 OrdersInvoiceUpdateRow）、
 * 200 oneOf 成功×2/嵌入 422/**嵌入 500 订单不存在**、401/403（拦截器禁用）/500。
 */
@SpringBootTest(
		classes = OrdersFrontInvoiceApplySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontInvoiceApplySpecTest {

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
		UserInvoiceController ordersFrontV1UserInvoice() {
			return new UserInvoiceController(
					Mockito.mock(UserInvoiceCreateService.class),
					Mockito.mock(UserInvoiceResendEmailService.class),
					Mockito.mock(OrderInvoiceSettingService.class),
					Mockito.mock(OrderInvoiceUpdateService.class),
					Mockito.mock(OrderInvoiceDetailService.class),
					Mockito.mock(OrderInvoiceListService.class),
					Mockito.mock(UserInvoiceProtocolService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontInvoiceApplyOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/order/invoice/apply").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.order.invoice.apply", op.path("operationId").asText());
		assertEquals("申请发票", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-发票"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode requestBody = op.path("requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "invoice_type/company_title 必填 → requestBody required");
		JsonNode content = requestBody.path("content");
		assertEquals(3, content.size(), "三 mediaType");
		assertTrue(content.path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFrontInvoiceApplyBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFrontInvoiceApplyBody");
		assertEquals(13, body.path("properties").size(), "body 13 用户键");
		JsonNode bodyRequired = body.path("required");
		assertEquals(2, bodyRequired.size(), "invoice_type/company_title 必填");
		assertTrue(bodyRequired.toString().contains("invoice_type"));
		assertTrue(bodyRequired.toString().contains("company_title"));
		assertTrue(body.path("properties").path("invoice_type").path("enum").toString().contains("enterprise"));
		assertTrue(body.path("properties").path("invoice_item").path("items").path("$ref").asText()
				.contains("OrdersFrontInvoiceApplyItemSel"));
		assertEquals(2, schemas.path("OrdersFrontInvoiceApplyItemSel").path("properties").size(), "invoice_item 元素 order_id/id");

		assertEquals(36, schemas.path("OrdersInvoiceUpdateRow").path("properties").size(), "发票申请行 36 列（复用后台）");
		assertTrue(schemas.path("OrdersFrontInvoiceApplySuccessEnvelope").path("properties").path("data")
				.toString().contains("OrdersInvoiceUpdateRow"));
		JsonNode listData = schemas.path("OrdersFrontInvoiceApplySuccessListEnvelope").path("properties").path("data");
		assertEquals("array", listData.path("type").asText());
		assertTrue(listData.path("items").path("$ref").asText().contains("OrdersInvoiceUpdateRow"));
		assertEquals(2, schemas.path("OrdersFrontInvoiceApplyBizFailData").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontInvoiceApplyBizFail500Data").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontInvoiceApplySuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontInvoiceApplySuccessListEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontInvoiceApplyBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontInvoiceApplyBizFail500Envelope"));

		JsonNode examples200 =
				op.path("responses").path("200").path("content").path("application/json").path("examples");
		assertTrue(examples200.has("success-single"));
		assertTrue(examples200.has("success-multi"));
		assertTrue(examples200.has("fail-order-500"), "嵌入 500 订单不存在形态");

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}