package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.api.admin.v1.ShopsController;
import cn.shopex.ecshopx.companys.service.setting.WxShopsSettingGetService;
import cn.shopex.ecshopx.companys.service.setting.WxShopsSettingSetService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsCreateService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsDeleteService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsDetailService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsJwtShopIdWhitelist;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsListService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsSetDefaultService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsSetResourceService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsSetShopStatusService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsSyncService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsUpdateService;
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

/** #459 更新微信门店：live /v3/api-docs/admin 校验 AdminBearer、path 必填、requestBody 24 键（6 必填）、data 恒 28 键回显、411/422/403 失败信封。 */
@SpringBootTest(
		classes = WxShopsUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WxShopsUpdateSpecTest {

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
		ShopsController shopsController() {
			return new ShopsController(
					Mockito.mock(WxShopsCreateService.class),
					Mockito.mock(WxShopsUpdateService.class),
					Mockito.mock(WxShopsSetDefaultService.class),
					Mockito.mock(WxShopsSetResourceService.class),
					Mockito.mock(WxShopsSetShopStatusService.class),
					Mockito.mock(WxShopsSettingSetService.class),
					Mockito.mock(WxShopsSettingGetService.class),
					Mockito.mock(WxShopsListService.class),
					Mockito.mock(WxShopsDetailService.class),
					Mockito.mock(WxShopsJwtShopIdWhitelist.class),
					Mockito.mock(WxShopsSyncService.class),
					Mockito.mock(WxShopsDeleteService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wxShopsUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/shops/wxshops/{wx_shop_id}");
		JsonNode op = path.path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("shops.update", op.path("operationId").asText());
		assertEquals("shops.detail", path.path("get").path("operationId").asText(), "GET 不受影响");
		assertEquals("shops.delete", path.path("delete").path("operationId").asText(), "DELETE 不受影响");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一显式入参：wx_shop_id（path，必填）；body hidden
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 wx_shop_id 一个参数");
		assertEquals("wx_shop_id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(false), "path 参数应必填");

		// 操作级 requestBody：required=true（@FlexibleBody 缺省），24 键，6 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(false), "@FlexibleBody 缺省 required=true");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysWxShopsUpdateBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysWxShopsUpdateBody");
		assertEquals(24, body.path("properties").size(), "请求体恒 24 键");
		JsonNode required = body.path("required");
		assertEquals(6, required.size(), "必填 6 键");
		for (String k : new String[] {"store_name", "address", "pic_list", "contract_phone", "hour", "add_type"}) {
			assertTrue(required.toString().contains(k), "必填应含 " + k);
			assertTrue(body.path("properties").has(k), "请求体应含 " + k);
		}
		for (String k : new String[] {"company_name", "qualification_list", "credential", "map_poi_id",
				"poi_id", "lng", "lat", "category", "card_id", "status", "errmsg", "audit_id",
				"resource_id", "expired_at", "country", "city", "is_direct_store", "is_open"}) {
			assertTrue(body.path("properties").has(k), "请求体应含 " + k);
		}

		// 成功 data：恒 28 键回显
		JsonNode envelope = schemas.path("CompanysWxShopsUpdateSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString().contains("CompanysWxShopsUpdateData"));
		JsonNode dataProps = schemas.path("CompanysWxShopsUpdateData").path("properties");
		assertEquals(28, dataProps.size(), "data 恒 28 键");
		assertTrue(dataProps.has("pic_list") && dataProps.has("is_open") && dataProps.has("is_direct_store")
				&& dataProps.has("distributor_id") && dataProps.has("is_domestic"));
		assertFalse(dataProps.has("errmsg"), "回显不含 errmsg");
		assertFalse(dataProps.has("audit_id"), "回显不含 audit_id");

		// 业务失败 data：message/status_code 2 键（411/422/403）
		JsonNode bizData = schemas.path("CompanysWxShopsUpdateBizFailData").path("properties");
		assertEquals(2, bizData.size(), "业务失败 data 恒 2 键");
		assertTrue(bizData.has("message") && bizData.has("status_code"));

		// 200 oneOf：成功 + 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysWxShopsUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxShopsUpdateBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxShopsUpdateActivatedFailEnvelope"));

		// 401 双形态 + 403 标准信封 + 500
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}
