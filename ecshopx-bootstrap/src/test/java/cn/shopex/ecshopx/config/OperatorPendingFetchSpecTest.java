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

/** #403 管理员取单：live /v3/api-docs/admin 校验 3 query 参数（pending_id 必填）、data 恒 9 键、pending_data 双形态与默认 AdminBearer。 */
@SpringBootTest(
		classes = OperatorPendingFetchSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorPendingFetchSpecTest {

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
	void pendingFetchOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/pending/fetch").path("post");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.pending.fetch", op.path("operationId").asText());

		// request_param 形态：POST 无 requestBody；3 个 query 参数，仅 pending_id 必填
		assertTrue(op.path("requestBody").isMissingNode(), "query 参数端点不应有 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "应有 3 个参数，实际：" + params.size());
		int requiredCount = 0;
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			String name = p.path("name").asText();
			assertTrue(name.equals("distributor_id") || name.equals("user_id") || name.equals("pending_id"),
					"未知参数：" + name);
			if (p.path("required").asBoolean(false)) {
				assertEquals("pending_id", name, "仅 pending_id 必填");
				requiredCount++;
			}
		}
		assertEquals(1, requiredCount);

		// 成功 data：恒 9 键；pending_data oneOf 双形态
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorPendingFetchData");
		JsonNode props = data.path("properties");
		assertEquals(9, props.size(), "data 恒 9 键");
		JsonNode pendingDataOneOf = props.path("pending_data").path("oneOf");
		assertEquals(2, pendingDataOneOf.size(), "pending_data oneOf：order 对象 / cart 数组");
		assertTrue(pendingDataOneOf.toString().contains("CompanysOperatorPendingFetchOrderPayload"));
		assertTrue(pendingDataOneOf.toString().contains("CompanysOperatorPendingFetchCartRowList"));

		// cart 行 10 键；order 载荷 1 键
		JsonNode cartRow = root.path("components").path("schemas").path("CompanysOperatorPendingFetchCartRow");
		assertEquals(10, cartRow.path("properties").size(), "cart 行 10 键");
		JsonNode orderPayload = root.path("components").path("schemas").path("CompanysOperatorPendingFetchOrderPayload");
		assertEquals(1, orderPayload.path("properties").size(), "order 载荷 1 键");
		assertTrue(orderPayload.path("properties").has("order_id"));
		JsonNode cartList = root.path("components").path("schemas").path("CompanysOperatorPendingFetchCartRowList");
		assertEquals("array", cartList.path("type").asText(), "cart 载荷为数组");

		// 200 oneOf 含成功信封、Dingo 业务失败信封与 @Activated 失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorPendingFetchSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysOperatorPendingFetchActivatedFailEnvelope"));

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