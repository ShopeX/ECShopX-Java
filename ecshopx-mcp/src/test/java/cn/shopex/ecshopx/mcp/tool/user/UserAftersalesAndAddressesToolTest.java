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

class UserAftersalesAndAddressesToolTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private ToolCallback aftersalesList;

	private ToolCallback aftersalesGet;

	private ToolCallback addresses;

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
		aftersalesList = UserAftersalesTools.aftersalesListCallback(gate, client, MAPPER);
		aftersalesGet = UserAftersalesTools.aftersalesGetCallback(gate, client, MAPPER);
		addresses = UserMemberTools.addressesListCallback(gate, client, MAPPER);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void aftersalesListReturnsCards() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"aftersales_bn":"AS1","order_id":"O1","aftersales_status":"1","progress":"审核中"}\
						]}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(aftersalesList.call("{\"limit\":10}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1, body.path("aftersales").size());
		assertEquals("AS1", body.path("aftersales").get(0).path("aftersales_bn").asText());
		RecordedRequest req = server.takeRequest();
		assertTrue(req.getPath().startsWith("/api/v1/h5app/wxapp/aftersales"));
		assertEquals("Bearer mem.jwt", req.getHeader(HttpHeaders.AUTHORIZATION));
	}

	@Test
	void aftersalesGetRequiresBn() throws Exception {
		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(aftersalesGet.call("{}"));
		assertEquals(false, body.path("ok").asBoolean());
		assertTrue(body.path("message").asText().contains("aftersales_bn"));
	}

	@Test
	void aftersalesGetReturnsDetail() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("{\"code\":200,\"data\":{\"aftersales_bn\":\"AS1\",\"order_id\":\"O1\",\"detail\":\"退款中\"}}"));
		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(aftersalesGet.call("{\"aftersales_bn\":\"AS1\"}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals("AS1", body.path("aftersales").path("aftersales_bn").asText());
		RecordedRequest req = server.takeRequest();
		assertTrue(req.getPath().contains("aftersales_bn=AS1"));
	}

	@Test
	void addressesReturnsDesensitizedCards() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"list":[\
						{"address_id":9,"username":"张*","telephone":"138****0000","province":"上海","city":"上海","county":"徐汇","adrdetail":"漕溪**","is_def":1,"id_card":"secret"}\
						]}}
						"""));
		ToolAuthContext.setBearer("Bearer mem.jwt");
		JsonNode body = MAPPER.readTree(addresses.call("{}"));
		assertEquals(true, body.path("ok").asBoolean());
		assertEquals(1, body.path("addresses").size());
		assertEquals("138****0000", body.path("addresses").get(0).path("mobile").asText());
		assertEquals("漕溪**", body.path("addresses").get(0).path("address").asText());
		assertFalse(body.path("addresses").get(0).has("id_card"));
		RecordedRequest req = server.takeRequest();
		assertTrue(req.getPath().startsWith("/api/v1/h5app/wxapp/member/addresslist"));
	}
}
