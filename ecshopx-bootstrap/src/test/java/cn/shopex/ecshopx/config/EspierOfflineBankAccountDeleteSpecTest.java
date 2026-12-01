package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.espier.api.admin.v1.OfflineBankAccountController;
import cn.shopex.ecshopx.espier.service.offline.OfflineBankAccountApplicationService;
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

/** #663 删除线下收款账户（DELETE /offline/backaccount/{id}，幂等）：live /v3/api-docs/admin 校验 AdminBearer、1 path 参数 id（必填；request hidden，无 requestBody）、成功 data 恒 1 键 status boolean、200 oneOf 3、401 单 Dingo、403、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierOfflineBankAccountDeleteSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierOfflineBankAccountDeleteSpecTest {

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
		OfflineBankAccountController offlineBankAccountController() {
			return new OfflineBankAccountController(Mockito.mock(OfflineBankAccountApplicationService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void espierOfflineBankAccountDeleteOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/offline/backaccount/{id}").path("delete");
		assertFalse(op.isMissingNode(), "DELETE operation 应存在");
		assertEquals("espier.offline.backaccount.delete", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-线下收款账户"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 无 requestBody；1 个 path 参数（request hidden）
		assertTrue(op.path("requestBody").isMissingNode(), "DELETE 无 body 读取，无 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "应 1 个 path 参数");
		JsonNode idParam = params.get(0);
		assertEquals("path", idParam.path("in").asText());
		assertEquals("id", idParam.path("name").asText());
		assertTrue(idParam.path("required").asBoolean(), "path 参数必填");
		assertEquals("string", idParam.path("schema").path("type").asText());

		JsonNode schemas = root.path("components").path("schemas");
		// 成功 data 恒 1 键 status（boolean）
		JsonNode data =
				schemas.path("EspierOfflineBankAccountDeleteSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EspierOfflineBankAccountDeleteData"), "data 引用删除结果");
		JsonNode dataDoc = schemas.path("EspierOfflineBankAccountDeleteData");
		assertEquals(1, dataDoc.path("properties").size(), "data 恒 1 键");
		assertEquals("boolean", dataDoc.path("properties").path("status").path("type").asText(), "status 为 boolean");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EspierOfflineBankAccountDeleteSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierOfflineBankAccountDeleteActivatedFailEnvelope"));

		// 401 单 Dingo 形态
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 为 Dingo 信封");
		assertFalse(schema401.toString().contains("CompanysAuthFailWrappedEnvelope"), "无包装 401001 形态");

		// 403 拦截器 + 500；无真实 400/422（本方法不抛 BadRequestException，类级 DINGO_400 不生效）
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}