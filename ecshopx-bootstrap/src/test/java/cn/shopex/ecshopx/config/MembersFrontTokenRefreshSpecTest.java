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
 * ECX-11429 C端刷新token（GET /api/v1/h5app/wxapp/token/refresh）：live /v3/api-docs/front 校验
 * 公开面 security=[]、Authorization header 参数、200 响应头 Authorization + result=true、401 oneOf 双形态、500。
 */
@SpringBootTest(
		classes = MembersFrontTokenRefreshSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersFrontTokenRefreshSpecTest {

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
	void membersFrontTokenRefreshOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/token/refresh").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("h5app.wxapp.members.token.refresh", op.path("operationId").asText());
		assertEquals("C端刷新token", op.path("summary").asText());

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.isEmpty(), "公开端点 security=[]（服务层鉴权）");

		assertTrue(op.path("requestBody").isMissingNode(), "GET 不应有 requestBody");
		assertEquals(1, op.path("parameters").size());
		assertEquals("Authorization", op.path("parameters").get(0).path("name").asText());
		assertEquals("header", op.path("parameters").get(0).path("in").asText());
		assertTrue(op.path("parameters").get(0).path("required").asBoolean());

		assertFalse(op.path("responses").path("200").path("headers").path("Authorization").isMissingNode(),
				"200 应声明 Authorization 响应头");

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode dataDoc = schemas.path("MembersFrontTokenRefreshData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键 result");
		assertEquals("boolean", dataDoc.path("properties").path("result").path("type").asText());
		JsonNode noCode = schemas.path("MembersFrontTokenRefresh401NoCodeData");
		assertEquals(2, noCode.path("properties").size(), "无 code 形态恒 message/status_code");
		assertTrue(noCode.path("properties").path("code").isMissingNode());

		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 双形态");
		assertTrue(oneOf401.toString().contains("MembersFrontTokenRefresh401NoCodeEnvelope"));
		assertTrue(oneOf401.toString().contains("MembersFrontUnauthorizedDingoEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode());

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
		assertFalse(schemas.path("MembersFrontTokenRefreshSuccessEnvelope").toString().contains("additionalProp"));
		assertFalse(schemas.path("MembersFrontTokenRefresh401NoCodeEnvelope").toString().contains("additionalProp"));
	}
}
