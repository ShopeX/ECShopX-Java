package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.selfservice.api.front.v1.FormTemplateController;
import cn.shopex.ecshopx.selfservice.service.UserDailyRecordDateListService;
import cn.shopex.ecshopx.selfservice.service.UserDailyRecordPersonalRecordService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Iterator;
import java.util.LinkedHashSet;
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
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 自助表单日期列表（GET /api/v1/h5app/wxapp/selfform/physical/datelist）：
 * live /v3/api-docs/front 校验类级 @FrontAuth → FrontToken、**badRequest=DINGO_400 为嵌入 400**、
 * pageSize ≤0 不分页、未登录返回空列表、data 2 键且 total_count 为 int64。
 */
@SpringBootTest(
		classes = SelfserviceFrontSelfformDateListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class SelfserviceFrontSelfformDateListSpecTest {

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
		FormTemplateController selfserviceFrontV1FormTemplate() {
			return new FormTemplateController(
					Mockito.mock(UserDailyRecordDateListService.class),
					Mockito.mock(UserDailyRecordPersonalRecordService.class),
					Mockito.mock(MessageSource.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void selfserviceFrontSelfformDateListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op =
				root.path("paths").path("/api/v1/h5app/wxapp/selfform/physical/datelist").path("get");
		assertFalse(op.isMissingNode(), "自助表单日期列表 GET operation 应存在");
		assertEquals("h5app.wxapp.selfform.physical.datelist", op.path("operationId").asText());
		assertEquals("自助表单日期列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-自助表单"));
		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"));
		assertTrue(op.path("requestBody").isMissingNode());

		Set<String> query = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			assertEquals("string", p.path("schema").path("type").asText());
			query.add(p.path("name").asText());
			switch (p.path("name").asText()) {
				case "form_type" -> assertEquals("physical", p.path("schema").path("default").asText());
				case "page" -> assertEquals("1", p.path("schema").path("default").asText());
				case "pageSize" -> {
					assertEquals("100", p.path("schema").path("default").asText());
					assertTrue(p.path("description").asText().contains("≤0 表示不分页"));
				}
				default -> { }
			}
		}
		assertEquals(Set.of("form_type", "page", "pageSize"), query);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("SelfserviceFrontSelfformDateListSuccessEnvelope").path("properties")));
		assertEquals(
				Set.of("list", "total_count"),
				fieldNames(schemas.path("SelfserviceFrontSelfformDateListData").path("properties")));
		assertEquals(
				"int64",
				schemas.path("SelfserviceFrontSelfformDateListData").path("properties")
						.path("total_count").path("format").asText(),
				"total_count 为 long");
		JsonNode row = schemas.path("SelfserviceFrontSelfformDateListRow").path("properties");
		assertEquals(Set.of("record_date", "record_date_str"), fieldNames(row));
		assertEquals("integer", row.path("record_date").path("type").asText());
		assertEquals("string", row.path("record_date_str").path("type").asText());
		assertEquals(
				"#/components/schemas/SelfserviceFrontSelfformDateListRow",
				schemas.path("SelfserviceFrontSelfformDateListData").path("properties")
						.path("list").path("items").path("$ref").asText());

		JsonNode badData = schemas.path("SelfserviceFrontSelfformDateListBadRequestData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(badData), "嵌入 400 无 code 键");
		assertEquals(2, badData.path("message").path("enum").size());
		assertEquals(400, badData.path("status_code").path("example").asInt());
		assertEquals(
				2, schemas.path("SelfserviceFrontSelfformDateListBizFailData").path("properties").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(3, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertTrue(op.path("responses").path("400").isMissingNode(), "DINGO_400 为嵌入形态，无真实 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("claims 无有效 user_id"));
		assertTrue(op.path("description").asText().contains("settingPhysical:"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}