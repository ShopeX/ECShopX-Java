package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.auth.McpBearerAuthFilter;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import cn.shopex.ecshopx.mcp.tool.user.UserWhoamiAuthGate;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Spec matrix 1–6 at filter + gate level ({@code docs/superpowers/specs/2026-12-02-ecshopx-user-mcp-auth-design.md}).
 */
class UserMcpAuthMatrixTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;
	private McpProperties mcpProperties;
	private UserWhoamiAuthGate gate;
	private UserMcpOptionalBearerFilter userFilter;

	@BeforeEach
	void setUp() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server = new MockWebServer();
		server.start();
		mcpProperties = new McpProperties();
		mcpProperties.setPublicBaseUrl("https://mcp.example.com");
		mcpProperties.getUser().setPath("/api/mcp-user");
		mcpProperties.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		ApiLoopbackClient client = new ApiLoopbackClient(mcpProperties, RestClient.builder());
		gate = new UserWhoamiAuthGate(UserAuthMode.OAUTH_B, new UserAuthUrlBuilder(mcpProperties), client, MAPPER);
		userFilter = new UserMcpOptionalBearerFilter(mcpProperties);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void anonymousPingGateOk() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<String> pingJson = new AtomicReference<>();

		userFilter.doFilter(request, response, (req, res) -> {
			Map<String, Object> ping = gate.ping();
			try {
				pingJson.set(MAPPER.writeValueAsString(ping));
			}
			catch (Exception ex) {
				throw new RuntimeException(ex);
			}
		});

		assertEquals(200, response.getStatus());
		assertTrue(pingJson.get() != null && pingJson.get().contains("ecshopx-user"));
		assertNull(ToolAuthContext.getBearer());
	}

	@Test
	void selfBuiltMissingTokenRequestsChallenge() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		request.setContentType("application/json");
		request.setContent("""
				{"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"mcp_user_whoami","arguments":{"use_external_authorize":false}}}
				""".getBytes());
		MockHttpServletResponse response = new MockHttpServletResponse();

		userFilter.doFilter(request, response, (req, res) -> {
			throw new AssertionError("MCP handler must not run for anonymous B whoami");
		});

		assertEquals(401, response.getStatus());
		String wwwAuth = response.getHeader(HttpHeaders.WWW_AUTHENTICATE);
		assertTrue(wwwAuth != null && wwwAuth.contains("resource_metadata"));
		assertTrue(wwwAuth.contains("/.well-known/oauth-protected-resource/api/mcp-user"));
	}

	@Test
	void externalMissingTokenReturnsAuthUrl() throws Exception {
		mcpProperties.getUser().setAuthorizeUrl("https://h5.example.com/subpages/auth/login");
		gate = new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(mcpProperties), loopbackClient(), MAPPER);

		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<Map<String, Object>> body = new AtomicReference<>();

		userFilter.doFilter(request, response, (req, res) -> body.set(gate.whoami("/pages/cart/index")));

		assertEquals(200, response.getStatus());
		assertEquals(Boolean.TRUE, body.get().get("need_auth"));
		assertTrue(String.valueOf(body.get().get("auth_url")).contains("redirect="));
		assertNull(body.get().get("auth_mode"));
	}

	@Test
	void externalWithoutBaseFallsBackToChallenge() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		request.setContentType("application/json");
		request.setContent("""
				{"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"mcp_user_whoami","arguments":{"use_external_authorize":true,"redirect":"/pages/cart/index"}}}
				""".getBytes());
		MockHttpServletResponse response = new MockHttpServletResponse();

		userFilter.doFilter(request, response, (req, res) -> {
			throw new AssertionError("MCP handler must not run for anonymous B fallback whoami");
		});

		assertEquals(401, response.getStatus());
		String wwwAuth = response.getHeader(HttpHeaders.WWW_AUTHENTICATE);
		assertTrue(wwwAuth != null && wwwAuth.contains("realm=\"mcp-user\""));
	}

	@Test
	void validBearerWhoamiSucceeds() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"user_id":7,"mobile":"13900000000","nickname":"matrix"}}
						"""));

		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer mem.jwt");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<Map<String, Object>> body = new AtomicReference<>();

		userFilter.doFilter(request, response, (req, res) -> body.set(gate.whoami(null)));

		assertEquals(200, response.getStatus());
		assertEquals(Boolean.TRUE, body.get().get("ok"));
		assertNull(body.get().get("need_auth"));

		RecordedRequest recorded = server.takeRequest();
		assertEquals("Bearer mem.jwt", recorded.getHeader(HttpHeaders.AUTHORIZATION));
	}

	@Test
	void adminBearerFilterStill401() throws Exception {
		McpBearerAuthFilter filter = new McpBearerAuthFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp");
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, new MockFilterChain());
		assertEquals(401, response.getStatus());
	}

	private ApiLoopbackClient loopbackClient() {
		return new ApiLoopbackClient(mcpProperties, RestClient.builder());
	}
}