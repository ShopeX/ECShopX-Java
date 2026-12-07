package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.orders.api.front.v1.PrescriptionController;
import cn.shopex.ecshopx.orders.service.front.wxapp.PrescriptionCreateDiagnosisService;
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

/**
 * ECX-11429 新增问诊单（POST /api/v1/h5app/wxapp/prescription/diagnosis）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken（类级 @FrontAuth）、操作级 requestBody 三 mediaType（14 用户键 7 必填 + 症状元素 value）、
 * data 恒 {url}、200 oneOf 成功/嵌入 400/嵌入 422、401/403（拦截器禁用）/500。
 */
@SpringBootTest(
		classes = OrdersFrontPrescriptionDiagnosisSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OrdersFrontPrescriptionDiagnosisSpecTest {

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
		PrescriptionController ordersFrontV1Prescription() {
			return new PrescriptionController(Mockito.mock(PrescriptionCreateDiagnosisService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void ordersFrontPrescriptionDiagnosisOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/prescription/diagnosis").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.prescription.diagnosis", op.path("operationId").asText());
		assertEquals("新增问诊单", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-处方问诊"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").isEmpty(),
				"@FlexibleBody Map 与 HttpServletRequest 均隐藏");

		JsonNode requestBody = op.path("requestBody");
		assertTrue(requestBody.path("required").asBoolean(), "必填键 → requestBody required");
		JsonNode content = requestBody.path("content");
		assertEquals(3, content.size(), "三 mediaType");
		assertTrue(content.path("application/json").path("schema").path("$ref").asText()
				.contains("OrdersFrontPrescriptionDiagnosisBody"));

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("OrdersFrontPrescriptionDiagnosisBody");
		assertEquals(14, body.path("properties").size(), "body 14 用户键");
		assertEquals(7, body.path("required").size(), "7 必填键（含症状数组）");
		assertTrue(body.path("properties").path("before_ai_result_symptom").toString().contains("必填"), "症状业务必填注明（字段或 items 描述）");
		assertTrue(body.path("properties").path("before_ai_result_symptom").path("items").path("$ref").asText()
				.contains("OrdersFrontPrescriptionSymptomItem"));
		assertEquals(1, schemas.path("OrdersFrontPrescriptionSymptomItem").path("properties").size(), "症状元素仅 value");

		assertEquals(1, schemas.path("OrdersFrontPrescriptionDiagnosisData").path("properties").size(), "data 恒 url 1 键");
		assertEquals(2, schemas.path("OrdersFrontPrescriptionDiagnosisParam400Data").path("properties").size());
		assertEquals(2, schemas.path("OrdersFrontPrescriptionDiagnosisBizFailData").path("properties").size());

		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size());
		assertTrue(oneOf200.toString().contains("OrdersFrontPrescriptionDiagnosisSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontPrescriptionDiagnosisParam400Envelope"));
		assertTrue(oneOf200.toString().contains("OrdersFrontPrescriptionDiagnosisBizFailEnvelope"));

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}
}