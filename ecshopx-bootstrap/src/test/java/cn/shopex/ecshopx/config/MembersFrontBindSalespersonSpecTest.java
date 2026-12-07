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
 * ECX-11429 绑定导购（POST /api/v1/h5app/wxapp/member/bindSalesperson）：live /v3/api-docs/front 校验
 * FrontToken 分组默认鉴权（类级 @FrontAuth）、操作级 requestBody（恒 1 键 work_userid 必填；request/body hidden）、
 * 200 oneOf 双 schema（成功/软失败同 envelope + 嵌入 422）、401/403 Dingo、500，无真实 400/422。
 */
@SpringBootTest(
		classes = MembersFrontBindSalespersonSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersFrontBindSalespersonSpecTest {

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
	void membersFrontBindSalespersonOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/member/bindSalesperson").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.members.bindsalesperson", op.path("operationId").asText());
		assertEquals("绑定导购", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-会员"), "应有业务子域 Tag");

		// front JWT：沿用分组默认 FrontToken
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("FrontToken"), "应为 FrontToken");

		// request/body 均 hidden → 无 parameters；POST 有操作级 requestBody
		assertEquals(0, op.path("parameters").size(), "request/body hidden，无 query/path 参数");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode(), "POST 应有操作级 requestBody");
		assertFalse(reqBody.path("required").asBoolean(), "body required=false");
		JsonNode bodySchema = reqBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("MembersFrontBindSalespersonBody"), "body 引用绑定入参");

		JsonNode schemas = root.path("components").path("schemas");
		// 请求体恒 1 键 work_userid 必填
		JsonNode body = schemas.path("MembersFrontBindSalespersonBody");
		assertEquals(1, body.path("properties").size(), "请求体恒 1 键");
		assertFalse(body.path("properties").path("work_userid").isMissingNode());
		Set<String> required = new HashSet<>();
		body.path("required").forEach(n -> required.add(n.asText()));
		assertEquals(Set.of("work_userid"), required, "work_userid 必填");

		// 成功/软失败同 envelope：data.status boolean 恒在 + data.msg 软失败才出现
		JsonNode data = schemas.path("MembersFrontBindSalespersonSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersFrontBindSalespersonData"), "data 引用绑定结果");
		JsonNode dataDoc = schemas.path("MembersFrontBindSalespersonData");
		assertEquals(2, dataDoc.path("properties").size(), "data 恒 status/msg 2 键（msg 仅软失败出现）");
		assertEquals("boolean", dataDoc.path("properties").path("status").path("type").asText());
		assertEquals("string", dataDoc.path("properties").path("msg").path("type").asText());

		// 嵌入 422 信封
		JsonNode bizData = schemas.path("MembersFrontBindSalespersonBizFailData");
		assertEquals(2, bizData.path("properties").size(), "失败 data 恒 message/status_code 2 键");

		// 200 oneOf 双 schema
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("MembersFrontBindSalespersonSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersFrontBindSalespersonBizFailEnvelope"));

		// 真实 401/403 Dingo + 500；无真实 400/422
		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("MembersFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		// 本条 operation 与文档 schema 的 example 不含 additionalProp 占位键
		assertFalse(op.toString().contains("additionalProp"), "operation example 不得含 additionalProp 占位键");
		for (String name :
				new String[] {
					"MembersFrontBindSalespersonBody",
					"MembersFrontBindSalespersonSuccessEnvelope",
					"MembersFrontBindSalespersonData",
					"MembersFrontBindSalespersonBizFailEnvelope",
					"MembersFrontBindSalespersonBizFailData"
				}) {
			assertFalse(schemas.path(name).toString().contains("additionalProp"), name + " 不得含占位键");
		}
	}
}
