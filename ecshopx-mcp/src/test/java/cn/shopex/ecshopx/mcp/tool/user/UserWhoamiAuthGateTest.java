package cn.shopex.ecshopx.mcp.tool.user;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthMode;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpOAuthChallenge;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpOAuthRequiredException;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserWhoamiAuthGateTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;

	private McpProperties props;

	private UserWhoamiAuthGate gate;

	@BeforeEach
	void setUp() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server = new MockWebServer();
		server.start();
		props = new McpProperties();
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		gate = new UserWhoamiAuthGate(UserAuthMode.OAUTH_B, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void pingReturnsServerNameForMode() {
		assertEquals("ecshopx-user", gate.ping().get("server"));
		gate = new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
		assertEquals("ecshopx-user-ext", gate.ping().get("server"));
	}

	@Test
	void modeAMissingTokenReturnsNeedAuthWithAuthUrl() {
		props.getUser().setAuthorizeUrl("https://h5.example.com/login");
		gate = new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
		Map<String, Object> result = gate.whoami("/pages/member/index");
		assertEquals(Boolean.TRUE, result.get("need_auth"));
		assertTrue(String.valueOf(result.get("auth_url")).contains("redirect="));
		assertFalse(UserMcpOAuthChallenge.isRequested());
	}

	@Test
	void modeAMissingTokenWithoutAuthorizeUrl() {
		gate = new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
		Map<String, Object> result = gate.whoami(null);
		assertEquals(Boolean.TRUE, result.get("need_auth"));
		assertEquals("authorize_url_unconfigured", result.get("auth_error"));
		assertNull(result.get("auth_url"));
	}

	@Test
	void modeBMissingTokenChallenges() {
		gate = new UserWhoamiAuthGate(UserAuthMode.OAUTH_B, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
		assertThrows(UserMcpOAuthRequiredException.class, () -> gate.whoami(null));
		assertTrue(UserMcpOAuthChallenge.isRequested());
	}

	@Test
	void modeBInvalidTokenChallenges() throws Exception {
		server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
		ToolAuthContext.setBearer("Bearer bad");
		gate = new UserWhoamiAuthGate(UserAuthMode.OAUTH_B, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
		assertThrows(UserMcpOAuthRequiredException.class, () -> gate.whoami(null));
	}

	@Test
	void modeAInvalidTokenReturnsNeedAuthWithAuthUrl() throws Exception {
		props.getUser().setAuthorizeUrl("https://h5.example.com/login");
		server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
		ToolAuthContext.setBearer("Bearer bad");
		gate = new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
		Map<String, Object> result = gate.whoami("/pages/member/index");
		assertEquals(Boolean.TRUE, result.get("need_auth"));
		assertEquals("invalid_token", result.get("auth_error"));
		assertTrue(String.valueOf(result.get("auth_url")).contains("redirect="));
		assertFalse(UserMcpOAuthChallenge.isRequested());
	}

	@Test
	void whoamiParsesMemberInfo() throws Exception {
		server.enqueue(new MockResponse().setResponseCode(200).setBody(
				"{\"code\":200,\"data\":{\"memberInfo\":{\"user_id\":42,\"mobile\":\"13800138000\",\"username\":\"demo\"}}}"));
		ToolAuthContext.setBearer("Bearer mem.jwt");
		gate = new UserWhoamiAuthGate(UserAuthMode.OAUTH_B, new UserAuthUrlBuilder(props), loopbackClient(props), MAPPER);
		Map<String, Object> result = gate.whoami(null);
		assertEquals(Boolean.TRUE, result.get("ok"));
		@SuppressWarnings("unchecked")
		Map<String, Object> member = (Map<String, Object>) result.get("member");
		assertEquals(42, member.get("user_id"));
		assertEquals("demo", member.get("nickname"));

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