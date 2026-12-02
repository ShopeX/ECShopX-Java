package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.members.api.admin.v1.ExportDataController;
import cn.shopex.ecshopx.members.service.admin.AdminMemberBatchOperatingService;
import cn.shopex.ecshopx.members.service.export.AdminMemberExportDispatchService;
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

/** #835 导出会员（GET /member/export，异步）：live /v3/api-docs/admin 校验 AdminBearer、21 query 参数（distributor_id + 过滤键 + x-datapass-block，均可选，request hidden，无 requestBody）、成功 data 恒 1 键 status boolean、200 oneOf 2（无 422 业务失败）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersExportSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersExportSpecTest {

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
		ExportDataController exportDataController() {
			return new ExportDataController(
					Mockito.mock(AdminMemberBatchOperatingService.class),
					Mockito.mock(AdminMemberExportDispatchService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersExportOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/export").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.export", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员导出与批量"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；21 个 query 参数（均可选）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(21, params.size(), "应 21 个 query 参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), "全部为 query");
			assertFalse(p.path("required").asBoolean(), "均可选");
			queryNames.add(p.path("name").asText());
		}
		assertTrue(queryNames.containsAll(Set.of("distributor_id", "user_id", "mobile", "remarks", "username",
				"grade_id", "vip_grade", "point", "shop_id", "tag_id", "x-datapass-block")), "关键 query 键齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 1 键 status（boolean）
		JsonNode data = schemas.path("MembersExportSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersExportData"), "data 引用导出结果");
		JsonNode dataDoc = schemas.path("MembersExportData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", dataDoc.path("properties").path("status").path("type").asText(), "status 为 boolean");

		// 200 oneOf 2：成功 + @Activated 失败（无 422 业务失败路径）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("MembersExportSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersExportActivatedFailEnvelope"));

		// 401 双形态：Dingo + 401001 包装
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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422");
	}
}