package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.api.front.v1.MessageController;
import cn.shopex.ecshopx.wsugc.service.message.FrontUgcMessageDashboardService;
import cn.shopex.ecshopx.wsugc.service.message.FrontUgcMessageDetailService;
import cn.shopex.ecshopx.wsugc.service.message.FrontUgcMessageListService;
import cn.shopex.ecshopx.wsugc.service.message.FrontUgcMessageMarkReadService;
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
 * ECX-11429 消息桌面（GET /api/v1/h5app/wxapp/ugc/message/dashboard）：live /v3/api-docs/front 校验
 * 类级 @FrontAuth → FrontToken、无入参、data 2 键（dashboard_info 恒 null）、
 * message_info 5 类型分组、消息行 11 键。
 */
@SpringBootTest(
		classes = WsugcFrontMessageDashboardSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WsugcFrontMessageDashboardSpecTest {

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
		MessageController wsugcFrontV1Message() {
			return new MessageController(
					Mockito.mock(FrontUgcMessageMarkReadService.class),
					Mockito.mock(FrontUgcMessageDashboardService.class),
					Mockito.mock(FrontUgcMessageDetailService.class),
					Mockito.mock(FrontUgcMessageListService.class),
					Mockito.mock(H5BearerJwtClaimsService.class),
					Mockito.mock(Environment.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wsugcFrontMessageDashboardOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/ugc/message/dashboard").path("get");
		assertFalse(op.isMissingNode(), "消息桌面 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.message.dashboard", op.path("operationId").asText());
		assertEquals("消息桌面", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-UGC消息"));
		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"));
		assertTrue(op.path("requestBody").isMissingNode());
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").size() == 0, "无入参");

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("WsugcFrontMessageDashboardSuccessEnvelope").path("properties")));
		JsonNode data = schemas.path("WsugcFrontMessageDashboardData").path("properties");
		assertEquals(Set.of("dashboard_info", "message_info"), fieldNames(data));
		assertTrue(data.path("dashboard_info").path("description").asText().contains("恒 null"));
		assertEquals(
				"#/components/schemas/WsugcFrontMessageDashboardGroup",
				data.path("message_info").path("items").path("$ref").asText());

		JsonNode group = schemas.path("WsugcFrontMessageDashboardGroup").path("properties");
		assertEquals(Set.of("type", "unread_nums", "recent_message"), fieldNames(group));
		assertEquals(5, group.path("type").path("enum").size(), "5 种消息类型");
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("WsugcFrontMessageDashboardRecent").path("properties")));
		JsonNode row = schemas.path("WsugcFrontMessageDashboardRow").path("properties");
		assertEquals(11, row.size());
		assertEquals("string", row.path("message_id").path("type").asText(), "ID 为字符串");
		assertEquals("integer", row.path("created").path("type").asText(), "created 为数值");
		assertTrue(row.has("created_text") && row.has("created_moment"));

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(3, ok.path("examples").size());
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("message_info 恒 5 元素"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的消息详情（2053）：message_info 三形态 + 条件嵌入
		JsonNode dtOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/message/detail").path("get");
		assertFalse(dtOp.isMissingNode(), "消息详情 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.message.detail", dtOp.path("operationId").asText());
		assertEquals("消息详情", dtOp.path("summary").asText());
		assertTrue(dtOp.path("security").get(0).has("FrontToken"));
		assertTrue(dtOp.path("requestBody").isMissingNode());
		assertEquals(1, dtOp.path("parameters").size());
		assertEquals("message_id", dtOp.path("parameters").get(0).path("name").asText());
		assertFalse(dtOp.path("parameters").get(0).path("required").asBoolean(), "缺省返回 null 而非报错");

		assertEquals(
				Set.of("message_info"),
				fieldNames(schemas.path("WsugcFrontMessageDetailData").path("properties")));
		JsonNode mi = schemas.path("WsugcFrontMessageDetailData").path("properties").path("message_info");
		assertEquals(2, mi.path("oneOf").size(), "格式化行 或 原始列行（另有 null）");
		assertTrue(mi.path("description").asText().contains("null"));
		JsonNode dtRow = schemas.path("WsugcFrontMessageDetailRow").path("properties");
		assertEquals(22, dtRow.size(), "18 固定 + 3 条件嵌入 + 列表专属 mutal_follow");
		assertTrue(dtRow.has("from_userInfo") && dtRow.has("postInfo") && dtRow.has("commentInfo"));
		assertTrue(dtRow.path("mutal_follow").path("description").asText().contains("消息详情端点不输出该键"),
				"共享 schema 中该键须标注仅列表出现");
		assertEquals("boolean", dtRow.path("hasread").path("type").asText());
		assertEquals(
				16, schemas.path("WsugcFrontMessageDetailRawRow").path("properties").size());
		assertFalse(schemas.path("WsugcFrontMessageDetailRawRow").path("properties").has("created_text"),
				"原始列形态无展示派生键");

		JsonNode dtOk = dtOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, dtOk.path("schema").path("oneOf").size());
		assertEquals(3, dtOk.path("examples").size());
		assertTrue(dtOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(dtOp.path("responses").path("401").isMissingNode());
		assertFalse(dtOp.path("responses").path("403").isMissingNode());
		assertFalse(dtOp.path("responses").path("500").isMissingNode());
		assertTrue(dtOp.path("description").asText().contains("不标记已读"));
		assertFalse(dtOp.toString().contains("additionalProp"));

		// 同控制器的消息列表（2054）：data 双形态 + type 决定行内追加键
		JsonNode mlOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/message/list").path("get");
		assertFalse(mlOp.isMissingNode(), "消息列表 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.message.list", mlOp.path("operationId").asText());
		assertEquals("消息列表", mlOp.path("summary").asText());
		assertTrue(mlOp.path("security").get(0).has("FrontToken"));
		assertTrue(mlOp.path("requestBody").isMissingNode());

		Set<String> mlQuery = new LinkedHashSet<>();
		for (JsonNode p : mlOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			mlQuery.add(p.path("name").asText());
			switch (p.path("name").asText()) {
				case "page" -> assertEquals("1", p.path("schema").path("default").asText());
				case "pageSize" -> {
					assertEquals("30", p.path("schema").path("default").asText());
					assertTrue(p.path("description").asText().contains("无上限截断"));
				}
				case "type" -> assertEquals(5, p.path("schema").path("enum").size());
				case "sort" -> assertTrue(p.path("description").asText().contains("created 恒倒序"));
				default -> { }
			}
		}
		assertEquals(Set.of("page", "pageSize", "type", "sort"), mlQuery);

		JsonNode mlData = schemas.path("WsugcFrontMessageListSuccessEnvelope").path("properties").path("data");
		assertEquals(2, mlData.path("oneOf").size(), "分页对象 或 空数组");
		assertEquals(
				Set.of("list", "total_count"),
				fieldNames(schemas.path("WsugcFrontMessageListData").path("properties")));
		assertEquals(
				"#/components/schemas/WsugcFrontMessageDetailRow",
				schemas.path("WsugcFrontMessageListData").path("properties")
						.path("list").path("items").path("$ref").asText(),
				"复用消息详情格式化行");

		JsonNode mlOk = mlOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, mlOk.path("schema").path("oneOf").size());
		assertEquals(4, mlOk.path("examples").size());
		assertTrue(mlOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(mlOp.path("responses").path("401").isMissingNode());
		assertFalse(mlOp.path("responses").path("403").isMissingNode());
		assertFalse(mlOp.path("responses").path("500").isMissingNode());
		assertTrue(mlOp.path("description").asText().contains("type=followerUser 追加 mutal_follow"));
		assertFalse(mlOp.toString().contains("additionalProp"));

		// 同控制器的设置已读（2055）：hasread 整数 1，无 company 条件的批量 UPDATE
		JsonNode mrOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/message/setTohasRead").path("post");
		assertFalse(mrOp.isMissingNode(), "设置已读 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.message.settohasread", mrOp.path("operationId").asText());
		assertEquals("设置已读", mrOp.path("summary").asText());
		assertTrue(mrOp.path("security").get(0).has("FrontToken"));

		JsonNode mrRb = mrOp.path("requestBody");
		assertFalse(mrRb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertEquals(Set.of("application/json"), fieldNames(mrRb.path("content")));
		assertEquals(
				Set.of("type", "user_id"),
				fieldNames(schemas.path("WsugcFrontMessageMarkReadBody").path("properties")));
		Set<String> mrQuery = new LinkedHashSet<>();
		for (JsonNode p : mrOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			mrQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("type", "user_id"), mrQuery);

		JsonNode mrData = schemas.path("WsugcFrontMessageMarkReadData").path("properties");
		assertEquals(Set.of("hasread", "message", "to_user_id", "type"), fieldNames(mrData));
		assertEquals("integer", mrData.path("hasread").path("type").asText(), "整数 1 而非布尔");
		assertEquals("设置已读成功", mrData.path("message").path("example").asText());
		assertEquals(
				"消息类型type不能为空",
				schemas.path("WsugcFrontMessageMarkReadBadRequestData").path("properties")
						.path("message").path("example").asText());

		JsonNode mrOk = mrOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, mrOk.path("schema").path("oneOf").size());
		assertEquals(2, mrOk.path("examples").size());
		assertTrue(mrOp.path("responses").path("400").isMissingNode(), "缺 type 为嵌入 400");
		assertFalse(mrOp.path("responses").path("401").isMissingNode(), "无会员为真实 401");
		assertFalse(mrOp.path("responses").path("403").isMissingNode());
		assertFalse(mrOp.path("responses").path("500").isMissingNode());
		assertTrue(mrOp.path("description").asText().contains("不带 company_id 条件"));
		assertFalse(mrOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}