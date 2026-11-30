package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.distribution.api.admin.v1.DistributorWhiteListController;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListAddService;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListDeleteService;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListListService;
import cn.shopex.ecshopx.distribution.service.export.DistributorWhiteListExportService;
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

/** #578 新增白名单：live /v3/api-docs/admin 校验 AdminBearer、0 显式参数（request/body hidden）+ 操作级 requestBody（4 键，distributor_id/mobile 必填）、成功 data 1 键 status、200 oneOf 2（成功 + Dingo 业务失败，无 @Activated）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = DistributionWhiteListAddSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class DistributionWhiteListAddSpecTest {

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
		DistributorWhiteListController distributorWhiteListController() {
			return new DistributorWhiteListController(
					Mockito.mock(DistributorWhiteListAddService.class),
					Mockito.mock(DistributorWhiteListExportService.class),
					Mockito.mock(DistributorWhiteListListService.class),
					Mockito.mock(DistributorWhiteListDeleteService.class),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void distributionWhiteListAddOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/distributor/whitelist/add").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("distribution.whitelist.add", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-分销白名单"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body 均 hidden → 无显式参数；操作级 requestBody 存在
		assertEquals(0, op.path("parameters").size(), "request/body hidden，应无显式参数");
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("DistributionWhiteListAddBody");
		assertEquals(4, body.path("properties").size(), "请求体恒 4 键");
		java.util.Set<String> requiredKeys = new java.util.HashSet<>();
		for (JsonNode r : body.path("required")) {
			requiredKeys.add(r.asText());
		}
		assertTrue(requiredKeys.contains("distributor_id"), "distributor_id 必填");
		assertTrue(requiredKeys.contains("mobile"), "mobile 必填");
		assertFalse(requiredKeys.contains("id"), "id 可选");
		assertFalse(requiredKeys.contains("username"), "username 可选");
		assertEquals("array", body.path("properties").path("distributor_id").path("type").asText(),
				"distributor_id 应为数组");

		// 成功 data 恒 1 键 status
		JsonNode addData =
				schemas.path("DistributionWhiteListAddSuccessEnvelope").path("properties").path("data");
		assertTrue(addData.path("$ref").asText().contains("DistributionWhiteListAddData"), "data 应引用新增结果");
		assertEquals(1, schemas.path("DistributionWhiteListAddData").path("properties").size(), "data 恒 1 键");
		assertTrue(schemas.path("DistributionWhiteListAddData").path("properties").has("status"), "data.status");

		// 200 oneOf 2：成功 + Dingo 业务失败（无 @Activated）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("DistributionWhiteListAddSuccessEnvelope"));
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