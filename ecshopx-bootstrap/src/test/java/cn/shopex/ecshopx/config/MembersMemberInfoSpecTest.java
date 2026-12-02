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

/** #829 会员信息（GET /member，GET 双通道，data 三形态）：live /v3/api-docs/admin 校验 AdminBearer、2 query 参数（user_id/mobile，request/body hidden，无 requestBody）、data oneOf 3（完整行 62 键/占位 3 键/空数组）、嵌套子 schema 键数、200 oneOf 3、401 双形态（Dingo+401001 包装）、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersMemberInfoSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersMemberInfoSpecTest {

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
	void membersMemberInfoOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.info", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// GET 无 requestBody；2 个 query 参数（request/body hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(2, params.size(), "应 2 个 query 参数");
		Set<String> queryNames = new HashSet<>();
		for (JsonNode p : params) {
			assertEquals("query", p.path("in").asText(), "全部为 query");
			assertFalse(p.path("required").asBoolean(), "均可选");
			queryNames.add(p.path("name").asText());
		}
		assertEquals(Set.of("user_id", "mobile"), queryNames, "2 个 query 键齐全");

		JsonNode schemas = root.path("components").path("schemas");
		// data oneOf 3：完整行 / 占位 / 空数组
		JsonNode data = schemas.path("MembersMemberInfoSuccessEnvelope").path("properties").path("data");
		JsonNode dataOneOf = data.path("oneOf");
		assertEquals(3, dataOneOf.size(), "data oneOf 恒 3 形态");
		assertTrue(dataOneOf.toString().contains("MembersMemberInfoRow"));
		assertTrue(dataOneOf.toString().contains("MembersMemberInfoPlaceholder"));
		assertTrue(dataOneOf.toString().contains("MembersMemberInfoEmptyArray"));

		// 完整行 62 顶层键
		JsonNode row = schemas.path("MembersMemberInfoRow");
		assertEquals(62, row.path("properties").size(), "完整行恒 62 顶层键");
		assertTrue(row.path("properties").has("user_id") && row.path("properties").has("requestFields")
				&& row.path("properties").has("tagList") && row.path("properties").has("cardInfo")
				&& row.path("properties").has("gradeInfo") && row.path("properties").has("vipgrade")
				&& row.path("properties").has("wechatUserInfo") && row.path("properties").has("salesperson_info")
				&& row.path("properties").has("store_info") && row.path("properties").has("deposit")
				&& row.path("properties").has("point") && row.path("properties").has("coupon_num"));
		// 占位 3 键
		assertEquals(3, schemas.path("MembersMemberInfoPlaceholder").path("properties").size(), "占位恒 3 键");
		assertEquals("array", schemas.path("MembersMemberInfoEmptyArray").path("type").asText());

		// 嵌套子 schema 键数
		assertEquals(16, schemas.path("MembersMemberInfoTagListItem").path("properties").size(), "tagList 元素 16 键");
		assertEquals(4, schemas.path("MembersMemberInfoOperationTagItem").path("properties").size());
		assertEquals(8, schemas.path("MembersMemberInfoSystemTagItem").path("properties").size());
		assertEquals(3, schemas.path("MembersMemberInfoTagSummary").path("properties").size());
		assertEquals(4, schemas.path("MembersMemberInfoTagPermissions").path("properties").size());
		assertEquals(9, schemas.path("MembersMemberInfoCardInfo").path("properties").size(), "cardInfo 9 键");
		assertEquals(14, schemas.path("MembersMemberInfoGradeInfo").path("properties").size(), "gradeInfo 14 键");
		assertEquals(14, schemas.path("MembersMemberInfoVipGrade").path("properties").size(), "vipgrade 14 键");
		assertEquals(12, schemas.path("MembersMemberInfoWechatUser").path("properties").size(), "wechatUserInfo 12 键");
		assertEquals(16, schemas.path("MembersMemberInfoSalesperson").path("properties").size(), "salesperson 16 键");
		assertEquals(2, schemas.path("MembersMemberInfoStoreInfo").path("properties").size(), "store_info 2 键");
		assertEquals(1, schemas.path("MembersMemberInfoDatapassFields").path("properties").size(), "datapass 1 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MembersMemberInfoSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersMemberInfoActivatedFailEnvelope"));

		// 401 双形态：Dingo + 401001 包装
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