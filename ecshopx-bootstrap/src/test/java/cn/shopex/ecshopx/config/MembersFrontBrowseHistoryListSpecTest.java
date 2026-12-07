package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.companys.service.setting.WhitelistSettingRedisService;
import cn.shopex.ecshopx.members.api.front.v1.MembersController;
import cn.shopex.ecshopx.members.mapper.MembersMapper;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.members.service.address.MemberAddressAreaService;
import cn.shopex.ecshopx.members.service.address.MemberAddressCreateService;
import cn.shopex.ecshopx.members.service.address.MemberAddressDeleteService;
import cn.shopex.ecshopx.members.service.address.MemberAddressGetService;
import cn.shopex.ecshopx.members.service.address.MemberAddressListService;
import cn.shopex.ecshopx.members.service.address.MemberAddressUpdateService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberRegisterSettingService;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavAddService;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavGetInfoService;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavGetNumService;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavListService;
import cn.shopex.ecshopx.members.service.articlefav.MemberArticleFavRemoveService;
import cn.shopex.ecshopx.members.service.browse.MemberBrowseHistoryListService;
import cn.shopex.ecshopx.members.service.browse.MemberBrowseHistorySaveService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavAddService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavCheckService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavGetNumService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavListService;
import cn.shopex.ecshopx.members.service.distributionfav.MemberDistributionFavRemoveService;
import cn.shopex.ecshopx.members.service.h5.H5LoginOrchestrator;
import cn.shopex.ecshopx.members.service.h5.H5LoginRequestAssembler;
import cn.shopex.ecshopx.members.service.h5.H5MemberTokenRefreshService;
import cn.shopex.ecshopx.members.service.h5.MemberNoAuthDecryptPhoneService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberDeleteMemberService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberEditInfoService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberGetMemberInfoService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberMobileChangeService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberNotUseValidationUpdateService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberRegAgreementService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberRegSettingService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberSmsCodeSendService;
import cn.shopex.ecshopx.members.service.h5.WxappMemberUpdateMemberService;
import cn.shopex.ecshopx.members.service.h5.bind.WxappBindSalespersonService;
import cn.shopex.ecshopx.members.service.h5.bind.WxappMemberBindFacade;
import cn.shopex.ecshopx.members.service.h5.bind.WxappSalespersonUniqueVisitoService;
import cn.shopex.ecshopx.members.service.h5.register.WxappMemberCreatMemberFacade;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceCreateService;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceDeleteService;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceGetService;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceListService;
import cn.shopex.ecshopx.members.service.invoice.MemberInvoiceUpdateService;
import cn.shopex.ecshopx.members.service.itemsfav.MemberItemsFavAddService;
import cn.shopex.ecshopx.members.service.itemsfav.MemberItemsFavGetNumService;
import cn.shopex.ecshopx.members.service.itemsfav.MemberItemsFavListService;
import cn.shopex.ecshopx.members.service.itemsfav.MemberItemsFavRemoveService;
import cn.shopex.ecshopx.members.service.wxapp.MemberBarcodeGenerateService;
import cn.shopex.ecshopx.members.service.wxapp.WxappGoodsArrivalNoticeSubscribeService;
import cn.shopex.ecshopx.members.service.wxapp.WxappPresaleStartNoticeSubscribeService;
import cn.shopex.ecshopx.members.service.wxapp.WxappMemberStatisticalService;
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

/**
 * ECX-11429 浏览记录（GET /api/v1/h5app/wxapp/member/browse/history/list）：live /v3/api-docs/front 校验
 * FrontToken 分组默认、5 个 query 参数（page/pageSize/company_id/user_id/country_code）、GET 无 requestBody、
 * data 恒 total_count/list、行恒 7 键、itemData oneOf 商品行（103 键）、401/403 Dingo、500。
 */
@SpringBootTest(
		classes = MembersFrontBrowseHistoryListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersFrontBrowseHistoryListSpecTest {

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
		MembersController membersFrontController() {
			return new MembersController(
					Mockito.mock(H5LoginRequestAssembler.class),
					Mockito.mock(H5LoginOrchestrator.class),
					Mockito.mock(H5MemberTokenRefreshService.class),
					Mockito.mock(MemberAccountService.class),
					Mockito.mock(MemberAddressCreateService.class),
					Mockito.mock(MemberAddressUpdateService.class),
					Mockito.mock(MemberAddressGetService.class),
					Mockito.mock(MemberAddressDeleteService.class),
					Mockito.mock(MemberAddressListService.class),
					Mockito.mock(MemberInvoiceCreateService.class),
					Mockito.mock(MemberInvoiceUpdateService.class),
					Mockito.mock(MemberInvoiceGetService.class),
					Mockito.mock(MemberInvoiceListService.class),
					Mockito.mock(MemberInvoiceDeleteService.class),
					Mockito.mock(MemberBrowseHistorySaveService.class),
					Mockito.mock(MemberBrowseHistoryListService.class),
					Mockito.mock(WhitelistSettingRedisService.class),
					Mockito.mock(WxappMemberBindFacade.class),
					Mockito.mock(WxappBindSalespersonService.class),
					Mockito.mock(WxappSalespersonUniqueVisitoService.class),
					Mockito.mock(WxappGoodsArrivalNoticeSubscribeService.class),
					Mockito.mock(WxappPresaleStartNoticeSubscribeService.class),
					Mockito.mock(MemberBarcodeGenerateService.class),
					Mockito.mock(MembersMapper.class),
					Mockito.mock(WxappMemberCreatMemberFacade.class),
					Mockito.mock(WxappMemberUpdateMemberService.class),
					Mockito.mock(WxappMemberDeleteMemberService.class),
					Mockito.mock(WxappMemberNotUseValidationUpdateService.class),
					Mockito.mock(WxappMemberMobileChangeService.class),
					Mockito.mock(WxappMemberGetMemberInfoService.class),
					Mockito.mock(WxappMemberEditInfoService.class),
					Mockito.mock(WxappMemberRegAgreementService.class),
					Mockito.mock(WxappMemberRegSettingService.class),
					Mockito.mock(WxappMemberStatisticalService.class),
					Mockito.mock(MemberArticleFavAddService.class),
					Mockito.mock(MemberArticleFavListService.class),
					Mockito.mock(MemberArticleFavGetInfoService.class),
					Mockito.mock(MemberArticleFavGetNumService.class),
					Mockito.mock(MemberArticleFavRemoveService.class),
					Mockito.mock(MemberDistributionFavAddService.class),
					Mockito.mock(MemberDistributionFavListService.class),
					Mockito.mock(MemberDistributionFavCheckService.class),
					Mockito.mock(MemberDistributionFavGetNumService.class),
					Mockito.mock(MemberDistributionFavRemoveService.class),
					Mockito.mock(MemberItemsFavAddService.class),
					Mockito.mock(MemberItemsFavListService.class),
					Mockito.mock(MemberItemsFavGetNumService.class),
					Mockito.mock(MemberItemsFavRemoveService.class),
					Mockito.mock(MemberAddressAreaService.class),
					Mockito.mock(MemberNoAuthDecryptPhoneService.class),
					Mockito.mock(AdminMemberRegisterSettingService.class),
					Mockito.mock(WxappMemberSmsCodeSendService.class),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersFrontBrowseHistoryListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/member/browse/history/list").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.members.browsehistory.list", op.path("operationId").asText());
		assertEquals("浏览记录", op.path("summary").asText());

		// front JWT：沿用分组默认 FrontToken
		assertTrue(op.path("security").toString().contains("FrontToken"), "应为 FrontToken");

		// GET 无 requestBody；5 个 query 参数
		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");
		Set<String> paramNames = new HashSet<>();
		op.path("parameters").forEach(p -> {
			assertEquals("query", p.path("in").asText());
			paramNames.add(p.path("name").asText());
		});
		assertEquals(Set.of("page", "pageSize", "company_id", "user_id", "country_code"), paramNames);

		JsonNode schemas = root.path("components").path("schemas");
		// data 恒 2 键
		JsonNode dataDoc = schemas.path("MembersFrontBrowseHistoryListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 total_count/list");
		// 行恒 7 键
		JsonNode rowDoc = schemas.path("MembersFrontBrowseHistoryRow");
		assertEquals(7, rowDoc.path("properties").size(), "行恒 7 键");
		Set<String> rowKeys = new HashSet<>();
		rowDoc.path("properties").fieldNames().forEachRemaining(rowKeys::add);
		assertEquals(Set.of("history_id", "company_id", "user_id", "item_id", "created", "updated", "itemData"), rowKeys);
		// itemData oneOf 商品行
		assertTrue(rowDoc.path("properties").path("itemData").path("oneOf").toString()
				.contains("MembersFrontBrowseHistoryItemRow"), "itemData oneOf 商品行");
		// 商品行 103 键
		JsonNode itemRow = schemas.path("MembersFrontBrowseHistoryItemRow");
		assertEquals(103, itemRow.path("properties").size(), "商品行恒 103 键（toRow 全量+镜像）");
		assertFalse(itemRow.path("properties").path("item_name").isMissingNode());
		assertFalse(itemRow.path("properties").path("itemName").isMissingNode());

		// 401/403 Dingo + 500；无 400/422
		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode());

		// 本条 operation 与文档 schema 不含 additionalProp 占位键
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		for (String name :
				new String[] {
					"MembersFrontBrowseHistoryListSuccessEnvelope",
					"MembersFrontBrowseHistoryListData",
					"MembersFrontBrowseHistoryRow",
					"MembersFrontBrowseHistoryItemRow"
				}) {
			assertFalse(schemas.path(name).toString().contains("additionalProp"), name + " 不得含占位键");
		}
	}
}
