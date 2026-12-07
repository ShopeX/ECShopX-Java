package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.selfservice.api.front.v1.RegistrationActivityController;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontCancelRecordService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontGetRegistrationActivityListService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontGetRegistrationActivityService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontGetRegistrationRecordInfoService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontGetRegistrationRecordListService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontRegistrationSubmitService;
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
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 取消报名记录（POST /api/v1/h5app/wxapp/cancelRecord）：live /v3/api-docs/front 校验
 * 类级 @FrontAuth → FrontToken、**query record_id 优先于 body**、标准 ApiResult data 24 键、
 * 真实 401 为 Dingo 固定英文文案、无真实 400（badRequest=NONE）。
 */
@SpringBootTest(
		classes = SelfserviceFrontCancelRecordSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SelfserviceFrontCancelRecordSpecTest {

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
		RegistrationActivityController selfserviceFrontV1RegistrationActivity() {
			return new RegistrationActivityController(
					Mockito.mock(RegistrationActivityFrontRegistrationSubmitService.class),
					Mockito.mock(RegistrationActivityFrontCancelRecordService.class),
					Mockito.mock(RegistrationActivityFrontGetRegistrationActivityService.class),
					Mockito.mock(MessageSource.class),
					new LangueProperties(),
					Mockito.mock(CompanyLanguageResolver.class),
					Mockito.mock(MemberAccountService.class),
					Mockito.mock(RegistrationActivityFrontGetRegistrationActivityListService.class),
					Mockito.mock(RegistrationActivityFrontGetRegistrationRecordInfoService.class),
					Mockito.mock(RegistrationActivityFrontGetRegistrationRecordListService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void selfserviceFrontCancelRecordOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/cancelRecord").path("post");
		assertFalse(op.isMissingNode(), "取消记录 POST operation 应存在");
		assertEquals("h5app.wxapp.cancelrecord", op.path("operationId").asText());
		assertEquals("取消记录", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-报名活动"));

		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"));

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertFalse(rb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(rb.path("content")));
		assertTrue(rb.path("content").path("application/json").path("schema").path("$ref").asText()
				.endsWith("SelfserviceFrontCancelRecordBody"));

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("record_id", "country_code"),
				fieldNames(schemas.path("SelfserviceFrontCancelRecordBody").path("properties")));
		assertTrue(schemas.path("SelfserviceFrontCancelRecordBody").path("properties")
				.path("record_id").path("description").asText().contains("query/form 同名参数优先"));

		Set<String> query = new LinkedHashSet<>();
		Set<String> required = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			query.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				required.add(p.path("name").asText());
			}
		}
		assertEquals(Set.of("record_id", "country_code"), query);
		assertEquals(Set.of("record_id"), required);

		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("SelfserviceFrontCancelRecordSuccessEnvelope").path("properties")));
		JsonNode data = schemas.path("SelfserviceFrontCancelRecordData").path("properties");
		assertEquals(24, data.size());
		assertTrue(data.has("record_id") && data.has("form_mobile") && data.has("is_white_list"));
		assertTrue(data.path("status").path("description").asText().contains("恒 canceled"));
		assertEquals(
				2, schemas.path("SelfserviceFrontCancelRecordBizFailData").path("properties").size());
		assertEquals(
				Set.of("message", "code", "status_code"),
				fieldNames(schemas.path("SelfserviceFrontCancelRecordUnauthorizedData").path("properties")));

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "badRequest=NONE 且本方法不抛 BadRequest");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(op.path("description").asText().contains("body 不覆盖 query"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的参加活动（1996）
		JsonNode jOp = root.path("paths").path("/api/v1/h5app/wxapp/joinActivity").path("post");
		assertFalse(jOp.isMissingNode(), "参加活动 POST operation 应存在");
		assertEquals("h5app.wxapp.joinactivity", jOp.path("operationId").asText());
		assertEquals("参加活动", jOp.path("summary").asText());
		assertTrue(jOp.path("security").get(0).has("FrontToken"));

		JsonNode jRb = jOp.path("requestBody");
		assertFalse(jRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(jRb.path("content")));
		assertEquals(
				Set.of("activity_id", "record_id", "distributor_id", "country_code"),
				fieldNames(schemas.path("SelfserviceFrontJoinActivityBody").path("properties")));

		Set<String> jQuery = new LinkedHashSet<>();
		for (JsonNode p : jOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			jQuery.add(p.path("name").asText());
			if ("activity_id".equals(p.path("name").asText())) {
				assertEquals("integer", p.path("schema").path("type").asText(), "long 绑定");
			}
		}
		assertEquals(Set.of("activity_id", "record_id", "distributor_id", "country_code"), jQuery);

		assertEquals(
				Set.of("record_data", "activity_info"),
				fieldNames(schemas.path("SelfserviceFrontJoinActivityData").path("properties")));
		assertTrue(schemas.path("SelfserviceFrontJoinActivityData").path("properties")
				.path("record_data").path("$ref").asText().endsWith("SelfserviceFrontCancelRecordData"),
				"复用报名记录 schema");
		assertEquals(31, schemas.path("SelfserviceFrontJoinActivityInfo").path("properties").size());
		assertEquals(
				2, schemas.path("SelfserviceFrontJoinActivityBizFailData").path("properties").size());
		assertEquals(
				Set.of("code", "msg"),
				fieldNames(schemas.path("SelfserviceFrontParamTypeMismatch400Envelope").path("properties")));

		JsonNode jOk = jOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, jOk.path("schema").path("oneOf").size());
		assertEquals(5, jOk.path("examples").size());
		assertFalse(jOp.path("responses").path("400").isMissingNode(), "long 绑定有真实 400");
		assertFalse(jOp.path("responses").path("401").isMissingNode());
		assertFalse(jOp.path("responses").path("403").isMissingNode());
		assertFalse(jOp.path("responses").path("500").isMissingNode());
		assertTrue(jOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(jOp.path("description").asText().contains("query 非 0 优先"));
		assertTrue(jOp.path("description").asText().contains("活动报名不允许修改"));
		assertFalse(jOp.toString().contains("additionalProp"));

		// 同控制器的报名活动详情（1997）
		JsonNode dOp = root.path("paths").path("/api/v1/h5app/wxapp/registrationActivity").path("get");
		assertFalse(dOp.isMissingNode(), "报名活动详情 GET operation 应存在");
		assertEquals("h5app.wxapp.registrationactivity.detail", dOp.path("operationId").asText());
		assertEquals("报名活动详情", dOp.path("summary").asText());
		assertTrue(dOp.path("security").get(0).has("FrontToken"));
		assertTrue(dOp.path("requestBody").isMissingNode());

		Set<String> dQuery = new LinkedHashSet<>();
		for (JsonNode p : dOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			dQuery.add(p.path("name").asText());
			if ("activity_id".equals(p.path("name").asText())) {
				assertEquals("integer", p.path("schema").path("type").asText());
				assertEquals("0", p.path("schema").path("default").asText());
			}
		}
		assertEquals(Set.of("activity_id", "country_code"), dQuery);

		assertEquals(
				Set.of("total_join_num", "activity_info"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationActivityDetailData").path("properties")));
		JsonNode info = schemas.path("SelfserviceFrontRegistrationActivityInfo").path("properties");
		assertEquals(37, info.size(), "31 基础 + 4 状态/日期 + record_info + formdata");
		assertTrue(info.path("record_info").path("description").asText().contains("条件键"));
		assertTrue(info.path("formdata").path("description").asText().contains("条件键"));
		assertEquals(2, info.path("formdata").path("oneOf").size());
		assertEquals(3, info.path("status").path("enum").size());
		assertEquals(6, schemas.path("SelfserviceFrontRegistrationRecordBrief").path("properties").size());
		assertEquals(14, schemas.path("SelfserviceFrontRegistrationFormRow").path("properties").size());
		assertEquals(2, schemas.path("SelfserviceFrontRegistrationActivityDetailBizFailData")
				.path("properties").size());

		JsonNode dOk = dOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, dOk.path("schema").path("oneOf").size());
		assertEquals(3, dOk.path("examples").size());
		assertFalse(dOp.path("responses").path("400").isMissingNode(), "long 绑定有真实 400");
		assertFalse(dOp.path("responses").path("401").isMissingNode());
		assertFalse(dOp.path("responses").path("403").isMissingNode());
		assertFalse(dOp.path("responses").path("500").isMissingNode());
		assertTrue(dOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(dOp.path("description").asText().contains("仅在 join_limit 非 0 时真实统计"));
		assertFalse(dOp.toString().contains("additionalProp"));

		// 同控制器的报名活动列表（1998）：@FrontNoAuth → security=[]
		JsonNode lOp = root.path("paths").path("/api/v1/h5app/wxapp/registrationActivityList").path("get");
		assertFalse(lOp.isMissingNode(), "报名活动列表 GET operation 应存在");
		assertEquals("h5app.wxapp.registrationactivity.list", lOp.path("operationId").asText());
		assertEquals("报名活动列表", lOp.path("summary").asText());
		assertTrue(lOp.path("security").isArray());
		assertEquals(0, lOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(lOp.path("requestBody").isMissingNode());

		Set<String> lQuery = new LinkedHashSet<>();
		String lPageSizeDefault = null;
		for (JsonNode p : lOp.path("parameters")) {
			if ("query".equals(p.path("in").asText())) {
				assertFalse(p.path("required").asBoolean());
				lQuery.add(p.path("name").asText());
				if ("pageSize".equals(p.path("name").asText())) {
					lPageSizeDefault = p.path("schema").path("default").asText();
				}
			}
		}
		assertEquals(
				Set.of("page", "pageSize", "status", "activity_name", "country_code", "appid", "company_id"),
				lQuery);
		assertEquals("1", lPageSizeDefault, "pageSize 缺省 1");

		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationActivityListData").path("properties")));
		JsonNode lRow = schemas.path("SelfserviceFrontRegistrationActivityListRow").path("properties");
		assertEquals(38, lRow.size(), "36 固定键 + total_join_num + record_info");
		assertTrue(lRow.has("area_name"));
		assertFalse(lRow.has("formdata"), "列表不输出 formdata");
		assertTrue(lRow.path("total_join_num").path("description").asText().contains("条件键"));
		assertTrue(lRow.path("record_info").path("items").path("$ref").asText()
				.endsWith("SelfserviceFrontRegistrationRecordBrief"), "复用记录摘要");

		JsonNode lOk = lOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(lOk.path("schema").path("$ref").asText()
				.endsWith("SelfserviceFrontRegistrationActivityListSuccessEnvelope"), "无失败信封");
		assertTrue(lOk.path("schema").path("oneOf").isMissingNode());
		assertEquals(2, lOk.path("examples").size());
		assertFalse(lOp.path("responses").path("401").isMissingNode());
		assertFalse(lOp.path("responses").path("500").isMissingNode());
		assertTrue(lOp.path("responses").path("400").isMissingNode());
		assertTrue(lOp.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(lOp.path("responses").path("422").isMissingNode());
		assertTrue(lOp.path("description").asText().contains("只覆盖 activity_name 多语言"));
		assertFalse(lOp.toString().contains("additionalProp"));

		// 同控制器的报名记录详情（1999）：record_id 宽松解析 → 无真实 400
		JsonNode rOp = root.path("paths").path("/api/v1/h5app/wxapp/registrationRecordInfo").path("get");
		assertFalse(rOp.isMissingNode(), "报名记录详情 GET operation 应存在");
		assertEquals("h5app.wxapp.registrationrecordinfo", rOp.path("operationId").asText());
		assertEquals("报名记录详情", rOp.path("summary").asText());
		assertTrue(rOp.path("security").get(0).has("FrontToken"));
		assertTrue(rOp.path("requestBody").isMissingNode());

		Set<String> rQuery = new LinkedHashSet<>();
		for (JsonNode p : rOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			rQuery.add(p.path("name").asText());
			if ("record_id".equals(p.path("name").asText())) {
				assertEquals("string", p.path("schema").path("type").asText(), "String 绑定 + 前导数字解析");
			}
		}
		assertEquals(Set.of("record_id", "country_code"), rQuery);

		JsonNode rData = schemas.path("SelfserviceFrontRegistrationRecordInfoData").path("properties");
		assertEquals(35, rData.size(), "24 记录键 + 8 活动摘要 + activity_info + status_name + action");
		assertEquals("string", rData.path("record_no").path("type").asText(), "record_no 覆盖为字符串");
		assertEquals("array", rData.path("content").path("type").asText(), "content 覆盖为 JSON 数组");
		assertEquals(
				"#/components/schemas/SelfserviceFrontRegistrationContentCard",
				rData.path("content").path("items").path("$ref").asText());
		assertEquals(
				Set.of("title", "formdata"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationContentCard").path("properties")));
		assertEquals(
				"#/components/schemas/SelfserviceFrontRegistrationContentLine",
				schemas.path("SelfserviceFrontRegistrationContentCard").path("properties")
						.path("formdata").path("items").path("$ref").asText());
		assertEquals(
				Set.of("id", "field_title", "field_name", "is_required", "answer"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationContentLine").path("properties")));
		assertEquals(
				9, schemas.path("SelfserviceFrontRegistrationRecordActivityInfo").path("properties").size());
		assertEquals(
				Set.of("cancel", "edit", "apply"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationRecordAction").path("properties")));
		assertEquals(
				2, schemas.path("SelfserviceFrontRegistrationRecordInfoBizFailData").path("properties").size());
		assertTrue(schemas.path("SelfserviceFrontRegistrationRecordInfoBizFailData").path("properties")
				.path("message").path("example").asText().equals("信息有误"));

		JsonNode rOk = rOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, rOk.path("schema").path("oneOf").size());
		assertEquals(3, rOk.path("examples").size());
		assertTrue(rOp.path("responses").path("400").isMissingNode(), "宽松解析不产生真实 400");
		assertFalse(rOp.path("responses").path("401").isMissingNode());
		assertFalse(rOp.path("responses").path("403").isMissingNode());
		assertFalse(rOp.path("responses").path("500").isMissingNode());
		assertTrue(rOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(rOp.path("description").asText().contains("不带 company_id 过滤"));
		assertTrue(rOp.path("description").asText().contains("activity_info 为空对象 {}"));
		assertFalse(rOp.toString().contains("additionalProp"));

		// 同控制器的报名记录列表（2000）：page/pageSize 非法 → 真实 400 标准 ApiResult
		JsonNode rlOp = root.path("paths").path("/api/v1/h5app/wxapp/registrationRecordList").path("get");
		assertFalse(rlOp.isMissingNode(), "报名记录列表 GET operation 应存在");
		assertEquals("h5app.wxapp.registrationrecordlist", rlOp.path("operationId").asText());
		assertEquals("报名记录列表", rlOp.path("summary").asText());
		assertTrue(rlOp.path("security").get(0).has("FrontToken"));
		assertTrue(rlOp.path("requestBody").isMissingNode());

		Set<String> rlQuery = new LinkedHashSet<>();
		for (JsonNode p : rlOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			assertEquals("string", p.path("schema").path("type").asText(), "全部 String 绑定");
			rlQuery.add(p.path("name").asText());
			switch (p.path("name").asText()) {
				case "page" -> assertEquals("1", p.path("schema").path("default").asText());
				case "pageSize" -> assertEquals("30", p.path("schema").path("default").asText());
				case "status" -> assertEquals(5, p.path("schema").path("enum").size());
				default -> { }
			}
		}
		assertEquals(Set.of("status", "page", "pageSize", "activity_id", "country_code"), rlQuery);

		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationRecordListData").path("properties")));
		JsonNode rlRow = schemas.path("SelfserviceFrontRegistrationRecordListRow").path("properties");
		assertEquals(37, rlRow.size(), "24 记录键 + 8 活动摘要 + activity_info + create_date + created_date + status_name + action");
		assertEquals("string", rlRow.path("record_no").path("type").asText());
		assertEquals("array", rlRow.path("content").path("type").asText());
		assertEquals("boolean", rlRow.path("is_sms_notice").path("type").asText(), "列表恒布尔");
		assertEquals("boolean", rlRow.path("is_wxapp_notice").path("type").asText());
		assertEquals(
				"#/components/schemas/SelfserviceFrontRegistrationRecordAction",
				rlRow.path("action").path("$ref").asText(),
				"复用详情端点 action schema");

		JsonNode rlInfo = schemas.path("SelfserviceFrontRegistrationRecordListActivityInfo").path("properties");
		assertEquals(
				Set.of("address", "place", "is_allow_duplicate", "intro", "pics", "start_time",
						"status_name", "area", "area_name"),
				fieldNames(rlInfo));
		assertFalse(rlInfo.has("is_offline_verify"), "列表 activity_info 无 is_offline_verify");
		assertEquals("string", rlInfo.path("start_time").path("type").asText(), "中文星期文本");
		assertTrue(rlInfo.path("start_time").path("example").asText().contains("四"));
		assertEquals(
				2, schemas.path("SelfserviceFrontRegistrationRecordListBizFailData").path("properties").size());
		assertEquals(
				Set.of("code", "msg"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationRecordListBadRequest400Envelope")
						.path("properties")));
		assertEquals(
				2,
				schemas.path("SelfserviceFrontRegistrationRecordListBadRequest400Envelope").path("properties")
						.path("msg").path("enum").size());

		JsonNode rlOk = rlOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, rlOk.path("schema").path("oneOf").size());
		assertEquals(3, rlOk.path("examples").size());
		assertFalse(rlOp.path("responses").path("400").isMissingNode(), "page/pageSize 非法有真实 400");
		assertEquals(
				2,
				rlOp.path("responses").path("400").path("content").path("application/json").path("examples").size());
		assertFalse(rlOp.path("responses").path("401").isMissingNode());
		assertFalse(rlOp.path("responses").path("403").isMissingNode());
		assertFalse(rlOp.path("responses").path("500").isMissingNode());
		assertTrue(rlOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(rlOp.path("description").asText().contains(">200 截断为 200"));
		assertTrue(rlOp.path("description").asText().contains("不做活动详情多语言覆盖"));
		assertFalse(rlOp.toString().contains("additionalProp"));

		// 同控制器的报名提交（2001）：@FlexibleBody → 操作级 requestBody；表单内容双通道
		JsonNode sOp = root.path("paths").path("/api/v1/h5app/wxapp/registrationSubmit").path("post");
		assertFalse(sOp.isMissingNode(), "报名提交 POST operation 应存在");
		assertEquals("h5app.wxapp.registrationsubmit", sOp.path("operationId").asText());
		assertEquals("报名提交", sOp.path("summary").asText());
		assertTrue(sOp.path("security").get(0).has("FrontToken"));

		JsonNode sRb = sOp.path("requestBody");
		assertFalse(sRb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertFalse(sRb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(sRb.path("content")));
		assertEquals(
				Set.of("activity_id", "record_id", "distributor_id", "formdata", "country_code"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationSubmitBody").path("properties")));
		assertEquals(
				Set.of("content"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationSubmitFormdata").path("properties")));
		JsonNode contentSchema = schemas.path("SelfserviceFrontRegistrationSubmitFormdata")
				.path("properties").path("content");
		assertEquals(2, contentSchema.path("oneOf").size(), "卡片数组 或 JSON 字符串");
		assertEquals("array", contentSchema.path("oneOf").get(0).path("type").asText());
		assertEquals(
				"#/components/schemas/SelfserviceFrontRegistrationContentCard",
				contentSchema.path("oneOf").get(0).path("items").path("$ref").asText());
		assertEquals("string", contentSchema.path("oneOf").get(1).path("type").asText());

		Set<String> sQuery = new LinkedHashSet<>();
		for (JsonNode p : sOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			sQuery.add(p.path("name").asText());
			switch (p.path("name").asText()) {
				case "activity_id", "record_id", "distributor_id" ->
						assertEquals("integer", p.path("schema").path("type").asText(), "long 绑定");
				case "formdata[content]" ->
						assertTrue(p.path("description").asText().contains("优先于 body.formdata.content"));
				default -> { }
			}
		}
		assertEquals(
				Set.of("activity_id", "record_id", "distributor_id", "true_name", "formdata[content]", "country_code"),
				sQuery);

		assertEquals(
				Set.of("record_data", "activity_info"),
				fieldNames(schemas.path("SelfserviceFrontRegistrationSubmitData").path("properties")));
		assertTrue(schemas.path("SelfserviceFrontRegistrationSubmitData").path("properties")
				.path("record_data").path("$ref").asText().endsWith("SelfserviceFrontCancelRecordData"));
		assertTrue(schemas.path("SelfserviceFrontRegistrationSubmitData").path("properties")
				.path("activity_info").path("$ref").asText().endsWith("SelfserviceFrontJoinActivityInfo"));
		assertEquals(
				2, schemas.path("SelfserviceFrontRegistrationSubmitBizFailData").path("properties").size());

		JsonNode sOk = sOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, sOk.path("schema").path("oneOf").size());
		assertEquals(5, sOk.path("examples").size());
		assertFalse(sOp.path("responses").path("400").isMissingNode(), "long 绑定有真实 400");
		assertFalse(sOp.path("responses").path("401").isMissingNode());
		assertFalse(sOp.path("responses").path("403").isMissingNode());
		assertFalse(sOp.path("responses").path("500").isMissingNode());
		assertTrue(sOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(sOp.path("description").asText().contains("嵌入 422「只有会员才可以参与报名」"));
		assertTrue(sOp.path("description").asText().contains("不校验 temp_id"));
		assertFalse(sOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}