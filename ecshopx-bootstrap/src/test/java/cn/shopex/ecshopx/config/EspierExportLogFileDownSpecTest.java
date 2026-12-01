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

/** #652 文件导出下载（GET /exportlog/file/down）：live /v3/api-docs/admin 校验 AdminBearer、1 query 参数 log_id（必填语义，request hidden，无 requestBody）、成功 data 2 键 csv_data/file_name（string）、200 oneOf 3、401 单 Dingo、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierExportLogFileDownSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierExportLogFileDownSpecTest {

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
	void espierExportLogFileDownOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/exportlog/file/down").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("espier.exportlog.file.down", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-导出记录"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；1 个 query 参数 log_id（request hidden；必填语义）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应 1 个 query 参数");
		JsonNode logId = params.get(0);
		assertEquals("query", logId.path("in").asText());
		assertEquals("log_id", logId.path("name").asText());
		assertTrue(logId.path("required").asBoolean(), "log_id 必填语义（缺失 → 422）");
		assertEquals("string", logId.path("schema").path("type").asText());

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 2 键 csv_data + file_name（均 string）
		JsonNode data =
				schemas.path("EspierExportLogFileDownSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EspierExportLogFileDownData"), "data 引用下载数据");
		JsonNode dataDoc = schemas.path("EspierExportLogFileDownData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertEquals("string", dataDoc.path("properties").path("csv_data").path("type").asText());
		assertEquals("string", dataDoc.path("properties").path("file_name").path("type").asText());

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EspierExportLogFileDownSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierExportLogFileDownActivatedFailEnvelope"));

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