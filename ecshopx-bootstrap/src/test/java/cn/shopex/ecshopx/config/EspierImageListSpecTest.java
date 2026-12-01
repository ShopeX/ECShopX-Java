package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.espier.api.admin.v1.UploadImagesController;
import cn.shopex.ecshopx.espier.service.UploadImagesService;
import cn.shopex.ecshopx.espier.storage.FileStorageService;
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

/** #662 获取图片列表（GET /images）：live /v3/api-docs/admin 校验 AdminBearer、7 query 参数（storage/distributor_id/disabled/image_name/image_cat_id/page/pageSize 均可选，request hidden，无 requestBody）、成功 data 2 键 total_count/list（行 16 键）、200 oneOf 3、401 单 Dingo、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierImageListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierImageListSpecTest {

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
		UploadImagesController uploadImagesController() {
			return new UploadImagesController(
					Mockito.mock(FileStorageService.class),
					Mockito.mock(UploadImagesService.class),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void espierImageListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/images").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("espier.image.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-图片管理"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；7 个 query 参数（均可选）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(7, params.size(), "应 7 个 query 参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), "全部为 query");
			assertFalse(p.path("required").asBoolean(), "均可选");
			queryNames.add(p.path("name").asText());
		}
		assertEquals(
				Set.of("storage", "distributor_id", "disabled", "image_name", "image_cat_id", "page", "pageSize"),
				queryNames,
				"7 个 query 键齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 2 键 total_count + list
		JsonNode data = schemas.path("EspierImageListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EspierImageListData"), "data 引用列表数据");
		JsonNode dataDoc = schemas.path("EspierImageListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 2 键");
		assertTrue(dataDoc.path("properties").has("total_count") && dataDoc.path("properties").has("list"));
		JsonNode list = dataDoc.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("EspierImageListRow"), "list 元素引用图片行");

		// 图片行 16 键
		JsonNode row = schemas.path("EspierImageListRow");
		assertEquals(16, row.path("properties").size(), "图片行恒 16 键");
		assertTrue(row.path("properties").has("image_id") && row.path("properties").has("brief")
				&& row.path("properties").has("disabled") && row.path("properties").has("image_full_url")
				&& row.path("properties").has("url") && row.path("properties").has("supplier_id")
				&& row.path("properties").has("merchant_id"));

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EspierImageListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierImageListActivatedFailEnvelope"));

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