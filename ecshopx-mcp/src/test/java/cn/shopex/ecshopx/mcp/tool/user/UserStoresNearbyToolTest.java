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
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserStoresNearbyToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private ToolCallback stores;

	@BeforeEach
	void setUp() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server = new MockWebServer();
		server.start();
		McpProperties props = new McpProperties();
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		props.getUser().setCompanyId(38L);
		ApiLoopbackClient client = new ApiLoopbackClient(props, RestClient.builder());
		UserWhoamiAuthGate gate =
				new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), client, MAPPER);
		stores = UserStoreTools.storesNearbyCallback(gate, client, MAPPER, 38L);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void asksForLocationWhenMissing() throws Exception {
		JsonNode body = MAPPER.readTree(stores.call("{}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(true, body.path("need_location").asBoolean());
		assertTrue(body.path("message").asText().contains("定位") || body.path("message").asText().contains("区域"));
	}

	@Test
	void returnsNearbyStoresByCoordinates() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"distributor_id":9,"name":"徐汇店","address":"漕溪北路","distance":120.5,"lat":31.1,"lng":121.4}\
						]}}
						"""));

		JsonNode body = MAPPER.readTree(stores.call("{\"lat\":31.2,\"lng\":121.5,\"limit\":5}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1, body.path("stores").size());
		assertEquals("徐汇店", body.path("stores").get(0).path("name").asText());
		assertTrue(body.path("stores").get(0).has("distance"));

		RecordedRequest req = server.takeRequest();
		assertTrue(req.getPath().startsWith("/api/v1/h5app/wxapp/distributor/alllist?"));
		assertTrue(req.getPath().contains("lat=31.2"));
		assertTrue(req.getPath().contains("lng=121.5"));
		assertTrue(req.getPath().contains("company_id=38"));
	}

	@Test
	void returnsStoresByRegionWithoutCoordinates() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"distributor_id":3,"name":"静安店","address":"南京西路","city":"上海"}\
						]}}
						"""));

		JsonNode body = MAPPER.readTree(stores.call("{\"region\":\"上海 静安\",\"limit\":8}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1, body.path("stores").size());

		RecordedRequest req = server.takeRequest();
		assertTrue(req.getPath().contains("company_id=38"));
		assertTrue(req.getPath().contains("name=") || req.getPath().contains("city=") || req.getPath().contains("province="));
	}
}
