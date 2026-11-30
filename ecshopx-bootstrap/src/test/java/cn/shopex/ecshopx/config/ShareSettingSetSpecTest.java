package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.crypto.MailSettingPasswordCodec;
import cn.shopex.ecshopx.companys.api.admin.v1.SettingController;
import cn.shopex.ecshopx.companys.service.setting.AllSettingsAggregateService;
import cn.shopex.ecshopx.companys.service.setting.CategoryPageSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.CompanyBaseSettingService;
import cn.shopex.ecshopx.companys.service.setting.CompanysPharmaIndustrySettingSaveService;
import cn.shopex.ecshopx.companys.service.setting.DianwuSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.GiftSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.InvoiceSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ItemPriceSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ItemSalesSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ItemShareSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ItemStartNumSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ItemStoreSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.KujialeConfigRedisService;
import cn.shopex.ecshopx.companys.service.setting.MailSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.NostoresSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.OpenDistributorDividedSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.PickupcodeSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.RechargeSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.SelfdeliveryAddressRedisService;
import cn.shopex.ecshopx.companys.service.setting.SendOmsSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ShareParametersSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.ShareSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.SupplierItemStartNumSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.TradeRateSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.WebUrlSettingRedisService;
import cn.shopex.ecshopx.companys.service.setting.WhitelistSettingRedisService;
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

/** #452 设置分享设置：live /v3/api-docs/admin 校验 AdminBearer、requestBody 25 键（6 嵌套场景 + 18 平铺 + country_code）、data 恒 status、失败信封。 */
@SpringBootTest(
		classes = ShareSettingSetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ShareSettingSetSpecTest {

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
		SettingController settingController() {
			return new SettingController(
					Mockito.mock(ItemShareSettingRedisService.class),
					Mockito.mock(ItemStoreSettingRedisService.class),
					Mockito.mock(ItemSalesSettingRedisService.class),
					Mockito.mock(ShareSettingRedisService.class),
					Mockito.mock(CategoryPageSettingRedisService.class),
					Mockito.mock(DianwuSettingRedisService.class),
					Mockito.mock(GiftSettingRedisService.class),
					Mockito.mock(CompanyBaseSettingService.class),
					Mockito.mock(InvoiceSettingRedisService.class),
					Mockito.mock(ItemPriceSettingRedisService.class),
					Mockito.mock(ItemStartNumSettingRedisService.class),
					Mockito.mock(SupplierItemStartNumSettingRedisService.class),
					Mockito.mock(KujialeConfigRedisService.class),
					Mockito.mock(MailSettingRedisService.class),
					Mockito.mock(MailSettingPasswordCodec.class),
					Mockito.mock(WhitelistSettingRedisService.class),
					Mockito.mock(NostoresSettingRedisService.class),
					Mockito.mock(OpenDistributorDividedSettingRedisService.class),
					Mockito.mock(PickupcodeSettingRedisService.class),
					Mockito.mock(RechargeSettingRedisService.class),
					Mockito.mock(SendOmsSettingRedisService.class),
					Mockito.mock(SelfdeliveryAddressRedisService.class),
					Mockito.mock(CompanysPharmaIndustrySettingSaveService.class),
					Mockito.mock(WebUrlSettingRedisService.class),
					Mockito.mock(ShareParametersSettingRedisService.class),
					Mockito.mock(TradeRateSettingRedisService.class),
					Mockito.mock(AllSettingsAggregateService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void shareSettingSetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/share/setting");
		JsonNode op = path.path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("share.setting.set", op.path("operationId").asText());
		assertEquals("share.setting.get", path.path("get").path("operationId").asText(),
				"同路径 GET operation 不受影响");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody Map hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：25 键（country_code + 6 嵌套场景 + 18 平铺键），均可选
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "requestBody required 应为 false 或缺省");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysShareSettingSetBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysShareSettingSetBody");
		JsonNode props = body.path("properties");
		assertEquals(25, props.size(), "请求体恒 25 键");
		assertTrue(props.has("country_code"));
		String[] scenes = {"index", "planting", "itemlist", "group", "seckill", "coupon"};
		for (String scene : scenes) {
			assertTrue(props.has(scene), "应含嵌套场景键 " + scene);
			assertTrue(props.path(scene).toString().contains("CompanysShareSettingSetScene"),
					scene + " 应引用请求场景组件");
			for (String field : new String[] {"title", "desc", "imageUrl"}) {
				assertTrue(props.has(scene + "." + field), "应含平铺键 " + scene + "." + field);
			}
		}
		assertTrue(body.path("required").isMissingNode() || body.path("required").isEmpty(), "25 键均可选");
		JsonNode sceneProps = schemas.path("CompanysShareSettingSetScene").path("properties");
		assertEquals(3, sceneProps.size(), "请求场景组件恒 3 键");
		assertTrue(sceneProps.has("title") && sceneProps.has("desc") && sceneProps.has("imageUrl"));

		// 成功 data：恒 1 键 status
		JsonNode envelope = schemas.path("CompanysShareSettingSetSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString().contains("CompanysShareSettingSetData"));
		JsonNode dataProps = schemas.path("CompanysShareSettingSetData").path("properties");
		assertEquals(1, dataProps.size(), "data 恒 1 键");
		assertTrue(dataProps.has("status"));

		// 200 oneOf：成功 + @Activated 失败 + 业务 422 信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysShareSettingSetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysShareSettingSetActivatedFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));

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
