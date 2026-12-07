package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.CheckInController;
import cn.shopex.ecshopx.promotions.service.checkin.CheckInFrontCreateService;
import cn.shopex.ecshopx.promotions.service.checkin.CheckInFrontListService;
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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 签到（POST /checkin/create）与签到列表（GET /checkin/getlist）：live /v3/api-docs/front 校验
 * 分组默认 FrontToken、无 requestBody；创建端 data 恒 6 键（id int 窄化）+ 200 oneOf×2；
 * 列表端 3 个可选 query、data 2 键、行 6 键（id 为 Long）、list 上限 100、无业务失败分支。
 */
@SpringBootTest(
		classes = PromotionsFrontCheckInSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontCheckInSpecTest {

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
		CheckInController promotionsFrontV1CheckIn() {
			return new CheckInController(
					Mockito.mock(CheckInFrontCreateService.class),
					Mockito.mock(CheckInFrontListService.class),
					new LangueProperties(),
					Mockito.mock(CompanyLanguageResolver.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontCheckInOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotion/checkin/create").path("post");
		assertFalse(op.isMissingNode(), "POST operation 应存在");
		assertEquals("h5app.wxapp.promotion.checkin.create", op.path("operationId").asText());
		assertEquals("签到", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-签到"));

		JsonNode security = op.path("security");
		assertTrue(security.isArray() && security.size() == 1, "分组默认 FrontToken");
		assertTrue(security.get(0).has("FrontToken"));

		assertTrue(op.path("requestBody").isMissingNode(), "@RequestParam 不产生 requestBody");
		JsonNode params = op.path("parameters");
		assertEquals(1, params.size(), "仅 check_day");
		assertEquals("check_day", params.get(0).path("name").asText());
		assertEquals("query", params.get(0).path("in").asText());
		assertFalse(params.get(0).path("required").asBoolean());

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode rowProps = schemas.path("PromotionsFrontCheckInCreateRow").path("properties");
		assertEquals(
				Set.of("id", "company_id", "user_id", "create_time", "tag", "created"),
				fieldNames(rowProps),
				"data 恒 6 键（无 updated）");
		assertEquals("integer", rowProps.path("create_time").path("type").asText());
		assertTrue(rowProps.path("create_time").path("description").asText().contains("yyyyMMdd"));
		assertEquals("string", rowProps.path("tag").path("type").asText(), "tag 字符串");
		assertEquals("integer", rowProps.path("id").path("type").asText(), "id int 窄化");

		assertEquals(
				2, schemas.path("PromotionsFrontCheckInCreateBizFailData").path("properties").size());

		JsonNode okContent = op.path("responses").path("200").path("content").path("application/json");
		JsonNode oneOf200 = okContent.path("schema").path("oneOf");
		assertEquals(2, oneOf200.size());
		assertTrue(oneOf200.toString().contains("PromotionsFrontCheckInCreateSuccessEnvelope"));
		assertTrue(oneOf200.toString().contains("PromotionsFrontCheckInCreateBizFailEnvelope"));
		assertEquals(3, okContent.path("examples").size());

		assertTrue(op.path("responses").path("401").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontUnauthorizedDingoEnvelope"));
		assertTrue(op.path("responses").path("403").path("content").path("application/json")
				.path("schema").toString().contains("EspierFrontDisabled403Envelope"));
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("422").isMissingNode(), "无真实 422（嵌入 200）");

		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的签到列表（1929）
		JsonNode listOp = root.path("paths").path("/api/v1/h5app/wxapp/promotion/checkin/getlist").path("get");
		assertFalse(listOp.isMissingNode(), "签到列表 GET operation 应存在");
		assertEquals("h5app.wxapp.promotion.checkin.getlist", listOp.path("operationId").asText());
		assertEquals("签到列表", listOp.path("summary").asText());
		assertTrue(listOp.path("security").get(0).has("FrontToken"));
		assertTrue(listOp.path("requestBody").isMissingNode());
		Set<String> listParams = new LinkedHashSet<>();
		for (JsonNode p : listOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			listParams.add(p.path("name").asText());
		}
		assertEquals(Set.of("check_type", "start_date", "end_date"), listParams);
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PromotionsFrontCheckInListData").path("properties")));
		JsonNode listRow = schemas.path("PromotionsFrontCheckInListRow").path("properties");
		assertEquals(
				Set.of("id", "company_id", "user_id", "create_time", "tag", "created"),
				fieldNames(listRow),
				"列表行 6 键");
		assertEquals("integer", listRow.path("id").path("type").asText());
		assertEquals("int64", listRow.path("id").path("format").asText(), "列表端 id 为 Long（区别于创建端 int）");
		assertEquals(100, schemas.path("PromotionsFrontCheckInListData").path("properties")
				.path("list").path("maxItems").asInt(), "list 固定上限 100");
		assertTrue(listOp.path("responses").path("422").isMissingNode(), "列表无业务失败分支");
		assertFalse(listOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}