package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.api.admin.v1.PosStoreAccountController;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountExportService;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountPasswordService;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountQueryService;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountStatusService;
import cn.shopex.ecshopx.companys.service.posaccount.PosStoreAccountWriteService;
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

/** #466 POS账号详情：live /v3/api-docs/admin 校验 AdminBearer、path id 必填、data 恒 12 键、400 类型错误/403 嵌入/422 失败信封。 */
@SpringBootTest(
		classes = PosAccountDetailSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PosAccountDetailSpecTest {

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
		PosStoreAccountController posStoreAccountController() {
			return new PosStoreAccountController(
					Mockito.mock(PosStoreAccountPasswordService.class),
					Mockito.mock(PosStoreAccountQueryService.class),
					Mockito.mock(PosStoreAccountWriteService.class),
					Mockito.mock(PosStoreAccountStatusService.class),
					Mockito.mock(PosStoreAccountExportService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void posAccountDetailOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/store/pos-accounts/{id}").path("get");
		assertFalse(op.isMissingNode(), "GET operation 应存在");
		assertEquals("store.pos_account.detail", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-POS账号"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一入参：id（path，必填）
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 id 一个参数");
		assertEquals("id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(false), "path 参数应必填");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		// data：恒 12 键公开字段
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode envelope = schemas.path("CompanysPosAccountDetailSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString().contains("CompanysPosAccountDetailData"));
		JsonNode props = schemas.path("CompanysPosAccountDetailData").path("properties");
		assertEquals(12, props.size(), "data 恒 12 键");
		String[] keys = {
			"id", "employee_no", "name", "email", "mobile", "role", "distributor_id",
			"shop_code", "shop_name", "status", "created", "updated"
		};
		for (String key : keys) {
			assertTrue(props.has(key), "data 应含 " + key);
		}

		// 200 oneOf：成功 + 业务失败（422/403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysPosAccountDetailSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysPosAccountDetailBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysPosAccountDetailActivatedFailEnvelope"));

		// 400 路径类型错误（真实 HTTP 400）
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("CompanysPosAccountDetailParamTypeFailEnvelope"));

		// 401 双形态 + 403 标准信封 + 500
		JsonNode oneOf401 =
				op.path("responses").path("401").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertTrue(oneOf401.toString().contains("CompanysAuthFailDingoEnvelope"));
		assertTrue(oneOf401.toString().contains("CompanysAuthFailWrappedEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
	}
}