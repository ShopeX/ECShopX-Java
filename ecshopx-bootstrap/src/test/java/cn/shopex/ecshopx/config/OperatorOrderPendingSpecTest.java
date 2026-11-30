package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.api.admin.v1.OperatorPendingOrderController;
import cn.shopex.ecshopx.companys.service.operatorpending.OperatorPendingOrderService;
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

/** #401 管理员待支付订单挂单：live /v3/api-docs/admin 校验 3 query 参数（order_id 必填）、data 恒 9 键与默认 AdminBearer。 */
@SpringBootTest(
		classes = OperatorOrderPendingSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorOrderPendingSpecTest {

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
		OperatorPendingOrderController operatorPendingOrderController() {
			return new OperatorPendingOrderController(Mockito.mock(OperatorPendingOrderService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void orderPendingOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/order/pending").path("post");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.order.pending", op.path("operationId").asText());

		// request_param 形态：POST 无 requestBody；3 个 query 参数
		assertTrue(op.path("requestBody").isMissingNode(), "query 参数端点不应有 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "应有 3 个参数，实际：" + params.size());
		int requiredCount = 0;
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			assertTrue(name.equals("distributor_id") || name.equals("user_id") || name.equals("order_id"),
					"未知参数：" + name);
			if (p.path("required").asBoolean(false)) {
				assertEquals("order_id", name, "仅 order_id 必填");
				requiredCount++;
			}
		}
		assertEquals(1, requiredCount);

		// 成功 data：恒 9 键
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorOrderPendingData");
		JsonNode props = data.path("properties");
		assertEquals(9, props.size(), "data 恒 9 键");
		assertEquals("string", props.path("pending_type").path("type").asText());
		assertEquals("string", props.path("pending_data").path("type").asText());
		assertTrue(props.has("pending_id") && props.has("created") && props.has("updated"));

		// 200 oneOf 含成功信封、Dingo 业务失败信封与 @Activated 失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorOrderPendingSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysOperatorOrderPendingActivatedFailEnvelope"));

		// 失败响应齐备
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());

		// admin 默认 AdminBearer（类级 @AdminAuth，无覆盖）
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1);
		assertTrue(security.get(0).has("AdminBearer"));
	}
}