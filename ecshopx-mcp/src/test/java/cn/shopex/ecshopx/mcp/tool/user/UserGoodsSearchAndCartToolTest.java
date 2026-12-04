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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserGoodsSearchAndCartToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private ToolCallback search;

	private ToolCallback get;

	private ToolCallback cart;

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
		search = UserGoodsTools.goodsSearchCallback(gate, client, MAPPER);
		get = UserGoodsTools.goodsGetCallback(gate, client, MAPPER);
		cart = UserCartTools.cartGetCallback(gate, client, MAPPER);
		ToolAuthContext.setCompanyId(38L);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void goodsSearchWorksWithoutAuth() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"item_id":101,"item_name":"绿茶","price":1200}\
						]}}
						"""));
		JsonNode body = MAPPER.readTree(search.call("{\"keywords\":\"茶\"}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1, body.path("items").size());
		assertEquals(101, body.path("items").get(0).path("item_id").asInt());
		RecordedRequest req = server.takeRequest();
		assertTrue(req.getPath().startsWith("/api/v1/h5app/wxapp/goods/items?"));
		assertTrue(req.getPath().contains("keywords=%E8%8C%B6") || req.getPath().contains("keywords=茶"));
		assertTrue(req.getPath().contains("item_type=normal"));
		assertNull(req.getHeader(HttpHeaders.AUTHORIZATION));
	}

	@Test
	void goodsGetReturnsDetailAndPriceStore() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"item_id\":101,\"item_name\":\"绿茶\",\"approve_status\":\"onsale\"}}"));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"price\":1100,\"store\":8}}"));
		JsonNode body = MAPPER.readTree(get.call("{\"item_id\":\"101\"}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals("绿茶", body.path("item").path("name").asText());
		assertEquals(1100, body.path("item").path("price").asInt());
		assertEquals(8, body.path("item").path("store").asInt());
		assertEquals(true, body.path("item").path("sellable").asBoolean());
		RecordedRequest detail = server.takeRequest();
		assertTrue(detail.getPath().startsWith("/api/v1/h5app/wxapp/goods/items/101"));
		RecordedRequest price = server.takeRequest();
		assertTrue(price.getPath().startsWith("/api/v1/h5app/wxapp/goods/items_price_store/101"));
	}

	@Test
	void cartRequiresAuth() throws Exception {
		JsonNode body = MAPPER.readTree(cart.call("{}"));
		assertTrue(body.path("need_auth").asBoolean());
	}

	@Test
	void cartReturnsLineItems() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"cart_id":1,"item_id":101,"item_name":"绿茶","num":2,"price":1200,"is_checked":1}\
						],"cart_count":2}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(cart.call("{}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1, body.path("items").size());
		assertEquals(101, body.path("items").get(0).path("item_id").asInt());
		RecordedRequest req = server.takeRequest();
		assertTrue(req.getPath().startsWith("/api/v1/h5app/wxapp/cart"));
		assertTrue(req.getPath().contains("shop_type=distributor"));
		assertEquals("Bearer mem.jwt", req.getHeader(HttpHeaders.AUTHORIZATION));
	}
}
