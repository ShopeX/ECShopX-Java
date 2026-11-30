package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.crossborder.api.admin.v1.CrossBorderSetController;
import cn.shopex.ecshopx.crossborder.service.CrossBorderSetInfoQueryService;
import cn.shopex.ecshopx.crossborder.service.CrossBorderSetSaveService;
import cn.shopex.ecshopx.crossborder.service.CrossBorderShopRoutePermissionService;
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

/** #494 获取设置信息：live /v3/api-docs/admin 校验 AdminBearer、无入参、data 4 键对象/[] 双形态、嵌入 403/401 双形态。 */
@SpringBootTest(
		classes = CrossBorderSetGetInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class CrossBorderSetGetInfoSpecTest {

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
		CrossBorderSetController crossBorderSetController() {
			return new CrossBorderSetController(
					Mockito.mock(CrossBorderSetSaveService.class),
					Mockito.mock(CrossBorderSetInfoQueryService.class),
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(CrossBorderShopRoutePermissionService.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void crossBorderSetGetInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/crossborder/set").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("crossborder.set.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-跨境设置"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无显式入参
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"不应有 parameters");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// data 双形态：4 键对象 / []
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("CrossborderSetGetInfoSuccessEnvelope");
		JsonNode dataOneOf = envelope.path("properties").path("data").path("oneOf");
		assertTrue(dataOneOf.toString().contains("CrossborderSetGetInfoData"), "data oneOf 应含 4 键对象");
		assertTrue(dataOneOf.toString().contains("CrossborderSetGetInfoEmptyArray"), "data oneOf 应含空数组");
		assertEquals("array", schemas.path("CrossborderSetGetInfoEmptyArray").path("type").asText());
		JsonNode props = schemas.path("CrossborderSetGetInfoData").path("properties");
		assertEquals(4, props.size(), "data 对象恒 4 键");
		assertTrue(props.has("tax_rate") && props.has("quota_tip") && props.has("crossborder_show")
				&& props.has("logistics"));

		// 200 oneOf：成功 + @Activated 失败 + 嵌入 403
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CrossborderSetGetInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CrossborderSetGetInfoActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CrossborderOriginCountryListForbiddenEnvelope"));

		// 401 双形态：过滤器 Dingo + 控制器原文 ApiResult 401
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CrossborderOriginCountryListUnauthorizedPlainEnvelope"));

		// 403 标准信封 + 500
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}