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

class UserGoodsRecommendToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private ToolCallback recommend;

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
		recommend = UserGoodsTools.goodsRecommendCallback(gate, client, MAPPER);
		ToolAuthContext.setCompanyId(38L);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void requiresQuery() throws Exception {
		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(recommend.call("{}"));
		assertEquals(false, body.path("ok").asBoolean());
		assertTrue(body.path("message").asText().contains("query"));
	}

	@Test
	void returnsNeedAuthWithoutBearer() throws Exception {
		JsonNode body = MAPPER.readTree(recommend.call("{\"query\":\"牛奶\"}"));
		assertTrue(body.path("need_auth").asBoolean());
	}

	@Test
	void returnsUpToThreeSellableItemsWithinBudget() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"item_id":1,"goods_id":10,"item_name":"低脂牛奶","approve_status":"onsale","price":1200,"store":8},\
						{"item_id":2,"goods_id":11,"item_name":"高价牛奶","approve_status":"onsale","price":9900,"store":3},\
						{"item_id":3,"goods_id":12,"item_name":"下架牛奶","approve_status":"instock","price":900,"store":0},\
						{"item_id":4,"goods_id":13,"item_name":"脱脂牛奶","approve_status":"onsale","price":1500,"store":2}\
						]}}
						"""));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"price\":1200,\"store\":8,\"member_price\":1100}}"));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"price\":9900,\"store\":3}}"));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"price\":900,\"store\":0}}"));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"price\":1500,\"store\":2}}"));

		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(recommend.call(
				"{\"query\":\"牛奶\",\"budget_max\":2000,\"limit\":3,\"record_impression\":true}"));

		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(2, body.path("items").size());
		assertEquals(1, body.path("items").get(0).path("item_id").asInt());
		assertEquals(true, body.path("items").get(0).path("sellable").asBoolean());
		assertTrue(body.path("items").get(0).path("reason").asText().length() > 0);
		assertTrue(body.path("items").get(0).path("detail_url").asText().contains("1"));
		assertEquals(true, body.path("impression_recorded").asBoolean());

		RecordedRequest listReq = server.takeRequest();
		assertTrue(listReq.getPath().startsWith("/api/v1/h5app/wxapp/goods/items?"));
		assertTrue(listReq.getPath().contains("keywords="));
		assertTrue(listReq.getPath().contains("item_type=normal"));
		assertEquals("Bearer mem.jwt", listReq.getHeader(HttpHeaders.AUTHORIZATION));
	}

	@Test
	void allUnsellableReturnsEmptyWithMessage() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"item_id":9,"item_name":"缺货","approve_status":"onsale","price":100,"store":0}\
						]}}
						"""));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"price\":100,\"store\":0}}"));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(recommend.call("{\"query\":\"缺货商品\"}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(0, body.path("items").size());
		assertTrue(body.path("message").asText().contains("可售"));
	}
}
