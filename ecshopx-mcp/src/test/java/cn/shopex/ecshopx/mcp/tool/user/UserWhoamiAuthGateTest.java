package cn.shopex.ecshopx.mcp.tool.user;

import cn.shopex.ecshopx.mcp.auth.user.UserMcpOAuthChallenge;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserWhoamiAuthGateTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private UserWhoamiAuthGate gate;

	@BeforeEach
	void setUp() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server = new MockWebServer();
		server.start();
		McpProperties props = new McpProperties();
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		ApiLoopbackClient client = new ApiLoopbackClient(props, RestClient.builder());
		gate = new UserWhoamiAuthGate(new UserAuthUrlBuilder(props), client, MAPPER);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void pingAlwaysOk() {
		Map<String, Object> result = gate.ping();
		assertEquals(Boolean.TRUE, result.get("ok"));
		assertEquals("ecshopx-user", result.get("server"));
	}

	@Test
	void whoamiExternalReturnsNeedAuthUrl() {
		McpProperties props = new McpProperties();
		props.getUser().setAuthorizeUrl("https://h5.example.com/subpages/auth/login");
		gate = new UserWhoamiAuthGate(new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);

		Map<String, Object> result = gate.whoami(Boolean.TRUE, "/pages/cart/index");

		assertEquals(Boolean.TRUE, result.get("need_auth"));
		assertTrue(String.valueOf(result.get("auth_url")).contains("redirect="));
		assertFalse(UserMcpOAuthChallenge.isRequested());
		assertNull(result.get("auth_mode"));
	}

	@Test
	void whoamiSelfRequestsOAuthChallenge() {
		Map<String, Object> result = gate.whoami(Boolean.FALSE, "/pages/member/index");

		assertEquals(Boolean.TRUE, result.get("need_auth"));
		assertEquals("oauth", result.get("auth_mode"));
		assertTrue(UserMcpOAuthChallenge.isRequested());
		assertNull(result.get("auth_url"));
	}

	@Test
	void whoamiExternalFallbackMarksFallbackAndChallenges() {
		Map<String, Object> result = gate.whoami(Boolean.TRUE, "/pages/cart/index");

		assertEquals(Boolean.TRUE, result.get("need_auth"));
		assertEquals("oauth", result.get("auth_mode"));
		assertEquals(Boolean.TRUE, result.get("auth_url_fallback"));
		assertTrue(UserMcpOAuthChallenge.isRequested());
	}

	@Test
	void whoamiWithBearerLoopbacksMember() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"user_id":42,"mobile":"13800138000","nickname":"demo"}}
						"""));

		ToolAuthContext.setBearer("Bearer mem.jwt");
		Map<String, Object> result = gate.whoami(null, null);

		assertEquals(Boolean.TRUE, result.get("ok"));
		assertNull(result.get("need_auth"));
		@SuppressWarnings("unchecked")
		Map<String, Object> member = (Map<String, Object>) result.get("member");
		assertEquals(42, member.get("user_id"));
		assertEquals("13800138000", member.get("mobile"));

		RecordedRequest request = server.takeRequest();
		assertEquals("GET", request.getMethod());
		assertEquals("/api/v1/h5app/wxapp/member", request.getPath());
		assertEquals("Bearer mem.jwt", request.getHeader(HttpHeaders.AUTHORIZATION));
	}

	private ApiLoopbackClient loopbackClient(McpProperties props) {
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		return new ApiLoopbackClient(props, RestClient.builder());
	}
}