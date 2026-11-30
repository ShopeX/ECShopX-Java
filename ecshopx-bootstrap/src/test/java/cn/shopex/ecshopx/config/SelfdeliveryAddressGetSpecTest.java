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

/** #446 获取自提地址配置：live /v3/api-docs/admin 校验 AdminBearer、无参数、data 行数组 5 固定键、@Activated 失败信封。 */
@SpringBootTest(
		classes = SelfdeliveryAddressGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SelfdeliveryAddressGetSpecTest {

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
	void selfdeliveryAddressGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/setting/selfdelivery").path("get");
		assertFalse(op.isMissingNode(), "operation 应存在");
		assertEquals("company.selfdelivery.get.address", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无参数、无 requestBody
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无请求参数");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");

		// 成功 data：行数组，行 5 固定键
		JsonNode envelope =
				root.path("components").path("schemas").path("CompanysSelfdeliveryAddressGetSuccessEnvelope");
		JsonNode data = envelope.path("properties").path("data");
		assertEquals("array", data.path("type").asText());
		assertTrue(data.path("items").toString().contains("CompanysSelfdeliveryAddressGetRow"));
		JsonNode row = root.path("components").path("schemas").path("CompanysSelfdeliveryAddressGetRow");
		assertEquals(5, row.path("properties").size(), "行 5 固定键");
		assertTrue(row.path("properties").has("username") && row.path("properties").has("telephone")
				&& row.path("properties").has("regions_id") && row.path("properties").has("adrdetail")
				&& row.path("properties").has("regions"));

		// 200 oneOf 含成功信封与 @Activated 失败信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf200.toString().contains("CompanysSelfdeliveryAddressGetSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysSelfdeliveryAddressGetActivatedFailEnvelope"));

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