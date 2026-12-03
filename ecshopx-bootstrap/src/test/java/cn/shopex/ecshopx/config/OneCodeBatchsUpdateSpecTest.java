package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.onecode.api.admin.v1.BatchsController;
import cn.shopex.ecshopx.onecode.service.BatchsAddService;
import cn.shopex.ecshopx.onecode.service.BatchsDeleteService;
import cn.shopex.ecshopx.onecode.service.BatchsDetailService;
import cn.shopex.ecshopx.onecode.service.BatchsListService;
import cn.shopex.ecshopx.onecode.service.BatchsUpdateService;
import cn.shopex.ecshopx.onecode.service.OneCodeBatchsWxaQrcodeService;
import cn.shopex.ecshopx.onecode.service.OneCodeShopOperatorContextGate;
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

/** #910 更新物品批次（PUT /onecode/batchs/{batch_id}）：live /v3/api-docs/admin 校验 AdminBearer、path batch_id required、操作级 requestBody（7 键）、成功 data 复用列表行（10 键）、200 oneOf 4（403/422 嵌入 + activated 500）、真实 401（单 schema 双形态）/403/500、无真实 400/422。 */
@SpringBootTest(
		classes = OneCodeBatchsUpdateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OneCodeBatchsUpdateSpecTest {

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
		BatchsController batchsController() {
			return new BatchsController(
					Mockito.mock(BatchsAddService.class),
					Mockito.mock(BatchsDeleteService.class),
					Mockito.mock(BatchsUpdateService.class),
					Mockito.mock(BatchsListService.class),
					Mockito.mock(BatchsDetailService.class),
					Mockito.mock(OneCodeShopOperatorContextGate.class),
					Mockito.mock(OneCodeBatchsWxaQrcodeService.class),
					Mockito.mock(OperatorLogsWriteService.class),
					new ObjectMapper());
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void oneCodeBatchsUpdateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/onecode/batchs/{batch_id}").path("put");
		assertFalse(op.isMissingNode(), "PUT operation 应存在");
		assertEquals("onecode.batchs.update", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-一物一码批次"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// 仅 1 个 path 参数 batch_id（required）；request/batchId/FlexibleBody hidden
		JsonNode params = op.path("parameters");
		assertTrue(params.isArray() && params.size() == 1, "仅 path batch_id 一个参数");
		assertEquals("batch_id", params.get(0).path("name").asText());
		assertEquals("path", params.get(0).path("in").asText());
		assertTrue(params.get(0).path("required").asBoolean(), "batch_id required=true");

		// 操作级 requestBody：application/json，7 键
		JsonNode requestBody = op.path("requestBody");
		assertFalse(requestBody.isMissingNode(), "requestBody 应存在");
		assertTrue(requestBody.path("required").asBoolean(), "requestBody required=true");
		JsonNode bodySchema =
				requestBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("OneCodeBatchsUpdateBody"), "body 引用文档 schema");
		JsonNode body = root.path("components").path("schemas").path("OneCodeBatchsUpdateBody");
		assertEquals(7, body.path("properties").size(), "body 恒 7 键");
		assertTrue(body.path("properties").has("thing_id"), "thing_id 键存在");
		assertTrue(body.path("properties").has("show_trace"), "show_trace 键存在");
		assertTrue(body.path("properties").has("trace_info"), "trace_info 键存在");
		assertTrue(body.path("properties").has("distributor_id"), "distributor_id 键存在");

		// 成功 data 复用列表行（10 键）
		JsonNode schemas = root.path("components").path("schemas");
		JsonNode data = schemas.path("OneCodeBatchsUpdateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("OneCodeBatchsListRow"), "data 复用列表行");
		assertEquals(10, schemas.path("OneCodeBatchsListRow").path("properties").size(), "行恒 10 键");

		// 200 oneOf 4：成功 + 业务失败（422 嵌入）+ Forbidden Dingo（403）+ @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(4, oneOf200.size(), "200 oneOf 恒 4 形态");
		assertTrue(oneOf200.toString().contains("OneCodeBatchsUpdateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OneCodeBizFailDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("OneCodeForbiddenDingoEnvelope"));
		assertTrue(oneOf200.toString().contains("OneCodeBatchsUpdateActivatedFailEnvelope"));

		// 真实 401 单 schema 双形态（unauthorized=false 缺省）
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("OneCodeAuthFailEnvelope"), "401 双形态单 schema");

		// 真实 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("OneCodeAuthForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无 422 路径");
	}
}