package cn.shopex.ecshopx.mcp.tool.user;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthMode;
import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpOAuthChallenge;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserPromotionsListToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private ToolCallback promotions;

	@BeforeEach
	void setUp() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server = new MockWebServer();
		server.start();
		McpProperties props = new McpProperties();
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		ApiLoopbackClient client = new ApiLoopbackClient(props, RestClient.builder());
		UserWhoamiAuthGate gate =
				new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), client, MAPPER);
		promotions = UserPromotionTools.promotionsListCallback(gate, client, MAPPER);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void returnsNeedAuthWithoutBearer() throws Exception {
		JsonNode body = MAPPER.readTree(promotions.call("{}"));
		assertTrue(body.path("need_auth").asBoolean());
	}

	@Test
	void aggregatesActivePromotionCardsAndSkipsEnded() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"seckill_id":11,"activity_name":"午间秒杀","status":"ongoing","activity_desc":"限时秒杀"},\
						{"seckill_id":12,"activity_name":"已结束秒杀","status":"ended"}\
						]}}
						"""));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"groups_activity_id":21,"activity_name":"三人团","rule_desc":"满3人成团","status":1}\
						]}}
						"""));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"bargain_id":31,"activity_name":"砍价购","description":"邀请好友砍价"}\
						]}}
						"""));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"package_id":41,"package_name":"组合装","package_desc":"买A送B"}\
						]}}
						"""));

		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(promotions.call("{\"limit\":10}"));

		assertEquals(true, body.path("ok").asBoolean());
		assertTrue(body.path("promotions").size() >= 3);
		Set<String> types = new HashSet<>();
		for (JsonNode p : body.path("promotions")) {
			types.add(p.path("type").asText());
			assertTrue(p.hasNonNull("title"));
			assertTrue(p.hasNonNull("landing_url"));
			assertTrue(p.path("landing_url").asText().length() > 0);
			assertEquals(false, "已结束秒杀".equals(p.path("title").asText()));
		}
		assertTrue(types.contains("seckill"));
		assertTrue(types.contains("groups"));
		assertTrue(types.contains("bargain") || types.contains("package"));

		RecordedRequest seckill = server.takeRequest();
		assertTrue(seckill.getPath().contains("/api/v1/h5app/wxapp/promotion/seckillactivity/getlist"));
		assertEquals("Bearer mem.jwt", seckill.getHeader(HttpHeaders.AUTHORIZATION));
		RecordedRequest groups = server.takeRequest();
		assertTrue(groups.getPath().contains("/api/v1/h5app/wxapp/promotions/groups"));
		assertTrue(groups.getPath().contains("group_goods_type=normal"));
		assertTrue(!groups.getPath().contains("view="));
	}

	@Test
	void emptySourcesReturnOkMessageWithoutInventingRules() throws Exception {
		server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"code\":200,\"data\":{\"list\":[]}}"));
		server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"code\":200,\"data\":{\"list\":[]}}"));
		server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"code\":200,\"data\":{\"list\":[]}}"));
		server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"code\":200,\"data\":{\"list\":[]}}"));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(promotions.call("{}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(0, body.path("promotions").size());
		assertTrue(body.path("message").asText().contains("促销") || body.path("message").asText().contains("活动"));
	}
}
