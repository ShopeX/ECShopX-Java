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

/** #654 保存图片（POST /image）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（7 键，3 必填；request/body hidden 无 parameters）、成功 data 16 键（image_full_url/url 公网 URL）、200 oneOf 3、401 单 Dingo、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierImageSaveSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierImageSaveSpecTest {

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
	void espierImageSaveOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/image").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("espier.image.save", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-图片管理"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body 均 hidden → 无 parameters；POST 有操作级 requestBody
		assertEquals(0, op.path("parameters").size(), "request/body hidden，无 query/path 参数");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode(), "POST 应有 requestBody");
		assertTrue(reqBody.path("required").asBoolean(), "requestBody required=true");
		JsonNode bodySchema =
				reqBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("EspierImageSaveBody"), "body 引用保存入参");

		JsonNode schemas = root.path("components").path("schemas");
		// 请求体 7 键，3 必填
		JsonNode body = schemas.path("EspierImageSaveBody");
		assertEquals(7, body.path("properties").size(), "请求体恒 7 键");
		Set<String> bodyKeys = new HashSet<>();
		body.path("properties").fieldNames().forEachRemaining(bodyKeys::add);
		assertEquals(
				Set.of("image_name", "storage", "image_url", "image_type", "image_cat_id", "image_full_url", "distributor_id"),
				bodyKeys,
				"7 个请求键齐全");
		Set<String> required = new HashSet<>();
		body.path("required").forEach(n -> required.add(n.asText()));
		assertEquals(Set.of("image_name", "storage", "image_url"), required, "3 个必填键");

		// 成功 data 16 键
		JsonNode data = schemas.path("EspierImageSaveSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EspierImageSaveData"), "data 引用图片记录");
		JsonNode dataDoc = schemas.path("EspierImageSaveData");
		assertEquals(16, dataDoc.path("properties").size(), "data 恒 16 键");
		assertTrue(dataDoc.path("properties").has("image_id") && dataDoc.path("properties").has("brief")
				&& dataDoc.path("properties").has("disabled") && dataDoc.path("properties").has("image_full_url")
				&& dataDoc.path("properties").has("url") && dataDoc.path("properties").has("supplier_id")
				&& dataDoc.path("properties").has("merchant_id"));
		assertEquals("integer", dataDoc.path("properties").path("disabled").path("type").asText(), "disabled 归一 int");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EspierImageSaveSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierImageSaveActivatedFailEnvelope"));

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