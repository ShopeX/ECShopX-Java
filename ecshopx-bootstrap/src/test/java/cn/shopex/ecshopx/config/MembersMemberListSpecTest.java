package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.members.api.admin.v1.MembersController;
import cn.shopex.ecshopx.members.service.admin.AdminBindUserSalespersonRelService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberBatchUpdateGradeService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberCreateMemberService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberGetMemberInfoService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberGetMemberListService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberMembersInfoUpdateService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberOperateLogListService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberReChangeRegDistributorService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberRegisterSettingService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberSetMemberSalesmanService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberSmsCodeSendService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberUpdateGradeByIdService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberUpdateMemberInfoService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberUpdateMobileService;
import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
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

/** #863 会员列表（GET /members）：live /v3/api-docs/admin 校验 AdminBearer、29 显式参数（28 query + 1 header，均可选）、无 requestBody、成功 data 3 键（list/total_count/datapass_block）、行 58 键（tagList 17 键行、promoter_info 5 键）、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersMemberListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersMemberListSpecTest {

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
		MembersController membersController() {
			return new MembersController(
					Mockito.mock(AdminMemberCreateMemberService.class),
					Mockito.mock(AdminMemberUpdateMemberInfoService.class),
					Mockito.mock(AdminBindUserSalespersonRelService.class),
					Mockito.mock(AdminMemberBatchUpdateGradeService.class),
					Mockito.mock(AdminMemberRegisterSettingService.class),
					Mockito.mock(AdminMemberSmsCodeSendService.class),
					Mockito.mock(AdminMemberReChangeRegDistributorService.class),
					Mockito.mock(AdminMemberUpdateMobileService.class),
					Mockito.mock(AdminMemberUpdateGradeByIdService.class),
					Mockito.mock(AdminMemberSetMemberSalesmanService.class),
					Mockito.mock(AdminMemberMembersInfoUpdateService.class),
					Mockito.mock(AdminMemberGetMemberInfoService.class),
					Mockito.mock(AdminMemberGetMemberListService.class),
					Mockito.mock(AdminMemberOperateLogListService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void membersMemberListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/members").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.list", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 29 显式参数：28 query + 1 header，均可选（request hidden）；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 29, "29 显式参数（28 query + 1 header）");
		Set<String> queryNames = new HashSet<>();
		int headerCount = 0;
		for (JsonNode p : params) {
			assertFalse(p.path("required").asBoolean(), "参数均可选");
			if ("header".equals(p.path("in").asText())) {
				headerCount++;
				assertEquals("x-datapass-block", p.path("name").asText());
			} else {
				assertEquals("query", p.path("in").asText());
				queryNames.add(p.path("name").asText());
			}
		}
		assertEquals(1, headerCount, "1 个 header 参数");
		for (String k : new String[] {
			"page", "pageSize", "user_id", "inviter_id", "inviter_mobile", "mobile", "user_card_code",
			"username", "name", "remarks", "source", "grade_id", "vip_grade", "have_consume", "tag_id",
			"birthday_start", "birthday_end", "time_start_begin", "time_start_end", "distributor_id",
			"shop_id", "store_bn", "store_name", "employee_number", "salesman_mobile", "promoter_mobile",
			"wechat_nickname", "x-datapass-block"
		}) {
			assertTrue(queryNames.contains(k), "query 含 " + k);
		}
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 3 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MembersMemberListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersMemberListData"), "data 引用列表数据");
		JsonNode listData = schemas.path("MembersMemberListData");
		assertEquals(3, listData.path("properties").size(), "data 恒 3 键");
		JsonNode list = listData.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("MembersMemberListRow"), "list 元素引用行");
		assertEquals("integer", listData.path("properties").path("total_count").path("type").asText());

		// 行 58 键；tagList 17 键行；promoter_info 5 键
		JsonNode row = schemas.path("MembersMemberListRow");
		assertEquals(58, row.path("properties").size(), "行恒 58 schema 键");
		for (String k : new String[] {
			"user_id", "company_id", "grade_id", "mobile", "username", "name", "sex", "birthday",
			"nickname", "vip_grade", "tagList", "is_chief", "reg_distributor_name", "maintain_store",
			"inviter", "requestFields", "datapassRequestFields", "salesperson_info", "shop_id",
			"store_name", "is_can_changepid", "promoter_info", "habbit", "password", "unionid", "open_id"
		}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}
		JsonNode tagList = row.path("properties").path("tagList");
		assertEquals("array", tagList.path("type").asText());
		assertTrue(tagList.path("items").path("$ref").asText().contains("MembersMemberListTagItem"), "tagList 元素引用标签行");
		assertEquals(17, schemas.path("MembersMemberListTagItem").path("properties").size(), "标签行 17 键");
		assertTrue(row.path("properties").path("promoter_info").path("$ref").asText()
				.contains("MembersMemberListPromoterInfo"), "promoter_info 引用子 schema");
		assertEquals(5, schemas.path("MembersMemberListPromoterInfo").path("properties").size(), "promoter_info 5 键");
		assertTrue(row.path("properties").path("datapassRequestFields").path("$ref").asText()
				.contains("MembersMemberInfoDatapassFields"), "datapassRequestFields 复用会员信息子 schema");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MembersMemberListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersMemberListActivatedFailEnvelope"));

		// 401 双形态
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf401.size(), "401 oneOf 恒 2 形态");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}