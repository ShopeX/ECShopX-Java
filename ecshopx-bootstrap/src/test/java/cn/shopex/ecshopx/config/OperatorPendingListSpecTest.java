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

/** #404 管理员挂单列表：live /v3/api-docs/admin 校验 3 query 参数、data 2 键、行/富化行/会员键集与默认 AdminBearer。 */
@SpringBootTest(
		classes = OperatorPendingListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OperatorPendingListSpecTest {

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
	void pendingListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operator/pending/list").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.operator.pending.list", op.path("operationId").asText());

		// GET 无 requestBody；3 个 query 参数均可选
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 3, "应有 3 个参数，实际：" + params.size());
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 可选");
			assertTrue(
					p.path("name").asText().equals("distributor_id")
							|| p.path("name").asText().equals("page")
							|| p.path("name").asText().equals("pageSize"),
					"未知参数：" + p.path("name").asText());
		}

		// data 恒 2 键
		JsonNode data = root.path("components").path("schemas").path("CompanysOperatorPendingListData");
		assertEquals(2, data.path("properties").size(), "data 恒 2 键");
		assertTrue(data.path("properties").has("total_count") && data.path("properties").has("list"));

		// 行恒 11 键（10 + memberInfo）
		JsonNode row = root.path("components").path("schemas").path("CompanysOperatorPendingListRow");
		assertEquals(11, row.path("properties").size(), "行 11 键");
		assertTrue(row.path("properties").has("memberInfo") && row.path("properties").has("total_num"));
		JsonNode pdOneOf = row.path("properties").path("pending_data").path("oneOf");
		assertEquals(2, pdOneOf.size(), "pending_data oneOf：order / cart");

		// cart 富化行 25 键；medicine_data 21 键；order 载荷 1 键
		JsonNode cartRow = root.path("components").path("schemas").path("CompanysOperatorPendingListCartRow");
		assertEquals(25, cartRow.path("properties").size(), "cart 行 25 键，实际：" + cartRow.path("properties").size());
		assertTrue(cartRow.path("properties").has("item_spec_desc") && cartRow.path("properties").has("medicine_data"));
		JsonNode medicine = root.path("components").path("schemas").path("CompanysOperatorPendingListMedicineData");
		assertEquals(21, medicine.path("properties").size(), "medicine_data 21 键");
		JsonNode orderPayload = root.path("components").path("schemas").path("CompanysOperatorPendingListOrderPayload");
		assertEquals(1, orderPayload.path("properties").size(), "order 载荷 1 键");

		// memberInfo 45 键（16 恒有 + 29 条件）
		JsonNode member = root.path("components").path("schemas").path("CompanysOperatorPendingListMemberInfo");
		assertEquals(45, member.path("properties").size(), "memberInfo 45 键，实际：" + member.path("properties").size());
		assertTrue(member.path("properties").has("user_id") && member.path("properties").has("open_id"));

		// 200 oneOf 含成功信封、Dingo 业务失败信封与 @Activated 失败信封
		JsonNode oneOf =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf.toString().contains("CompanysOperatorPendingListSuccessEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf.toString().contains("CompanysOperatorPendingListActivatedFailEnvelope"));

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