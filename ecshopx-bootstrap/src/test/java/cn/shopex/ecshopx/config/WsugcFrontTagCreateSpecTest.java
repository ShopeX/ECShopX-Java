package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.api.front.v1.TagController;
import cn.shopex.ecshopx.wsugc.service.tag.FrontUgcTagCreateService;
import cn.shopex.ecshopx.wsugc.service.tag.FrontUgcTagListService;
import cn.shopex.ecshopx.wsugc.service.tag.TagDetailService;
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
import org.springframework.core.env.Environment;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ECX-11429 创建图片标签（POST /api/v1/h5app/wxapp/ugc/tag/create）：live /v3/api-docs/front 校验
 * 方法级 @FrontAuth → FrontToken、三键白名单请求体、data 16 键（source/operator_id 恒 null、无 mobile）、
 * 同名判定为全表计数。
 */
@SpringBootTest(
		classes = WsugcFrontTagCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WsugcFrontTagCreateSpecTest {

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
		TagController wsugcFrontV1Tag() {
			return new TagController(
					Mockito.mock(FrontUgcTagCreateService.class),
					Mockito.mock(TagDetailService.class),
					Mockito.mock(FrontUgcTagListService.class),
					Mockito.mock(H5BearerJwtClaimsService.class),
					Mockito.mock(Environment.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wsugcFrontTagCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/ugc/tag/create").path("post");
		assertFalse(op.isMissingNode(), "创建图片标签 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.tag.create", op.path("operationId").asText());
		assertEquals("创建图片标签", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-UGC图片标签"));
		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"));

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertEquals(Set.of("application/json"), fieldNames(rb.path("content")));

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("tag_name", "tag_id", "user_id"),
				fieldNames(schemas.path("WsugcFrontTagCreateBody").path("properties")));
		assertTrue(schemas.path("WsugcFrontTagCreateBody").path("properties")
				.path("tag_id").path("description").asText().contains("服务侧不读取"));

		Set<String> query = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			query.add(p.path("name").asText());
		}
		assertEquals(Set.of("tag_name", "tag_id", "user_id"), query);

		JsonNode data = schemas.path("WsugcFrontTagCreateData").path("properties");
		assertEquals(16, data.size());
		assertFalse(data.has("mobile"), "成功响应不返回 mobile");
		assertTrue(data.path("source").path("description").asText().contains("恒 null"));
		assertTrue(data.path("operator_id").path("description").asText().contains("恒 null"));
		assertEquals("integer", data.path("user_id").path("type").asText(), "user_id 输出 int");
		assertEquals(3, data.path("message").path("enum").size());
		assertEquals(3, data.path("status").path("enum").size());
		assertEquals(
				3,
				schemas.path("WsugcFrontTagCreateBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("全表计数（不带 company_id）"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的标签详情（2065）：security=[]，tag_info 可为 null
		JsonNode tdOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/tag/detail").path("get");
		assertFalse(tdOp.isMissingNode(), "标签详情 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.tag.detail", tdOp.path("operationId").asText());
		assertEquals("标签详情", tdOp.path("summary").asText());
		assertEquals(0, tdOp.path("security").size(), "方法级 @FrontNoAuth → security=[]");
		assertTrue(tdOp.path("requestBody").isMissingNode());
		assertEquals(1, tdOp.path("parameters").size());
		assertEquals("tag_id", tdOp.path("parameters").get(0).path("name").asText());
		assertTrue(tdOp.path("parameters").get(0).path("description").asText().contains("查 -1"));

		assertEquals(
				Set.of("tag_info"),
				fieldNames(schemas.path("WsugcFrontTagDetailData").path("properties")));
		JsonNode info = schemas.path("WsugcFrontTagDetailInfo").path("properties");
		assertEquals(20, info.size(), "16 基础 + created_text/updated_text/status_text/userInfo");
		assertTrue(info.path("updated_text").path("description").asText().contains("同值"));
		assertTrue(info.path("manual_verify_time").path("description").asText().contains("文本"));
		assertTrue(info.path("mobile").path("description").asText().contains("被移除"));
		assertTrue(info.path("ai_verify_time").path("description").asText().contains("字符串"));

		JsonNode tdOk = tdOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(tdOk.path("schema").path("$ref").asText().endsWith("WsugcFrontTagDetailSuccessEnvelope"));
		assertEquals(2, tdOk.path("examples").size());
		assertFalse(tdOp.path("responses").path("401").isMissingNode(), "company 缺失为真实 401");
		assertTrue(tdOp.path("responses").path("403").isMissingNode(), "免登不校验禁用");
		assertFalse(tdOp.path("responses").path("500").isMissingNode());
		assertTrue(tdOp.path("description").asText().contains("非数字 → 查 tag_id=-1"));
		assertFalse(tdOp.toString().contains("additionalProp"));

		// 同控制器的标签列表（2066）：security=[]，data 双形态，mobile 恒在
		JsonNode tlOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/tag/list").path("get");
		assertFalse(tlOp.isMissingNode(), "标签列表 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.tag.list", tlOp.path("operationId").asText());
		assertEquals("标签列表", tlOp.path("summary").asText());
		assertEquals(0, tlOp.path("security").size(), "方法级 @FrontNoAuth → security=[]");
		assertTrue(tlOp.path("requestBody").isMissingNode());

		Set<String> tlQuery = new LinkedHashSet<>();
		for (JsonNode p : tlOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			tlQuery.add(p.path("name").asText());
			switch (p.path("name").asText()) {
				case "page" -> {
					assertEquals("integer", p.path("schema").path("type").asText());
					assertEquals("1", p.path("schema").path("default").asText());
				}
				case "pageSize" -> {
					assertEquals("integer", p.path("schema").path("type").asText());
					assertEquals("30", p.path("schema").path("default").asText());
					assertTrue(p.path("description").asText().contains("不分页"));
				}
				case "sort" -> assertTrue(p.path("description").asText().contains("静默回落"));
				default -> { }
			}
		}
		assertEquals(Set.of("page", "pageSize", "tag_name", "sort"), tlQuery);

		JsonNode tlData =
				schemas.path("WsugcFrontTagListSuccessEnvelope").path("properties").path("data");
		assertEquals(2, tlData.path("oneOf").size(), "分页对象 或 空数组");
		assertEquals(
				Set.of("list", "total_count"),
				fieldNames(schemas.path("WsugcFrontTagListData").path("properties")));
		assertEquals(
				"#/components/schemas/WsugcFrontTagListRow",
				schemas.path("WsugcFrontTagListData").path("properties")
						.path("list").path("items").path("$ref").asText());
		JsonNode row = schemas.path("WsugcFrontTagListRow").path("properties");
		assertEquals(21, row.size(), "16 基础 + created_text/updated_text/status_text/userInfo/rank");
		assertTrue(row.path("mobile").path("description").asText().contains("恒返回该键"));
		assertTrue(row.path("rank").path("description").asText().contains("仅传 tag_name"));
		assertTrue(row.path("status_text").path("description").asText().contains("审核通过"));
		assertTrue(row.path("updated_text").path("description").asText().contains("同值"));
		assertFalse(row.path("userInfo").path("description").asText().isEmpty());

		JsonNode tlOk = tlOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(tlOk.path("schema").path("$ref").asText().endsWith("WsugcFrontTagListSuccessEnvelope"));
		assertEquals(3, tlOk.path("examples").size());
		assertFalse(tlOp.path("responses").path("400").isMissingNode(), "int 绑定有真实 400");
		assertFalse(tlOp.path("responses").path("401").isMissingNode(), "company 缺失为真实 401");
		assertTrue(tlOp.path("responses").path("403").isMissingNode(), "免登不校验禁用");
		assertTrue(tlOp.path("responses").path("422").isMissingNode(), "sort 非法静默回落，无 422");
		assertFalse(tlOp.path("responses").path("500").isMissingNode());
		assertTrue(tlOp.path("description").asText().contains("enabled=1 且 status=1"));
		assertTrue(tlOp.path("description").asText().contains("前缀 LIKE"));
		assertTrue(tlOp.path("description").asText().contains("mobile 键恒在"));
		assertFalse(tlOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}