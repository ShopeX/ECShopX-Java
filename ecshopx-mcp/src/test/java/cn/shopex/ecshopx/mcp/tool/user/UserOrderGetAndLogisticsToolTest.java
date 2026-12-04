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

class UserOrderGetAndLogisticsToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private McpProperties props;

	private UserWhoamiAuthGate gate;

	private ToolCallback orderGet;

	private ToolCallback logistics;

	@BeforeEach
	void setUp() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server = new MockWebServer();
		server.start();
		props = new McpProperties();
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		ApiLoopbackClient client = loopbackClient(props);
		gate = new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), client, MAPPER);
		orderGet = UserOrderTools.orderGetCallback(gate, client, MAPPER);
		logistics = UserOrderTools.orderLogisticsCallback(gate, client, MAPPER);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void orderGetRequiresOrderId() throws Exception {
		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(orderGet.call("{}"));
		assertEquals(false, body.path("ok").asBoolean());
		assertTrue(body.path("message").asText().contains("order_id"));
	}

	@Test
	void orderGetReturnsDetail() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"order_id\":\"O9\",\"order_status\":\"PAYED\"}}"));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(orderGet.call("{\"order_id\":\"O9\"}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals("O9", body.path("order").path("order_id").asText());

		RecordedRequest recorded = server.takeRequest();
		assertTrue(recorded.getPath().startsWith("/api/v1/h5app/wxapp/order/O9"));
		assertEquals("Bearer mem.jwt", recorded.getHeader(HttpHeaders.AUTHORIZATION));
	}

	@Test
	void logisticsReturnsPackages() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":[{"delivery_corp":"SF","delivery_code":"1","traces":[{"context":"已发货"}]}]}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");

		JsonNode body = MAPPER.readTree(logistics.call("{\"order_id\":\"O9\"}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1, body.path("packages").size());
		assertEquals("SF", body.path("packages").get(0).path("delivery_corp").asText());

		RecordedRequest recorded = server.takeRequest();
		assertTrue(recorded.getPath().startsWith("/api/v1/h5app/wxapp/trackerpull?"));
		assertTrue(recorded.getPath().contains("order_id=O9"));
	}

	private static ApiLoopbackClient loopbackClient(McpProperties props) {
		return new ApiLoopbackClient(props, RestClient.builder());
	}
}
