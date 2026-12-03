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

/** #944 分账统计列表（GET /hfpay/statistics/orderList）：live /v3/api-docs/admin 校验 AdminBearer、9 query（start_date/end_date required，余 optional）、无 requestBody、data 恒 2 键（total 12 键指标 + list 行 13 键、移除键不出现、order_id 数值）、200 oneOf 3、真实 400（int 绑定）、401 双形态、403、500、无真实 422。 */
@SpringBootTest(
		classes = OrdersHfpayStatisticsOrderListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersHfpayStatisticsOrderListSpecTest {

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
	void ordersHfpayStatisticsOrderListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/hfpay/statistics/orderList").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("hfpay.statistics.orderList", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-汇付分账统计"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 9 个 query：start_date/end_date required，余 optional；request hidden；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 9, "恒 9 个 query 参数");
		Set<String> requiredNames = Set.of("start_date", "end_date");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			assertEquals(requiredNames.contains(name), p.path("required").asBoolean(), name + " required 语义");
		}

		JsonNode schemas = root.path("components").path("schemas");
		// data 恒 2 键
		JsonNode data = schemas.path("OrdersHfpayStatisticsOrderListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OrdersHfpayStatisticsOrderListData"), "data 引用结果对象");
		JsonNode dataDoc = schemas.path("OrdersHfpayStatisticsOrderListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");

		// total 12 键指标
		JsonNode total = dataDoc.path("properties").path("total");
		assertTrue(total.path("$ref").asText().contains("OrdersHfpayStatisticsOrderListMetrics"), "total 引用指标");
		assertEquals(12, schemas.path("OrdersHfpayStatisticsOrderListMetrics").path("properties").size(), "指标恒 12 键");

		// list 2 键，行 13 键
		JsonNode list = dataDoc.path("properties").path("list");
		assertTrue(list.path("$ref").asText().contains("OrdersHfpayStatisticsOrderListWrapper"), "list 引用分页包装");
		JsonNode wrapper = schemas.path("OrdersHfpayStatisticsOrderListWrapper");
		assertEquals(2, wrapper.path("properties").size(), "list 恒 2 键");
		assertTrue(wrapper.path("properties").path("data").path("items").path("$ref").asText()
				.contains("OrdersHfpayStatisticsOrderListRow"), "data 引用订单行");
		JsonNode row = schemas.path("OrdersHfpayStatisticsOrderListRow");
		assertEquals(13, row.path("properties").size(), "行恒 13 键");
		for (String k : new String[] {"delivery_status", "receipt_type", "ziti_status", "cancel_status"}) {
			assertFalse(row.path("properties").has(k), "移除键 " + k + " 不得出现");
		}
		assertEquals("integer", row.path("properties").path("order_id").path("type").asText(), "order_id 保持数值");
		assertEquals("string", row.path("properties").path("create_time").path("type").asText(), "create_time 格式化字符串");

		// 200 oneOf 3：成功 + Dingo 业务失败（嵌入 422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("OrdersHfpayStatisticsOrderListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersHfpayStatisticsOrderListActivatedFailEnvelope"));

		// 真实 400（int 绑定）
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("OrdersHfpayStatisticsOrderListTypeMismatch"), "真实 400 类型形态");

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 拦截器 + 500；无真实 422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}