package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.api.front.v1.CommentController;
import cn.shopex.ecshopx.wsugc.api.front.v1.SettingController;
import cn.shopex.ecshopx.wsugc.service.comment.FrontUgcCommentCreateService;
import cn.shopex.ecshopx.wsugc.service.comment.FrontUgcCommentDeleteService;
import cn.shopex.ecshopx.wsugc.service.comment.FrontUgcCommentLikeService;
import cn.shopex.ecshopx.wsugc.service.comment.FrontUgcCommentListService;
import cn.shopex.ecshopx.wsugc.service.setting.UgcSettingListReadService;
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
 * ECX-11429 pullfeed（GET /api/v1/h5app/wxapp/mps/pullfeed）：live /v3/api-docs/front 校验
 * **空实现占位端点** —— 无入参、无响应体、security=[]（类级 @FrontNoAuth）。
 */
@SpringBootTest(
		classes = WsugcFrontPullfeedSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WsugcFrontPullfeedSpecTest {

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
		CommentController wsugcFrontV1Comment() {
			return new CommentController(
					Mockito.mock(FrontUgcCommentCreateService.class),
					Mockito.mock(FrontUgcCommentDeleteService.class),
					Mockito.mock(FrontUgcCommentLikeService.class),
					Mockito.mock(FrontUgcCommentListService.class),
					Mockito.mock(H5BearerJwtClaimsService.class),
					Mockito.mock(Environment.class));
		}

		@Bean
		SettingController wsugcFrontV1Setting() {
			return new SettingController(Mockito.mock(UgcSettingListReadService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wsugcFrontPullfeedOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/mps/pullfeed").path("get");
		assertFalse(op.isMissingNode(), "pullfeed GET operation 应存在");
		assertEquals("h5app.wxapp.mps.pullfeed", op.path("operationId").asText());
		assertEquals("pullfeed", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-UGC设置"));
		assertTrue(op.path("security").isArray());
		assertEquals(0, op.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(op.path("requestBody").isMissingNode());
		assertTrue(op.path("parameters").isMissingNode() || op.path("parameters").size() == 0, "无入参");

		JsonNode ok = op.path("responses").path("200");
		assertFalse(ok.isMissingNode());
		assertTrue(ok.path("content").isMissingNode(), "空实现无响应体");
		assertEquals(1, op.path("responses").size(), "占位端点只有 200");
		assertTrue(op.path("description").asText().contains("空实现占位端点"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同 bundle 的发表评论（2045）：@FrontAuth + CT 分支合并 + 24 键 data
		JsonNode ccOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/comment/create").path("post");
		assertFalse(ccOp.isMissingNode(), "发表评论 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.comment.create", ccOp.path("operationId").asText());
		assertEquals("发表评论", ccOp.path("summary").asText());
		assertTrue(ccOp.path("tags").toString().contains("H5-UGC评论"));
		assertTrue(ccOp.path("security").get(0).has("FrontToken"), "方法级 @FrontAuth → 分组默认");

		JsonNode ccRb = ccOp.path("requestBody");
		assertFalse(ccRb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertEquals(Set.of("application/json"), fieldNames(ccRb.path("content")));
		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("post_id", "content", "parent_comment_id", "reply_comment_id", "user_id"),
				fieldNames(schemas.path("WsugcFrontCommentCreateBody").path("properties")));

		Set<String> ccQuery = new LinkedHashSet<>();
		for (JsonNode p : ccOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			ccQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("post_id", "content", "parent_comment_id", "reply_comment_id"), ccQuery);

		JsonNode ccData = schemas.path("WsugcFrontCommentCreateData").path("properties");
		assertEquals(24, ccData.size(), "23 列 + message");
		assertEquals("string", ccData.path("comment_id").path("type").asText(), "ID 为十进制字符串");
		assertEquals("integer", ccData.path("post_id").path("type").asText());
		assertEquals("integer", ccData.path("disabled").path("type").asText(), "0/1 整数");
		assertEquals(3, ccData.path("status").path("enum").size());
		assertEquals(3, ccData.path("message").path("enum").size());
		assertEquals(
				7,
				schemas.path("WsugcFrontCommentCreateBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode ccOk = ccOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ccOk.path("schema").path("oneOf").size());
		assertEquals(4, ccOk.path("examples").size());
		assertTrue(ccOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(ccOp.path("responses").path("401").isMissingNode());
		assertFalse(ccOp.path("responses").path("403").isMissingNode());
		assertFalse(ccOp.path("responses").path("500").isMissingNode());
		assertTrue(ccOp.path("description").asText().contains("body 覆盖同名 query/form"));
		assertTrue(ccOp.path("description").asText().contains("msg_sec_check"));
		assertFalse(ccOp.toString().contains("additionalProp"));

		// 同控制器的删除评论（2046）：软删，data 23 键无 message
		JsonNode cdOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/comment/delete").path("post");
		assertFalse(cdOp.isMissingNode(), "删除评论 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.comment.delete", cdOp.path("operationId").asText());
		assertEquals("删除评论", cdOp.path("summary").asText());
		assertTrue(cdOp.path("security").get(0).has("FrontToken"));

		JsonNode cdRb = cdOp.path("requestBody");
		assertFalse(cdRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(cdRb.path("content")));
		assertEquals(
				Set.of("comment_id", "user_id"),
				fieldNames(schemas.path("WsugcFrontCommentDeleteBody").path("properties")));
		assertEquals(1, cdOp.path("parameters").size());
		assertEquals("comment_id", cdOp.path("parameters").get(0).path("name").asText());

		JsonNode cdData = schemas.path("WsugcFrontCommentDeleteData").path("properties");
		assertEquals(23, cdData.size(), "23 列，无 message");
		assertFalse(cdData.has("message"));
		assertTrue(cdData.path("disabled").path("description").asText().contains("恒 1"));
		assertEquals(
				4,
				schemas.path("WsugcFrontCommentDeleteBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode cdOk = cdOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, cdOk.path("schema").path("oneOf").size());
		assertEquals(3, cdOk.path("examples").size());
		assertTrue(cdOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(cdOp.path("responses").path("401").isMissingNode());
		assertFalse(cdOp.path("responses").path("403").isMissingNode());
		assertFalse(cdOp.path("responses").path("500").isMissingNode());
		assertTrue(cdOp.path("description").asText().contains("只能删自己的评论"));
		assertTrue(cdOp.path("description").asText().contains("软删"));
		assertFalse(cdOp.toString().contains("additionalProp"));

		// 同控制器的评论点赞（2047）：like/unlike 切换，data 2 键
		JsonNode clOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/comment/like").path("post");
		assertFalse(clOp.isMissingNode(), "评论点赞 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.comment.like", clOp.path("operationId").asText());
		assertEquals("评论点赞", clOp.path("summary").asText());
		assertTrue(clOp.path("security").get(0).has("FrontToken"));

		JsonNode clRb = clOp.path("requestBody");
		assertFalse(clRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(clRb.path("content")));
		assertEquals(
				Set.of("post_id", "comment_id", "user_id"),
				fieldNames(schemas.path("WsugcFrontCommentLikeBody").path("properties")));
		Set<String> clQuery = new LinkedHashSet<>();
		for (JsonNode p : clOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			clQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("post_id", "comment_id"), clQuery);

		JsonNode clData = schemas.path("WsugcFrontCommentLikeData").path("properties");
		assertEquals(Set.of("action", "likes"), fieldNames(clData));
		assertEquals(2, clData.path("action").path("enum").size());
		assertEquals("integer", clData.path("likes").path("type").asText());
		assertEquals("int64", clData.path("likes").path("format").asText());
		assertEquals(
				6,
				schemas.path("WsugcFrontCommentLikeBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode clOk = clOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, clOk.path("schema").path("oneOf").size());
		assertEquals(4, clOk.path("examples").size());
		assertTrue(clOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(clOp.path("responses").path("401").isMissingNode());
		assertFalse(clOp.path("responses").path("403").isMissingNode());
		assertFalse(clOp.path("responses").path("500").isMissingNode());
		assertTrue(clOp.path("description").asText().contains("切换语义"));
		assertTrue(clOp.path("description").asText().contains("不校验 post_id 与评论是否匹配"));
		assertFalse(clOp.toString().contains("additionalProp"));

		// 同控制器的评论列表免登（2048）：security=[]，data 3 键 + 子回复
		JsonNode lsOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/comment/list").path("get");
		assertFalse(lsOp.isMissingNode(), "评论列表 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.comment.list", lsOp.path("operationId").asText());
		assertEquals("评论列表免登", lsOp.path("summary").asText());
		assertEquals(0, lsOp.path("security").size(), "方法级 @FrontNoAuth → security=[]");
		assertTrue(lsOp.path("requestBody").isMissingNode());

		Set<String> lsQuery = new LinkedHashSet<>();
		Set<String> lsRequired = new LinkedHashSet<>();
		for (JsonNode p : lsOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			lsQuery.add(p.path("name").asText());
			if (p.path("required").asBoolean()) {
				lsRequired.add(p.path("name").asText());
			}
			switch (p.path("name").asText()) {
				case "page_no" -> assertEquals("1", p.path("schema").path("default").asText());
				case "page_size" -> {
					assertEquals("20", p.path("schema").path("default").asText());
					assertTrue(p.path("description").asText().contains("1..50"));
				}
				case "parent_comment_id" -> assertEquals("0", p.path("schema").path("default").asText());
				default -> { }
			}
		}
		assertEquals(Set.of("post_id", "parent_comment_id", "page_no", "page_size", "user_id"), lsQuery);
		assertEquals(Set.of("post_id"), lsRequired);

		assertEquals(
				Set.of("list", "pager", "total_count"),
				fieldNames(schemas.path("WsugcFrontCommentListData").path("properties")));
		assertEquals(
				Set.of("count", "page_no", "page_size"),
				fieldNames(schemas.path("WsugcFrontCommentListPager").path("properties")));
		JsonNode lsRow = schemas.path("WsugcFrontCommentListRow").path("properties");
		assertEquals(18, lsRow.size(), "9 基础 + 8 富化/条件 + child");
		assertEquals("string", lsRow.path("created").path("type").asText(), "created 为相对时间文本");
		assertTrue(lsRow.path("created_text").path("description").asText().contains("条件键"));
		assertEquals(
				"#/components/schemas/WsugcFrontCommentListChildRow",
				lsRow.path("child").path("items").path("$ref").asText());
		assertEquals(
				Set.of("nickanme", "headimgurl"),
				fieldNames(schemas.path("WsugcFrontCommentListUserInfo").path("properties")),
				"原拼写 nickanme");
		JsonNode lsChild = schemas.path("WsugcFrontCommentListChildRow").path("properties");
		assertEquals(13, lsChild.size());
		assertFalse(lsChild.has("status"), "子行无 status");
		assertFalse(lsChild.has("userInfo"), "子行无 userInfo");

		JsonNode lsOk = lsOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, lsOk.path("schema").path("oneOf").size());
		assertEquals(3, lsOk.path("examples").size());
		assertTrue(lsOp.path("responses").path("401").isMissingNode(), "免登不产生 401");
		assertTrue(lsOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(lsOp.path("responses").path("500").isMissingNode());
		assertTrue(lsOp.path("description").asText().contains("最多 2 条子回复"));
		assertFalse(lsOp.toString().contains("additionalProp"));

		// 同控制器的 UGC 设置（2062）：company 回落 1，data 键值 Map 或 []
		JsonNode usOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/post/setting").path("get");
		assertFalse(usOp.isMissingNode(), "UGC 设置 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.post.setting", usOp.path("operationId").asText());
		assertEquals("UGC设置", usOp.path("summary").asText());
		assertEquals(0, usOp.path("security").size(), "@FrontNoAuth → security=[]");
		assertTrue(usOp.path("requestBody").isMissingNode());
		assertEquals(1, usOp.path("parameters").size());
		assertEquals("type", usOp.path("parameters").get(0).path("name").asText());

		JsonNode usData = schemas.path("WsugcFrontUgcSettingSuccessEnvelope").path("properties").path("data");
		assertEquals(2, usData.path("oneOf").size(), "键值 Map 或 空数组");
		assertTrue(usData.path("example").has("point.post.refuse.get_once"),
				"点号键名须在样例中体现");
		JsonNode usKeys = schemas.path("WsugcFrontUgcSettingData").path("properties");
		assertTrue(usKeys.has("point_enable") && usKeys.has("contentCheck_url"));
		assertEquals("string", usKeys.path("point_enable").path("type").asText(), "值恒字符串");

		JsonNode usOk = usOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(usOk.path("schema").path("$ref").asText().endsWith("WsugcFrontUgcSettingSuccessEnvelope"));
		assertEquals(2, usOk.path("examples").size());
		assertTrue(usOp.path("responses").path("401").isMissingNode(), "company 回落 1，不产生 401");
		assertTrue(usOp.path("responses").path("422").isMissingNode());
		assertFalse(usOp.path("responses").path("500").isMissingNode());
		assertTrue(usOp.path("description").asText().contains("否则回落 1"));
		assertFalse(usOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}