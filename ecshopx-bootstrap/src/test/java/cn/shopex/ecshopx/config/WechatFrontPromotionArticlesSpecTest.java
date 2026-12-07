package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.promotions.port.WxaNewTmplListPort;
import cn.shopex.ecshopx.common.wechat.WxappCommonSettingFacade;
import cn.shopex.ecshopx.wechat.api.front.v1.WxappController;
import cn.shopex.ecshopx.wechat.service.WxappGetByShareIdService;
import cn.shopex.ecshopx.wechat.service.WxappOAuthGetOpenIdService;
import cn.shopex.ecshopx.wechat.service.WxappOAuthRedirectUrlService;
import cn.shopex.ecshopx.wechat.service.WxappOauthLoginAuthorizeService;
import cn.shopex.ecshopx.wechat.service.WxappOpenIdUnionidService;
import cn.shopex.ecshopx.wechat.service.WxappShareSettingService;
import cn.shopex.ecshopx.wechat.service.WxappWxaUrlLinkService;
import cn.shopex.ecshopx.wechat.service.WxappWxaUrlSchemeService;
import cn.shopex.ecshopx.wechat.service.wxa.WxaCartremindSettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappMemberCenterSettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappPageParamsSettingService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappPagestemplateBaseinfoService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappPromotionArticlesService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Iterator;
import java.util.LinkedHashSet;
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
 * ECX-11429 推广文章（GET /api/v1/h5app/wxa/promotion/articles）：live /v3/api-docs/front 校验
 * 方法级 @FrontNoAuth → security=[]、**裸 {data:[...]} 无 code/msg**、行 6 键、
 * 模板不存在为嵌入 400、配置无效为嵌入 422、company 三源缺失为真实 401。
 */
@SpringBootTest(
		classes = WechatFrontPromotionArticlesSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WechatFrontPromotionArticlesSpecTest {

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
		WxappController wechatFrontV1Wxapp() {
			return new WxappController(
					Mockito.mock(WxappOauthLoginAuthorizeService.class),
					Mockito.mock(WxappOAuthGetOpenIdService.class),
					Mockito.mock(WxappOAuthRedirectUrlService.class),
					Mockito.mock(WxappOpenIdUnionidService.class),
					Mockito.mock(WxappShareSettingService.class),
					Mockito.mock(WxappWxaUrlLinkService.class),
					Mockito.mock(WxappWxaUrlSchemeService.class),
					Mockito.mock(WxappPromotionArticlesService.class),
					Mockito.mock(WxaCartremindSettingService.class),
					Mockito.mock(WxappCommonSettingFacade.class),
					Mockito.mock(WxappGetByShareIdService.class),
					Mockito.mock(WxappMemberCenterSettingService.class),
					Mockito.mock(WxaNewTmplListPort.class),
					Mockito.mock(WxappPageParamsSettingService.class),
					Mockito.mock(WxappPagestemplateBaseinfoService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wechatFrontPromotionArticlesOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxa/promotion/articles").path("get");
		assertFalse(op.isMissingNode(), "推广文章 GET operation 应存在");
		assertEquals("h5app.wxa.promotion.articles", op.path("operationId").asText());
		assertEquals("推广文章", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-微信小程序"));
		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode());

		Set<String> query = new LinkedHashSet<>();
		Set<String> required = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			query.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				required.add(p.path("name").asText());
			}
			if ("page_name".equals(p.path("name").asText())) {
				assertEquals("index", p.path("schema").path("default").asText());
			}
		}
		assertEquals(Set.of("template_name", "name", "page_name", "country_code", "company_id"), query);
		assertEquals(Set.of("template_name"), required);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontPromotionArticlesBody").path("properties")),
				"裸响应无 code/msg");
		assertEquals(
				"array",
				schemas.path("WechatFrontPromotionArticlesBody").path("properties").path("data").path("type").asText());
		assertEquals(
				Set.of("id", "template_name", "company_id", "name", "page_name", "params"),
				fieldNames(schemas.path("WechatFrontPromotionArticlesRow").path("properties")));
		JsonNode params = schemas.path("WechatFrontPromotionArticlesParams").path("properties");
		assertTrue(params.has("data") && params.has("list"));
		assertTrue(params.has("content") && params.has("viewcontent"));
		assertTrue(params.path("content").path("description").asText().contains("首行"));
		JsonNode fail = schemas.path("WechatFrontPromotionArticlesFailData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(fail));
		assertEquals(2, fail.path("message").path("enum").size());
		assertEquals(2, fail.path("status_code").path("enum").size());
		assertEquals(
				Set.of("message", "code", "status_code"),
				fieldNames(schemas.path("WechatFrontUnauthorized401Data").path("properties")));

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertTrue(op.path("responses").path("400").isMissingNode(), "DINGO_400 为嵌入形态");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("version=v1.0.0"));
		assertTrue(op.path("description").asText().contains("首行裁剪"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的推广文章详情（2023）：data 三形态，仅移除 viewcontent
		JsonNode infoOp = root.path("paths").path("/api/v1/h5app/wxa/promotion/articles/info").path("get");
		assertFalse(infoOp.isMissingNode(), "推广文章详情 GET operation 应存在");
		assertEquals("h5app.wxa.promotion.articles.info", infoOp.path("operationId").asText());
		assertEquals("推广文章详情", infoOp.path("summary").asText());
		assertEquals(0, infoOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(infoOp.path("requestBody").isMissingNode());

		Set<String> infoQuery = new LinkedHashSet<>();
		Set<String> infoRequired = new LinkedHashSet<>();
		for (JsonNode p : infoOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			infoQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				infoRequired.add(p.path("name").asText());
			}
			if ("index".equals(p.path("name").asText())) {
				assertTrue(p.path("description").asText().contains("为对象时是键名"));
			}
		}
		assertEquals(
				Set.of("template_name", "index", "name", "page_name", "country_code", "company_id"), infoQuery);
		assertEquals(Set.of("template_name"), infoRequired);

		JsonNode infoData = schemas.path("WechatFrontPromotionArticlesInfoBody").path("properties").path("data");
		assertEquals(2, infoData.path("oneOf").size(), "块对象 或 空数组（另有 null）");
		assertTrue(infoData.path("description").asText().contains("取不到 → null"), "null 形态须在描述中说明");
		assertTrue(infoData.path("description").asText().contains("保留 content"));
		assertEquals(
				"#/components/schemas/WechatFrontPromotionArticlesParams",
				infoData.path("oneOf").get(0).path("$ref").asText(),
				"复用列表端点的 params schema");

		JsonNode infoOk = infoOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, infoOk.path("schema").path("oneOf").size());
		assertEquals(4, infoOk.path("examples").size());
		assertTrue(infoOp.path("responses").path("400").isMissingNode(), "嵌入 400");
		assertTrue(infoOp.path("responses").path("422").isMissingNode(), "嵌入 422");
		assertFalse(infoOp.path("responses").path("401").isMissingNode());
		assertFalse(infoOp.path("responses").path("500").isMissingNode());
		assertTrue(infoOp.path("description").asText().contains("仅移除 viewcontent"));
		assertFalse(infoOp.toString().contains("additionalProp"));

		// 同控制器的购物车提醒（2024）：裸 {data}，无业务失败分支
		JsonNode crOp = root.path("paths").path("/api/v1/h5app/wxapp/cartremind/setting").path("get");
		assertFalse(crOp.isMissingNode(), "购物车提醒 GET operation 应存在");
		assertEquals("h5app.wxapp.cartremind.setting", crOp.path("operationId").asText());
		assertEquals("购物车提醒", crOp.path("summary").asText());
		assertEquals(0, crOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(crOp.path("requestBody").isMissingNode());
		assertEquals(1, crOp.path("parameters").size());
		assertEquals("company_id", crOp.path("parameters").get(0).path("name").asText());

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontCartremindSettingBody").path("properties")),
				"裸响应无 code/msg");
		JsonNode crData = schemas.path("WechatFrontCartremindSettingData").path("properties");
		assertEquals(Set.of("is_open", "remind_content"), fieldNames(crData));
		assertEquals("boolean", crData.path("is_open").path("type").asText(), "归一为布尔");
		assertEquals("string", crData.path("remind_content").path("type").asText());

		JsonNode crOk = crOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(crOk.path("schema").path("$ref").asText().endsWith("WechatFrontCartremindSettingBody"));
		assertTrue(crOk.path("schema").path("oneOf").isMissingNode(), "无失败信封");
		assertEquals(2, crOk.path("examples").size());
		assertTrue(crOp.path("responses").path("400").isMissingNode());
		assertTrue(crOp.path("responses").path("422").isMissingNode());
		assertFalse(crOp.path("responses").path("401").isMissingNode());
		assertFalse(crOp.path("responses").path("500").isMissingNode());
		assertTrue(crOp.path("description").asText().contains("wxaCartremind:"));
		assertFalse(crOp.toString().contains("additionalProp"));

		// 同控制器的首页配置（2025）：data 恒 10 键，聚合多个子块
		JsonNode csOp = root.path("paths").path("/api/v1/h5app/wxapp/common/setting").path("get");
		assertFalse(csOp.isMissingNode(), "首页配置 GET operation 应存在");
		assertEquals("h5app.wxapp.common.setting", csOp.path("operationId").asText());
		assertEquals("首页配置", csOp.path("summary").asText());
		assertEquals(0, csOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(csOp.path("requestBody").isMissingNode());

		Set<String> csQuery = new LinkedHashSet<>();
		for (JsonNode p : csOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			csQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("country_code", "company_id"), csQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontCommonSettingBody").path("properties")),
				"裸响应无 code/msg");
		JsonNode csData = schemas.path("WechatFrontCommonSettingData").path("properties");
		assertEquals(10, csData.size());
		assertEquals(
				Set.of("meiqia", "echat", "nostores_status", "whitelist_status", "distributor_param_status",
						"disk_driver", "point_rule_name", "category_style", "dmcrm_is_open", "currency"),
				fieldNames(csData));
		assertEquals("boolean", csData.path("nostores_status").path("type").asText());
		assertEquals("boolean", csData.path("dmcrm_is_open").path("type").asText());
		assertEquals(
				Set.of("channel", "meiqia_url", "is_open", "is_distributor_open"),
				fieldNames(schemas.path("WechatFrontCommonSettingMeiqia").path("properties")));
		assertEquals(
				6, schemas.path("WechatFrontCommonSettingMeiqiaUrl").path("properties").size());
		assertEquals(
				Set.of("is_open", "echat_url"),
				fieldNames(schemas.path("WechatFrontCommonSettingEchat").path("properties")));
		assertEquals(
				8, schemas.path("WechatFrontCommonSettingCurrency").path("properties").size());

		JsonNode csOk = csOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(csOk.path("schema").path("$ref").asText().endsWith("WechatFrontCommonSettingBody"));
		assertEquals(2, csOk.path("examples").size());
		assertTrue(csOp.path("responses").path("400").isMissingNode());
		assertTrue(csOp.path("responses").path("422").isMissingNode());
		assertFalse(csOp.path("responses").path("401").isMissingNode());
		assertFalse(csOp.path("responses").path("500").isMissingNode());
		assertTrue(csOp.path("description").asText().contains("INSERT 一条 CNY 默认行"), "须写明 GET 写副作用");
		assertFalse(csOp.toString().contains("additionalProp"));

		// 同控制器的 share_id 参数（2026）：data 多形态 + 导购富化键
		JsonNode gsOp = root.path("paths").path("/api/v1/h5app/wxapp/getbyshareid").path("get");
		assertFalse(gsOp.isMissingNode(), "share_id 参数 GET operation 应存在");
		assertEquals("h5app.wxapp.getbyshareid", gsOp.path("operationId").asText());
		assertEquals("share_id参数", gsOp.path("summary").asText());
		assertEquals(0, gsOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(gsOp.path("requestBody").isMissingNode());

		Set<String> gsQuery = new LinkedHashSet<>();
		Set<String> gsRequired = new LinkedHashSet<>();
		for (JsonNode p : gsOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			gsQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				gsRequired.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("share_id", "company_id"), gsQuery);
		assertEquals(Set.of("share_id"), gsRequired);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontGetByShareIdBody").path("properties")),
				"裸响应无 code/msg");
		JsonNode gsData = schemas.path("WechatFrontGetByShareIdBody").path("properties").path("data");
		assertEquals(2, gsData.path("oneOf").size(), "载荷对象 或 空数组（另有 null）");
		JsonNode gsRow = schemas.path("WechatFrontGetByShareIdData").path("properties");
		assertEquals(
				Set.of("gu", "distributor_id", "dtid", "name", "salespersonInfo", "distributorInfo"),
				fieldNames(gsRow));
		assertTrue(gsRow.path("salespersonInfo").path("description").asText().contains("basics.salesperson.info"));
		assertTrue(gsRow.path("distributorInfo").path("description").asText().contains("store_bn"));
		assertEquals(
				"参数错误",
				schemas.path("WechatFrontGetByShareIdBadRequestData").path("properties")
						.path("message").path("example").asText());

		JsonNode gsOk = gsOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, gsOk.path("schema").path("oneOf").size());
		assertEquals(4, gsOk.path("examples").size());
		assertTrue(gsOp.path("responses").path("400").isMissingNode(), "DINGO_400 为嵌入形态");
		assertFalse(gsOp.path("responses").path("401").isMissingNode());
		assertFalse(gsOp.path("responses").path("500").isMissingNode());
		assertTrue(gsOp.path("description").asText().contains("调用外部营销中心 OpenAPI"), "须写明外部调用副作用");
		assertFalse(gsOp.toString().contains("additionalProp"));

		// 同控制器的 openid/unionid（2027）：@FlexibleBody 操作级 body + claims 短路
		JsonNode oiOp = root.path("paths").path("/api/v1/h5app/wxapp/getopenid").path("post");
		assertFalse(oiOp.isMissingNode(), "openid/unionid POST operation 应存在");
		assertEquals("h5app.wxapp.getopenid", oiOp.path("operationId").asText());
		assertEquals("openid与unionid", oiOp.path("summary").asText());
		assertEquals(0, oiOp.path("security").size(), "@FrontNoAuth → security=[]");

		JsonNode oiRb = oiOp.path("requestBody");
		assertFalse(oiRb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertFalse(oiRb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(oiRb.path("content")));
		assertEquals(
				Set.of("appid", "code"),
				fieldNames(schemas.path("WechatFrontGetOpenidBody").path("properties")));

		Set<String> oiQuery = new LinkedHashSet<>();
		for (JsonNode p : oiOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			oiQuery.add(p.path("name").asText());
			assertTrue(p.path("description").asText().contains("覆盖 body 同名键"));
		}
		assertEquals(Set.of("appid", "code"), oiQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontGetOpenidUnionidBody").path("properties")),
				"裸响应无 code/msg");
		assertEquals(
				Set.of("openid", "unionid"),
				fieldNames(schemas.path("WechatFrontGetOpenidUnionidData").path("properties")));
		JsonNode oiFail = schemas.path("WechatFrontGetOpenidUnionidFailData").path("properties");
		assertEquals(Set.of("message", "code", "status_code"), fieldNames(oiFail));
		assertEquals(3, oiFail.path("message").path("enum").size());
		assertEquals(400001, oiFail.path("code").path("example").asInt());

		JsonNode oiOk = oiOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, oiOk.path("schema").path("oneOf").size());
		assertEquals(4, oiOk.path("examples").size());
		assertTrue(oiOp.path("responses").path("400").isMissingNode(), "DINGO_400 为嵌入形态");
		assertFalse(oiOp.path("responses").path("500").isMissingNode());
		assertTrue(oiOp.path("description").asText().contains("忽略 appid/code 且不调微信"));
		assertTrue(oiOp.path("description").asText().contains("jscode2session"));
		assertFalse(oiOp.toString().contains("additionalProp"));

		// 同控制器的会员中心参数（2028）：list 恒 1 元素，三页面 data 合并
		JsonNode mcOp = root.path("paths").path("/api/v1/h5app/wxapp/membercenter/setting").path("get");
		assertFalse(mcOp.isMissingNode(), "会员中心参数 GET operation 应存在");
		assertEquals("h5app.wxapp.membercenter.setting", mcOp.path("operationId").asText());
		assertEquals("会员中心参数", mcOp.path("summary").asText());
		assertEquals(0, mcOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(mcOp.path("requestBody").isMissingNode());

		Set<String> mcQuery = new LinkedHashSet<>();
		Set<String> mcRequired = new LinkedHashSet<>();
		for (JsonNode p : mcOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			mcQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				mcRequired.add(p.path("name").asText());
			}
			if ("version".equals(p.path("name").asText())) {
				assertEquals("v1.0.0", p.path("schema").path("default").asText());
			}
		}
		assertEquals(Set.of("template_name", "version", "country_code", "company_id"), mcQuery);
		assertEquals(Set.of("template_name"), mcRequired);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontMemberCenterSettingBody").path("properties")),
				"裸响应无 code/msg");
		assertEquals(
				Set.of("list"),
				fieldNames(schemas.path("WechatFrontMemberCenterSettingData").path("properties")));
		assertEquals(
				Set.of("params"),
				fieldNames(schemas.path("WechatFrontMemberCenterSettingItem").path("properties")));
		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontMemberCenterSettingParams").path("properties")));
		JsonNode merged = schemas.path("WechatFrontMemberCenterSettingMerged").path("properties");
		assertEquals(9, merged.size(), "菜单默认 9 个布尔开关");
		assertEquals("boolean", merged.path("ziti_order").path("type").asText());
		assertTrue(merged.path("member_code").path("description").asText().contains("默认 true"));

		JsonNode mcOk = mcOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, mcOk.path("schema").path("oneOf").size());
		assertEquals(4, mcOk.path("examples").size());
		assertTrue(mcOp.path("responses").path("400").isMissingNode(), "嵌入 400");
		assertTrue(mcOp.path("responses").path("422").isMissingNode(), "嵌入 422");
		assertFalse(mcOp.path("responses").path("401").isMissingNode());
		assertFalse(mcOp.path("responses").path("500").isMissingNode());
		assertTrue(mcOp.path("description").asText().contains("list 恒 1 元素"));
		assertTrue(mcOp.path("description").asText().contains("member_center_menu_setting"));
		assertFalse(mcOp.toString().contains("additionalProp"));

		// 同控制器的订阅消息模板（2029）：缺参短路空态，先于 company 校验
		JsonNode ntOp = root.path("paths").path("/api/v1/h5app/wxapp/newtemplate").path("get");
		assertFalse(ntOp.isMissingNode(), "订阅消息模板 GET operation 应存在");
		assertEquals("h5app.wxapp.newtemplate", ntOp.path("operationId").asText());
		assertEquals("订阅消息模板", ntOp.path("summary").asText());
		assertEquals(0, ntOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(ntOp.path("requestBody").isMissingNode());

		Set<String> ntQuery = new LinkedHashSet<>();
		for (JsonNode p : ntOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "缺参走空态而非必填");
			ntQuery.add(p.path("name").asText());
			if ("source_type".equals(p.path("name").asText())) {
				assertEquals(8, p.path("schema").path("enum").size());
			}
		}
		assertEquals(Set.of("source_type", "temp_name", "company_id"), ntQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontNewTemplateBody").path("properties")),
				"裸响应无 code/msg");
		JsonNode ntData = schemas.path("WechatFrontNewTemplateData").path("properties");
		assertEquals(Set.of("template_id"), fieldNames(ntData));
		assertEquals("array", ntData.path("template_id").path("type").asText());
		assertEquals("string", ntData.path("template_id").path("items").path("type").asText());

		JsonNode ntOk = ntOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(ntOk.path("schema").path("$ref").asText().endsWith("WechatFrontNewTemplateBody"));
		assertEquals(2, ntOk.path("examples").size());
		assertTrue(ntOp.path("responses").path("400").isMissingNode(), "缺参不报错");
		assertTrue(ntOp.path("responses").path("422").isMissingNode());
		assertFalse(ntOp.path("responses").path("401").isMissingNode());
		assertFalse(ntOp.path("responses").path("500").isMissingNode());
		assertTrue(ntOp.path("description").asText().contains("短路空态先于 company 校验"));
		assertFalse(ntOp.toString().contains("additionalProp"));

		// 同控制器的公众号 OAuth openid（2030）：未绑定为嵌入 400，其余 422
		JsonNode ooOp = root.path("paths").path("/api/v1/h5app/wxapp/oauth/getopenid").path("get");
		assertFalse(ooOp.isMissingNode(), "公众号 OAuth openid GET operation 应存在");
		assertEquals("h5app.wxapp.oauth.getopenid", ooOp.path("operationId").asText());
		assertEquals("获取openid", ooOp.path("summary").asText());
		assertEquals(0, ooOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(ooOp.path("requestBody").isMissingNode());

		Set<String> ooQuery = new LinkedHashSet<>();
		Set<String> ooRequired = new LinkedHashSet<>();
		for (JsonNode p : ooOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			ooQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				ooRequired.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("code", "company_id"), ooQuery);
		assertEquals(Set.of("code"), ooRequired);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontOauthOpenIdBody").path("properties")),
				"裸响应无 code/msg");
		assertEquals(
				Set.of("open_id"),
				fieldNames(schemas.path("WechatFrontOauthOpenIdData").path("properties")));
		JsonNode ooFail = schemas.path("WechatFrontOauthOpenIdFailData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(ooFail));
		assertEquals(5, ooFail.path("message").path("enum").size());
		assertEquals(2, ooFail.path("status_code").path("enum").size());
		assertTrue(ooFail.path("message").path("description").asText().contains("微信 errmsg"));

		JsonNode ooOk = ooOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ooOk.path("schema").path("oneOf").size());
		assertEquals(4, ooOk.path("examples").size());
		assertTrue(ooOp.path("responses").path("400").isMissingNode(), "未绑定为嵌入 400");
		assertTrue(ooOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(ooOp.path("responses").path("401").isMissingNode());
		assertFalse(ooOp.path("responses").path("500").isMissingNode());
		assertTrue(ooOp.path("description").asText().contains("sns/oauth2/access_token"));
		assertFalse(ooOp.toString().contains("additionalProp"));

		// 同控制器的微信登录跳转（2031）：url 空白返回空串而非报错
		JsonNode ruOp = root.path("paths").path("/api/v1/h5app/wxapp/oauth/getredirecturl").path("get");
		assertFalse(ruOp.isMissingNode(), "微信登录跳转 GET operation 应存在");
		assertEquals("h5app.wxapp.oauth.getredirecturl", ruOp.path("operationId").asText());
		assertEquals("微信登录跳转", ruOp.path("summary").asText());
		assertEquals(0, ruOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(ruOp.path("requestBody").isMissingNode());

		Set<String> ruQuery = new LinkedHashSet<>();
		for (JsonNode p : ruOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "url 空白不报错");
			ruQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("url", "company_id"), ruQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontOauthRedirectUrlBody").path("properties")),
				"裸响应无 code/msg");
		JsonNode ruData = schemas.path("WechatFrontOauthRedirectUrlData").path("properties");
		assertEquals(Set.of("redirect_url"), fieldNames(ruData));
		assertTrue(ruData.path("redirect_url").path("description").asText().contains("空串"));
		assertEquals(
				"当前账号未绑定公众号或小程序，请先授权绑定",
				schemas.path("WechatFrontOauthRedirectUrlBadRequestData").path("properties")
						.path("message").path("example").asText());

		JsonNode ruOk = ruOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ruOk.path("schema").path("oneOf").size());
		assertEquals(3, ruOk.path("examples").size());
		assertTrue(ruOp.path("responses").path("400").isMissingNode(), "DINGO_400 为嵌入形态");
		assertFalse(ruOp.path("responses").path("401").isMissingNode());
		assertFalse(ruOp.path("responses").path("500").isMissingNode());
		assertTrue(ruOp.path("description").asText().contains("snsapi_base"));
		assertTrue(ruOp.path("description").asText().contains("不调用微信"));
		assertFalse(ruOp.toString().contains("additionalProp"));

		// 同控制器的 oauth 授权（2032）：status 恒 true，Redis 授权码状态机
		JsonNode oaOp = root.path("paths").path("/api/v1/h5app/wxapp/oauth/login/authorize").path("post");
		assertFalse(oaOp.isMissingNode(), "oauth 授权 POST operation 应存在");
		assertEquals("h5app.wxapp.oauth.login.authorize", oaOp.path("operationId").asText());
		assertEquals("oauth授权", oaOp.path("summary").asText());
		assertEquals(0, oaOp.path("security").size(), "@FrontNoAuth → security=[]");

		JsonNode oaRb = oaOp.path("requestBody");
		assertFalse(oaRb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertEquals(Set.of("application/json"), fieldNames(oaRb.path("content")));
		assertEquals(
				Set.of("token", "status", "openid", "open_id", "appid", "code"),
				fieldNames(schemas.path("WechatFrontOauthAuthorizeBody").path("properties")));
		assertEquals(2, oaRb.path("content").path("application/json").path("examples").size());

		Set<String> oaQuery = new LinkedHashSet<>();
		for (JsonNode p : oaOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			oaQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("token", "status", "openid", "open_id", "appid", "code"), oaQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontOauthAuthorizeBodyResp").path("properties")),
				"裸响应无 code/msg");
		JsonNode oaStatus = schemas.path("WechatFrontOauthAuthorizeRespData").path("properties").path("status");
		assertEquals("boolean", oaStatus.path("type").asText());
		assertTrue(oaStatus.path("description").asText().contains("恒 true"));
		JsonNode oaFail = schemas.path("WechatFrontOauthAuthorizeFailData").path("properties");
		assertEquals(Set.of("message", "code", "status_code"), fieldNames(oaFail));
		assertEquals(4, oaFail.path("message").path("enum").size());
		assertEquals(400001, oaFail.path("code").path("example").asInt());

		JsonNode oaOk = oaOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, oaOk.path("schema").path("oneOf").size());
		assertEquals(4, oaOk.path("examples").size());
		assertTrue(oaOp.path("responses").path("400").isMissingNode(), "微信业务错误为嵌入 400");
		assertTrue(oaOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(oaOp.path("responses").path("401").isMissingNode(), "本方法不解析 company");
		assertFalse(oaOp.path("responses").path("500").isMissingNode());
		assertTrue(oaOp.path("description").asText().contains("member:oauth:login:"));
		assertTrue(oaOp.path("description").asText().contains("保留 TTL"));
		assertFalse(oaOp.toString().contains("additionalProp"));

		// 同控制器的 oauth 校验（2033）：状态机 0..5，token 仅 status=2
		JsonNode ovOp = root.path("paths").path("/api/v1/h5app/wxapp/oauth/login/valid").path("get");
		assertFalse(ovOp.isMissingNode(), "oauth 校验 GET operation 应存在");
		assertEquals("h5app.wxapp.oauth.login.valid", ovOp.path("operationId").asText());
		assertEquals("oauth校验", ovOp.path("summary").asText());
		assertEquals(0, ovOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(ovOp.path("requestBody").isMissingNode());
		assertEquals(1, ovOp.path("parameters").size());
		assertEquals("token", ovOp.path("parameters").get(0).path("name").asText());
		assertFalse(ovOp.path("parameters").get(0).path("required").asBoolean());

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontOauthValidBody").path("properties")),
				"裸响应无 code/msg 外层");
		JsonNode ovData = schemas.path("WechatFrontOauthValidData").path("properties");
		assertEquals(Set.of("status", "msg", "token"), fieldNames(ovData));
		assertEquals(6, ovData.path("status").path("enum").size(), "状态 0..5");
		assertEquals(6, ovData.path("msg").path("enum").size());
		assertTrue(ovData.path("token").path("description").asText().contains("仅 status=2"));

		JsonNode ovOk = ovOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(ovOk.path("schema").path("$ref").asText().endsWith("WechatFrontOauthValidBody"));
		assertTrue(ovOk.path("schema").path("oneOf").isMissingNode(), "无失败信封");
		assertEquals(4, ovOk.path("examples").size());
		assertTrue(ovOp.path("responses").path("400").isMissingNode());
		assertTrue(ovOp.path("responses").path("401").isMissingNode(), "不解析 company");
		assertTrue(ovOp.path("responses").path("422").isMissingNode(), "异常路径落 status=5");
		assertFalse(ovOp.path("responses").path("500").isMissingNode());
		assertTrue(ovOp.path("description").asText().contains("不抛业务错误"));
		assertFalse(ovOp.toString().contains("additionalProp"));

		// 同控制器的 oauth 登录校验（2034）：status 为真实布尔，与 authorize 恒 true 不同
		JsonNode ocOp = root.path("paths").path("/api/v1/h5app/wxapp/oauthlogin").path("post");
		assertFalse(ocOp.isMissingNode(), "oauth 登录校验 POST operation 应存在");
		assertEquals("h5app.wxapp.oauthlogin", ocOp.path("operationId").asText());
		assertEquals("oauth登录校验", ocOp.path("summary").asText());
		assertEquals(0, ocOp.path("security").size(), "@FrontNoAuth → security=[]");

		JsonNode ocRb = ocOp.path("requestBody");
		assertFalse(ocRb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertEquals(Set.of("application/json"), fieldNames(ocRb.path("content")));
		assertEquals(
				Set.of("appid", "code", "token"),
				fieldNames(schemas.path("WechatFrontOauthLoginCheckBody").path("properties")));

		Set<String> ocQuery = new LinkedHashSet<>();
		for (JsonNode p : ocOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			ocQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("appid", "code", "token"), ocQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontOauthLoginCheckResp").path("properties")),
				"裸响应无 code/msg");
		JsonNode ocStatus = schemas.path("WechatFrontOauthLoginCheckRespData")
				.path("properties").path("status");
		assertEquals("boolean", ocStatus.path("type").asText());
		assertTrue(ocStatus.path("description").asText().contains("false=无 unionid"));
		JsonNode ocFail = schemas.path("WechatFrontOauthLoginCheckFailData").path("properties");
		assertEquals(Set.of("message", "code", "status_code"), fieldNames(ocFail));
		assertEquals(6, ocFail.path("message").path("enum").size());
		assertEquals(400001, ocFail.path("code").path("example").asInt());

		JsonNode ocOk = ocOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ocOk.path("schema").path("oneOf").size());
		assertEquals(5, ocOk.path("examples").size());
		assertTrue(ocOp.path("responses").path("400").isMissingNode(), "绑定/微信类为嵌入 400");
		assertTrue(ocOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(ocOp.path("responses").path("401").isMissingNode(), "不解析 company");
		assertFalse(ocOp.path("responses").path("500").isMissingNode());
		assertTrue(ocOp.path("description").asText().contains("status 是真实布尔结果"));
		assertFalse(ocOp.toString().contains("additionalProp"));

		// 同控制器的页面参数配置（2035）：name 决定聚合/明细双模式
		JsonNode ppOp = root.path("paths").path("/api/v1/h5app/wxapp/pageparams/setting").path("get");
		assertFalse(ppOp.isMissingNode(), "页面参数配置 GET operation 应存在");
		assertEquals("h5app.wxapp.pageparams.setting", ppOp.path("operationId").asText());
		assertEquals("页面参数配置", ppOp.path("summary").asText());
		assertEquals(0, ppOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(ppOp.path("requestBody").isMissingNode());

		Set<String> ppQuery = new LinkedHashSet<>();
		Set<String> ppRequired = new LinkedHashSet<>();
		for (JsonNode p : ppOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			ppQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				ppRequired.add(p.path("name").asText());
			}
		}
		assertEquals(
				Set.of("name", "template_name", "page_name", "version", "distributor_id", "regionauth_id",
						"country_code", "company_id"),
				ppQuery);
		assertEquals(Set.of("template_name"), ppRequired);

		JsonNode ppData = schemas.path("WechatFrontPageParamsSettingBody").path("properties").path("data");
		assertEquals(2, ppData.path("oneOf").size(), "聚合对象 或 明细数组");
		assertEquals("array", ppData.path("oneOf").get(1).path("type").asText(), "明细模式 data 直接是数组");
		Set<String> aggKeys = new LinkedHashSet<>(
				fieldNames(schemas.path("WechatFrontPageParamsSettingAggregate").path("properties")));
		aggKeys.removeIf(k -> k.startsWith("_") && k.endsWith("Shape"));
		assertEquals(Set.of("list", "config", "share"), aggKeys);
		assertEquals(
				11, schemas.path("WechatFrontPageParamsShare").path("properties").size());
		JsonNode catNode = schemas.path("WechatFrontPageParamsCategoryNode").path("properties");
		assertTrue(catNode.has("name") && catNode.has("img"), "分类节点追加 name/img");
		assertEquals(
				"#/components/schemas/WechatFrontPageParamsCategoryNode",
				catNode.path("children").path("items").path("$ref").asText(),
				"children 用 ref 避免自引用");
		assertEquals(
				3,
				schemas.path("WechatFrontPageParamsSettingFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode ppOk = ppOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ppOk.path("schema").path("oneOf").size());
		assertEquals(4, ppOk.path("examples").size());
		assertTrue(ppOp.path("responses").path("400").isMissingNode(), "嵌入 400");
		assertTrue(ppOp.path("responses").path("422").isMissingNode(), "嵌入 422");
		assertFalse(ppOp.path("responses").path("401").isMissingNode());
		assertFalse(ppOp.path("responses").path("500").isMissingNode());
		assertTrue(ppOp.path("description").asText().contains("data 直接是行数组"));
		assertFalse(ppOp.toString().contains("additionalProp"));

		// 同控制器的模板基础信息（2036）：color_style/title 恒在 + 设置行平铺
		JsonNode biOp = root.path("paths").path("/api/v1/h5app/wxapp/pagestemplate/baseinfo").path("get");
		assertFalse(biOp.isMissingNode(), "模板基础信息 GET operation 应存在");
		assertEquals("h5app.wxapp.pagestemplate.baseinfo", biOp.path("operationId").asText());
		assertEquals("模板基础信息", biOp.path("summary").asText());
		assertEquals(0, biOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(biOp.path("requestBody").isMissingNode());

		Set<String> biQuery = new LinkedHashSet<>();
		Set<String> biRequired = new LinkedHashSet<>();
		for (JsonNode p : biOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			biQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				biRequired.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("template_name", "version", "regionauth_id", "country_code", "company_id"), biQuery);
		assertEquals(Set.of("template_name"), biRequired);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontPagestemplateBaseinfoBody").path("properties")),
				"裸响应无 code/msg");
		JsonNode biData = schemas.path("WechatFrontPagestemplateBaseinfoData").path("properties");
		assertEquals(14, biData.size(), "color_style/title + 11 设置行键 + 条件 tab_bar_lang");
		assertTrue(biData.has("color_style") && biData.has("title"));
		assertTrue(biData.path("id").path("description").asText().contains("条件平铺"));
		assertEquals(
				Set.of("primary", "accent", "marketing"),
				fieldNames(schemas.path("WechatFrontPagestemplateColorStyle").path("properties")));

		JsonNode biOk = biOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, biOk.path("schema").path("oneOf").size());
		assertEquals(3, biOk.path("examples").size());
		assertTrue(biOp.path("responses").path("400").isMissingNode(), "嵌入 400");
		assertTrue(biOp.path("responses").path("422").isMissingNode(), "嵌入 422");
		assertFalse(biOp.path("responses").path("401").isMissingNode());
		assertFalse(biOp.path("responses").path("500").isMissingNode());
		assertTrue(biOp.path("description").asText().contains("直接平铺进 data"));
		assertFalse(biOp.toString().contains("additionalProp"));

		// 同控制器的会员中心模板（2037）：data 直接是合并配置，无 list 包装
		JsonNode pmOp = root.path("paths").path("/api/v1/h5app/wxapp/pagestemplate/membercenter").path("get");
		assertFalse(pmOp.isMissingNode(), "会员中心模板 GET operation 应存在");
		assertEquals("h5app.wxapp.pagestemplate.membercenter", pmOp.path("operationId").asText());
		assertEquals("会员中心模板", pmOp.path("summary").asText());
		assertEquals(0, pmOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(pmOp.path("requestBody").isMissingNode());

		Set<String> pmQuery = new LinkedHashSet<>();
		Set<String> pmRequired = new LinkedHashSet<>();
		for (JsonNode p : pmOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			pmQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				pmRequired.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("template_name", "version", "country_code", "company_id"), pmQuery);
		assertEquals(Set.of("template_name"), pmRequired);

		JsonNode pmBody = schemas.path("WechatFrontPagestemplateMembercenterBody").path("properties");
		assertEquals(Set.of("data"), fieldNames(pmBody), "裸响应无 code/msg");
		assertEquals(
				"#/components/schemas/WechatFrontMemberCenterSettingMerged",
				pmBody.path("data").path("$ref").asText(),
				"data 直接引用合并配置（无 list/params 包装）");

		JsonNode pmOk = pmOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, pmOk.path("schema").path("oneOf").size());
		assertEquals(3, pmOk.path("examples").size());
		assertTrue(pmOp.path("responses").path("400").isMissingNode(), "嵌入 400");
		assertTrue(pmOp.path("responses").path("422").isMissingNode(), "嵌入 422");
		assertFalse(pmOp.path("responses").path("401").isMissingNode());
		assertFalse(pmOp.path("responses").path("500").isMissingNode());
		assertTrue(pmOp.path("description").asText().contains("只查 member_center_setting"));
		assertFalse(pmOp.toString().contains("additionalProp"));

		// 同控制器的分享设置（2040）：Redis 语言切片 + 场景键
		JsonNode ssOp = root.path("paths").path("/api/v1/h5app/wxapp/share/setting").path("get");
		assertFalse(ssOp.isMissingNode(), "分享设置 GET operation 应存在");
		assertEquals("h5app.wxapp.share.setting", ssOp.path("operationId").asText());
		assertEquals("分享设置", ssOp.path("summary").asText());
		assertEquals(0, ssOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(ssOp.path("requestBody").isMissingNode());

		Set<String> ssQuery = new LinkedHashSet<>();
		for (JsonNode p : ssOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			ssQuery.add(p.path("name").asText());
			if ("shareindex".equals(p.path("name").asText())) {
				assertEquals("index", p.path("schema").path("default").asText());
				assertEquals(6, p.path("schema").path("enum").size());
			}
		}
		assertEquals(Set.of("shareindex", "country_code", "company_id"), ssQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontShareSettingBody").path("properties")),
				"裸响应无 code/msg");
		assertEquals(
				Set.of("title", "desc", "imageUrl"),
				fieldNames(schemas.path("WechatFrontShareSettingData").path("properties")));
		assertEquals(
				2, schemas.path("WechatFrontShareSettingFailData").path("properties").size());

		JsonNode ssOk = ssOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ssOk.path("schema").path("oneOf").size());
		assertEquals(3, ssOk.path("examples").size());
		assertTrue(ssOp.path("responses").path("400").isMissingNode());
		assertTrue(ssOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(ssOp.path("responses").path("401").isMissingNode());
		assertFalse(ssOp.path("responses").path("500").isMissingNode());
		assertTrue(ssOp.path("description").asText().contains("shareSetting:"));
		assertFalse(ssOp.toString().contains("additionalProp"));

		// 同控制器的小程序 URL Link（2041）：三键必填 + 微信响应透传
		JsonNode ulOp = root.path("paths").path("/api/v1/h5app/wxapp/urllink").path("post");
		assertFalse(ulOp.isMissingNode(), "小程序 URL Link POST operation 应存在");
		assertEquals("h5app.wxapp.urllink", ulOp.path("operationId").asText());
		assertEquals("小程序url链接", ulOp.path("summary").asText());
		assertEquals(0, ulOp.path("security").size(), "@FrontNoAuth → security=[]");

		JsonNode ulRb = ulOp.path("requestBody");
		assertFalse(ulRb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertEquals(Set.of("application/json"), fieldNames(ulRb.path("content")));
		JsonNode ulBody = schemas.path("WechatFrontWxaUrlLinkBody").path("properties");
		assertEquals(Set.of("path", "query", "env_version"), fieldNames(ulBody));
		assertEquals(3, ulBody.path("env_version").path("enum").size());
		assertTrue(ulBody.path("query").path("description").asText().contains("实际发空 query"));

		Set<String> ulQuery = new LinkedHashSet<>();
		for (JsonNode p : ulOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			ulQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("path", "query", "env_version", "company_id"), ulQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontWxaUrlLinkResp").path("properties")),
				"裸响应无 code/msg");
		assertTrue(schemas.path("WechatFrontWxaUrlLinkResp").path("properties")
				.path("data").path("description").asText().contains("url_link"));
		JsonNode ulFail = schemas.path("WechatFrontWxaUrlLinkFailData").path("properties");
		assertEquals(Set.of("message", "code", "status_code"), fieldNames(ulFail));
		assertEquals(6, ulFail.path("message").path("enum").size());
		assertEquals(400001, ulFail.path("code").path("example").asInt());

		JsonNode ulOk = ulOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ulOk.path("schema").path("oneOf").size());
		assertEquals(4, ulOk.path("examples").size());
		assertTrue(ulOp.path("responses").path("400").isMissingNode(), "微信类为嵌入 400");
		assertTrue(ulOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(ulOp.path("responses").path("401").isMissingNode());
		assertFalse(ulOp.path("responses").path("500").isMissingNode());
		assertTrue(ulOp.path("description").asText().contains("generateUrlLink"));
		assertFalse(ulOp.toString().contains("additionalProp"));

		// 同控制器的小程序 URL Scheme（2042）：复用 urllink 请求体，返回 openlink
		JsonNode usOp = root.path("paths").path("/api/v1/h5app/wxapp/urlschema").path("post");
		assertFalse(usOp.isMissingNode(), "小程序 URL Scheme POST operation 应存在");
		assertEquals("h5app.wxapp.urlschema", usOp.path("operationId").asText());
		assertEquals("小程序schema链接", usOp.path("summary").asText());
		assertEquals(0, usOp.path("security").size(), "@FrontNoAuth → security=[]");

		JsonNode usRb = usOp.path("requestBody");
		assertFalse(usRb.isMissingNode());
		assertTrue(usRb.path("content").path("application/json").path("schema").path("$ref").asText()
				.endsWith("WechatFrontWxaUrlLinkBody"), "复用 urllink 的请求体契约");

		Set<String> usQuery = new LinkedHashSet<>();
		for (JsonNode p : usOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			usQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("path", "query", "env_version", "company_id"), usQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("WechatFrontWxaUrlSchemaResp").path("properties")),
				"裸响应无 code/msg");
		assertTrue(schemas.path("WechatFrontWxaUrlSchemaResp").path("properties")
				.path("data").path("description").asText().contains("openlink"));
		JsonNode usFail = schemas.path("WechatFrontWxaUrlSchemaFailData").path("properties");
		assertEquals(Set.of("message", "code", "status_code"), fieldNames(usFail));
		assertEquals(6, usFail.path("message").path("enum").size());
		assertTrue(java.util.Arrays.asList(
						usFail.path("message").path("enum").get(0).asText(),
						usFail.path("message").path("enum").get(5).asText())
				.contains("生成小程序 URL Scheme 失败"));

		JsonNode usOk = usOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, usOk.path("schema").path("oneOf").size());
		assertEquals(4, usOk.path("examples").size());
		assertTrue(usOp.path("responses").path("400").isMissingNode(), "微信类为嵌入 400");
		assertTrue(usOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(usOp.path("responses").path("401").isMissingNode());
		assertFalse(usOp.path("responses").path("500").isMissingNode());
		assertTrue(usOp.path("description").asText().contains("expire_time = 当前秒 + 86400"));
		assertFalse(usOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}