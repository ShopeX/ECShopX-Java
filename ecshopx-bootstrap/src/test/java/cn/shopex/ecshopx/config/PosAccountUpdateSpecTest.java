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

/** #467 编辑POS账号：live /v3/api-docs/admin 校验 AdminBearer、path id 必填、requestBody 7 键均可选、data 复用 12 键回显、422/403 失败信封。 */
@SpringBootTest(
		classes = PosAccountUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PosAccountUpdateSpecTest {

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
	void posAccountUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode path = root.path("paths").path("/api/v1/store/pos-accounts/{id}");
		JsonNode op = path.path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("store.pos_account.update", op.path("operationId").asText());
		assertEquals("store.pos_account.detail", path.path("get").path("operationId").asText(),
				"同路径 GET operation 不受影响");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 唯一显式入参：id（path，必填）；body hidden
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 id 一个参数");
		assertEquals("id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(false), "path 参数应必填");

		// 操作级 requestBody：required=true，7 键均可选
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(false), "@FlexibleBody 缺省 required=true");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysPosAccountUpdateBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysPosAccountUpdateBody");
		assertEquals(7, body.path("properties").size(), "请求体恒 7 键");
		String[] keys = {"updated", "status", "distributor_id", "role", "name", "email", "mobile"};
		for (String key : keys) {
			assertTrue(body.path("properties").has(key), "请求体应含 " + key);
		}
		assertTrue(body.path("required").isMissingNode() || body.path("required").isEmpty(), "7 键均可选");

		// 成功 data：复用详情 12 键组件
		JsonNode envelope = schemas.path("CompanysPosAccountUpdateSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString().contains("CompanysPosAccountDetailData"));
		assertEquals(12, schemas.path("CompanysPosAccountDetailData").path("properties").size());

		// 200 oneOf：成功 + 业务失败（422/403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysPosAccountUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysPosAccountUpdateBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysPosAccountUpdateActivatedFailEnvelope"));

		// 400 路径类型错误（复用详情组件）+ 401 双形态 + 403 标准信封 + 500
		assertTrue(op.path("responses").path("400").path("content").path("application/json")
				.path("schema").toString().contains("CompanysPosAccountDetailParamTypeFailEnvelope"));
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
