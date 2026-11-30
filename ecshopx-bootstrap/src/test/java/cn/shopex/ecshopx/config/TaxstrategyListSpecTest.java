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

/** #496 税费策略列表：live /v3/api-docs/admin 校验 AdminBearer、3 可选 query（String 归一）、data 恒 list+total_count（行 4 键，不含策略内容）、401 双形态、200 嵌入 403/500。 */
@SpringBootTest(
		classes = TaxstrategyListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class TaxstrategyListSpecTest {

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
	void taxstrategyListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/crossborder/taxstrategy").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("crossborder.taxstrategy.getlist", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-跨境税费策略"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 3 个可选 query 参数（String：空白/0/负数/非数值归 1/10，不报错）
		JsonNode params = op.path("parameters");
		assertEquals(3, params.size(), "应仅 page/pageSize/keywords 三个参数");
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(false), p.path("name").asText() + " 应可选");
			assertEquals("string", p.path("schema").path("type").asText(), "参数应为 String");
		}
		assertTrue(params.toString().contains("page") && params.toString().contains("pageSize")
				&& params.toString().contains("keywords"));
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// data：恒 2 键 list + total_count（行 4 键，不含策略内容）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("CrossborderTaxstrategyListSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString()
				.contains("CrossborderTaxstrategyListData"));
		JsonNode props = schemas.path("CrossborderTaxstrategyListData").path("properties");
		assertEquals(2, props.size(), "data 恒 2 键");
		assertTrue(props.has("list") && props.has("total_count"));
		assertEquals("integer", props.path("total_count").path("type").asText(), "total_count 为 Integer");
		assertTrue(props.path("list").path("items").toString().contains("CrossborderTaxstrategyListRow"));
		JsonNode row = schemas.path("CrossborderTaxstrategyListRow").path("properties");
		assertEquals(4, row.size(), "行恒 4 键");
		assertTrue(row.has("id") && row.has("taxstrategy_name")
				&& row.has("created") && row.has("updated"));
		assertFalse(row.has("content"), "列表行不含策略内容");

		// 200 oneOf：成功 + @Activated 失败 + 嵌入 403
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CrossborderTaxstrategyListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CrossborderTaxstrategyListActivatedFailEnvelope"));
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