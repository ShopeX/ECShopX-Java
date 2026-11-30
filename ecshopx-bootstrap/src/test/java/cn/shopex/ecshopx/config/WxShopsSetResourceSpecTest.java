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

/** #461 激活门店：live /v3/api-docs/admin 校验 AdminBearer、requestBody 2 键均必填、data.status 恒 15 键资源包状态、411/422/403 失败信封。 */
@SpringBootTest(
		classes = WxShopsSetResourceSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WxShopsSetResourceSpecTest {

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
	void wxShopsSetResourceOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/shops/wxshops/setShopResource").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("shops.shopresource.set", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody Map hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：required=true，恒 2 键均必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(false), "@FlexibleBody 缺省 required=true");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysWxShopsSetResourceBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysWxShopsSetResourceBody");
		assertEquals(2, body.path("properties").size(), "请求体恒 2 键");
		assertTrue(body.path("properties").has("wx_shop_id") && body.path("properties").has("resource_id"));
		assertEquals(2, body.path("required").size(), "2 键均必填");

		// 成功 data：恒 1 键 status → 资源包状态恒 15 键
		JsonNode envelope = schemas.path("CompanysWxShopsSetResourceSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString().contains("CompanysWxShopsSetResourceData"));
		JsonNode dataProps = schemas.path("CompanysWxShopsSetResourceData").path("properties");
		assertEquals(1, dataProps.size(), "data 恒 1 键");
		assertTrue(dataProps.path("status").toString().contains("CompanysWxShopsResourceStatus"));
		JsonNode status = schemas.path("CompanysWxShopsResourceStatus").path("properties");
		assertEquals(15, status.size(), "资源包状态恒 15 键");
		String[] keys = {
			"resource_id", "resource_name", "company_id", "eid", "passport_uid", "shop_num",
			"left_shop_num", "source", "available_days", "active_at", "expired_at", "active_code",
			"issue_id", "goods_code", "product_code"
		};
		for (String key : keys) {
			assertTrue(status.has(key), "资源包状态应含 " + key);
		}

		// 业务失败 data：message/status_code 2 键（411/422/403）
		JsonNode bizData = schemas.path("CompanysWxShopsSetResourceBizFailData").path("properties");
		assertEquals(2, bizData.size(), "业务失败 data 恒 2 键");
		assertTrue(bizData.has("message") && bizData.has("status_code"));

		// 200 oneOf：成功 + 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysWxShopsSetResourceSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxShopsSetResourceBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxShopsSetResourceActivatedFailEnvelope"));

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
