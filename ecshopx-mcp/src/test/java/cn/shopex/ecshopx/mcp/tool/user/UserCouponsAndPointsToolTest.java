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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserCouponsAndPointsToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private ToolCallback coupons;

	private ToolCallback points;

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
		coupons = UserAssetTools.couponsListCallback(gate, client, MAPPER);
		points = UserAssetTools.pointsGetCallback(gate, client, MAPPER);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void couponsRequiresAuth() throws Exception {
		JsonNode body = MAPPER.readTree(coupons.call("{}"));
		assertTrue(body.path("need_auth").asBoolean());
	}

	@Test
	void couponsReturnsAvailableCards() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"card_id":"C1","title":"满100减10","status":1,"end_date":"2099-12-31","card_type":"cash","least_cost":100,"reduce_cost":10}\
						],"total_count":1}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(coupons.call("{\"status\":\"1\",\"limit\":10}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1, body.path("coupons").size());
		assertEquals("满100减10", body.path("coupons").get(0).path("title").asText());
		assertEquals(100, body.path("coupons").get(0).path("least_cost").asInt());
		assertEquals(10, body.path("coupons").get(0).path("reduce_cost").asInt());
		assertEquals(1, body.path("total_count").asInt());

		RecordedRequest req = server.takeRequest();
		assertTrue(req.getPath().startsWith("/api/v1/h5app/wxapp/user/getUserCardList?"));
		assertTrue(req.getPath().contains("status=1"));
		assertTrue(req.getPath().contains("page=1"));
		assertTrue(req.getPath().contains("pageSize=10"));
		assertEquals("Bearer mem.jwt", req.getHeader(HttpHeaders.AUTHORIZATION));
	}

	@Test
	void couponsReturnsUsedCardsAlignedWithHistoryPage() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"card_id":11,"title":"10-5","status":2,"begin_date":"2026-07-08","end_date":"2026-08-07","card_type":"cash","least_cost":10,"reduce_cost":5,"tagClass":"used"},\
						{"card_id":11,"title":"10-5","status":2,"begin_date":"2026-07-08","end_date":"2026-08-07","card_type":"cash","least_cost":10,"reduce_cost":5,"tagClass":"used"}\
						],"total_count":2}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(coupons.call("{\"status\":\"2\",\"limit\":20}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(2, body.path("coupons").size());
		assertEquals("10-5", body.path("coupons").get(0).path("title").asText());
		assertEquals("used", body.path("coupons").get(0).path("tagClass").asText());
		assertEquals(2, body.path("total_count").asInt());

		RecordedRequest req = server.takeRequest();
		assertTrue(req.getPath().startsWith("/api/v1/h5app/wxapp/user/getUserCardList?"));
		assertTrue(req.getPath().contains("status=2"));
	}

	@Test
	void pointsReturnsBalanceAndOptionalLedger() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"point\":1280,\"expired_point\":0}}"));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"point":100,"remark":"签到","created":1700000000}\
						]}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(points.call("{\"include_ledger\":true,\"ledger_limit\":5}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1280, body.path("point").asInt());
		assertEquals(1, body.path("ledger").size());

		RecordedRequest info = server.takeRequest();
		assertEquals("/api/v1/h5app/wxapp/point/member/info", info.getPath());
		RecordedRequest ledger = server.takeRequest();
		assertTrue(ledger.getPath().startsWith("/api/v1/h5app/wxapp/point/member?"));
	}
}
