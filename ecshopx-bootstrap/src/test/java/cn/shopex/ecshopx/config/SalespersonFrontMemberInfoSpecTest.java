package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.salesperson.api.front.v1.SalespersonController;
import cn.shopex.ecshopx.salesperson.service.BindUserSalespersonRelationshipService;
import cn.shopex.ecshopx.salesperson.service.MemberH5SalespersonInfoService;
import cn.shopex.ecshopx.salesperson.service.SalespersonBaInfoUpdateService;
import cn.shopex.ecshopx.salesperson.service.SalespersonComplaintsDetailService;
import cn.shopex.ecshopx.salesperson.service.SalespersonComplaintsListService;
import cn.shopex.ecshopx.salesperson.service.SalespersonSigninQrcodeService;
import cn.shopex.ecshopx.salesperson.service.SalespersonSigninValidService;
import cn.shopex.ecshopx.salesperson.service.SendSalespersonComplaintsService;
import cn.shopex.ecshopx.salesperson.service.UserSalespersonRelationshipReadService;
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
 * ECX-11429 会员端导购员信息（GET /api/v1/h5app/wxapp/salesperson）：live /v3/api-docs/front 校验
 * 方法级 @FrontAuth → FrontToken、无入参、**外层只有 data 无 code/msg**、
 * 未绑定仅 is_show、distributor_id 可为布尔 false、嵌入 400 而非 401。
 */
@SpringBootTest(
		classes = SalespersonFrontMemberInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SalespersonFrontMemberInfoSpecTest {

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
		SalespersonController salespersonBaFrontV1() {
			return new SalespersonController(
					Mockito.mock(BindUserSalespersonRelationshipService.class),
					Mockito.mock(SalespersonBaInfoUpdateService.class),
					Mockito.mock(SendSalespersonComplaintsService.class),
					Mockito.mock(SalespersonSigninValidService.class),
					Mockito.mock(SalespersonSigninQrcodeService.class),
					Mockito.mock(MemberH5SalespersonInfoService.class),
					Mockito.mock(SalespersonComplaintsDetailService.class),
					Mockito.mock(SalespersonComplaintsListService.class),
					Mockito.mock(UserSalespersonRelationshipReadService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void salespersonFrontMemberInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/salesperson").path("get");
		assertFalse(op.isMissingNode(), "导购员信息 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.info", op.path("operationId").asText());
		assertEquals("获取导购员信息", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-导购员"));

		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"));
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(), "无入参");
		assertTrue(op.path("requestBody").isMissingNode());

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontMemberInfoSuccessEnvelope").path("properties")),
				"外层只有 data，无 code/msg");
		JsonNode data = schemas.path("SalespersonFrontMemberInfoData").path("properties");
		assertEquals(32, data.size(), "is_show/is_friend/distributor + 详情 25 + 条件 4");
		assertTrue(data.path("is_show").path("description").asText().contains("恒在"));
		assertTrue(data.path("is_friend").path("description").asText().contains("条件键"));
		assertEquals(2, data.path("distributor_id").path("oneOf").size(), "字符串或布尔 false");
		assertTrue(data.path("distributor_id").path("oneOf").toString().contains("boolean"));
		assertEquals(2, data.path("distributor").path("oneOf").size(), "店铺行对象或空数组");
		assertTrue(data.path("distributor").path("oneOf").toString().contains("DistributionAdminListRow"));
		assertEquals("string", data.path("salesperson_id").path("type").asText());
		assertEquals("string", data.path("company_id").path("type").asText());
		assertTrue(data.path("name").path("description").asText().contains("解密"));
		assertEquals(2, data.path("store_type").path("enum").size());
		assertEquals(
				2, schemas.path("SalespersonFrontMemberInfoParamFailData").path("properties").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(op.path("responses").path("422").isMissingNode());
		assertTrue(op.path("description").asText().contains("没有 code/msg"));
		assertTrue(op.path("description").asText().contains("不是 401"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的更新导购敏感信息（1975）：@QywxSalespersonAuth → security=[]
		JsonNode baOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/bainfo").path("post");
		assertFalse(baOp.isMissingNode(), "更新导购敏感信息 POST operation 应存在");
		assertEquals("h5app.wxapp.salesperson.bainfo.update", baOp.path("operationId").asText());
		assertEquals("更新导购敏感信息", baOp.path("summary").asText());
		assertTrue(baOp.path("security").isArray());
		assertEquals(0, baOp.path("security").size(), "x-wxapp-session 非分组默认");

		JsonNode rb = baOp.path("requestBody");
		assertFalse(rb.isMissingNode());
		assertFalse(rb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(rb.path("content")));
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.endsWith("SalespersonFrontBaInfoUpdateBody"));
		assertEquals(
				Set.of("avatar", "qrcode", "mobile"),
				fieldNames(schemas.path("SalespersonFrontBaInfoUpdateBody").path("properties")));

		Set<String> baHeader = new LinkedHashSet<>();
		Set<String> baQuery = new LinkedHashSet<>();
		for (JsonNode p : baOp.path("parameters")) {
			if ("header".equals(p.path("in").asText())) {
				baHeader.add(p.path("name").asText());
			} else {
				assertFalse(p.path("required").asBoolean());
				baQuery.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("x-wxapp-session", "salesperson-type"), baHeader);
		assertEquals(Set.of("avatar", "qrcode", "mobile"), baQuery);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontBaInfoUpdateSuccessEnvelope").path("properties")));
		JsonNode baData = schemas.path("SalespersonFrontBaInfoUpdateData").path("properties");
		assertEquals(23, baData.size());
		assertEquals("integer", baData.path("created_time").path("type").asText(), "本端点为 Unix 秒数值");
		assertTrue(baData.path("shop_id").path("description").asText().contains("null → 空串"));
		assertEquals(
				2, schemas.path("SalespersonFrontBaInfoUpdateBizFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontBaInfoUpdateParamFailData").path("properties").size());
		assertEquals(
				Set.of("message", "code", "status_code"),
				fieldNames(schemas.path("SalespersonFrontQywxAuth401Data").path("properties")));

		JsonNode baOk = baOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, baOk.path("schema").path("oneOf").size());
		assertEquals(4, baOk.path("examples").size());
		assertTrue(baOp.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("SalespersonFrontQywxAuth401Envelope"));
		assertFalse(baOp.path("responses").path("500").isMissingNode());
		assertTrue(baOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(baOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(baOp.path("description").asText().contains("qrcode 不是可写列"));
		assertTrue(baOp.path("description").asText().contains("无 code/msg"));
		assertFalse(baOp.toString().contains("additionalProp"));

		// 同控制器的提交投诉（1980）：方法级 DINGO_422
		JsonNode cpOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/complaints").path("post");
		assertFalse(cpOp.isMissingNode(), "提交投诉 POST operation 应存在");
		assertEquals("h5app.wxapp.salesperson.complaints.create", cpOp.path("operationId").asText());
		assertEquals("提交投诉导购员", cpOp.path("summary").asText());
		assertTrue(cpOp.path("security").get(0).has("FrontToken"));

		JsonNode cpRb = cpOp.path("requestBody");
		assertFalse(cpRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(cpRb.path("content")));
		assertEquals(
				Set.of("complaints_content", "complaints_images"),
				fieldNames(schemas.path("SalespersonFrontComplaintsCreateBody").path("properties")));
		Set<String> cpBodyRequired = new LinkedHashSet<>();
		for (JsonNode r : schemas.path("SalespersonFrontComplaintsCreateBody").path("required")) {
			cpBodyRequired.add(r.asText());
		}
		assertEquals(Set.of("complaints_content"), cpBodyRequired);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontComplaintsCreateSuccessEnvelope").path("properties")));
		JsonNode cpData = schemas.path("SalespersonFrontComplaintsCreateData").path("properties");
		assertEquals(21, cpData.size());
		assertEquals("integer", cpData.path("reply_status").path("type").asText(), "数值 0/1 非布尔");
		assertEquals(2, cpData.path("reply_status").path("enum").size());
		assertEquals(
				2, schemas.path("SalespersonFrontComplaintsCreateBizFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontComplaintsCreateParamFailData").path("properties").size());

		JsonNode cpOk = cpOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, cpOk.path("schema").path("oneOf").size());
		assertEquals(5, cpOk.path("examples").size());
		assertFalse(cpOp.path("responses").path("401").isMissingNode());
		assertFalse(cpOp.path("responses").path("403").isMissingNode());
		assertFalse(cpOp.path("responses").path("500").isMissingNode());
		assertTrue(cpOp.path("responses").path("400").isMissingNode(), "方法级 DINGO_422，无 400");
		assertTrue(cpOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(cpOp.path("description").asText().contains("先判长度"));
		assertTrue(cpOp.path("description").asText().contains("带感叹号"));
		assertFalse(cpOp.toString().contains("additionalProp"));

		// 同控制器的投诉详情（1981）：未命中 data 为 []
		JsonNode cdOp =
				root.path("paths").path("/api/v1/h5app/wxapp/salesperson/complaintsDetail/{id}").path("get");
		assertFalse(cdOp.isMissingNode(), "投诉详情 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.complaints.detail", cdOp.path("operationId").asText());
		assertEquals("投诉详情", cdOp.path("summary").asText());
		assertTrue(cdOp.path("security").get(0).has("FrontToken"));
		assertTrue(cdOp.path("requestBody").isMissingNode());
		assertEquals(1, cdOp.path("parameters").size());
		assertEquals("path", cdOp.path("parameters").get(0).path("in").asText());
		assertEquals("id", cdOp.path("parameters").get(0).path("name").asText());
		assertTrue(cdOp.path("parameters").get(0).path("required").asBoolean());

		JsonNode cdEnvelope = schemas.path("SalespersonFrontComplaintsDetailSuccessEnvelope").path("properties");
		assertEquals(Set.of("data"), fieldNames(cdEnvelope));
		assertEquals(2, cdEnvelope.path("data").path("oneOf").size(), "21 键对象或空数组");
		assertTrue(cdEnvelope.path("data").path("oneOf").toString()
				.contains("SalespersonFrontComplaintsCreateData"), "复用投诉记录 schema");
		assertTrue(cdEnvelope.path("data").path("description").asText().contains("空数组"));
		assertEquals(
				2, schemas.path("SalespersonFrontComplaintsDetailParamFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontComplaintsDetailBizFailData").path("properties").size());

		JsonNode cdOk = cdOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, cdOk.path("schema").path("oneOf").size());
		assertEquals(4, cdOk.path("examples").size());
		assertFalse(cdOp.path("responses").path("401").isMissingNode());
		assertFalse(cdOp.path("responses").path("403").isMissingNode());
		assertFalse(cdOp.path("responses").path("500").isMissingNode());
		assertTrue(cdOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(cdOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(cdOp.path("description").asText().contains("查无 → data=[]"));
		assertFalse(cdOp.toString().contains("additionalProp"));

		// 同控制器的已投诉列表（1982）
		JsonNode clOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/complaintsList").path("get");
		assertFalse(clOp.isMissingNode(), "已投诉列表 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.complaints.list", clOp.path("operationId").asText());
		assertEquals("已投诉导购员列表", clOp.path("summary").asText());
		assertTrue(clOp.path("security").get(0).has("FrontToken"));
		assertTrue(clOp.path("requestBody").isMissingNode());

		Set<String> clQuery = new LinkedHashSet<>();
		String clPageSizeDefault = null;
		for (JsonNode p : clOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			clQuery.add(p.path("name").asText());
			if ("pageSize".equals(p.path("name").asText())) {
				clPageSizeDefault = p.path("schema").path("default").asText();
			}
		}
		assertEquals(Set.of("page", "pageSize"), clQuery);
		assertEquals("20", clPageSizeDefault);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontComplaintsListSuccessEnvelope").path("properties")));
		JsonNode clData = schemas.path("SalespersonFrontComplaintsListData").path("properties");
		assertEquals(Set.of("total_count", "list"), fieldNames(clData));
		assertEquals("integer", clData.path("total_count").path("type").asText());
		assertTrue(clData.path("list").path("items").path("$ref").asText()
				.endsWith("SalespersonFrontComplaintsCreateData"), "复用投诉记录 schema");
		assertEquals(
				2, schemas.path("SalespersonFrontComplaintsListParamFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontComplaintsListBizFailData").path("properties").size());

		JsonNode clOk = clOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, clOk.path("schema").path("oneOf").size());
		assertEquals(4, clOk.path("examples").size());
		assertFalse(clOp.path("responses").path("401").isMissingNode());
		assertFalse(clOp.path("responses").path("403").isMissingNode());
		assertFalse(clOp.path("responses").path("500").isMissingNode());
		assertTrue(clOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(clOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(clOp.path("description").asText().contains("无上限校验"));
		assertFalse(clOp.toString().contains("additionalProp"));

		// 同控制器的免登导购信息（1985）：@FrontNoAuth → security=[]
		JsonNode nlOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/nologin").path("get");
		assertFalse(nlOp.isMissingNode(), "免登导购信息 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.nologin", nlOp.path("operationId").asText());
		assertEquals("导购员信息免登", nlOp.path("summary").asText());
		assertTrue(nlOp.path("security").isArray());
		assertEquals(0, nlOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(nlOp.path("requestBody").isMissingNode());

		Set<String> nlQuery = new LinkedHashSet<>();
		Set<String> nlRequired = new LinkedHashSet<>();
		for (JsonNode p : nlOp.path("parameters")) {
			if ("query".equals(p.path("in").asText())) {
				nlQuery.add(p.path("name").asText());
				if (p.path("required").asBoolean()) {
					nlRequired.add(p.path("name").asText());
				}
			}
		}
		assertEquals(Set.of("salesperson_id", "appid", "company_id"), nlQuery);
		assertEquals(Set.of("salesperson_id"), nlRequired);

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontNologinInfoSuccessEnvelope").path("properties")));
		JsonNode nlData = schemas.path("SalespersonFrontNologinInfoData").path("properties");
		assertEquals(30, nlData.size());
		assertFalse(nlData.has("is_show"), "免登版不输出 is_show");
		assertFalse(nlData.has("is_friend"), "免登版不输出 is_friend");
		assertTrue(nlData.has("distributor"));
		assertEquals(2, nlData.path("distributor_id").path("oneOf").size());
		assertEquals(
				2, schemas.path("SalespersonFrontNologinInfoParamFailData").path("properties").size());

		JsonNode nlOk = nlOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, nlOk.path("schema").path("oneOf").size());
		assertEquals(3, nlOk.path("examples").size());
		assertFalse(nlOp.path("responses").path("401").isMissingNode());
		assertFalse(nlOp.path("responses").path("500").isMissingNode());
		assertTrue(nlOp.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(nlOp.path("responses").path("400").isMissingNode(), "本端点无 400");
		assertTrue(nlOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(nlOp.path("description").asText().contains("不输出 is_show 与 is_friend"));
		assertFalse(nlOp.toString().contains("additionalProp"));

		// 同控制器的门店签到码（1989）
		JsonNode qOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/signinQrcode").path("get");
		assertFalse(qOp.isMissingNode(), "门店签到码 GET operation 应存在");
		assertEquals("h5app.wxapp.salesperson.signinqrcode", qOp.path("operationId").asText());
		assertEquals("门店签到码", qOp.path("summary").asText());
		assertTrue(qOp.path("security").isArray());
		assertEquals(0, qOp.path("security").size());
		assertTrue(qOp.path("requestBody").isMissingNode());

		Set<String> qRequired = new LinkedHashSet<>();
		String typeEnumSize = null;
		for (JsonNode p : qOp.path("parameters")) {
			if ("query".equals(p.path("in").asText()) && p.path("required").asBoolean()) {
				qRequired.add(p.path("name").asText());
			}
			if ("type".equals(p.path("name").asText())) {
				typeEnumSize = String.valueOf(p.path("schema").path("enum").size());
			}
		}
		assertEquals(Set.of("type", "distributor_id"), qRequired);
		assertEquals("2", typeEnumSize, "type 仅 signin/signout");

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontSigninQrcodeSuccessEnvelope").path("properties")));
		assertEquals(
				Set.of("base64Image", "access_token"),
				fieldNames(schemas.path("SalespersonFrontSigninQrcodeData").path("properties")));
		assertEquals(
				Set.of("message", "errors", "status_code"),
				fieldNames(schemas.path("SalespersonFrontSigninQrcodeFieldFailData").path("properties")));
		assertEquals(
				2, schemas.path("SalespersonFrontSigninQrcodeBizFailData").path("properties").size());

		JsonNode qOk = qOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, qOk.path("schema").path("oneOf").size());
		assertEquals(4, qOk.path("examples").size());
		assertFalse(qOp.path("responses").path("401").isMissingNode());
		assertFalse(qOp.path("responses").path("500").isMissingNode());
		assertTrue(qOp.path("responses").path("400").isMissingNode(), "全部失败为 422");
		assertTrue(qOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(qOp.path("description").asText().contains("副作用（GET 但有写 Redis）"));
		assertTrue(qOp.path("description").asText().contains("实际字节为 PNG"));
		assertFalse(qOp.toString().contains("additionalProp"));

		// 同控制器的签到校验（1990）
		JsonNode vOp = root.path("paths").path("/api/v1/h5app/wxapp/salesperson/signinValid").path("post");
		assertFalse(vOp.isMissingNode(), "签到校验 POST operation 应存在");
		assertEquals("h5app.wxapp.salesperson.signinvalid", vOp.path("operationId").asText());
		assertEquals("签到校验", vOp.path("summary").asText());
		assertTrue(vOp.path("security").isArray());
		assertEquals(0, vOp.path("security").size());

		JsonNode vRb = vOp.path("requestBody");
		assertFalse(vRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(vRb.path("content")));
		assertEquals(
				Set.of("token"),
				fieldNames(schemas.path("SalespersonFrontSigninValidBody").path("properties")));

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontSigninValidSuccessEnvelope").path("properties")));
		JsonNode vData = schemas.path("SalespersonFrontSigninValidData").path("properties");
		assertEquals(Set.of("status", "msg", "salesperson", "distributor"), fieldNames(vData));
		assertEquals(8, vData.path("status").path("enum").size());
		assertEquals(8, vData.path("msg").path("enum").size());
		assertEquals(2, vData.path("salesperson").path("oneOf").size());
		assertEquals(2, vData.path("distributor").path("oneOf").size());
		assertEquals(27, schemas.path("SalespersonFrontSigninValidSalesperson").path("properties").size());
		assertEquals(
				Set.of("message", "errors", "status_code"),
				fieldNames(schemas.path("SalespersonFrontSigninValidParamFailData").path("properties")));

		JsonNode vOk = vOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, vOk.path("schema").path("oneOf").size());
		assertEquals(5, vOk.path("examples").size());
		assertFalse(vOp.path("responses").path("401").isMissingNode());
		assertFalse(vOp.path("responses").path("500").isMissingNode());
		assertTrue(vOp.path("responses").path("400").isMissingNode(), "参数失败为 422");
		assertTrue(vOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(vOp.path("description").asText().contains("status=2 时另加"));
		assertFalse(vOp.toString().contains("additionalProp"));

		// 同控制器的用户与导购员关系（1993）
		JsonNode rOp = root.path("paths").path("/api/v1/h5app/wxapp/usersalespersonrel").path("get");
		assertFalse(rOp.isMissingNode(), "用户导购关系 GET operation 应存在");
		assertEquals("h5app.wxapp.usersalespersonrel.get", rOp.path("operationId").asText());
		assertEquals("用户与导购员关系", rOp.path("summary").asText());
		assertTrue(rOp.path("security").get(0).has("FrontToken"));
		assertTrue(rOp.path("requestBody").isMissingNode());
		assertEquals(1, rOp.path("parameters").size());
		assertEquals("salesperson_id", rOp.path("parameters").get(0).path("name").asText());
		assertFalse(rOp.path("parameters").get(0).path("required").asBoolean());
		assertEquals("0", rOp.path("parameters").get(0).path("schema").path("default").asText());

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontUserRelSuccessEnvelope").path("properties")));
		JsonNode rData = schemas.path("SalespersonFrontUserRelData").path("properties");
		assertEquals(33, rData.size());
		assertEquals("integer", rData.path("is_friend").path("type").asText(), "数值 0/1");
		assertEquals("integer", rData.path("is_bind").path("type").asText());
		assertEquals("boolean", rData.path("bound").path("type").asText());
		assertTrue(rData.path("bound_salesperson").path("description").asText().contains("条件键"));
		assertEquals(2, rData.path("distributor_id").path("oneOf").size());
		assertEquals(
				2, schemas.path("SalespersonFrontUserRelParamFailData").path("properties").size());

		JsonNode rOk = rOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, rOk.path("schema").path("oneOf").size());
		assertEquals(3, rOk.path("examples").size());
		assertFalse(rOp.path("responses").path("401").isMissingNode());
		assertFalse(rOp.path("responses").path("403").isMissingNode());
		assertFalse(rOp.path("responses").path("500").isMissingNode());
		assertTrue(rOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(rOp.path("responses").path("422").isMissingNode());
		assertTrue(rOp.path("description").asText().contains("不过滤 salesperson_type / is_valid"));
		assertFalse(rOp.toString().contains("additionalProp"));

		// 同路径的绑定入口（1994）
		JsonNode bOp = root.path("paths").path("/api/v1/h5app/wxapp/usersalespersonrel").path("post");
		assertFalse(bOp.isMissingNode(), "绑定关系 POST operation 应存在");
		assertEquals("h5app.wxapp.usersalespersonrel.post", bOp.path("operationId").asText());
		assertEquals("绑定用户导购关系", bOp.path("summary").asText());
		assertTrue(bOp.path("security").get(0).has("FrontToken"));

		JsonNode bRb = bOp.path("requestBody");
		assertFalse(bRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(bRb.path("content")));
		assertEquals(
				Set.of("salesperson_id"),
				fieldNames(schemas.path("SalespersonFrontUserRelBindBody").path("properties")));

		assertEquals(
				Set.of("data"),
				fieldNames(schemas.path("SalespersonFrontUserRelBindSuccessEnvelope").path("properties")));
		assertEquals(
				Set.of("success"),
				fieldNames(schemas.path("SalespersonFrontUserRelBindData").path("properties")));
		assertEquals("boolean", schemas.path("SalespersonFrontUserRelBindData").path("properties")
				.path("success").path("type").asText());
		assertEquals(
				2, schemas.path("SalespersonFrontUserRelBindParamFailData").path("properties").size());
		assertEquals(
				2, schemas.path("SalespersonFrontUserRelBindBizFailData").path("properties").size());

		JsonNode bOk = bOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, bOk.path("schema").path("oneOf").size());
		assertEquals(4, bOk.path("examples").size());
		assertFalse(bOp.path("responses").path("401").isMissingNode());
		assertFalse(bOp.path("responses").path("403").isMissingNode());
		assertFalse(bOp.path("responses").path("500").isMissingNode());
		assertTrue(bOp.path("responses").path("400").isMissingNode(), "400 为嵌入形态");
		assertTrue(bOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(bOp.path("description").asText().contains("短路不写库"));
		assertTrue(bOp.path("description").asText().contains("入参 unionid 无效"));
		assertFalse(bOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}