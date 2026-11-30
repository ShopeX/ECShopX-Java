package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.crossborder.api.admin.v1.TaxstrategyController;
import cn.shopex.ecshopx.crossborder.service.CrossBorderShopRoutePermissionService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyAddService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyDeleteService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyInfoQueryService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyListService;
import cn.shopex.ecshopx.crossborder.service.TaxstrategyUpdateService;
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

/** #500 税费策略修改：live /v3/api-docs/admin 校验 AdminBearer、1 必填 path 参数 + FlexibleBody hidden 操作级 requestBody（复用 AddBody 2 键必填）、data 恒 1 键 status、200 oneOf 4 形态（含 422）、401 双形态。 */
@SpringBootTest(
		classes = TaxstrategyUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class TaxstrategyUpdateSpecTest {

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
		TaxstrategyController taxstrategyController() {
			return new TaxstrategyController(
					Mockito.mock(TaxstrategyAddService.class),
					Mockito.mock(TaxstrategyListService.class),
					Mockito.mock(TaxstrategyUpdateService.class),
					Mockito.mock(TaxstrategyDeleteService.class),
					Mockito.mock(TaxstrategyInfoQueryService.class),
					Mockito.mock(CompanysActivationService.class),
					Mockito.mock(CrossBorderShopRoutePermissionService.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void taxstrategyUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/crossborder/taxstrategy/{taxstrategy_id}");
		JsonNode op = path.path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("crossborder.taxstrategy.isupdate", op.path("operationId").asText());
		assertEquals("crossborder.taxstrategy.getinfo", path.path("get").path("operationId").asText(),
				"同路径 GET operation 不受影响");
		assertEquals("crossborder.taxstrategy.isdel", path.path("delete").path("operationId").asText(),
				"同路径 DELETE operation 不受影响");
		assertTrue(op.path("tags").toString().contains("管理端-跨境税费策略"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 1 个必填 path 参数（String）；FlexibleBody hidden 无参数残留
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 taxstrategy_id 一个参数");
		JsonNode p = params.get(0);
		assertEquals("taxstrategy_id", p.path("name").asText());
		assertEquals("path", p.path("in").asText());
		assertTrue(p.path("required").asBoolean(false), "path 参数必填");
		assertEquals("string", p.path("schema").path("type").asText());

		// 操作级 requestBody：required=false，复用 AddBody（2 键均必填）
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "@FlexibleBody(required=false)");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CrossborderTaxstrategyAddBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CrossborderTaxstrategyAddBody");
		assertEquals(2, body.path("properties").size(), "请求体恒 2 键");
		assertTrue(body.path("properties").has("taxstrategy_name")
				&& body.path("properties").has("taxstrategy_content"));
		assertEquals(2, body.path("required").size(), "2 键均必填");

		// 成功 data：恒 1 键 status
		JsonNode envelope = schemas.path("CrossborderTaxstrategyUpdateSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString()
				.contains("CrossborderTaxstrategyUpdateData"));
		JsonNode dataProps = schemas.path("CrossborderTaxstrategyUpdateData").path("properties");
		assertEquals(1, dataProps.size(), "data 恒 1 键");
		assertTrue(dataProps.has("status"));
		assertEquals("boolean", dataProps.path("status").path("type").asText());

		// 200 oneOf：成功 + @Activated 失败 + 嵌入 403 + 业务 422
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("CrossborderTaxstrategyUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CrossborderTaxstrategyUpdateActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CrossborderOriginCountryListForbiddenEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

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