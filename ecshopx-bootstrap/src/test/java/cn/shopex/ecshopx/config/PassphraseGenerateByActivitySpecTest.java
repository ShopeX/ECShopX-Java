package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.employeepurchase.api.admin.v1.PassphraseAdminController;
import cn.shopex.ecshopx.employeepurchase.service.passphrase.PassphraseGenerateService;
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

/** #613 按活动生成企业购口令（POST）：live /v3/api-docs/admin 校验 AdminBearer、activityId path（request/body hidden）、操作级 requestBody（enterprise_ids 必填 + count）、成功 data 1 键 list→行 enterprise_id/passphrase_codes[string]、200 oneOf 3（成功 + Dingo 422 + @Activated 失败）、401 双形态、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = PassphraseGenerateByActivitySpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PassphraseGenerateByActivitySpecTest {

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
		PassphraseAdminController passphraseAdminController() {
			return new PassphraseAdminController(Mockito.mock(PassphraseGenerateService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void passphraseGenerateByActivityOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths")
						.path("/api/v1/employeepurchase/activity/{activityId}/passphrase-codes/generate")
						.path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("employeepurchase.passphrase.generate.by_activity", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-企业购口令"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// activityId path（request/body hidden）；操作级 requestBody 存在
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应仅 activityId 一个 path 参数（request/body hidden）");
		assertEquals("activityId", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		JsonNode reqBody = op.path("requestBody").path("content").path("application/json").path("schema");
		assertTrue(reqBody.path("$ref").asText().contains("PassphraseGenerateByActivityBody"), "操作级 requestBody 引用 body doc");

		JsonNode schemas = root.path("components").path("schemas");
		// body：enterprise_ids 必填、count 可选（2 键）
		JsonNode body = schemas.path("PassphraseGenerateByActivityBody");
		assertEquals(2, body.path("properties").size(), "body 恒 2 键");
		assertTrue(body.path("properties").has("enterprise_ids") && body.path("properties").has("count"));
		Set<String> bodyRequired = new HashSet<>();
		for (JsonNode r : body.path("required")) {
			bodyRequired.add(r.asText());
		}
		assertTrue(bodyRequired.contains("enterprise_ids"), "enterprise_ids 必填");
		assertFalse(bodyRequired.contains("count"), "count 可选");
		assertEquals("array", body.path("properties").path("enterprise_ids").path("type").asText());
		assertEquals("integer", body.path("properties").path("enterprise_ids").path("items").path("type").asText(), "enterprise_ids 元素为 integer");

		// 成功 data 恒 1 键 list → 行 enterprise_id + passphrase_codes[string]
		JsonNode data = schemas.path("PassphraseGenerateByActivitySuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("PassphraseGenerateByActivityData"), "data 引用生成结果");
		JsonNode dataDoc = schemas.path("PassphraseGenerateByActivityData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		JsonNode list = dataDoc.path("properties").path("list");
		assertEquals("array", list.path("type").asText(), "data.list 为数组");
		assertTrue(list.path("items").path("$ref").asText().contains("PassphraseGenerateByActivityRow"), "list 元素引用行");
		JsonNode row = schemas.path("PassphraseGenerateByActivityRow");
		assertEquals(2, row.path("properties").size(), "行恒 2 键");
		assertTrue(row.path("properties").has("enterprise_id") && row.path("properties").has("passphrase_codes"));
		JsonNode codes = row.path("properties").path("passphrase_codes");
		assertEquals("array", codes.path("type").asText(), "passphrase_codes 为数组");
		assertEquals("string", codes.path("items").path("type").asText(), "口令元素为 string");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("PassphraseGenerateByActivitySuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("PassphraseGenerateByActivityActivatedFailEnvelope"));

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