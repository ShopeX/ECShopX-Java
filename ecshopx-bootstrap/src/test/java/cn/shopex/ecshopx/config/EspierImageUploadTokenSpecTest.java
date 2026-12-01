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

/** #655 获取上传图片token（POST /image_upload_token）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（仅 filename；request/body hidden）、成功 data oneOf 5 驱动形态（local 2 键/oss 7 键含 callback-var/aws 3 键/qiniu 5 键/cosv5 3 键）、200 oneOf 3、401 单 Dingo、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierImageUploadTokenSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierImageUploadTokenSpecTest {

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
	void espierImageUploadTokenOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/image_upload_token").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("espier.image.uploadToken.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-图片管理"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body 均 hidden → 无 parameters；POST 有操作级 requestBody（仅 filename）
		assertEquals(0, op.path("parameters").size(), "request/body hidden，无 query/path 参数");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode(), "POST 应有 requestBody");
		JsonNode bodySchema =
				reqBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("EspierImageUploadTokenBody"), "body 引用 token 入参");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("EspierImageUploadTokenBody");
		assertEquals(1, body.path("properties").size(), "请求体恒 1 键");
		assertTrue(body.path("properties").has("filename"));

		// 成功 data oneOf 5 驱动形态
		JsonNode data = schemas.path("EspierImageUploadTokenSuccessEnvelope").path("properties").path("data");
		JsonNode dataOneOf = data.path("oneOf");
		assertEquals(5, dataOneOf.size(), "data oneOf 恒 5 驱动形态");
		assertTrue(dataOneOf.toString().contains("EspierImageUploadTokenLocal"));
		assertTrue(dataOneOf.toString().contains("EspierImageUploadTokenOss"));
		assertTrue(dataOneOf.toString().contains("EspierImageUploadTokenAws"));
		assertTrue(dataOneOf.toString().contains("EspierImageUploadTokenQiniu"));
		assertTrue(dataOneOf.toString().contains("EspierImageUploadTokenCos"));

		// 各驱动键数与键名
		assertEquals(2, schemas.path("EspierImageUploadTokenLocal").path("properties").size(), "local 2 键");
		JsonNode oss = schemas.path("EspierImageUploadTokenOss");
		assertEquals(7, oss.path("properties").size(), "oss 7 键");
		assertTrue(oss.path("properties").has("accessid") && oss.path("properties").has("callback-var")
				&& oss.path("properties").has("dir") && oss.path("properties").has("expire"));
		assertFalse(oss.path("properties").has("domain"), "oss 无 domain");
		assertFalse(oss.path("properties").has("key"), "oss 无 key（dir 即完整 key）");
		assertEquals(3, schemas.path("EspierImageUploadTokenAws").path("properties").size(), "aws 3 键");
		assertEquals(5, schemas.path("EspierImageUploadTokenQiniu").path("properties").size(), "qiniu 5 键");
		assertTrue(schemas.path("EspierImageUploadTokenQiniu").path("properties").has("token")
				&& schemas.path("EspierImageUploadTokenQiniu").path("properties").has("region"));
		assertEquals(3, schemas.path("EspierImageUploadTokenCos").path("properties").size(), "cosv5 3 键");
		assertTrue(schemas.path("EspierImageUploadTokenCos").path("properties").has("url"));

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EspierImageUploadTokenSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierImageUploadTokenActivatedFailEnvelope"));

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