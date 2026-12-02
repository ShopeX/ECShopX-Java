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

/** #842 设置导购员（PUT /member/salesman）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（2 键均必填）+ 1 query distributor_id（request/body hidden）、成功 data 恒 1 键 status boolean、200 oneOf 3、401 双形态、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = MembersSetSalesmanSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MembersSetSalesmanSpecTest {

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
	void membersSetSalesmanOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/member/salesman").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("member.upate.salesman", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-会员"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 1 query 参数 distributor_id（request/body hidden）；PUT 有操作级 requestBody
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应 1 个 query 参数");
		assertEquals("distributor_id", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode(), "PUT 应有 requestBody");
		assertTrue(reqBody.path("required").asBoolean(), "requestBody required=true");
		JsonNode bodySchema =
				reqBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("MembersSetSalesmanBody"), "body 引用设置导购入参");

		JsonNode schemas = root.path("components").path("schemas");
		// 请求体 2 键均必填
		JsonNode body = schemas.path("MembersSetSalesmanBody");
		assertEquals(2, body.path("properties").size(), "请求体恒 2 键");
		assertTrue(body.path("properties").has("user_ids") && body.path("properties").has("salesman_id"));
		Set<String> required = new HashSet<>();
		body.path("required").forEach(n -> required.add(n.asText()));
		assertEquals(Set.of("user_ids", "salesman_id"), required, "2 键均必填");

		// 成功 data 恒 1 键 status（boolean）
		JsonNode data = schemas.path("MembersSetSalesmanSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("MembersSetSalesmanData"), "data 引用设置结果");
		JsonNode dataDoc = schemas.path("MembersSetSalesmanData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", dataDoc.path("properties").path("status").path("type").asText(), "status 为 boolean");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("MembersSetSalesmanSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("MembersSetSalesmanActivatedFailEnvelope"));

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