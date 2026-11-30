package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.distribution.api.admin.v1.ShopScreenController;
import cn.shopex.ecshopx.distribution.service.ShopScreenAdvertisementCreateService;
import cn.shopex.ecshopx.distribution.service.ShopScreenAdvertisementDeleteService;
import cn.shopex.ecshopx.distribution.service.ShopScreenAdvertisementListService;
import cn.shopex.ecshopx.distribution.service.ShopScreenAdvertisementUpdateService;
import cn.shopex.ecshopx.distribution.service.ShopScreenSliderGetService;
import cn.shopex.ecshopx.distribution.service.ShopScreenSliderSaveService;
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
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** #596 添加广告（POST）：live /v3/api-docs/admin 校验 AdminBearer、0 显式参数（request/body hidden）+ 操作级 requestBody（6 键，4 必填）、成功 data 复用 11 键行、失败 plain Dingo 含 errors、200 oneOf 2（成功 + 失败，无 @Activated）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionShopScreenAdAddSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionShopScreenAdAddSpecTest {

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
		ShopScreenController shopScreenController() {
			return new ShopScreenController(
					Mockito.mock(ShopScreenAdvertisementCreateService.class),
					Mockito.mock(ShopScreenAdvertisementUpdateService.class),
					Mockito.mock(ShopScreenAdvertisementListService.class),
					Mockito.mock(ShopScreenAdvertisementDeleteService.class),
					Mockito.mock(ShopScreenSliderSaveService.class),
					Mockito.mock(ShopScreenSliderGetService.class),
					Mockito.mock(MessageSource.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionShopScreenAdAddOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/shopScreen/advertisement").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("distribution.shopscreen.advertisement.add", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-店铺开屏"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body hidden → 无显式参数；操作级 requestBody 存在
		assertEquals(0, op.path("parameters").size(), "request/body hidden，应无显式参数");
		assertFalse(op.path("requestBody").isMissingNode(), "应有操作级 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("DistributionShopScreenAdAddBody");
		assertEquals(6, body.path("properties").size(), "请求体恒 6 键");
		Set<String> requiredKeys = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			requiredKeys.add(r.asText());
		}
		assertEquals(4, requiredKeys.size(), "4 必填");
		assertTrue(requiredKeys.contains("title"), "title 必填");
		assertTrue(requiredKeys.contains("media_url"), "media_url 必填");
		assertTrue(requiredKeys.contains("thumb_img"), "thumb_img 必填");
		assertTrue(requiredKeys.contains("media_type"), "media_type 必填");
		assertFalse(requiredKeys.contains("distributor_id"), "distributor_id 可选");

		// 成功 data 复用 11 键行
		JsonNode data = schemas.path("DistributionShopScreenAdAddSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("DistributionShopScreenAdListRow"), "data 复用广告行");
		assertEquals(11, schemas.path("DistributionShopScreenAdListRow").path("properties").size(), "广告行恒 11 键");

		// 失败 plain Dingo 含 errors
		JsonNode failData = schemas.path("DistributionShopScreenAdAddFailData").path("properties");
		assertTrue(failData.has("message") && failData.has("status_code") && failData.has("errors"),
				"失败 data.message/status_code/errors");

		// 200 oneOf 2：成功 + 失败（无 @Activated）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("DistributionShopScreenAdAddSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionShopScreenAdAddFailEnvelope"));

		// 401 双形态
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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}