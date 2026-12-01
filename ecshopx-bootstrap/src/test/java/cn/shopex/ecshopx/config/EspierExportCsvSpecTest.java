package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.espier.api.admin.v1.ExportDataController;
import cn.shopex.ecshopx.espier.service.ExportCsvDataService;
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

/** #651 导出csv文件（GET /exportCsvData）：live /v3/api-docs/admin 校验 AdminBearer、3 query 参数（page/key/total_count，均可选缺省 0，无 requestBody）、成功 data 4 键（data 二维字符串数组/percent/total_count/file_name）、200 oneOf 4（含 key error 独立信封）、401 单 Dingo、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierExportCsvSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierExportCsvSpecTest {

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
			return new ExportDataController(Mockito.mock(ExportCsvDataService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void espierExportCsvOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/exportCsvData").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("espier.export.file.down", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-数据导出"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；3 个 query 参数（均可选，缺省 0）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "应 3 个 query 参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), "全部为 query");
			assertFalse(p.path("required").asBoolean(), "均可选");
			assertEquals("0", p.path("schema").path("default").asText(), "缺省 0");
			queryNames.add(p.path("name").asText());
		}
		assertEquals(Set.of("page", "key", "total_count"), queryNames, "3 个 query 键齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 4 键
		JsonNode data = schemas.path("EspierExportCsvSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EspierExportCsvData"), "data 引用导出数据");
		JsonNode dataDoc = schemas.path("EspierExportCsvData");
		assertEquals(4, dataDoc.path("properties").size(), "data 恒 4 键");
		assertTrue(dataDoc.path("properties").has("data") && dataDoc.path("properties").has("percent")
				&& dataDoc.path("properties").has("total_count") && dataDoc.path("properties").has("file_name"));

		// data.data 为二维字符串数组（行 → 单元格）
		JsonNode rows = dataDoc.path("properties").path("data");
		assertEquals("array", rows.path("type").asText());
		assertEquals("array", rows.path("items").path("type").asText(), "行元素为数组");
		assertEquals("string", rows.path("items").path("items").path("type").asText(), "单元格为 string");
		assertEquals("integer", dataDoc.path("properties").path("percent").path("type").asText());
		assertEquals("string", dataDoc.path("properties").path("file_name").path("type").asText());

		// 200 oneOf 4：成功 + key error 独立信封 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("EspierExportCsvSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierExportCsvKeyErrorEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierExportCsvActivatedFailEnvelope"));

		// key error 信封：data 2 键 message/status_code，无外层 code/msg
		JsonNode keyErr = schemas.path("EspierExportCsvKeyErrorEnvelope");
		assertEquals(1, keyErr.path("properties").size(), "key error 信封仅 data 键");
		JsonNode keyErrData = schemas.path("EspierExportCsvKeyErrorData");
		assertEquals(2, keyErrData.path("properties").size(), "key error data 2 键");
		assertTrue(keyErrData.path("properties").has("message") && keyErrData.path("properties").has("status_code"));

		// 401 单 Dingo 形态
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