package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.hfpay.api.admin.v1.HfpayStatisticsOrderRecordController;
import cn.shopex.ecshopx.common.dispatch.HfpayOrderRecordExportFileJobDispatchPublisher;
import cn.shopex.ecshopx.hfpay.service.statistics.HfpayStatisticsOrderDetailService;
import cn.shopex.ecshopx.hfpay.service.statistics.HfpayStatisticsOrderListService;
import cn.shopex.ecshopx.hfpay.service.statistics.HfpayStatisticsOrderMetricsService;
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

/** #942 分账统计详情（GET /hfpay/statistics/orderDetail/{orderId}）：live /v3/api-docs/admin 校验 AdminBearer、path orderId required、无 requestBody、成功 data 恒 19 键（refund_list 5 键/profit_share_list 3 键）、200 oneOf 3（422 嵌入 + activated 500）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = OrdersHfpayStatisticsOrderDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersHfpayStatisticsOrderDetailSpecTest {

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
		HfpayStatisticsOrderRecordController hfpayStatisticsOrderRecordController() {
			return new HfpayStatisticsOrderRecordController(
					Mockito.mock(HfpayOrderRecordExportFileJobDispatchPublisher.class),
					Mockito.mock(HfpayStatisticsOrderDetailService.class),
					Mockito.mock(HfpayStatisticsOrderListService.class),
					Mockito.mock(HfpayStatisticsOrderMetricsService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersHfpayStatisticsOrderDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/hfpay/statistics/orderDetail/{orderId}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("hfpay.statistics.orderDetail", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-汇付分账统计"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 1 个 path 参数 orderId（required）；request/orderId hidden；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path orderId 一个参数");
		assertEquals("orderId", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "orderId required=true");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 19 键
		JsonNode data = schemas.path("OrdersHfpayStatisticsOrderDetailSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersHfpayStatisticsOrderDetailData"), "data 引用详情对象");
		JsonNode dataDoc = schemas.path("OrdersHfpayStatisticsOrderDetailData");
		assertEquals(19, dataDoc.path("properties").size(), "data 恒 19 键");
		for (String k : new String[] {"create_time", "order_id", "profitsharing_status", "total_fee", "charge",
				"profitsharing_rate", "distributor_name", "distributor_id", "order_status", "app_pay_type",
				"app_pay_type_desc", "refund_fee", "balance", "trade_id", "pay_time", "hf_order_id", "hf_order_date",
				"refund_list", "profit_share_list"}) {
			assertTrue(dataDoc.path("properties").has(k), "data 含 " + k);
		}
		// 移除键不得出现
		for (String k : new String[] {"delivery_status", "receipt_type", "ziti_status", "cancel_status", "is_invoiced"}) {
			assertFalse(dataDoc.path("properties").has(k), "移除键 " + k + " 不得出现");
		}
		assertEquals("string", dataDoc.path("properties").path("order_id").path("type").asText(), "order_id 字符串化");

		// refund_list 5 键 / profit_share_list 3 键
		JsonNode refundList = dataDoc.path("properties").path("refund_list");
		assertEquals("array", refundList.path("type").asText());
		assertTrue(refundList.path("items").path("$ref").asText().contains("OrdersHfpayStatisticsRefundRow"));
		assertEquals(5, schemas.path("OrdersHfpayStatisticsRefundRow").path("properties").size(), "退款行 5 键");
		JsonNode shareList = dataDoc.path("properties").path("profit_share_list");
		assertEquals("array", shareList.path("type").asText());
		assertTrue(shareList.path("items").path("$ref").asText().contains("OrdersHfpayStatisticsShareRow"));
		assertEquals(3, schemas.path("OrdersHfpayStatisticsShareRow").path("properties").size(), "分账行 3 键");

		// 200 oneOf 3：成功 + Dingo 业务失败（422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersHfpayStatisticsOrderDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersHfpayStatisticsOrderDetailActivatedFailEnvelope"));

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