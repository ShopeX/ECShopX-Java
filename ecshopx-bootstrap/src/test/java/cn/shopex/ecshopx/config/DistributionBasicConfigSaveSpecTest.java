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

/** #535 保存分销基础配置：live /v3/api-docs/admin 校验 AdminBearer、FlexibleBody hidden + 操作级 requestBody（return_name/address/phone 必填）、标准 ApiResult data 配置对象 11 键、200 oneOf 3、401 双形态（Dingo + 包装）、无真实 400。 */
@SpringBootTest(
		classes = DistributionBasicConfigSaveSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionBasicConfigSaveSpecTest {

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
	void distributionBasicConfigSaveOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/distribution/basic_config");
		JsonNode op = path.path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("distribution.basic_config.save", op.path("operationId").asText());
		assertEquals("distributor.basic_config.get", path.path("get").path("operationId").asText(),
				"同路径 GET operation 不受影响");
		assertTrue(op.path("tags").toString().contains("管理端-分销基础配置"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：required=false，5 键，3 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "@FlexibleBody(required=false)");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("DistributionBasicConfigSaveBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("DistributionBasicConfigSaveBody");
		assertEquals(5, body.path("properties").size(), "请求体恒 5 键");
		assertTrue(body.path("properties").has("return_name") && body.path("properties").has("return_address")
				&& body.path("properties").has("return_phone") && body.path("properties").has("limit_time")
				&& body.path("properties").has("limit_rebate"));
		assertEquals(3, body.path("required").size(), "return_name/address/phone 必填");

		// 成功标准 ApiResult：data 配置对象 11 键
		JsonNode envelope = schemas.path("DistributionBasicConfigSaveSuccessEnvelope");
		assertTrue(envelope.path("properties").has("code") && envelope.path("properties").has("msg"));
		assertTrue(envelope.path("properties").path("data").toString()
				.contains("DistributionBasicConfigGetDataObject"));
		JsonNode obj = schemas.path("DistributionBasicConfigGetDataObject").path("properties");
		assertEquals(11, obj.size(), "配置对象恒 11 键");

		// 200 oneOf 3：成功 + @Activated 失败 + 业务（嵌入 403/422）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionBasicConfigSaveSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionBasicConfigSaveActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器包装
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 标准信封 + 500；无真实 400
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
	}
}