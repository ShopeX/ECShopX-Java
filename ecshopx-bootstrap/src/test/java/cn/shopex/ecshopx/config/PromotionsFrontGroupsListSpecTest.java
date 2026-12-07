package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.promotions.api.front.v1.PromotionGroupsActivityController;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsActivityListService;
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
 * ECX-11429 拼团列表（GET /api/v1/h5app/wxapp/promotions/groups）：live /v3/api-docs/front 校验
 * 类级 @FrontNoAuth → security=[]、data 恒 2 键、行 26 键（含 goods_name/activity_status）、
 * items 6 键、view 非法为嵌入 422、无真实 400/403/422。
 */
@SpringBootTest(
		classes = PromotionsFrontGroupsListSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class PromotionsFrontGroupsListSpecTest {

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
		PromotionGroupsActivityController promotionsFrontV1PromotionGroupsActivity() {
			return new PromotionGroupsActivityController(
					Mockito.mock(PromotionGroupsActivityListService.class),
					Mockito.mock(MessageSource.class),
					new LangueProperties(),
					Mockito.mock(CompanyLanguageResolver.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void promotionsFrontGroupsListOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/promotions/groups").path("get");
		assertFalse(op.isMissingNode(), "拼团列表 GET operation 应存在");
		assertEquals("h5app.wxapp.promotions.groups.list", op.path("operationId").asText());
		assertEquals("拼团列表", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-拼团"));

		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "类级 @FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode(), "GET 无 requestBody");

		Set<String> query = new LinkedHashSet<>();
		Set<String> header = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertFalse(p.path("required").asBoolean(), "全部入参可选");
			("header".equals(p.path("in").asText()) ? header : query).add(p.path("name").asText());
		}
		assertEquals(
				Set.of("page", "pageSize", "keywords", "view", "group_goods_type", "appid", "company_id"),
				query);
		assertEquals(Set.of("authorizer-appid", "Accept-Language"), header);

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("PromotionsFrontGroupsListData").path("properties")));
		JsonNode row = schemas.path("PromotionsFrontGroupsListRow").path("properties");
		assertEquals(26, row.size(), "装配器 24 键 + goods_name + activity_status");
		assertTrue(row.has("goods_name") && row.has("activity_status"));
		assertEquals(3, row.path("activity_status").path("enum").size());
		assertEquals(2, row.path("show_status").path("enum").size(), "仅 nostart/noend");
		assertTrue(row.path("show_status").path("description").asText().contains("含已结束"));
		assertTrue(row.path("goods_name").path("description").asText().contains("无效商品"));
		assertTrue(row.path("act_name").path("description").asText().contains("等值匹配"));
		assertTrue(row.path("disabled").path("description").asText().contains("恒 false"));
		assertTrue(row.path("items").path("description").asText().contains("恒非空"));
		assertTrue(row.path("items").path("items").path("$ref").asText()
				.endsWith("PromotionsFrontGroupsListItem"));
		assertEquals(6, schemas.path("PromotionsFrontGroupsListItem").path("properties").size());
		assertEquals(
				2, schemas.path("PromotionsFrontGroupsListBizFailData").path("properties").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("responses").path("400").isMissingNode(), "本方法不抛 BadRequest");
		assertTrue(op.path("responses").path("403").isMissingNode(), "@FrontNoAuth 不校验禁用");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertTrue(op.path("description").asText().contains("不传（null）→ 不加任何时间过滤"));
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