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

/** #472 批量变更POS账号状态：live /v3/api-docs/admin 校验 AdminBearer、requestBody ids+action 必填、data 恒 success/skipped/failed、部分失败成功信封。 */
@SpringBootTest(
		classes = PosAccountBatchStatusSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PosAccountBatchStatusSpecTest {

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
	void posAccountBatchStatusOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/store/pos-accounts/batch-status").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("store.pos_account.batch_status", op.path("operationId").asText());

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// FlexibleBody Map hidden：无参数残留
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"body 参数 hidden，不应有 parameters");

		// 操作级 requestBody：required=true，恒 2 键均必填
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "应有操作级 requestBody");
		assertTrue(requestBody.path("required").asBoolean(false), "@FlexibleBody 缺省 required=true");
		assertTrue(requestBody.path("content").path("application/json").path("schema").toString()
				.contains("CompanysPosAccountBatchStatusBody"));
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("CompanysPosAccountBatchStatusBody");
		assertEquals(2, body.path("properties").size(), "请求体恒 2 键");
		assertTrue(body.path("properties").has("ids") && body.path("properties").has("action"));
		assertEquals(2, body.path("required").size(), "2 键均必填");
		JsonNode enumVals = body.path("properties").path("action").path("enum");
		assertEquals(3, enumVals.size(), "action 枚举恒 3 值");

		// 成功 data：恒 3 键 success/skipped/failed
		JsonNode envelope = schemas.path("CompanysPosAccountBatchStatusSuccessEnvelope");
		assertTrue(envelope.path("properties").path("data").toString()
				.contains("CompanysPosAccountBatchStatusData"));
		JsonNode props = schemas.path("CompanysPosAccountBatchStatusData").path("properties");
		assertEquals(3, props.size(), "data 恒 3 键");
		assertEquals("array", props.path("success").path("type").asText());
		assertEquals("array", props.path("skipped").path("type").asText());
		assertEquals("array", props.path("failed").path("type").asText());
		assertTrue(props.path("failed").path("items").toString()
				.contains("CompanysPosAccountBatchStatusFailedRow"));
		JsonNode failedRow = schemas.path("CompanysPosAccountBatchStatusFailedRow").path("properties");
		assertEquals(2, failedRow.size(), "failed 行恒 2 键");
		assertTrue(failedRow.has("id") && failedRow.has("reason"));

		// 200 oneOf：成功 + 业务失败（422）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("CompanysPosAccountBatchStatusSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysPosAccountBatchStatusBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysPosAccountBatchStatusActivatedFailEnvelope"));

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
