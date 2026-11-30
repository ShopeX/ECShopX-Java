package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.distribution.api.admin.v1.PickupLocationController;
import cn.shopex.ecshopx.distribution.service.PickupLocationCreateService;
import cn.shopex.ecshopx.distribution.service.PickupLocationListService;
import cn.shopex.ecshopx.distribution.service.PickupLocationRelDistributorService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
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

/** #591 更新自提点（PUT）：live /v3/api-docs/admin 校验 AdminBearer、id path + distributor_id query（request/body hidden）+ 操作级 requestBody（13 键，10 必填）、成功 data 复用 18 键行、200 oneOf 3（成功 + Dingo 422 + @Activated 失败）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionPickupLocationUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionPickupLocationUpdateSpecTest {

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
		PickupLocationController pickupLocationController() {
			return new PickupLocationController(
					Mockito.mock(PickupLocationCreateService.class),
					Mockito.mock(PickupLocationRelDistributorService.class),
					Mockito.mock(PickupLocationListService.class),
					Mockito.mock(MessageSource.class),
					Mockito.mock(Validator.class),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionPickupLocationUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/pickuplocation/{id}").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("distribution.pickuplocation.update", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-自提点"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// id path + distributor_id query（request/body hidden）；操作级 requestBody 存在
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "应 2 个参数（path + query）");
		assertFalse(op.path("requestBody").isMissingNode(), "应有操作级 requestBody");
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("DistributionPickupLocationUpdateBody");
		assertEquals(13, body.path("properties").size(), "请求体恒 13 键");
		Set<String> requiredKeys = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			requiredKeys.add(r.asText());
		}
		assertEquals(10, requiredKeys.size(), "10 必填");
		assertTrue(requiredKeys.contains("name"), "name 必填");
		assertTrue(requiredKeys.contains("hours"), "hours 必填");
		assertTrue(requiredKeys.contains("workdays"), "workdays 必填");
		assertTrue(requiredKeys.contains("contract_phone"), "contract_phone 必填");
		assertFalse(requiredKeys.contains("distributor_id"), "distributor_id 可选");
		assertFalse(requiredKeys.contains("country_code"), "country_code 可选");

		// 成功 data 复用 18 键行
		JsonNode data = schemas.path("DistributionPickupLocationUpdateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("DistributionPickupLocationInfoRow"), "data 复用自提点行");
		assertEquals(18, schemas.path("DistributionPickupLocationInfoRow").path("properties").size(), "自提点行恒 18 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("DistributionPickupLocationUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("DistributionPickupLocationUpdateActivatedFailEnvelope"));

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