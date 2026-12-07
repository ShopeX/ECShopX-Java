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
	}

	private static Set<String> fieldNames(JsonNode properties) {
		Set<String> names = new LinkedHashSet<>();
		for (Iterator<String> it = properties.fieldNames(); it.hasNext(); ) {
			names.add(it.next());
		}
		return names;
	}
}