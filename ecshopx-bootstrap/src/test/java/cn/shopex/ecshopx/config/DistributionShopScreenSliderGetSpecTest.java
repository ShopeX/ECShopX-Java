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

/** #599 轮播图（GET）：live /v3/api-docs/admin 校验 AdminBearer、distributor_id query（request hidden、无 requestBody）、成功 data 8 键行（slide_id 条件）、失败 plain Dingo 含 errors、200 oneOf 2（成功 + 失败，无 @Activated）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionShopScreenSliderGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionShopScreenSliderGetSpecTest {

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
	void distributionShopScreenSliderGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/shopScreen/slider").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.shopscreen.slider.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-店铺开屏"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// distributor_id query（request hidden）；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应 1 个 query 参数");
		assertEquals("distributor_id", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 8 键行
		JsonNode data = schemas.path("DistributionShopScreenSliderGetSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("DistributionShopScreenSliderGetRow"), "data 引用轮播行");
		assertEquals(8, schemas.path("DistributionShopScreenSliderGetRow").path("properties").size(), "轮播行恒 8 键");
		assertTrue(schemas.path("DistributionShopScreenSliderGetRow").path("properties").has("slide_id"), "slide_id 键");

		// 失败 plain Dingo 含 errors
		JsonNode failData = schemas.path("DistributionShopScreenSliderGetFailData").path("properties");
		assertTrue(failData.has("message") && failData.has("status_code") && failData.has("errors"),
				"失败 data.message/status_code/errors");

		// 200 oneOf 2：成功 + 失败（无 @Activated）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("DistributionShopScreenSliderGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionShopScreenSliderGetFailEnvelope"));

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