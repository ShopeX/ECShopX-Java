package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.auth.McpBearerAuthFilter;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.config.McpPublicUrls;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Spec matrix 1–6 at filter + gate level ({@code docs/superpowers/specs/2026-12-02-ecshopx-user-mcp-auth-design.md}).
 */
class UserMcpAuthMatrixTest {

	private static final String EXT_PATH = "/api/mcp-user-ext";
	private static final ObjectMapper MAPPER = new ObjectMapper();

	private MockWebServer server;
	private McpProperties mcpProperties;
	private UserWhoamiAuthGate gate;
	private UserMcpBearerRequiredFilter bFilter;
	private UserMcpOptionalBearerFilter aFilter;

	@BeforeEach
	void setUp() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server = new MockWebServer();
		server.start();
		mcpProperties = new McpProperties();
		mcpProperties.setPublicBaseUrl("https://mcp.example.com");
		mcpProperties.getUser().setPath("/api/mcp-user");
		mcpProperties.getUser().setExtPath(EXT_PATH);
		mcpProperties.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		ApiLoopbackClient client = new ApiLoopbackClient(mcpProperties, RestClient.builder());
		gate = new UserWhoamiAuthGate(UserAuthMode.OAUTH_B, new UserAuthUrlBuilder(mcpProperties), client, MAPPER);
		bFilter = new UserMcpBearerRequiredFilter(mcpProperties);
		aFilter = new UserMcpOptionalBearerFilter(mcpProperties);
	}

	@AfterEach
	void tearDown() throws Exception {
		UserMcpOAuthChallenge.clear();
		ToolAuthContext.clear();
		server.shutdown();
	}

	@Test
	void bAnonymousReturns401() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		MockHttpServletResponse response = new MockHttpServletResponse();
		bFilter.doFilter(request, response, (req, res) -> {
			throw new AssertionError("B handler must not run without Bearer");
		});
		assertEquals(401, response.getStatus());
		assertTrue(response.getHeader("WWW-Authenticate").contains("mcp-user"));
	}

	@Test
	void anonymousPingGateOkOnExtPath() throws Exception {
		gate = new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(mcpProperties), loopbackClient(), MAPPER);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", EXT_PATH);
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<String> pingJson = new AtomicReference<>();

		aFilter.doFilter(request, response, (req, res) -> {
			Map<String, Object> ping = gate.ping();
			try {
				pingJson.set(MAPPER.writeValueAsString(ping));
			}
			catch (Exception ex) {
				throw new RuntimeException(ex);
			}
		});

		assertEquals(200, response.getStatus());
		assertTrue(pingJson.get() != null && pingJson.get().contains("ecshopx-user-ext"));
		assertNull(ToolAuthContext.getBearer());
		assertNull(response.getHeader("WWW-Authenticate"));
	}

	@Test
	void selfBuiltMissingTokenRequestsChallenge() {
		assertThrows(UserMcpOAuthRequiredException.class, () -> gate.whoami(null));
		assertTrue(UserMcpOAuthChallenge.isRequested());
	}

	@Test
	void externalMissingTokenReturnsAuthUrl() throws Exception {
		mcpProperties.getUser().setAuthorizeUrl("https://h5.example.com/subpages/auth/login");
		gate = new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(mcpProperties), loopbackClient(), MAPPER);

		MockHttpServletRequest request = new MockHttpServletRequest("POST", EXT_PATH);
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<Map<String, Object>> body = new AtomicReference<>();

		aFilter.doFilter(request, response, (req, res) -> body.set(gate.whoami("/pages/cart/index")));

		assertEquals(200, response.getStatus());
		assertEquals(Boolean.TRUE, body.get().get("need_auth"));
		assertTrue(String.valueOf(body.get().get("auth_url")).contains("redirect="));
		assertNull(body.get().get("auth_mode"));
		assertNull(response.getHeader("WWW-Authenticate"));
	}

	@Test
	void externalWithoutAuthorizeUrlReturnsNeedAuthUnconfigured() throws Exception {
		gate = new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, new UserAuthUrlBuilder(mcpProperties), loopbackClient(), MAPPER);

		MockHttpServletRequest request = new MockHttpServletRequest("POST", EXT_PATH);
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<Map<String, Object>> body = new AtomicReference<>();

		aFilter.doFilter(request, response, (req, res) -> body.set(gate.whoami("/pages/cart/index")));

		assertEquals(200, response.getStatus());
		assertEquals(Boolean.TRUE, body.get().get("need_auth"));
		assertEquals("authorize_url_unconfigured", body.get().get("auth_error"));
		assertNull(body.get().get("auth_url"));
		assertFalse(UserMcpOAuthChallenge.isRequested());
		assertNull(response.getHeader("WWW-Authenticate"));
	}

	@Test
	void bInvalidBearerWhoamiReturns401WithUserPrm() throws Exception {
		server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));

		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer expired.jwt");
		MockHttpServletResponse response = new MockHttpServletResponse();

		bFilter.doFilter(request, response, (req, res) -> gate.whoami(null));

		assertEquals(401, response.getStatus());
		String wwwAuthenticate = response.getHeader("WWW-Authenticate");
		assertTrue(wwwAuthenticate != null && wwwAuthenticate.contains("realm=\"mcp-user\""));
		assertTrue(wwwAuthenticate.contains(McpPublicUrls.userResourceMetadataUrl(mcpProperties)));

		RecordedRequest recorded = server.takeRequest();
		assertEquals("Bearer expired.jwt", recorded.getHeader(HttpHeaders.AUTHORIZATION));
	}

	@Test
	void validBearerWhoamiSucceedsOnOAuthPath() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setBody("""
						{"code":200,"data":{"user_id":7,"mobile":"13900000000","nickname":"matrix"}}
						"""));

		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer mem.jwt");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<Map<String, Object>> body = new AtomicReference<>();

		bFilter.doFilter(request, response, (req, res) -> body.set(gate.whoami(null)));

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