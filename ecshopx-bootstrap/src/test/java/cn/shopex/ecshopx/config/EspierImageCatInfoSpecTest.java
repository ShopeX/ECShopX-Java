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

/** #658 获取分类详情（GET /image/cat/{image_cat_id}）：live /v3/api-docs/admin 校验 AdminBearer、1 path 参数（必填；request hidden，无 requestBody）、成功 data oneOf 2（12 键记录对象复用 CatEditData / 空数组）、200 oneOf 3、401 单 Dingo、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierImageCatInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierImageCatInfoSpecTest {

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
	void espierImageCatInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/image/cat/{image_cat_id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("espier.image.cat.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-图片管理"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；1 个 path 参数（request hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应 1 个 path 参数");
		JsonNode catId = params.get(0);
		assertEquals("path", catId.path("in").asText());
		assertEquals("image_cat_id", catId.path("name").asText());
		assertTrue(catId.path("required").asBoolean(), "path 参数必填");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data oneOf 2：记录对象（复用 CatEditData 12 键）或空数组
		JsonNode data = schemas.path("EspierImageCatInfoSuccessEnvelope").path("properties").path("data");
		JsonNode dataOneOf = data.path("oneOf");
		assertEquals(2, dataOneOf.size(), "data oneOf 恒 2 形态");
		assertTrue(dataOneOf.toString().contains("EspierImageCatEditData"), "记录对象复用 CatEditData");
		assertTrue(dataOneOf.toString().contains("EspierImageCatInfoEmptyArray"), "空数组形态");
		assertEquals(12, schemas.path("EspierImageCatEditData").path("properties").size(), "记录对象 12 键");
		assertEquals("array", schemas.path("EspierImageCatInfoEmptyArray").path("type").asText(), "空数组为 array");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EspierImageCatInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierImageCatInfoActivatedFailEnvelope"));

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