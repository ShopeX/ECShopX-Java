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

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserOrdersListToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private McpProperties props;

	private UserWhoamiAuthGate gate;

	private ToolCallback ordersList;

	@BeforeEach
	void setUp() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server = new MockWebServer();
		server.start();
		props = new McpProperties();
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		gate = new UserWhoamiAuthGate(
				UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
		ordersList = UserOrderTools.ordersListCallback(gate, loopbackClient(props), MAPPER);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void missingBearerReturnsNeedAuth() throws Exception {
		props.getUser().setAuthorizeUrl("https://h5.example.com/login");
		gate = new UserWhoamiAuthGate(
				UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
		ordersList = UserOrderTools.ordersListCallback(gate, loopbackClient(props), MAPPER);

		JsonNode body = MAPPER.readTree(ordersList.call("{}"));
		assertEquals(true, body.path("need_auth").asBoolean());
		assertTrue(body.path("auth_url").asText().contains("redirect="));
	}

	@Test
	void listsRecentOrdersWithTimeWindowAndNormalType() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[{"order_id":"O1","order_status":"DONE","total_fee":"10.00"}],"total_count":1}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(ordersList.call("{\"months\":3,\"page\":1,\"page_size\":10}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1, body.path("orders").size());
		assertEquals("O1", body.path("orders").get(0).path("order_id").asText());

		RecordedRequest recorded = server.takeRequest();
		assertEquals("GET", recorded.getMethod());
		assertTrue(recorded.getPath().startsWith("/api/v1/h5app/wxapp/orders?"));
		assertTrue(recorded.getPath().contains("order_type=normal"));
		assertTrue(recorded.getPath().contains("page=1"));
		assertTrue(recorded.getPath().contains("pageSize=10"));
		assertTrue(recorded.getPath().contains("time_start_begin="));
		assertEquals("Bearer mem.jwt", recorded.getHeader(HttpHeaders.AUTHORIZATION));
	}

	@Test
	void emptyListReturnsMessage() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"list\":[],\"total_count\":0}}"));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(ordersList.call("{}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(0, body.path("orders").size());
		assertTrue(body.path("message").asText().contains("近"));
	}

	private static ApiLoopbackClient loopbackClient(McpProperties props) {
		return new ApiLoopbackClient(props, RestClient.builder());
	}
}
