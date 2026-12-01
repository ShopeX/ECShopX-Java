package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.espier.api.admin.v1.ExportLogController;
import cn.shopex.ecshopx.espier.service.ExportLogFileDownService;
import cn.shopex.ecshopx.espier.service.ExportLogListService;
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

/** #653 获取文件导出列表（GET /exportlog/list）：live /v3/api-docs/admin 校验 AdminBearer、3 query 参数（page/pageSize 必填语义 + export_type 方法级可选，request hidden，无 requestBody）、成功 data 2 键 total_count/list、记录行 15 键、200 oneOf 3、401 单 Dingo、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierExportLogListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierExportLogListSpecTest {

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
		ExportLogController exportLogController() {
			return new ExportLogController(
					Mockito.mock(ExportLogFileDownService.class), Mockito.mock(ExportLogListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void espierExportLogListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/exportlog/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("espier.export.loglist", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-导出记录"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；3 个 query 参数（page/pageSize 必填语义，export_type 可选）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "应 3 个 query 参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), "全部为 query");
			String name = p.path("name").asText();
			queryNames.add(name);
			if ("page".equals(name) || "pageSize".equals(name)) {
				assertTrue(p.path("required").asBoolean(), name + " 必填语义（缺失 → 422）");
			} else {
				assertFalse(p.path("required").asBoolean(), "export_type 可选");
			}
		}
		assertEquals(Set.of("page", "pageSize", "export_type"), queryNames, "3 个 query 键齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 2 键 total_count + list
		JsonNode data = schemas.path("EspierExportLogListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EspierExportLogListData"), "data 引用列表数据");
		JsonNode dataDoc = schemas.path("EspierExportLogListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertTrue(dataDoc.path("properties").has("total_count") && dataDoc.path("properties").has("list"));
		JsonNode list = dataDoc.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("EspierExportLogListRow"), "list 元素引用记录行");

		// 记录行 15 键
		JsonNode row = schemas.path("EspierExportLogListRow");
		assertEquals(15, row.path("properties").size(), "记录行恒 15 键");
		assertTrue(row.path("properties").has("log_id") && row.path("properties").has("file_url")
				&& row.path("properties").has("handle_status") && row.path("properties").has("finish_time")
				&& row.path("properties").has("finish_date") && row.path("properties").has("supplier_id")
				&& row.path("properties").has("merchant_id"));

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EspierExportLogListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierExportLogListActivatedFailEnvelope"));

		// 401 单 Dingo 形态（unauthorized=false，无包装形态）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 为 Dingo 信封");
		assertFalse(schema401.toString().contains("CompanysAuthFailWrappedEnvelope"), "无包装 401001 形态");

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}