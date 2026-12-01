package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.espier.api.admin.v1.ConfigRequestFieldsController;
import cn.shopex.ecshopx.espier.service.config.ConfigRequestFieldsApplicationService;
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

/** #648 创建配置的请求字段（POST）：live /v3/api-docs/admin 校验 AdminBearer、操作级 requestBody（12 键，4 必填；request/body hidden 无 parameters）、radio_list 元素 3 键（label/is_checked 必填）、成功 data 引用 24 键字段行、200 oneOf 3、401 单 Dingo、403 拦截器、500、无真实 400/422。 */
@SpringBootTest(
		classes = EspierRequestFieldsCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class EspierRequestFieldsCreateSpecTest {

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
		ConfigRequestFieldsController configRequestFieldsController() {
			return new ConfigRequestFieldsController(
					Mockito.mock(ConfigRequestFieldsApplicationService.class),
					Mockito.mock(LangueProperties.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void espierRequestFieldsCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/espier/config/request_fields").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("espier.config.request_fields.create", op.path("operationId").asText());
		assertTrue(op.path("tags").toString().contains("管理端-配置请求字段"), "应有业务子域 Tag");

		// admin JWT：沿用分组默认 AdminBearer
		JsonNode security = op.path("security");
		assertTrue(security.isArray() && !security.isEmpty(), "security 应含分组默认");
		assertTrue(security.toString().contains("AdminBearer"), "应为 AdminBearer");

		// request/body 均 hidden → 无 parameters；POST 有操作级 requestBody
		assertEquals(0, op.path("parameters").size(), "request/body hidden，无 query/path 参数");
		JsonNode reqBody = op.path("requestBody");
		assertFalse(reqBody.isMissingNode(), "POST 应有 requestBody");
		assertTrue(reqBody.path("required").asBoolean(), "requestBody required=true");
		JsonNode bodySchema =
				reqBody.path("content").path("application/json").path("schema");
		assertTrue(bodySchema.path("$ref").asText().contains("EspierRequestFieldsCreateBody"), "body 引用创建入参");

		JsonNode schemas = root.path("components").path("schemas");
		// 请求体 12 键，4 必填
		JsonNode body = schemas.path("EspierRequestFieldsCreateBody");
		assertEquals(12, body.path("properties").size(), "请求体恒 12 键");
		Set<String> bodyKeys = new HashSet<>();
		body.path("properties").fieldNames().forEachRemaining(bodyKeys::add);
		assertTrue(
				bodyKeys.containsAll(
						Set.of(
								"module_type", "label", "field_type", "alert_required_message",
								"key_name", "distributor_id", "is_open", "is_required", "is_edit",
								"alert_validate_message", "range", "radio_list")),
				"12 个请求键齐全");
		Set<String> required = new HashSet<>();
		body.path("required").forEach(n -> required.add(n.asText()));
		assertEquals(
				Set.of("module_type", "label", "field_type", "alert_required_message"),
				required,
				"4 个必填键");

		// radio_list 元素引用选项 schema（3 键，label/is_checked 必填）
		JsonNode radioList = body.path("properties").path("radio_list");
		assertEquals("array", radioList.path("type").asText());
		assertTrue(
				radioList.path("items").path("$ref").asText().contains("EspierRequestFieldsCreateRadioOption"),
				"radio_list 元素引用选项入参");
		JsonNode radioOpt = schemas.path("EspierRequestFieldsCreateRadioOption");
		assertEquals(3, radioOpt.path("properties").size(), "选项入参恒 3 键");
		assertTrue(
				radioOpt.path("properties").has("key")
						&& radioOpt.path("properties").has("label")
						&& radioOpt.path("properties").has("is_checked"));
		Set<String> radioRequired = new HashSet<>();
		radioOpt.path("required").forEach(n -> radioRequired.add(n.asText()));
		assertEquals(Set.of("label", "is_checked"), radioRequired, "选项 label/is_checked 必填");

		// 成功 data 引用 24 键字段行（与列表行同形）
		JsonNode data =
				schemas.path("EspierRequestFieldsCreateSuccessEnvelope").path("properties").path("data");
		assertTrue(data.path("$ref").asText().contains("EspierRequestFieldsListRow"), "data 引用字段行");
		assertEquals(24, schemas.path("EspierRequestFieldsListRow").path("properties").size(), "字段行恒 24 键");

		// 200 oneOf 3：成功 + Dingo 业务失败 + @Activated 失败
		JsonNode oneOf200 =
				op.path("responses").path("200").path("content").path("application/json")
						.path("schema").path("oneOf");
		assertEquals(3, oneOf200.size(), "200 oneOf 恒 3 形态");
		assertTrue(oneOf200.toString().contains("EspierRequestFieldsCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("CompanysBizFailEnvelope"));
		assertTrue(oneOf200.toString().contains("EspierRequestFieldsCreateActivatedFailEnvelope"));

		// 401 单 Dingo 形态
		JsonNode schema401 =
				op.path("responses").path("401").path("content").path("application/json").path("schema");
		assertTrue(schema401.toString().contains("CompanysAuthFailDingoEnvelope"), "401 为 Dingo 信封");
		assertFalse(schema401.toString().contains("CompanysAuthFailWrappedEnvelope"), "无包装 401001 形态");

		// 403 拦截器 + 500；无真实 400/422
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("CompanysForbiddenPlainEnvelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");
	}
}