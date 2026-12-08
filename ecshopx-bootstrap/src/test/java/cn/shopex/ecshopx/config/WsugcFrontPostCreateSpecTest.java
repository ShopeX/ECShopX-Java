package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.api.front.v1.PostController;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostCreateService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostDeleteService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostDetailEmbedService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostFavoriteService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostLikeService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostListService;
import cn.shopex.ecshopx.wsugc.service.post.FrontUgcPostShareService;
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
 * ECX-11429 发布笔记（POST /api/v1/h5app/wxapp/ugc/post/create）：live /v3/api-docs/front 校验
 * 类级 @FrontAuth → FrontToken、白名单 19 键请求体、data 43 键（含 message 四态）、
 * 草稿免校验与 is_top 恒 0 等实证结论。
 */
@SpringBootTest(
		classes = WsugcFrontPostCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WsugcFrontPostCreateSpecTest {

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
		PostController wsugcFrontV1Post() {
			return new PostController(
					Mockito.mock(FrontUgcPostFavoriteService.class),
					Mockito.mock(FrontUgcPostLikeService.class),
					Mockito.mock(FrontUgcPostShareService.class),
					Mockito.mock(FrontUgcPostDetailEmbedService.class),
					Mockito.mock(FrontUgcPostListService.class),
					Mockito.mock(FrontUgcPostDeleteService.class),
					Mockito.mock(FrontUgcPostCreateService.class),
					Mockito.mock(H5BearerJwtClaimsService.class),
					Mockito.mock(MemberAccountService.class),
					new ObjectMapper(),
					Mockito.mock(Environment.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wsugcFrontPostCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/ugc/post/create").path("post");
		assertFalse(op.isMissingNode(), "发布笔记 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.post.create", op.path("operationId").asText());
		assertEquals("发布笔记", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-UGC笔记"));
		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"));

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertEquals(Set.of("application/json"), fieldNames(rb.path("content")));
		assertEquals(3, rb.path("content").path("application/json").path("examples").size());

		JsonNode schemas = root.path("components").path("schemas");
		JsonNode body = schemas.path("WsugcFrontPostCreateBody").path("properties");
		assertEquals(19, body.size(), "白名单 19 键");
		assertTrue(body.has("post_id") && body.has("is_draft") && body.has("image_path"));
		assertTrue(body.path("is_top").path("description").asText().contains("强制写入 0"));

		Set<String> query = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			query.add(p.path("name").asText());
		}
		assertEquals(Set.of("post_id", "is_draft", "title", "cover"), query);

		JsonNode data = schemas.path("WsugcFrontPostCreateData").path("properties");
		assertEquals(43, data.size(), "42 列 + message");
		assertEquals(4, data.path("message").path("enum").size());
		assertTrue(data.path("share_nums").path("description").asText().contains("归一为 null"));
		assertEquals(
				8,
				schemas.path("WsugcFrontPostCreateBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("无 local 兜底"));
		assertTrue(op.path("description").asText().contains("is_top 恒写 0"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的删除笔记（2057）：标量/批量双形态，软删不校验行数
		JsonNode pdOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/post/delete").path("post");
		assertFalse(pdOp.isMissingNode(), "删除笔记 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.post.delete", pdOp.path("operationId").asText());
		assertEquals("删除笔记", pdOp.path("summary").asText());
		assertTrue(pdOp.path("security").get(0).has("FrontToken"));

		JsonNode pdRb = pdOp.path("requestBody");
		assertFalse(pdRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(pdRb.path("content")));
		assertEquals(2, pdRb.path("content").path("application/json").path("examples").size());
		assertEquals(
				Set.of("post_id", "user_id"),
				fieldNames(schemas.path("WsugcFrontPostDeleteBody").path("properties")));
		Set<String> pdQuery = new LinkedHashSet<>();
		for (JsonNode p : pdOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			pdQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("post_id", "user_id"), pdQuery);

		JsonNode pdData = schemas.path("WsugcFrontPostDeleteData").path("properties");
		assertEquals(Set.of("post_id", "message"), fieldNames(pdData));
		assertEquals(2, pdData.path("post_id").path("oneOf").size(), "标量数值 或 数组");
		assertEquals("删除成功", pdData.path("message").path("example").asText());
		assertTrue(schemas.path("WsugcFrontPostDeleteBizFailData").path("properties")
				.path("message").path("description").asText().contains("不属于您"));

		JsonNode pdOk = pdOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, pdOk.path("schema").path("oneOf").size());
		assertEquals(4, pdOk.path("examples").size());
		assertTrue(pdOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(pdOp.path("responses").path("401").isMissingNode(), "无会员为真实 401");
		assertFalse(pdOp.path("responses").path("403").isMissingNode());
		assertFalse(pdOp.path("responses").path("500").isMissingNode());
		assertTrue(pdOp.path("description").asText().contains("不校验影响行数"));
		assertTrue(pdOp.path("description").asText().contains("查不到的 ID 被忽略"));
		assertFalse(pdOp.toString().contains("additionalProp"));

		// 同控制器的笔记详情免登（2058）：security=[]，post_info 三形态
		JsonNode ptOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/post/detail").path("get");
		assertFalse(ptOp.isMissingNode(), "笔记详情 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.post.detail", ptOp.path("operationId").asText());
		assertEquals("笔记详情免登", ptOp.path("summary").asText());
		assertEquals(0, ptOp.path("security").size(), "方法级 @FrontNoAuth → security=[]");
		assertTrue(ptOp.path("requestBody").isMissingNode());
		assertEquals(1, ptOp.path("parameters").size());
		assertEquals("post_id", ptOp.path("parameters").get(0).path("name").asText());

		assertEquals(
				Set.of("post_info"),
				fieldNames(schemas.path("WsugcFrontPostDetailData").path("properties")));
		JsonNode pi = schemas.path("WsugcFrontPostDetailData").path("properties").path("post_info");
		assertEquals(2, pi.path("oneOf").size(), "详情形态 或 原始行（另有 null）");
		JsonNode info = schemas.path("WsugcFrontPostDetailInfo").path("properties");
		assertFalse(info.has("mobile"), "详情形态移除 mobile");
		assertFalse(info.has("ip"), "详情形态移除 ip");
		assertTrue(info.has("topics_origin") && info.has("badges_origin"));
		assertTrue(info.has("user_id_auth") && info.has("favorite_nums"));
		assertEquals("string", info.path("ai_verify_time").path("type").asText(), "审核时间转字符串");
		assertTrue(info.path("ai_refuse_reason").path("description").asText().contains("被移除"));

		JsonNode ptOk = ptOp.path("responses").path("200").path("content").path("application/json");
		assertTrue(ptOk.path("schema").path("$ref").asText().endsWith("WsugcFrontPostDetailSuccessEnvelope"));
		assertEquals(2, ptOk.path("examples").size());
		assertFalse(ptOp.path("responses").path("401").isMissingNode(), "company 缺失为真实 401");
		assertTrue(ptOp.path("responses").path("403").isMissingNode(), "免登不校验禁用");
		assertFalse(ptOp.path("responses").path("500").isMissingNode());
		assertTrue(ptOp.path("description").asText().contains("非数字 → 原样参与 SQL 比较"));
		assertFalse(ptOp.toString().contains("additionalProp"));

		// 同控制器的笔记收藏（2059）：security=[]，无会员是 422 而非 401
		JsonNode pfOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/post/favorite").path("post");
		assertFalse(pfOp.isMissingNode(), "笔记收藏 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.post.favorite", pfOp.path("operationId").asText());
		assertEquals("笔记收藏", pfOp.path("summary").asText());
		assertEquals(0, pfOp.path("security").size(), "方法级 @FrontNoAuth → security=[]");

		JsonNode pfRb = pfOp.path("requestBody");
		assertFalse(pfRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(pfRb.path("content")));
		assertEquals(
				Set.of("post_id", "user_id"),
				fieldNames(schemas.path("WsugcFrontPostFavoriteBody").path("properties")));
		Set<String> pfQuery = new LinkedHashSet<>();
		for (JsonNode p : pfOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			pfQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("post_id", "user_id"), pfQuery);

		JsonNode pfData = schemas.path("WsugcFrontPostFavoriteData").path("properties");
		assertEquals(Set.of("action", "likes"), fieldNames(pfData));
		assertEquals(2, pfData.path("action").path("enum").size());
		assertTrue(pfData.path("likes").path("description").asText().contains("有效收藏总数"));
		assertEquals(
				5,
				schemas.path("WsugcFrontPostFavoriteBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode pfOk = pfOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, pfOk.path("schema").path("oneOf").size());
		assertEquals(4, pfOk.path("examples").size());
		assertTrue(pfOp.path("responses").path("401").isMissingNode(), "无会员为嵌入 422 而非 401");
		assertTrue(pfOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(pfOp.path("responses").path("403").isMissingNode(), "有 claims 且禁用才 403");
		assertFalse(pfOp.path("responses").path("500").isMissingNode());
		assertTrue(pfOp.path("description").asText().contains("不是 401"));
		assertFalse(pfOp.toString().contains("additionalProp"));

		// 同控制器的笔记点赞（2060）：@FrontAuth，company 也参与校验
		JsonNode plOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/post/like").path("post");
		assertFalse(plOp.isMissingNode(), "笔记点赞 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.post.like", plOp.path("operationId").asText());
		assertEquals("笔记点赞", plOp.path("summary").asText());
		assertTrue(plOp.path("security").get(0).has("FrontToken"), "方法级 @FrontAuth → 分组默认");

		JsonNode plRb = plOp.path("requestBody");
		assertFalse(plRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(plRb.path("content")));
		assertEquals(
				Set.of("post_id", "user_id"),
				fieldNames(schemas.path("WsugcFrontPostLikeBody").path("properties")));
		Set<String> plQuery = new LinkedHashSet<>();
		for (JsonNode p : plOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			plQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("post_id", "user_id"), plQuery);

		JsonNode plData = schemas.path("WsugcFrontPostLikeData").path("properties");
		assertEquals(Set.of("action", "likes"), fieldNames(plData));
		assertEquals(2, plData.path("action").path("enum").size());
		assertEquals("int64", plData.path("likes").path("format").asText());
		assertEquals(
				5,
				schemas.path("WsugcFrontPostLikeBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode plOk = plOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, plOk.path("schema").path("oneOf").size());
		assertEquals(4, plOk.path("examples").size());
		assertTrue(plOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(plOp.path("responses").path("401").isMissingNode());
		assertFalse(plOp.path("responses").path("403").isMissingNode());
		assertFalse(plOp.path("responses").path("500").isMissingNode());
		assertTrue(plOp.path("description").asText().contains("company 也参与校验"));
		assertTrue(plOp.path("description").asText().contains("回写 post.likes"));
		assertFalse(plOp.toString().contains("additionalProp"));

		// 同控制器的笔记列表免登（2061）：int 绑定真实 400 + sort 白名单 422
		JsonNode psOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/post/list").path("get");
		assertFalse(psOp.isMissingNode(), "笔记列表 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.post.list", psOp.path("operationId").asText());
		assertEquals("笔记列表免登", psOp.path("summary").asText());
		assertEquals(0, psOp.path("security").size(), "方法级 @FrontNoAuth → security=[]");
		assertTrue(psOp.path("requestBody").isMissingNode());

		Set<String> psQuery = new LinkedHashSet<>();
		for (JsonNode p : psOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			psQuery.add(p.path("name").asText());
			switch (p.path("name").asText()) {
				case "page" -> assertEquals("integer", p.path("schema").path("type").asText());
				case "pageSize" -> assertEquals("30", p.path("schema").path("default").asText());
				case "topics" -> assertEquals("array", p.path("schema").path("type").asText());
				case "sort" -> assertEquals(2, p.path("schema").path("enum").size());
				case "searchType" -> assertEquals(2, p.path("schema").path("enum").size());
				default -> { }
			}
		}
		assertEquals(
				Set.of("page", "pageSize", "source", "content", "topics", "user_id", "is_draft",
						"searchType", "sort"),
				psQuery);

		JsonNode psData = schemas.path("WsugcFrontPostListSuccessEnvelope").path("properties").path("data");
		assertEquals(2, psData.path("oneOf").size(), "分页对象 或 空数组");
		assertEquals(
				Set.of("list", "total_count"),
				fieldNames(schemas.path("WsugcFrontPostListData").path("properties")));
		assertEquals(
				"#/components/schemas/WsugcFrontPostDetailInfo",
				schemas.path("WsugcFrontPostListData").path("properties")
						.path("list").path("items").path("$ref").asText(),
				"复用详情行 schema");
		assertEquals(
				"排序不合法",
				schemas.path("WsugcFrontPostListBizFailData").path("properties")
						.path("message").path("example").asText());

		JsonNode psOk = psOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, psOk.path("schema").path("oneOf").size());
		assertEquals(3, psOk.path("examples").size());
		assertFalse(psOp.path("responses").path("400").isMissingNode(), "int 绑定有真实 400");
		assertTrue(psOp.path("responses").path("422").isMissingNode(), "sort 非法为嵌入 422");
		assertFalse(psOp.path("responses").path("401").isMissingNode());
		assertFalse(psOp.path("responses").path("500").isMissingNode());
		assertTrue(psOp.path("description").asText().contains("只 select 13 列"));
		assertFalse(psOp.toString().contains("additionalProp"));

		// 同控制器的分享笔记（2063）：非切换语义，post_id 原样回显
		JsonNode shOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/post/share").path("post");
		assertFalse(shOp.isMissingNode(), "分享笔记 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.post.share", shOp.path("operationId").asText());
		assertEquals("分享笔记", shOp.path("summary").asText());
		assertTrue(shOp.path("security").get(0).has("FrontToken"));

		JsonNode shRb = shOp.path("requestBody");
		assertFalse(shRb.isMissingNode());
		assertEquals(Set.of("application/json"), fieldNames(shRb.path("content")));
		assertEquals(
				Set.of("post_id", "user_id"),
				fieldNames(schemas.path("WsugcFrontPostShareBody").path("properties")));
		Set<String> shQuery = new LinkedHashSet<>();
		for (JsonNode p : shOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			shQuery.add(p.path("name").asText());
		}
		assertEquals(Set.of("post_id", "user_id"), shQuery);

		JsonNode shData = schemas.path("WsugcFrontPostShareData").path("properties");
		assertEquals(
				Set.of("post_id", "user_id", "company_id", "share_nums", "message"), fieldNames(shData));
		assertTrue(shData.path("post_id").path("description").asText().contains("原样回显入参"));
		assertEquals("分享成功", shData.path("message").path("example").asText());
		assertEquals(
				3,
				schemas.path("WsugcFrontPostShareBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode shOk = shOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, shOk.path("schema").path("oneOf").size());
		assertEquals(4, shOk.path("examples").size());
		assertTrue(shOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(shOp.path("responses").path("401").isMissingNode());
		assertFalse(shOp.path("responses").path("403").isMissingNode());
		assertFalse(shOp.path("responses").path("500").isMissingNode());
		assertTrue(shOp.path("description").asText().contains("不去重、不可取消"));
		assertTrue(shOp.path("description").asText().contains("ugc_share"));
		assertFalse(shOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}