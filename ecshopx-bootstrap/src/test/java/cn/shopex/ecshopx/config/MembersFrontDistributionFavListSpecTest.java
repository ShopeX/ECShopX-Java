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
 * ECX-11429 收藏店铺列表（GET /api/v1/h5app/wxapp/member/collect/distribution）：live /v3/api-docs/front 校验
 * FrontToken 分组默认、2 个 query 参数（page/pageSize）、GET 无 requestBody、
 * 200 oneOf（成功信封 data oneOf 三形态 + 嵌入 422）、行 80 键（79 + fav_num）、401/403 Dingo、500。
 */
@SpringBootTest(
		classes = MembersFrontDistributionFavListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersFrontDistributionFavListSpecTest {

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
	void membersFrontDistributionFavListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/member/collect/distribution").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.members.distributionfav.list", op.path("operationId").asText());
		assertEquals("收藏店铺列表", op.path("summary").asText());
		assertTrue(op.path("security").toString().contains("FrontToken"), "应为 FrontToken");

		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");
		Set<String> paramNames = new HashSet<>();
		op.path("parameters").forEach(p -> {
			assertEquals("query", p.path("in").asText());
			paramNames.add(p.path("name").asText());
		});
		assertEquals(Set.of("page", "pageSize"), paramNames);

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("MembersFrontDistributionFavListSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").path("oneOf").toString()
				.contains("MembersFrontDistributionFavListData"), "data oneOf 对象形态（另形态 []）");
		JsonNode dataDoc = schemas.path("MembersFrontDistributionFavListData");
		assertEquals(2, dataDoc.path("properties").size(), "data 对象形态恒 total_count/list");

		JsonNode row = schemas.path("MembersFrontDistributionFavRow");
		assertEquals(80, row.path("properties").size(), "行 79 formatStoreRow 键 + fav_num");
		for (String k : new String[] {"distributor_id", "store_address", "store_name", "phone",
				"distance_show", "distance_unit", "selfDeliveryRule", "fav_num"}) {
			assertFalse(row.path("properties").path(k).isMissingNode(), "行应含 " + k);
		}
		assertTrue(row.path("properties").path("name_lang").isMissingNode(), "无 *_lang 键");
		JsonNode rule = schemas.path("MembersFrontDistributionFavSelfDeliveryRule");
		assertEquals(4, rule.path("properties").size(), "selfDeliveryRule 恒 4 键");

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("MembersFrontDistributionFavListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersFrontArticleFavInfoBizFailEnvelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode());

		assertFalse(op.toString().contains("additionalProp"), "operation example 不得含占位键");
		assertFalse(schemas.path("MembersFrontDistributionFavListData").toString().contains("additionalProp"));
		assertFalse(schemas.path("MembersFrontDistributionFavSelfDeliveryRule").toString().contains("additionalProp"));
	}
}
