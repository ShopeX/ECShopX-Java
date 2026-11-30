package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.distribution.api.admin.v1.DistributionConfigController;
import cn.shopex.ecshopx.distribution.service.DistributionConfigRedisReadService;
import cn.shopex.ecshopx.distribution.service.DistributionConfigSetService;
import cn.shopex.ecshopx.distribution.service.DistributionStoreEntryRuleRedisService;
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

/** #553 获取店铺进店规格：live /v3/api-docs/admin 校验 AdminBearer、无入参、无 requestBody、标准 ApiResult data 8 键（4 嵌套块）、200 oneOf 2（成功 + 嵌入 422）、401 双形态（Dingo + 包装）、403 拦截器、500、无真实 400/422、无 @Activated。 */
@SpringBootTest(
		classes = DistributionConfigInRuleGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionConfigInRuleGetSpecTest {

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
		DistributionConfigController distributionConfigController() {
			return new DistributionConfigController(
					Mockito.mock(DistributionConfigRedisReadService.class),
					Mockito.mock(DistributionConfigSetService.class),
					Mockito.mock(DistributionStoreEntryRuleRedisService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionConfigInRuleGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distributor/config/inRule").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distribution.config.inrule.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销分润配置"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无入参（request hidden）；无 requestBody
		assertEquals(0, op.path("parameters").size(), "无可见参数");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 8 键
		JsonNode dataProps = schemas.path("DistributionConfigInRuleData").path("properties");
		assertEquals(8, dataProps.size(), "进店规格 data 恒 8 键（保存态）");
		assertTrue(dataProps.has("distributor_code"));
		assertTrue(dataProps.has("shop_assistant"));
		assertTrue(dataProps.has("shop_white"));
		assertTrue(dataProps.has("shop_assistant_pro"));
		assertTrue(dataProps.has("shop_lbs"));
		assertTrue(dataProps.has("radio_type"));
		assertTrue(dataProps.has("default_shop"));
		assertTrue(dataProps.has("intro_page"));
		// 嵌套块键数
		assertEquals(2, schemas.path("DistributionConfigInRuleDistributorCode").path("properties").size());
		assertEquals(3, schemas.path("DistributionConfigInRuleShopAssistant").path("properties").size());
		assertEquals(2, schemas.path("DistributionConfigInRuleShopWhite").path("properties").size());
		assertEquals(2, schemas.path("DistributionConfigInRuleShopAssistantPro").path("properties").size());

		// 200 oneOf 2：成功 + 嵌入 422（无 @Activated）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("DistributionConfigInRuleGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器包装（unauthorized=true）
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