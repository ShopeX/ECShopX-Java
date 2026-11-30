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

/** #595 开屏广告列表（GET）：live /v3/api-docs/admin 校验 AdminBearer、3 query（distributor_id/page/pageSize，request hidden、无 requestBody）、成功 data 2 键（total_count + list 行 11 键）、200 oneOf 2（成功 + Dingo 422，无 @Activated）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionShopScreenAdListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionShopScreenAdListSpecTest {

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
	void distributionShopScreenAdListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/shopScreen/advertisement").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.shopscreen.advertisement.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-店铺开屏"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 3 query（request hidden）；无 requestBody
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "应 3 个 query 参数");
		Set<String> names = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			names.add(p.path("name").asText());
		}
		assertTrue(names.contains("distributor_id"), "distributor_id");
		assertTrue(names.contains("page"), "page");
		assertTrue(names.contains("pageSize"), "pageSize");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 2 键
		JsonNode dataProps = schemas.path("DistributionShopScreenAdListData").path("properties");
		assertEquals(2, dataProps.size(), "data 恒 2 键");
		assertTrue(dataProps.has("total_count") && dataProps.has("list"), "total_count/list");
		assertTrue(dataProps.path("list").path("items").path("$ref").asText().contains("DistributionShopScreenAdListRow"),
				"list 引用广告行");
		assertEquals(11, schemas.path("DistributionShopScreenAdListRow").path("properties").size(), "广告行恒 11 键");

		// 200 oneOf 2：成功 + Dingo 业务失败（无 @Activated）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("DistributionShopScreenAdListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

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