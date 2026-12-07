package cn.shopex.ecshopx.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.wsugc.api.front.v1.FollowerController;
import cn.shopex.ecshopx.wsugc.service.follower.FrontUgcFollowerCreateService;
import cn.shopex.ecshopx.wsugc.service.follower.FrontUgcFollowerListService;
import cn.shopex.ecshopx.wsugc.service.follower.FrontUgcFollowerStatService;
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
 * ECX-11429 关注取消关注（POST /api/v1/h5app/wxapp/ugc/follower/create）：live /v3/api-docs/front 校验
 * 类级 @FrontAuth → FrontToken、follow/unfollow 切换、data 2 键、
 * 缺 user_id 为嵌入 400、其余业务失败为嵌入 422。
 */
@SpringBootTest(
		classes = WsugcFrontFollowerCreateSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class WsugcFrontFollowerCreateSpecTest {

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
		FollowerController wsugcFrontV1Follower() {
			return new FollowerController(
					Mockito.mock(FrontUgcFollowerCreateService.class),
					Mockito.mock(H5BearerJwtClaimsService.class),
					Mockito.mock(Environment.class),
					Mockito.mock(FrontUgcFollowerListService.class),
					Mockito.mock(FrontUgcFollowerStatService.class));
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void wsugcFrontFollowerCreateOperationContract() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/front"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		JsonNode op = root.path("paths").path("/api/v1/h5app/wxapp/ugc/follower/create").path("post");
		assertFalse(op.isMissingNode(), "关注取消关注 POST operation 应存在");
		assertEquals("h5app.wxapp.ugc.follower.create", op.path("operationId").asText());
		assertEquals("关注取消关注", op.path("summary").asText());
		assertTrue(op.path("tags").toString().contains("H5-UGC关注"));
		assertTrue(op.path("security").isArray() && op.path("security").size() == 1);
		assertTrue(op.path("security").get(0).has("FrontToken"), "类级 @FrontAuth → 分组默认");

		JsonNode rb = op.path("requestBody");
		assertFalse(rb.isMissingNode(), "@FlexibleBody 须落到操作级 requestBody");
		assertFalse(rb.path("required").asBoolean());
		assertEquals(Set.of("application/json"), fieldNames(rb.path("content")));

		JsonNode schemas = root.path("components").path("schemas");
		assertEquals(
				Set.of("user_id", "follower_user_id"),
				fieldNames(schemas.path("WsugcFrontFollowerCreateBody").path("properties")));
		assertTrue(schemas.path("WsugcFrontFollowerCreateBody").path("properties")
				.path("user_id").path("description").asText().contains("被关注的博主"));

		Set<String> query = new LinkedHashSet<>();
		for (JsonNode p : op.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean());
			query.add(p.path("name").asText());
		}
		assertEquals(Set.of("user_id", "follower_user_id"), query);

		assertEquals(
				Set.of("code", "msg", "data"),
				fieldNames(schemas.path("WsugcFrontFollowerCreateSuccessEnvelope").path("properties")));
		JsonNode data = schemas.path("WsugcFrontFollowerCreateData").path("properties");
		assertEquals(Set.of("action", "followers"), fieldNames(data));
		assertEquals(2, data.path("action").path("enum").size());
		assertEquals("int64", data.path("followers").path("format").asText());

		JsonNode fail = schemas.path("WsugcFrontFollowerCreateFailData").path("properties");
		assertEquals(Set.of("message", "status_code"), fieldNames(fail));
		assertEquals(4, fail.path("message").path("enum").size());
		assertEquals(2, fail.path("status_code").path("enum").size(), "缺字段 400 / 其余 422");

		JsonNode ok = op.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, ok.path("schema").path("oneOf").size());
		assertEquals(4, ok.path("examples").size());
		assertTrue(op.path("responses").path("400").isMissingNode(), "缺字段为嵌入 400");
		assertTrue(op.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(op.path("responses").path("401").isMissingNode());
		assertFalse(op.path("responses").path("403").isMissingNode());
		assertFalse(op.path("responses").path("500").isMissingNode());
		assertTrue(op.path("description").asText().contains("切换语义"));
		assertFalse(op.toString().contains("additionalProp"), "operation 不得含占位键");

		// 同控制器的关注/粉丝列表（2050）：user_id 三态 + mutal_follow 原拼写
		JsonNode flOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/follower/list").path("get");
		assertFalse(flOp.isMissingNode(), "关注粉丝列表 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.follower.list", flOp.path("operationId").asText());
		assertEquals("关注粉丝列表", flOp.path("summary").asText());
		assertTrue(flOp.path("security").get(0).has("FrontToken"));
		assertTrue(flOp.path("requestBody").isMissingNode());

		Set<String> flQuery = new LinkedHashSet<>();
		for (JsonNode p : flOp.path("parameters")) {
			assertEquals("query", p.path("in").asText());
			assertFalse(p.path("required").asBoolean(), "未传 user_id 走 422 而非 required");
			flQuery.add(p.path("name").asText());
			switch (p.path("name").asText()) {
				case "user_type" -> assertEquals(2, p.path("schema").path("enum").size());
				case "company_id" -> assertEquals("1", p.path("schema").path("default").asText());
				case "page_size" -> assertEquals("20", p.path("schema").path("default").asText());
				case "user_id" -> assertTrue(p.path("description").asText().contains("未传"));
				default -> { }
			}
		}
		assertEquals(Set.of("user_id", "user_type", "company_id", "page_no", "page_size"), flQuery);

		assertEquals(
				Set.of("list", "pager", "total_count"),
				fieldNames(schemas.path("WsugcFrontFollowerListData").path("properties")));
		assertEquals(
				Set.of("count", "page_no", "page_size"),
				fieldNames(schemas.path("WsugcFrontFollowerListPager").path("properties")));
		JsonNode flRow = schemas.path("WsugcFrontFollowerListRow").path("properties");
		assertEquals(Set.of("user_id", "nickname", "headimgurl", "mutal_follow"), fieldNames(flRow));
		assertEquals(2, flRow.path("mutal_follow").path("enum").size());
		assertEquals(
				2,
				schemas.path("WsugcFrontFollowerListBizFailData").path("properties")
						.path("message").path("enum").size());

		JsonNode flOk = flOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, flOk.path("schema").path("oneOf").size());
		assertEquals(3, flOk.path("examples").size());
		assertTrue(flOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(flOp.path("responses").path("401").isMissingNode());
		assertFalse(flOp.path("responses").path("403").isMissingNode());
		assertFalse(flOp.path("responses").path("500").isMissingNode());
		assertTrue(flOp.path("description").asText().contains("不取 claims 公司"));
		assertFalse(flOp.toString().contains("additionalProp"));

		// 同控制器的粉丝统计（2051）：data 9 键，userInfo/draft_post 多形态
		JsonNode fsOp = root.path("paths").path("/api/v1/h5app/wxapp/ugc/follower/stat").path("get");
		assertFalse(fsOp.isMissingNode(), "粉丝统计 GET operation 应存在");
		assertEquals("h5app.wxapp.ugc.follower.stat", fsOp.path("operationId").asText());
		assertEquals("粉丝统计", fsOp.path("summary").asText());
		assertTrue(fsOp.path("security").get(0).has("FrontToken"));
		assertTrue(fsOp.path("requestBody").isMissingNode());
		assertEquals(1, fsOp.path("parameters").size());
		assertEquals("user_id", fsOp.path("parameters").get(0).path("name").asText());

		JsonNode fsData = schemas.path("WsugcFrontFollowerStatData").path("properties");
		assertEquals(9, fsData.size());
		assertEquals(
				Set.of("followers", "idols", "likes", "userInfo", "post_all_nums", "unread_nums",
						"mutal_follow", "follow_status", "draft_post"),
				fieldNames(fsData));
		assertEquals(2, fsData.path("userInfo").path("oneOf").size(), "资料对象 或 []");
		assertEquals(3, fsData.path("draft_post").path("oneOf").size(), "草稿 / 空包装 / []");
		assertEquals(
				Set.of("nickname", "user_id", "headimgurl", "unionid"),
				fieldNames(schemas.path("WsugcFrontFollowerStatUserInfo").path("properties")));
		assertEquals(
				Set.of("post_id", "title", "cover"),
				fieldNames(schemas.path("WsugcFrontFollowerStatDraftPost").path("properties")));
		assertEquals(
				Set.of("total_count", "list"),
				fieldNames(schemas.path("WsugcFrontFollowerStatDraftEmpty").path("properties")));

		JsonNode fsOk = fsOp.path("responses").path("200").path("content").path("application/json");
		assertEquals(2, fsOk.path("schema").path("oneOf").size());
		assertEquals(4, fsOk.path("examples").size());
		assertTrue(fsOp.path("responses").path("422").isMissingNode(), "422 为嵌入形态");
		assertFalse(fsOp.path("responses").path("401").isMissingNode());
		assertFalse(fsOp.path("responses").path("403").isMissingNode());
		assertFalse(fsOp.path("responses").path("500").isMissingNode());
		assertTrue(fsOp.path("parameters").get(0).path("description").asText()
				.contains("只有等于 JWT 会员时才返回草稿信息"));
		assertFalse(fsOp.toString().contains("additionalProp"));
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}