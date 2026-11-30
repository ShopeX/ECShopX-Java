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

/** #424 保存医药行业设置：live /v3/api-docs/admin 校验 AdminBearer、requestBody 3 键（1 必填）、data 2+条件键、@Activated 失败信封。 */
@SpringBootTest(
		classes = PharmaIndustrySettingSaveSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PharmaIndustrySettingSaveSpecTest {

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
	void pharmaIndustrySettingSaveOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/pharmaIndustry/setting").path("post");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("companys.pharma.industry.setting.save", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody Map hidden + HttpServletRequest 忽略：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：3 键，仅 is_pharma_industry 必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertFalse(requestBody.path("required").asBoolean(false), "requestBody required 应为 false 或缺省");
		JsonNode body = root.path("components").path("schemas").path("CompanysPharmaIndustrySettingSaveBody");
		JsonNode bodyProps = body.path("properties");
		assertEquals(3, bodyProps.size(), "请求体恒 3 键");
		assertTrue(bodyProps.has("is_pharma_industry") && bodyProps.has("use_third_party_system")
				&& bodyProps.has("kuaizhen580_config"));
		JsonNode bodyRequired = body.path("required");
		assertEquals(1, bodyRequired.size(), "仅 is_pharma_industry 必填");
		assertEquals("is_pharma_industry", bodyRequired.get(0).asText());

		// kuaizhen580_config 子 schema：3 键全必填
		assertTrue(bodyProps.path("kuaizhen580_config").toString()
				.contains("CompanysPharmaIndustryKuaizhen580Config"));
		JsonNode cfg = root.path("components").path("schemas").path("CompanysPharmaIndustryKuaizhen580Config");
		assertEquals(3, cfg.path("properties").size(), "config 恒 3 子键");
		assertEquals(3, cfg.path("required").size(), "config 3 子键均必填");

		// 成功 data：2 恒键 + 条件 kuaizhen580（9 键行）
		JsonNode data = root.path("components").path("schemas").path("CompanysPharmaIndustrySettingSaveData");
		JsonNode dataProps = data.path("properties");
		assertEquals(3, dataProps.size(), "data 2 恒键 + 条件 kuaizhen580");
		assertTrue(dataProps.has("is_pharma_industry") && dataProps.has("use_third_party_system")
				&& dataProps.has("kuaizhen580"));
		JsonNode row = root.path("components").path("schemas").path("CompanysPharmaIndustryKuaizhen580Row");
		assertEquals(9, row.path("properties").size(), "kuaizhen580 行恒 9 键");
		assertTrue(row.path("properties").has("client_id") && row.path("properties").has("kuaizhen_store_id")
				&& row.path("properties").has("online") && row.path("properties").has("is_open"));

		// 200 oneOf 含成功信封、@Activated 失败信封与业务失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysPharmaIndustrySettingSaveSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysPharmaIndustrySettingSaveActivatedFailEnvelope"));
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