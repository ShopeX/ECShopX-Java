package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.theme.api.front.v1.MemberCenterShareController;
import cn.shopex.ecshopx.theme.api.front.v1.OpenScreenAdController;
import cn.shopex.ecshopx.theme.api.front.v1.PagesAdPlaceController;
import cn.shopex.ecshopx.theme.api.front.v1.PagesSideBarController;
import cn.shopex.ecshopx.theme.api.front.v1.PagesTemplateController;
import cn.shopex.ecshopx.theme.api.front.v1.PcTemplateController;
import cn.shopex.ecshopx.theme.api.front.v1.WebMenuFrontController;
import cn.shopex.ecshopx.theme.service.MemberCenterShareSetService;
import cn.shopex.ecshopx.theme.service.OpenScreenAdWxappGetInfoService;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.distribution.service.DistributorRepositoryGetInfoSimpleService;
import cn.shopex.ecshopx.tdkset.service.TdkGivenSaveService;
import cn.shopex.ecshopx.theme.service.PagesAdPlaceWxappAdListService;
import cn.shopex.ecshopx.theme.service.PagesSideBarWxappSidebarInfoService;
import cn.shopex.ecshopx.theme.service.PcLoginPageSettingGetService;
import cn.shopex.ecshopx.theme.service.PcTemplateGetDecorationContentService;
import cn.shopex.ecshopx.theme.service.PcTemplateGetHeaderOrFooterService;
import cn.shopex.ecshopx.theme.service.PagesTemplateFrontDetailService;
import cn.shopex.ecshopx.theme.service.PagesTemplateFrontShopDetailService;
import cn.shopex.ecshopx.theme.service.PagesTemplateSetGetInfoService;
import cn.shopex.ecshopx.theme.service.PagesTemplateWidgetItemsService;
import cn.shopex.ecshopx.theme.service.WebMenuFrontReadService;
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
 * ECX-11429 Web 导航菜单树（GET /api/v1/h5app/web/menus/{key}）：live /v3/api-docs/front 校验
 * **@FrontNoAuth → security=[]**、path key 必填、data 4 键、节点 8 键且 children 自引用用 ref、
 * 缺少 company 上下文为真实 401。
 */
@SpringBootTest(
		classes = ThemeFrontWebMenuTreeSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class ThemeFrontWebMenuTreeSpecTest {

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
		MemberCenterShareController themeFrontV1MemberCenterShare() {
			return new MemberCenterShareController(Mockito.mock(MemberCenterShareSetService.class));
		}

		@Bean
		OpenScreenAdController themeFrontV1OpenScreenAd() {
			return new OpenScreenAdController(Mockito.mock(OpenScreenAdWxappGetInfoService.class));
		}

		@Bean
		PagesSideBarController themeFrontV1PagesSideBar() {
			return new PagesSideBarController(Mockito.mock(PagesSideBarWxappSidebarInfoService.class));
		}

		@Bean
		PcTemplateController themeFrontV1PcTemplate() {
			return new PcTemplateController(
					Mockito.mock(PcTemplateGetHeaderOrFooterService.class),
					Mockito.mock(PcTemplateGetDecorationContentService.class),
					new LangueProperties(),
					Mockito.mock(PcLoginPageSettingGetService.class));
		}

		@Bean
		PagesTemplateController themeFrontV1PagesTemplate() {
			return new PagesTemplateController(
					Mockito.mock(PagesTemplateSetGetInfoService.class),
					Mockito.mock(PagesTemplateFrontDetailService.class),
					Mockito.mock(PagesTemplateFrontShopDetailService.class),
					Mockito.mock(DistributorRepositoryGetInfoSimpleService.class),
					new LangueProperties(),
					Mockito.mock(TdkGivenSaveService.class),
					Mockito.mock(PagesTemplateWidgetItemsService.class));
		}

		@Bean
		PagesAdPlaceController themeFrontV1PagesAdPlace() {
			return new PagesAdPlaceController(Mockito.mock(PagesAdPlaceWxappAdListService.class));
		}

		@Bean
		WebMenuFrontController themeFrontV1WebMenu() {
			return new WebMenuFrontController(Mockito.mock(WebMenuFrontReadService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void themeFrontWebMenuTreeOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/web/menus/{key}").path("get");
		assertFalse(op.isMissingNode(), "Web 导航菜单树 GET operation 应存在");
		assertEquals("h5app.web.menus.bykey", op.path("operationId").asText());
		assertEquals("Web导航菜单树", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-Web导航菜单"));
		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode());

		assertEquals(1, op.path("parameters").size());
		JsonNode keyParam = op.path("parameters").get(0);
		assertEquals("key", keyParam.path("name").asText());
		assertEquals("path", keyParam.path("in").asText());
		assertTrue(keyParam.path("required").asBoolean());
		assertEquals("string", keyParam.path("schema").path("type").asText());

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("ThemeFrontWebMenuTreeSuccessEnvelope").path("properties")));
		assertEquals(
				Set.of("id", "name", "key", "items"),
				fieldNames(schemas.path("ThemeFrontWebMenuTreeData").path("properties")));
		assertEquals(
				"#/components/schemas/ThemeFrontWebMenuNode",
				schemas.path("ThemeFrontWebMenuTreeData").path("properties")
						.path("items").path("items").path("$ref").asText());

		JsonNode node = schemas.path("ThemeFrontWebMenuNode").path("properties");
		assertEquals(
				Set.of("id", "name", "image_url", "link_type", "link_value", "link_extra", "sort", "children"),
				fieldNames(node),
				"C 端节点 8 键（无 parent_id/status）");
		assertEquals(
				"#/components/schemas/ThemeFrontWebMenuNode",
				node.path("children").path("items").path("$ref").asText(),
				"children 用 ref 避免自引用");
		assertEquals(
				2, schemas.path("ThemeFrontWebMenuTreeBizFailData").path("properties").size());
		assertEquals(
				Set.of("message", "code", "status_code"),
				fieldNames(schemas.path("ThemeFrontUnauthorized401Data").path("properties")));

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(3, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode(), "缺少 company 上下文为真实 401");
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode());
		assertTrue(op.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(op.path("description").asText().contains("孤儿节点被丢弃"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同 bundle 的广告列表（2008）：@FrontNoAuth + 嵌入 400/422，data 为数组
		JsonNode adOp = root.path("paths").path("/api/v1/h5app/wxapp/ad/list").path("get");
		assertFalse(adOp.isMissingNode(), "广告列表 GET operation 应存在");
		assertEquals("h5app.wxapp.ad.list", adOp.path("operationId").asText());
		assertEquals("广告列表", adOp.path("summary").asText());
		assertTrue(adOp.path("tags").toString().contains("H5-广告位"));
		assertEquals(0, adOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(adOp.path("requestBody").isMissingNode());

		Set<String> adQuery = new LinkedHashSet<>();
		Set<String> adRequired = new LinkedHashSet<>();
		for (JsonNode p : adOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			adQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				adRequired.add(p.path("name").asText());
			}
			switch (p.path("name").asText()) {
				case "ad_type" -> assertEquals(2, p.path("schema").path("enum").size());
				case "regionauth_id" -> assertEquals("0", p.path("schema").path("default").asText());
				default -> { }
			}
		}
		assertEquals(Set.of("ad_type", "page_type", "regionauth_id", "distributor_id"), adQuery);
		assertEquals(Set.of("ad_type", "page_type"), adRequired);

		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("ThemeFrontAdListSuccessEnvelope").path("properties")));
		assertEquals(
				"array",
				schemas.path("ThemeFrontAdListSuccessEnvelope").path("properties").path("data").path("type").asText());
		JsonNode adRow = schemas.path("ThemeFrontAdListRow").path("properties");
		assertEquals(25, adRow.size(), "21 列映射 + ad_place_id + distributor_id + rel_tags + rel_distributors");
		assertFalse(adRow.has("status"), "includeDerivedStatus=false，不含派生 status");
		assertEquals("string", adRow.path("setting").path("type").asText(), "setting 不解码");
		assertEquals(
				"#/components/schemas/ThemeFrontAdListRelTag",
				adRow.path("rel_tags").path("items").path("$ref").asText());
		assertEquals(
				Set.of("tag_id", "tag_name"),
				fieldNames(schemas.path("ThemeFrontAdListRelTag").path("properties")));
		assertEquals(
				Set.of("distributor_id", "distributor_name"),
				fieldNames(schemas.path("ThemeFrontAdListRelDistributor").path("properties")));

		JsonNode adBiz = schemas.path("ThemeFrontAdListBizFailData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(adBiz));
		assertEquals(2, adBiz.path("message").path("enum").size());
		assertEquals("validation.in", adBiz.path("message").path("example").asText());
		assertEquals(
				4,
				schemas.path("ThemeFrontAdListBadRequestData").path("properties")
						.path("message").path("enum").size());

		JsonNode adOk = adOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, adOk.path("schema").path("oneOf").size());
		assertEquals(4, adOk.path("examples").size());
		assertTrue(adOp.path("responses").path("400").isMissingNode(), "DINGO_400 为嵌入形态");
		assertTrue(adOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(adOp.path("responses").path("401").isMissingNode());
		assertFalse(adOp.path("responses").path("500").isMissingNode());
		assertTrue(adOp.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(adOp.path("description").asText().contains("匿名时剔除所有带标签的广告"));
		assertFalse(adOp.toString().contains("additionalProp"));

		// 同 bundle 的会员中心分享（2009）：data 联合形态（对象或 []），同文案两种嵌入码
		JsonNode mcOp = root.path("paths").path("/api/v1/h5app/wxapp/memberCenterShare/getInfo").path("get");
		assertFalse(mcOp.isMissingNode(), "会员中心分享 GET operation 应存在");
		assertEquals("h5app.wxapp.membercentershare.getinfo", mcOp.path("operationId").asText());
		assertEquals("会员中心分享", mcOp.path("summary").asText());
		assertTrue(mcOp.path("tags").toString().contains("H5-会员中心分享"));
		assertEquals(0, mcOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(mcOp.path("requestBody").isMissingNode());

		assertEquals(1, mcOp.path("parameters").size());
		JsonNode cidParam = mcOp.path("parameters").get(0);
		assertEquals("company_id", cidParam.path("name").asText());
		assertEquals("query", cidParam.path("in").asText());
		assertFalse(cidParam.path("required").asBoolean());
		assertTrue(cidParam.path("description").asText().contains("仅匿名分支读取"));

		JsonNode mcData = schemas.path("ThemeFrontMemberCenterShareSuccessEnvelope")
				.path("properties").path("data");
		assertEquals(2, mcData.path("oneOf").size(), "8 键对象 或 空数组");
		assertEquals(
				Set.of("theme_member_center_share_id", "company_id", "share_title", "share_description",
						"share_pic_wechatapp", "share_pic_h5", "created", "updated"),
				fieldNames(schemas.path("ThemeFrontMemberCenterShareData").path("properties")));
		JsonNode mcBad = schemas.path("ThemeFrontMemberCenterShareBadRequestData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(mcBad));
		assertEquals(2, mcBad.path("status_code").path("enum").size(), "同文案 400/422 两种嵌入码");
		assertEquals("缺少company_id", mcBad.path("message").path("example").asText());

		JsonNode mcOk = mcOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, mcOk.path("schema").path("oneOf").size());
		assertEquals(4, mcOk.path("examples").size());
		assertTrue(mcOp.path("responses").path("400").isMissingNode(), "DINGO_400 为嵌入形态");
		assertTrue(mcOp.path("responses").path("422").isMissingNode(), "422 亦为嵌入形态");
		assertTrue(mcOp.path("responses").path("401").isMissingNode(), "本方法不抛 Unauthorized");
		assertTrue(mcOp.path("responses").path("403").isMissingNode());
		assertFalse(mcOp.path("responses").path("500").isMissingNode());
		assertTrue(mcOp.path("description").asText().contains("空数组 []"));
		assertFalse(mcOp.toString().contains("additionalProp"));

		// 同 bundle 的开屏广告（2010）：无入参，data 双形态，ad_url 解码失败为 null
		JsonNode osOp = root.path("paths").path("/api/v1/h5app/wxapp/openscreenad").path("get");
		assertFalse(osOp.isMissingNode(), "开屏广告 GET operation 应存在");
		assertEquals("h5app.wxapp.openscreenad", osOp.path("operationId").asText());
		assertEquals("开屏广告", osOp.path("summary").asText());
		assertTrue(osOp.path("tags").toString().contains("H5-开屏广告"));
		assertEquals(0, osOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(osOp.path("requestBody").isMissingNode());
		assertTrue(osOp.path("parameters").isMissingNode() || osOp.path("parameters").size() == 0, "无入参");

		JsonNode osData = schemas.path("ThemeFrontOpenScreenAdSuccessEnvelope")
				.path("properties").path("data");
		assertEquals(2, osData.path("oneOf").size(), "15 键对象 或 空数组");
		JsonNode osRow = schemas.path("ThemeFrontOpenScreenAdData").path("properties");
		assertEquals(15, osRow.size());
		assertTrue(osRow.path("is_enable").path("description").asText().contains("恒 1"));
		assertTrue(osRow.path("ad_url").path("description").asText().contains("空白/null/解析失败一律为 null"));
		assertTrue(osRow.path("end_time").path("description").asText().contains("≥ now"));

		JsonNode osOk = osOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(osOk.path("schema").path("$ref").asText()
				.endsWith("ThemeFrontOpenScreenAdSuccessEnvelope"), "无失败信封");
		assertTrue(osOk.path("schema").path("oneOf").isMissingNode());
		assertEquals(3, osOk.path("examples").size());
		assertFalse(osOp.path("responses").path("401").isMissingNode());
		assertFalse(osOp.path("responses").path("500").isMissingNode());
		assertTrue(osOp.path("responses").path("400").isMissingNode());
		assertTrue(osOp.path("responses").path("403").isMissingNode());
		assertTrue(osOp.path("responses").path("422").isMissingNode());
		assertTrue(osOp.path("description").asText().contains("按 id 倒序取最新一条"));
		assertFalse(osOp.toString().contains("additionalProp"));

		// 同 bundle 的模板详情（2011）：data 双形态 + 动态 params 容器 + 组件/商品/标签子 schema
		JsonNode ptOp = root.path("paths").path("/api/v1/h5app/wxapp/pagestemplate/detail").path("get");
		assertFalse(ptOp.isMissingNode(), "模板详情 GET operation 应存在");
		assertEquals("h5app.wxapp.pagestemplate.detail", ptOp.path("operationId").asText());
		assertEquals("模板详情", ptOp.path("summary").asText());
		assertTrue(ptOp.path("tags").toString().contains("H5-页面模板"));
		assertEquals(0, ptOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(ptOp.path("requestBody").isMissingNode());

		Set<String> ptQuery = new LinkedHashSet<>();
		Set<String> ptRequired = new LinkedHashSet<>();
		for (JsonNode p : ptOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			ptQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				ptRequired.add(p.path("name").asText());
			}
			switch (p.path("name").asText()) {
				case "page" -> assertEquals("1", p.path("schema").path("default").asText());
				case "page_size" -> assertEquals("50", p.path("schema").path("default").asText());
				case "version" -> assertEquals("v1.0.2", p.path("schema").path("default").asText());
				case "weapp_pages" -> assertEquals("index", p.path("schema").path("default").asText());
				default -> { }
			}
		}
		assertEquals(
				Set.of("template_name", "distributor_id", "regionauth_id", "weapp_pages", "version",
						"page", "page_size", "weapp_setting_id", "goods_grid_tab_id", "pages_template_id",
						"e_activity_id"),
				ptQuery);
		assertEquals(Set.of("template_name"), ptRequired);

		JsonNode ptData = schemas.path("ThemeFrontPagesTemplateDetailSuccessEnvelope")
				.path("properties").path("data");
		assertEquals(2, ptData.path("oneOf").size(), "对象 或 空数组");
		Set<String> ptDataKeys = new LinkedHashSet<>(
				fieldNames(schemas.path("ThemeFrontPagesTemplateDetailData").path("properties")));
		ptDataKeys.removeIf(k -> k.startsWith("_") && k.endsWith("Shape"));
		assertEquals(Set.of("tab_bar", "tab_bar_lang", "list", "config"), ptDataKeys,
				"其余 _*Shape 为 schema 注册占位，非响应键");
		assertEquals(
				Set.of("id", "template_name", "company_id", "name", "page_name", "params"),
				fieldNames(schemas.path("ThemeFrontPagesTemplateComponent").path("properties")));
		JsonNode ptParams = schemas.path("ThemeFrontPagesTemplateParams").path("properties");
		assertTrue(ptParams.has("user_id") && ptParams.has("distributor_id") && ptParams.has("e_activity_id"));
		assertTrue(ptParams.has("more") && ptParams.has("data") && ptParams.has("list"));
		assertTrue(ptParams.has("seletedTags") && ptParams.has("voucher_package"));
		assertEquals(18, schemas.path("ThemeFrontPagesTemplateGoodsDatum").path("properties").size());
		assertEquals(
				5, schemas.path("ThemeFrontPagesTemplateShopDatum").path("properties").size());
		assertEquals(
				Set.of("id", "name", "logo", "items"),
				fieldNames(schemas.path("ThemeFrontPagesTemplateStoreDatum").path("properties")));
		assertEquals(
				Set.of("more", "goodsList"),
				fieldNames(schemas.path("ThemeFrontPagesTemplateGridTab").path("properties")));
		assertEquals(10, schemas.path("ThemeFrontPagesTemplateDistributorTag").path("properties").size());
		assertEquals(13, schemas.path("ThemeFrontPagesTemplateItemsTag").path("properties").size());
		assertEquals(
				2, schemas.path("ThemeFrontPagesTemplateDetailBizFailData").path("properties").size());
		assertEquals(
				3,
				schemas.path("ThemeFrontPagesTemplateDetailBadRequestData").path("properties")
						.path("message").path("enum").size());

		JsonNode ptOk = ptOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, ptOk.path("schema").path("oneOf").size());
		assertEquals(5, ptOk.path("examples").size());
		assertTrue(ptOp.path("responses").path("400").isMissingNode(), "DINGO_400 为嵌入形态");
		assertTrue(ptOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(ptOp.path("responses").path("500").isMissingNode());
		assertTrue(ptOp.path("description").asText().contains("config 只收 params 同时含 name 与 base"));
		assertFalse(ptOp.toString().contains("additionalProp"));

		// 同控制器的 TDK 配置（2012）：company_id 优先且原样作 Redis 后缀，data 三形态
		JsonNode tdkOp = root.path("paths").path("/api/v1/h5app/wxapp/pagestemplate/gettdk").path("get");
		assertFalse(tdkOp.isMissingNode(), "TDK 配置 GET operation 应存在");
		assertEquals("h5app.wxapp.pagestemplate.gettdk", tdkOp.path("operationId").asText());
		assertEquals("tdk配置", tdkOp.path("summary").asText());
		assertEquals(0, tdkOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(tdkOp.path("requestBody").isMissingNode());

		Set<String> tdkQuery = new LinkedHashSet<>();
		for (JsonNode p : tdkOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			tdkQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("company_id", "country_code"), tdkQuery);

		JsonNode tdkData = schemas.path("ThemeFrontTdkSuccessEnvelope").path("properties").path("data");
		assertEquals(2, tdkData.path("oneOf").size(), "切片对象 或 空数组");
		assertEquals(
				Set.of("title", "mate_description", "mate_keywords", "update_time"),
				fieldNames(schemas.path("ThemeFrontTdkData").path("properties")));
		assertTrue(schemas.path("ThemeFrontTdkData").path("properties")
				.path("update_time").path("description").asText().contains("条件键"));
		JsonNode tdkFail = schemas.path("ThemeFrontTdkFailData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(tdkFail));
		assertEquals(2, tdkFail.path("message").path("enum").size());
		assertEquals(2, tdkFail.path("status_code").path("enum").size());

		JsonNode tdkOk = tdkOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, tdkOk.path("schema").path("oneOf").size());
		assertEquals(4, tdkOk.path("examples").size());
		assertTrue(tdkOp.path("responses").path("400").isMissingNode(), "嵌入 400");
		assertTrue(tdkOp.path("responses").path("422").isMissingNode(), "嵌入 422");
		assertFalse(tdkOp.path("responses").path("500").isMissingNode());
		assertTrue(tdkOp.path("description").asText().contains("原样作为 Redis 键后缀"));
		assertFalse(tdkOp.toString().contains("additionalProp"));

		// 同控制器的模板设置信息（2013）：pages_template_id 恒 0，查无为 []
		JsonNode siOp2 = root.path("paths").path("/api/v1/h5app/wxapp/pagestemplate/setInfo").path("get");
		assertFalse(siOp2.isMissingNode(), "模板设置信息 GET operation 应存在");
		assertEquals("h5app.wxapp.pagestemplate.setinfo", siOp2.path("operationId").asText());
		assertEquals("模板设置信息", siOp2.path("summary").asText());
		assertEquals(0, siOp2.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(siOp2.path("requestBody").isMissingNode());

		Set<String> siQuery2 = new LinkedHashSet<>();
		for (JsonNode p : siOp2.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			siQuery2.add(p.path("name").asText());
			if ("regionauth_id".equals(p.path("name").asText())) {
				assertEquals("0", p.path("schema").path("default").asText());
			}
		}
		assertEquals(Set.of("regionauth_id", "country_code"), siQuery2);

		JsonNode siData2 = schemas.path("ThemeFrontPagesTemplateSetInfoSuccessEnvelope")
				.path("properties").path("data");
		assertEquals(2, siData2.path("oneOf").size(), "设置行对象 或 空数组");
		JsonNode siRow2 = schemas.path("ThemeFrontPagesTemplateSetInfoData").path("properties");
		assertEquals(12, siRow2.size(), "11 键 + 条件 tab_bar_lang");
		assertEquals("0", siRow2.path("pages_template_id").path("example").asText());
		assertTrue(siRow2.path("tab_bar_lang").path("description").asText().contains("条件键"));

		JsonNode siOk2 = siOp2.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, siOk2.path("schema").path("oneOf").size());
		assertEquals(3, siOk2.path("examples").size());
		assertTrue(siOp2.path("responses").path("400").isMissingNode(), "嵌入 400");
		assertFalse(siOp2.path("responses").path("500").isMissingNode());
		assertTrue(siOp2.path("description").asText().contains("pages_template_id=0"));
		assertFalse(siOp2.toString().contains("additionalProp"));

		// 同控制器的店铺模板详情（2014）：无模板时 list/config 为空字符串
		JsonNode sdOp = root.path("paths").path("/api/v1/h5app/wxapp/pagestemplate/shopDetail").path("get");
		assertFalse(sdOp.isMissingNode(), "店铺模板详情 GET operation 应存在");
		assertEquals("h5app.wxapp.pagestemplate.shopdetail", sdOp.path("operationId").asText());
		assertEquals("店铺模板详情", sdOp.path("summary").asText());
		assertEquals(0, sdOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(sdOp.path("requestBody").isMissingNode());

		Set<String> sdQuery = new LinkedHashSet<>();
		Set<String> sdRequired = new LinkedHashSet<>();
		for (JsonNode p : sdOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			sdQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				sdRequired.add(p.path("name").asText());
			}
		}
		assertEquals(
				Set.of("distributor_id", "template_name", "weapp_pages", "version", "country_code"), sdQuery);
		assertEquals(Set.of("template_name"), sdRequired);

		JsonNode sdData = schemas.path("ThemeFrontPagesTemplateShopDetailData").path("properties");
		assertEquals(Set.of("tab_bar", "list", "config"), fieldNames(sdData));
		assertFalse(sdData.has("tab_bar_lang"), "本端点无语言分表覆盖");
		assertEquals(2, sdData.path("list").path("oneOf").size(), "组件数组 或 空字符串");
		assertEquals("string", sdData.path("list").path("oneOf").get(1).path("type").asText());
		assertEquals(
				"#/components/schemas/ThemeFrontPagesTemplateComponent",
				sdData.path("list").path("oneOf").get(0).path("items").path("$ref").asText());
		assertEquals(
				"#/components/schemas/ThemeFrontPagesTemplateParams",
				sdData.path("config").path("oneOf").get(0).path("items").path("$ref").asText(),
				"config 元素是 params 而非组件行");
		JsonNode sdFail = schemas.path("ThemeFrontPagesTemplateShopDetailFailData").path("properties");
		assertEquals(5, sdFail.path("message").path("enum").size());
		assertEquals(2, sdFail.path("status_code").path("enum").size());

		JsonNode sdOk = sdOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, sdOk.path("schema").path("oneOf").size());
		assertEquals(5, sdOk.path("examples").size());
		assertTrue(sdOp.path("responses").path("400").isMissingNode(), "嵌入 400");
		assertTrue(sdOp.path("responses").path("422").isMissingNode(), "嵌入 422");
		assertFalse(sdOp.path("responses").path("500").isMissingNode());
		assertTrue(sdOp.path("description").asText().contains("distributor_index"));
		assertTrue(sdOp.path("description").asText().contains("config 为 params 原引用"));
		assertFalse(sdOp.toString().contains("additionalProp"));

		// 同控制器的模板组件商品（2015）：裸 {data,filter,goodsSort}，行复用 goods 契约
		JsonNode wiOp = root.path("paths").path("/api/v1/h5app/wxapp/pagestemplate/widget/items").path("get");
		assertFalse(wiOp.isMissingNode(), "模板组件商品 GET operation 应存在");
		assertEquals("h5app.wxapp.pagestemplate.widget.items", wiOp.path("operationId").asText());
		assertEquals("模板组件商品", wiOp.path("summary").asText());
		assertEquals(0, wiOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(wiOp.path("requestBody").isMissingNode());

		Set<String> wiQuery = new LinkedHashSet<>();
		for (JsonNode p : wiOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			wiQuery.add(p.path("name").asText());
			switch (p.path("name").asText()) {
				case "data_type" -> assertEquals(10, p.path("schema").path("enum").size());
				case "num" -> assertEquals("10", p.path("schema").path("default").asText());
				case "page" -> assertEquals("1", p.path("schema").path("default").asText());
				default -> { }
			}
		}
		assertTrue(wiQuery.containsAll(Set.of("data_type", "data_value", "data_value[]", "data_value[0]",
				"distributor_id", "regionauth_id", "sort_gte", "num", "page", "pageSize", "e_activity_id",
				"country_code")));

		JsonNode wiBody = schemas.path("ThemeFrontWidgetItemsBody").path("properties");
		assertTrue(wiBody.has("data") && wiBody.has("filter") && wiBody.has("goodsSort"));
		assertFalse(wiBody.has("code") && wiBody.has("msg"), "裸响应无 ApiResult 包装");
		assertEquals(
				"#/components/schemas/ThemeFrontWidgetItemsGoodsRow",
				wiBody.path("data").path("items").path("$ref").asText());
		assertEquals(2, wiBody.path("filter").path("oneOf").size(), "回显对象 或 []");
		assertTrue(schemas.path("ThemeFrontWidgetItemsGoodsRow").path("allOf").get(0).path("$ref").asText()
				.endsWith("GoodsFrontItemsListRow"), "复用 goods 前台列表行契约");
		assertTrue(schemas.path("ThemeFrontWidgetItemsPointsmallRow").path("allOf").get(0).path("$ref").asText()
				.endsWith("PointsmallItemsListNormalRow"));
		assertTrue(schemas.path("ThemeFrontWidgetItemsGoodsRow").path("allOf").get(1).path("properties")
				.has("activity_start_time"), "seckill 追加键在 allOf 扩展分支");
		assertEquals(
				9, schemas.path("ThemeFrontWidgetItemsFilter").path("properties").size());
		assertEquals(
				7,
				schemas.path("ThemeFrontWidgetItemsBadRequestData").path("properties")
						.path("message").path("enum").size());

		JsonNode wiOk = wiOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, wiOk.path("schema").path("oneOf").size());
		assertEquals(4, wiOk.path("examples").size());
		assertTrue(wiOp.path("responses").path("400").isMissingNode(), "DINGO_400 为嵌入形态");
		assertFalse(wiOp.path("responses").path("401").isMissingNode(), "company 缺失为真实 401");
		assertFalse(wiOp.path("responses").path("500").isMissingNode());
		assertTrue(wiOp.path("description").asText().contains("上限截断 50"));
		assertFalse(wiOp.toString().contains("additionalProp"));

		// 同 bundle 的 PC 头尾部（2016）：DINGO_422，非数字 company_id 直接空数组
		JsonNode pcOp = root.path("paths").path("/api/v1/h5app/wxapp/pctemplate/getHeaderOrFooter").path("get");
		assertFalse(pcOp.isMissingNode(), "PC 头尾部 GET operation 应存在");
		assertEquals("h5app.wxapp.pctemplate.getheaderorfooter", pcOp.path("operationId").asText());
		assertEquals("PC头尾部", pcOp.path("summary").asText());
		assertTrue(pcOp.path("tags").toString().contains("H5-PC模板"));
		assertEquals(0, pcOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(pcOp.path("requestBody").isMissingNode());

		Set<String> pcQuery = new LinkedHashSet<>();
		Set<String> pcRequired = new LinkedHashSet<>();
		for (JsonNode p : pcOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			pcQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				pcRequired.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("page_name", "company_id", "country_code"), pcQuery);
		assertEquals(Set.of("page_name"), pcRequired);

		JsonNode pcData = schemas.path("ThemeFrontPcHeaderOrFooterSuccessEnvelope")
				.path("properties").path("data");
		assertEquals(2, pcData.path("oneOf").size(), "配置行 或 空数组");
		JsonNode pcRow = schemas.path("ThemeFrontPcHeaderOrFooterData").path("properties");
		assertEquals(10, pcRow.size(), "8 列 + name_lang/params_lang");
		assertTrue(pcRow.has("name_lang") && pcRow.has("params_lang"));
		assertEquals("string", pcRow.path("params").path("type").asText(), "params 为 JSON 文本");
		JsonNode pcBad = schemas.path("ThemeFrontPcHeaderOrFooterBadRequestData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(pcBad));
		assertEquals(2, pcBad.path("message").path("enum").size());
		assertEquals(422, pcBad.path("status_code").path("example").asInt());

		JsonNode pcOk = pcOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, pcOk.path("schema").path("oneOf").size());
		assertEquals(4, pcOk.path("examples").size());
		assertTrue(pcOp.path("responses").path("400").isMissingNode());
		assertTrue(pcOp.path("responses").path("422").isMissingNode(), "DINGO_422 为嵌入形态");
		assertFalse(pcOp.path("responses").path("500").isMissingNode());
		assertTrue(pcOp.path("description").asText().contains("非数字 → 直接返回 data=[]"));
		assertFalse(pcOp.toString().contains("additionalProp"));

		// 同控制器的 PC 模板内容（2017）：data 恒 3 键，空态 id 为数字 0
		JsonNode ptcOp = root.path("paths").path("/api/v1/h5app/wxapp/pctemplate/getTemplateContent").path("get");
		assertFalse(ptcOp.isMissingNode(), "PC 模板内容 GET operation 应存在");
		assertEquals("h5app.wxapp.pctemplate.gettemplatecontent", ptcOp.path("operationId").asText());
		assertEquals("PC模板内容", ptcOp.path("summary").asText());
		assertEquals(0, ptcOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(ptcOp.path("requestBody").isMissingNode());

		Set<String> ptcQuery = new LinkedHashSet<>();
		for (JsonNode p : ptcOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			ptcQuery.add(p.path("name").asText());
			if ("page_type".equals(p.path("name").asText())) {
				assertEquals("home", p.path("schema").path("default").asText());
				assertEquals(5, p.path("schema").path("enum").size());
			}
		}
		assertEquals(
				Set.of("page_type", "theme_pc_template_id", "page_id", "distributor_id", "company_id", "country_code"),
				ptcQuery);

		assertEquals(
				Set.of("id", "name", "config"),
				fieldNames(schemas.path("ThemeFrontPcTemplateContentData").path("properties")));
		assertEquals(
				2,
				schemas.path("ThemeFrontPcTemplateContentData").path("properties").path("id").path("oneOf").size(),
				"命中字符串 / 空态数字 0");
		assertEquals(
				"string",
				schemas.path("ThemeFrontPcTemplateContentData").path("properties").path("config").path("type").asText());
		assertEquals(
				3,
				schemas.path("ThemeFrontPcTemplateContentBadRequestData").path("properties")
						.path("message").path("enum").size());

		JsonNode ptcOk = ptcOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ptcOk.path("schema").path("oneOf").size());
		assertEquals(4, ptcOk.path("examples").size());
		assertTrue(ptcOp.path("responses").path("422").isMissingNode(), "DINGO_422 为嵌入形态");
		assertFalse(ptcOp.path("responses").path("500").isMissingNode());
		assertTrue(ptcOp.path("description").asText().contains("前台 GET 从不写库"));
		assertTrue(ptcOp.path("description").asText().contains("ECX_SP_WEB_DECORATION_DSL_V1"));
		assertFalse(ptcOp.toString().contains("additionalProp"));

		// 同控制器的 PC 登录页设置（2018）：无入参，data 恒 4 键
		JsonNode lpOp = root.path("paths").path("/api/v1/h5app/wxapp/pctemplate/loginPage/setting").path("get");
		assertFalse(lpOp.isMissingNode(), "PC 登录页设置 GET operation 应存在");
		assertEquals("h5app.wxapp.pctemplate.loginpage.setting", lpOp.path("operationId").asText());
		assertEquals("PC登录页设置", lpOp.path("summary").asText());
		assertEquals(0, lpOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(lpOp.path("requestBody").isMissingNode());
		assertTrue(lpOp.path("parameters").isMissingNode() || lpOp.path("parameters").size() == 0, "无入参");

		assertEquals(
				Set.of("logo", "logo_light", "logo_dark", "background"),
				fieldNames(schemas.path("ThemeFrontPcLoginPageSettingData").path("properties")));
		assertTrue(schemas.path("ThemeFrontPcLoginPageSettingData").path("properties")
				.path("logo").path("description").asText().contains("回落 logo_light"));
		assertEquals(
				Set.of("message", "status_code"),
				fieldNames(schemas.path("ThemeFrontPcLoginPageSettingBadRequestData").path("properties")));

		JsonNode lpOk = lpOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, lpOk.path("schema").path("oneOf").size());
		assertEquals(3, lpOk.path("examples").size());
		assertTrue(lpOp.path("responses").path("422").isMissingNode(), "DINGO_422 为嵌入形态");
		assertFalse(lpOp.path("responses").path("500").isMissingNode());
		assertTrue(lpOp.path("description").asText().contains("不读 query company_id"));
		assertFalse(lpOp.toString().contains("additionalProp"));

		// 同 bundle 的侧边栏设置（2019）：pages 原值不拆数组，page_type 缺失为 key 字面量 422
		JsonNode sbOp = root.path("paths").path("/api/v1/h5app/wxapp/sidebar/info").path("get");
		assertFalse(sbOp.isMissingNode(), "侧边栏设置 GET operation 应存在");
		assertEquals("h5app.wxapp.sidebar.info", sbOp.path("operationId").asText());
		assertEquals("侧边栏设置", sbOp.path("summary").asText());
		assertTrue(sbOp.path("tags").toString().contains("H5-侧边栏"));
		assertEquals(0, sbOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(sbOp.path("requestBody").isMissingNode());

		Set<String> sbQuery = new LinkedHashSet<>();
		Set<String> sbRequired = new LinkedHashSet<>();
		for (JsonNode p : sbOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			sbQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				sbRequired.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("page_type", "regionauth_id"), sbQuery);
		assertEquals(Set.of("page_type"), sbRequired);

		JsonNode sbData = schemas.path("ThemeFrontSideBarInfoSuccessEnvelope").path("properties").path("data");
		assertEquals(2, sbData.path("oneOf").size(), "配置对象 或 空数组");
		JsonNode sbRow = schemas.path("ThemeFrontSideBarInfoData").path("properties");
		assertEquals(9, sbRow.size());
		assertEquals("string", sbRow.path("pages").path("type").asText(), "本端点 pages 不拆数组");
		assertEquals("boolean", sbRow.path("disabled").path("type").asText());
		assertEquals(
				"validation.required",
				schemas.path("ThemeFrontSideBarInfoBizFailData").path("properties")
						.path("message").path("example").asText());

		JsonNode sbOk = sbOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, sbOk.path("schema").path("oneOf").size());
		assertEquals(3, sbOk.path("examples").size());
		assertTrue(sbOp.path("responses").path("400").isMissingNode(), "badRequest=NONE 且不抛 BadRequest");
		assertTrue(sbOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(sbOp.path("responses").path("401").isMissingNode());
		assertFalse(sbOp.path("responses").path("500").isMissingNode());
		assertTrue(sbOp.path("description").asText().contains("先于 company 校验"));
		assertFalse(sbOp.toString().contains("additionalProp"));

		// 同控制器的按 ID 取菜单树（2020）：path id 宽松归 0，结构与 byKey 一致
		JsonNode midOp = root.path("paths").path("/api/v1/h5app/wxapp/web/menus/id/{id}").path("get");
		assertFalse(midOp.isMissingNode(), "按 ID 取菜单树 GET operation 应存在");
		assertEquals("h5app.wxapp.web.menus.byid", midOp.path("operationId").asText());
		assertEquals("根据ID获取Web导航菜单树", midOp.path("summary").asText());
		assertEquals(0, midOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(midOp.path("requestBody").isMissingNode());
		assertEquals(1, midOp.path("parameters").size());
		JsonNode idParam = midOp.path("parameters").get(0);
		assertEquals("id", idParam.path("name").asText());
		assertEquals("path", idParam.path("in").asText());
		assertTrue(idParam.path("required").asBoolean());
		assertEquals("string", idParam.path("schema").path("type").asText());
		assertTrue(idParam.path("description").asText().contains("宽松归 0"));

		JsonNode midOk = midOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, midOk.path("schema").path("oneOf").size());
		assertEquals(3, midOk.path("examples").size());
		assertTrue(midOk.path("schema").path("oneOf").get(0).path("$ref").asText()
				.endsWith("ThemeFrontWebMenuTreeSuccessEnvelope"), "复用 byKey 的成功信封");
		assertTrue(midOp.path("responses").path("400").isMissingNode(), "宽松解析不产生 400");
		assertTrue(midOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(midOp.path("responses").path("401").isMissingNode());
		assertFalse(midOp.path("responses").path("500").isMissingNode());
		assertTrue(midOp.path("description").asText().contains("与 byKey 的唯一差异是定位方式"));
		assertFalse(midOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}