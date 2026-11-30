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

/** #450 获取全部配置：live /v3/api-docs/admin 校验 AdminBearer、无入参、data 恒 17 键、nullable/[] 形态、失败信封。 */
@SpringBootTest(
		classes = AllSettingsGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class AllSettingsGetSpecTest {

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
	void allSettingsGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/settings").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("all.setting.get", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无显式入参：无 parameters、无 requestBody
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"不应有 parameters");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data：恒 17 个顶层键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("CompanysAllSettingsGetSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString().contains("CompanysAllSettingsGetData"));
		JsonNode data = schemas.path("CompanysAllSettingsGetData");
		JsonNode props = data.path("properties");
		assertEquals(17, props.size(), "data 恒 17 个顶层键");
		String[] keys = {
			"traderate_setting", "share_parameters_setting", "whitelist_setting", "pickupcode_setting",
			"gift_setting", "sendoms_setting", "nostores_setting", "recharge_setting", "cancel_setting",
			"item_store_setting", "item_sales_setting", "invoice_setting", "dianwu_setting",
			"item_price_setting", "category_style", "medicine_setting", "open_distributor_divided"
		};
		for (String key : keys) {
			assertTrue(props.has(key), "data 应含 " + key);
		}

		// 复用既有组件
		assertTrue(props.path("whitelist_setting").toString().contains("CompanysWhitelistSettingGetData"));
		assertTrue(props.path("item_price_setting").toString().contains("CompanysItemPriceSettingGetData"));
		assertTrue(props.path("open_distributor_divided").toString().contains("CompanysOpenDividedSettingReadData"));

		// nullable 三键：解析失败/损坏时整键 null。
		// springdoc 2.8.13 对 $ref/oneOf/对象组件剥离 nullable=true（字段级、类级实测均不生效），
		// 故 null 形态以 description 说明；对象形态用 oneOf/$ref 表达。
		assertTrue(props.path("traderate_setting").toString().contains("CompanysAllSettingsTradeRateData"));
		assertTrue(props.path("traderate_setting").path("description").asText().contains("null"),
				"traderate_setting description 应说明 null 形态");
		assertTrue(props.path("share_parameters_setting").toString()
				.contains("CompanysAllSettingsShareParametersData"));
		assertTrue(props.path("share_parameters_setting").path("description").asText().contains("null"),
				"share_parameters_setting description 应说明 null 形态");
		assertTrue(props.path("category_style").toString().contains("CompanysCategoryPageSettingGetData"));
		assertTrue(props.path("category_style").path("description").asText().contains("null"),
				"category_style description 应说明 null 形态");

		// invoice_setting：对象 或 []（空数组）
		JsonNode invoiceOneOf = props.path("invoice_setting").path("oneOf");
		assertTrue(invoiceOneOf.toString().contains("CompanysInvoiceSettingGetData"),
				"invoice_setting oneOf 应含对象形态");
		assertTrue(invoiceOneOf.toString().contains("CompanysAllSettingsInvoiceEmptyArray"),
				"invoice_setting oneOf 应含空数组形态");
		assertEquals("array", schemas.path("CompanysAllSettingsInvoiceEmptyArray").path("type").asText(),
				"空数组形态应为 type=array");

		// 新建 4 分支组件键集合
		assertEquals(1, schemas.path("CompanysAllSettingsTradeRateData").path("properties").size());
		assertTrue(schemas.path("CompanysAllSettingsTradeRateData").path("properties").has("rate_status"));
		assertTrue(schemas.path("CompanysAllSettingsShareParametersData").path("properties")
				.has("distributor_param_status"));
		assertTrue(schemas.path("CompanysAllSettingsCancelData").path("properties").has("repeat_cancel"));
		JsonNode medicine = schemas.path("CompanysAllSettingsMedicineData").path("properties");
		assertEquals(3, medicine.size(), "medicine_setting 恒 3 键");
		assertTrue(medicine.has("is_pharma_industry") && medicine.has("use_third_party_system")
				&& medicine.has("kuaizhen580_config"));
		JsonNode kuaizhen = schemas.path("CompanysAllSettingsKuaizhen580Config").path("properties");
		assertEquals(3, kuaizhen.size(), "kuaizhen580_config 恒 3 键");
		assertTrue(kuaizhen.has("client_id") && kuaizhen.has("client_secret") && kuaizhen.has("kuaizhen_store_id"));

		// 200 oneOf：成功 + @Activated 失败 + 业务 422 信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysAllSettingsGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysAllSettingsGetActivatedFailEnvelope"));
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