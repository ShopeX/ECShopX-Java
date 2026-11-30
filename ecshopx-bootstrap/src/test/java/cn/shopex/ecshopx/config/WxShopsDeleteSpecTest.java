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

/** #457 删除微信门店：live /v3/api-docs/admin 校验 AdminBearer、path 参数必填、204 无体成功、200 失败信封（errors/code）、401/403/500。 */
@SpringBootTest(
		classes = WxShopsDeleteSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WxShopsDeleteSpecTest {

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
	void wxShopsDeleteOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/shops/wxshops/{wx_shop_id}").path("delete");
		assertFalse(op.isMissingNode(), "DELETE operation 应存在");
		assertEquals("shops.delete", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-微信门店"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一入参：wx_shop_id（path，必填）；HttpServletRequest hidden
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 wx_shop_id 一个参数");
		JsonNode p = params.get(0);
		assertEquals("wx_shop_id", p.path("name").asText());
		assertEquals("path", p.path("in").asText());
		assertTrue(p.path("required").asBoolean(false), "path 参数应必填");
		assertTrue(op.path("requestBody").isMissingNode(), "DELETE 无 requestBody");

		// 成功 204 无体
		JsonNode r204 = op.path("responses").path("204");
		assertFalse(r204.isMissingNode(), "应有 204 响应");
		assertTrue(r204.path("content").isMissingNode() || r204.path("content").isEmpty(),
				"204 不应有响应体 schema");

		// 200 仅失败形态：业务失败（errors/code）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 失败形态");
		assertTrue(oneOf200.toString().contains("CompanysWxShopsDeleteBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxShopsDeleteActivatedFailEnvelope"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode bizData = schemas.path("CompanysWxShopsDeleteBizFailData").path("properties");
		assertEquals(4, bizData.size(), "业务失败 data 恒 4 键");
		assertTrue(bizData.has("message") && bizData.has("status_code") && bizData.has("errors")
				&& bizData.has("code"));
		assertEquals("object", bizData.path("errors").path("type").asText(), "errors 应为对象");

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