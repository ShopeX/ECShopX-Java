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

/** #458 获取单个微信门店详情：live /v3/api-docs/admin 校验 AdminBearer、path 必填、data 详情 31 键/白名单空数组双形态、422 errors 信封。 */
@SpringBootTest(
		classes = WxShopsDetailGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WxShopsDetailGetSpecTest {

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
	void wxShopsDetailGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/shops/wxshops/{wx_shop_id}");
		JsonNode op = path.path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("shops.detail", op.path("operationId").asText());
		assertEquals("shops.delete", path.path("delete").path("operationId").asText(),
				"同路径 DELETE operation 不受影响");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一入参：wx_shop_id（path，必填）
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 wx_shop_id 一个参数");
		assertEquals("wx_shop_id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(false), "path 参数应必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 双形态：详情对象 / 白名单空数组
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("CompanysWxShopsDetailGetSuccessEnvelope");
		JsonNode dataOneOf = envelope.path("properties").path("data").path("oneOf");
		assertTrue(dataOneOf.toString().contains("CompanysWxShopsDetailGetData"), "data oneOf 应含详情对象");
		assertTrue(dataOneOf.toString().contains("CompanysWxShopsDetailEmptyArray"), "data oneOf 应含空数组");
		assertEquals("array", schemas.path("CompanysWxShopsDetailEmptyArray").path("type").asText());

		// 详情组件：恒 30 键 + 条件 resource_name = 31 键
		JsonNode props = schemas.path("CompanysWxShopsDetailGetData").path("properties");
		assertEquals(31, props.size(), "详情组件应列 31 键");
		String[] keys = {
			"wx_shop_id", "map_poi_id", "store_name", "poi_id", "lng", "lat", "address", "category",
			"pic_list", "contract_phone", "distributor_id", "hour", "add_type", "credential",
			"company_name", "qualification_list", "card_id", "status", "errmsg", "company_id",
			"created", "updated", "resource_id", "expired_at", "is_domestic", "country", "city",
			"is_direct_store", "is_open", "qqmapimg", "resource_name"
		};
		for (String key : keys) {
			assertTrue(props.has(key), "详情应含 " + key);
		}

		// 业务失败 data：message/status_code/errors 3 键
		JsonNode bizData = schemas.path("CompanysWxShopsDetailGetBizFailData").path("properties");
		assertEquals(3, bizData.size(), "业务失败 data 恒 3 键");
		assertTrue(bizData.has("message") && bizData.has("status_code") && bizData.has("errors"));

		// 200 oneOf：成功 + 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysWxShopsDetailGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxShopsDetailGetBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysWxShopsDetailGetActivatedFailEnvelope"));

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
