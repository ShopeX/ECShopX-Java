package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.merchant.api.admin.v1.MerchantController;
import cn.shopex.ecshopx.merchant.port.MerchantShopRoutePermissionPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorDatapassApplyPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.merchant.service.MerchantAuditGoodsUpdateService;
import cn.shopex.ecshopx.merchant.service.MerchantCreateService;
import cn.shopex.ecshopx.merchant.service.MerchantDetailQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantDisabledUpdateService;
import cn.shopex.ecshopx.merchant.service.MerchantListParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantListQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantListRequestParamsResolver;
import cn.shopex.ecshopx.merchant.service.MerchantUpdateMerchantService;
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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** #894 商户列表（GET /merchant/list）：live /v3/api-docs/admin 校验 AdminBearer、11 参数（10 query + 1 header；page/pageSize required；time_start 数组）、无 requestBody、data 恒 3 键（行 27 属性，无 mobile 键）、200 oneOf 4（403/422 嵌入 + activated 500）、真实 401（单 schema 双形态）/403/500、无真实 400/422。 */
@SpringBootTest(
		classes = MerchantListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MerchantListSpecTest {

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
		MerchantController merchantController() {
			return new MerchantController(
					new ObjectMapper(),
					Mockito.mock(ShopOperatorCompanyActivation.class),
					Mockito.mock(MerchantCreateService.class),
					Mockito.mock(MerchantAuditGoodsUpdateService.class),
					Mockito.mock(MerchantDisabledUpdateService.class),
					Mockito.mock(MerchantUpdateMerchantService.class),
					Mockito.mock(ShopOperatorLogsWrite.class),
					Mockito.mock(ShopOperatorDatapassApplyPort.class),
					Mockito.mock(MerchantShopRoutePermissionPort.class),
					Mockito.mock(MerchantListRequestParamsResolver.class),
					Mockito.mock(MerchantListParamValidator.class),
					Mockito.mock(MerchantListQueryService.class),
					Mockito.mock(MerchantDetailQueryService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void merchantListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/merchant/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("merchant.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-商户"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 11 参数：10 query + 1 header；page/pageSize required；Accept-Language 未使用不出现
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 11, "11 个参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			String name = p.path("name").asText();
			String in = p.path("in").asText();
			if ("X-Datapass-Block".equals(name)) {
				assertEquals("header", in);
				assertFalse(p.path("required").asBoolean(), "X-Datapass-Block 可选");
				continue;
			}
			assertEquals("query", in, name + " 应为 query");
			queryNames.add(name);
			if ("page".equals(name) || "pageSize".equals(name)) {
				assertTrue(p.path("required").asBoolean(), name + " required=true");
			} else {
				assertFalse(p.path("required").asBoolean(), name + " 可选");
			}
			if ("time_start".equals(name)) {
				assertEquals("array", p.path("schema").path("type").asText(), "time_start 为数组");
			}
		}
		assertEquals(
				Set.of("page", "pageSize", "page_size", "params", "merchant_name", "contact_name",
						"contact_mobile", "country_code", "time_start", "x-datapass-block"),
				queryNames,
				"10 个 query 参数齐全");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 3 键；行 27 属性（26 固定 + 条件 contact_mobile）；无 mobile 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MerchantListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MerchantListData"), "data 引用列表数据");
		JsonNode listData = schemas.path("MerchantListData");
		assertEquals(3, listData.path("properties").size(), "data 恒 3 键");
		assertEquals("integer", listData.path("properties").path("total_count").path("type").asText());
		JsonNode list = listData.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("MerchantListRow"), "list 元素引用行");
		assertTrue(listData.path("properties").has("datapass_block"), "datapass_block 键存在");
		JsonNode row = schemas.path("MerchantListRow");
		assertEquals(27, row.path("properties").size(), "行 27 属性");
		assertTrue(row.path("properties").has("contact_mobile"), "条件键 contact_mobile 已文档化");
		assertFalse(row.path("properties").has("mobile"), "列表无 mobile 键");

		// 200 oneOf 4：成功 + 业务失败（422）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("MerchantListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("MerchantListActivatedFailEnvelope"));

		// 真实 401 单 schema 双形态（unauthorized=false 缺省）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("MerchantAuthFailEnvelope"), "401 双形态单 schema");

		// 真实 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("MerchantAuthForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}