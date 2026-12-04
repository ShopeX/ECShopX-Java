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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserOrderItemsStatusToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private ToolCallback itemsStatus;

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
		itemsStatus = UserOrderTools.orderItemsStatusCallback(gate, client, MAPPER);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void requiresOrderId() throws Exception {
		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(itemsStatus.call("{}"));
		assertEquals(false, body.path("ok").asBoolean());
		assertTrue(body.path("message").asText().contains("order_id"));
	}

	@Test
	void returnsNeedAuthWithoutBearer() throws Exception {
		JsonNode body = MAPPER.readTree(itemsStatus.call("{\"order_id\":\"O1\"}"));
		assertTrue(body.path("need_auth").asBoolean());
	}

	@Test
	void returnsCurrentItemStatusWithSellableAndUnsellable() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"orderInfo":{"order_id":"O1","items":[\
						{"item_id":101,"item_name":"可售商品","distributor_id":9},\
						{"item_id":202,"item_name":"下架商品","distributor_id":0}\
						]}}}
						"""));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"item_id\":101,\"item_name\":\"可售商品\",\"approve_status\":\"onsale\"}}"));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"price\":1990,\"store\":5,\"member_price\":1890}}"));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"item_id\":202,\"item_name\":\"下架商品\",\"approve_status\":\"instock\"}}"));
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"price\":990,\"store\":0}}"));

		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(itemsStatus.call("{\"order_id\":\"O1\"}"));

		assertEquals(true, body.path("ok").asBoolean());
		assertEquals("O1", body.path("order_id").asText());
		assertEquals(2, body.path("items").size());

		JsonNode sellable = body.path("items").get(0);
		assertEquals(101, sellable.path("item_id").asInt());
		assertEquals(true, sellable.path("sellable").asBoolean());
		assertEquals(1990, sellable.path("price").asInt());
		assertEquals(5, sellable.path("store").asInt());
		assertTrue(sellable.path("detail_url").asText().contains("101"));
		assertFalse(sellable.has("buy_url") || sellable.has("purchase_url"));

		JsonNode unsellable = body.path("items").get(1);
		assertEquals(202, unsellable.path("item_id").asInt());
		assertEquals(false, unsellable.path("sellable").asBoolean());
		assertTrue(unsellable.path("unsellable_reason").asText().length() > 0);
		assertTrue(unsellable.path("detail_url").asText().contains("202"));

		RecordedRequest orderReq = server.takeRequest();
		assertTrue(orderReq.getPath().startsWith("/api/v1/h5app/wxapp/order/O1"));
		assertEquals("Bearer mem.jwt", orderReq.getHeader(HttpHeaders.AUTHORIZATION));

		RecordedRequest detail1 = server.takeRequest();
		assertTrue(detail1.getPath().startsWith("/api/v1/h5app/wxapp/goods/items/101"));

		RecordedRequest price1 = server.takeRequest();
		assertTrue(price1.getPath().startsWith("/api/v1/h5app/wxapp/goods/items_price_store/101"));
		assertTrue(price1.getPath().contains("distributor_id=9"));

		RecordedRequest detail2 = server.takeRequest();
		assertTrue(detail2.getPath().startsWith("/api/v1/h5app/wxapp/goods/items/202"));

		RecordedRequest price2 = server.takeRequest();
		assertTrue(price2.getPath().startsWith("/api/v1/h5app/wxapp/goods/items_price_store/202"));
	}

	@Test
	void emptyOrderItemsReturnsOkWithMessage() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"orderInfo\":{\"order_id\":\"O2\",\"items\":[]}}}"));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(itemsStatus.call("{\"order_id\":\"O2\"}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(0, body.path("items").size());
		assertTrue(body.path("message").asText().contains("商品"));
	}
}
