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

/** #474 供应商商品起订量读写（GET 轮）：共享 GET+POST 映射、operationId POST 去重 _1、requestBody 1 键、data 恒 1 键、失败信封。 */
@SpringBootTest(
		classes = SupplierItemStartNumSettingGetSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SupplierItemStartNumSettingGetSpecTest {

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
	void supplierItemStartNumSettingGetOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/supplierItems/startNum/setting");
		JsonNode op = path.path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("supplieritem.startnum.setting.get", op.path("operationId").asText());

		// 共享映射：POST operation 存在，springdoc 自动去重 operationId 加 _1
		JsonNode post = path.path("post");
		assertFalse(post.isMissingNode(), "POST operation 应存在");
		assertEquals("supplieritem.startnum.setting.get_1", post.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody hidden：无参数残留；操作级 requestBody 同时出现在 GET
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "操作级 requestBody 应出现在 GET");
		assertFalse(requestBody.path("required").asBoolean(false), "requestBody required 应为 false 或缺省");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysSupplierItemStartNumSettingBody"));
		assertFalse(post.path("requestBody").isMissingNode(), "POST 亦应有 requestBody");

		// 请求体恒 1 键；成功 data 恒 1 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysSupplierItemStartNumSettingBody");
		assertEquals(1, body.path("properties").size(), "请求体恒 1 键");
		assertTrue(body.path("properties").has("supplier_item_start_num"));
		JsonNode envelope = schemas.path("CompanysSupplierItemStartNumSettingSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString()
				.contains("CompanysSupplierItemStartNumSettingData"));
		JsonNode dataProps = schemas.path("CompanysSupplierItemStartNumSettingData").path("properties");
		assertEquals(1, dataProps.size(), "data 恒 1 键");
		assertTrue(dataProps.has("supplier_item_start_num"));

		// 200 oneOf：成功 + @Activated 失败 + 业务 422 信封
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysSupplierItemStartNumSettingSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysSupplierItemStartNumSettingActivatedFailEnvelope"));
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
