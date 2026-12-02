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

/** #874 会员操作日志（GET /operate/loglist）：live /v3/api-docs/admin 校验 AdminBearer、query user_id 唯一显式参数（可选）、无 requestBody、成功 data 2 键（total_count/list 行 9 键）、200 oneOf 2（无 422 路径）、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersOperateLogListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersOperateLogListSpecTest {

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
	void membersOperateLogListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/operate/loglist").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("member.operate.logs", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一显式参数：query user_id（可选；request hidden）；无 requestBody
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 query user_id 一个显式参数");
		JsonNode uid = params.get(0);
		assertEquals("user_id", uid.path("name").asText());
		assertEquals("query", uid.path("in").asText());
		assertFalse(uid.path("required").asBoolean(), "user_id 可选");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// 成功 data 恒 2 键；行 9 键
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("MembersOperateLogListSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersOperateLogListData"), "data 引用日志数据");
		JsonNode logData = schemas.path("MembersOperateLogListData");
		assertEquals(2, logData.path("properties").size(), "data 恒 2 键");
		assertEquals("integer", logData.path("properties").path("total_count").path("type").asText());
		JsonNode list = logData.path("properties").path("list");
		assertEquals("array", list.path("type").asText());
		assertTrue(list.path("items").path("$ref").asText().contains("MembersOperateLogListRow"), "list 元素引用行");
		JsonNode row = schemas.path("MembersOperateLogListRow");
		assertEquals(9, row.path("properties").size(), "行恒 9 键");
		for (String k : new String[] {
			"id", "company_id", "user_id", "operate_type", "remarks", "old_data", "new_data", "operater", "created"
		}) {
			assertTrue(row.path("properties").has(k), "行含 " + k);
		}

		// 200 oneOf 2：成功 + @Activated 失败（无 422 路径）
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size(), "200 oneOf 恒 2 形态");
		assertTrue(oneOf200.toString().contains("MembersOperateLogListSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersOperateLogListActivatedFailEnvelope"));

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
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}