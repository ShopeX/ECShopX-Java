package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.distribution.api.admin.v1.BasicConfigController;
import cn.shopex.ecshopx.distribution.repository.BasicConfigWriteRepository;
import cn.shopex.ecshopx.distribution.service.BasicConfigSaveService;
import cn.shopex.ecshopx.distribution.service.DistributorMenuPermissionService;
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

/** #534 获取分销基础配置：live /v3/api-docs/admin 校验 AdminBearer、FlexibleBody hidden（GET 不读 body）、标准 ApiResult data 双形态（对象 11 键 / 空数组）、200 oneOf 3、401 双形态（Dingo + 包装 code=401001）、无 400。 */
@SpringBootTest(
		classes = DistributionBasicConfigGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionBasicConfigGetSpecTest {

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
		BasicConfigController basicConfigController() {
			return new BasicConfigController(
					Mockito.mock(BasicConfigSaveService.class),
					Mockito.mock(BasicConfigWriteRepository.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper(),
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(DistributorMenuPermissionService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionBasicConfigGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distribution/basic_config").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("distributor.basic_config.get", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销基础配置"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody hidden：无参数残留，无 requestBody
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		assertTrue(op.path("responses").path("400").isMissingNode(), "无 400 分支");

		JsonNode schemas = root.path("components").path("schemas");

		// 成功标准 ApiResult：data oneOf 2（对象 11 键 / 空数组）
		JsonNode envelope = schemas.path("DistributionBasicConfigGetSuccessEnvelope");
		assertTrue(envelope.path("properties").has("code") && envelope.path("properties").has("msg"));
		JsonNode dataOneOf = envelope.path("properties").path("data").path("oneOf");
		assertEquals(2, dataOneOf.size(), "data 双形态");
		assertTrue(dataOneOf.toString().contains("DistributionBasicConfigGetDataObject"));
		assertTrue(dataOneOf.toString().contains("DistributionBasicConfigGetEmptyArray"));
		JsonNode obj = schemas.path("DistributionBasicConfigGetDataObject").path("properties");
		assertEquals(11, obj.size(), "配置对象恒 11 键");
		assertTrue(obj.has("company_id") && obj.has("is_buy") && obj.has("limit_rebate")
				&& obj.has("return_name") && obj.has("is_income_tax") && obj.has("updated"));

		// 200 oneOf 3：成功 + @Activated 失败 + 业务（嵌入 403/422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionBasicConfigGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionBasicConfigGetActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器包装（code=401001）
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 标准信封 + 500
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}