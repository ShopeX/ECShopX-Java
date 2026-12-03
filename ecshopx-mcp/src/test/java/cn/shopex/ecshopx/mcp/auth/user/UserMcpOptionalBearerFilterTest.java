package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.auth.McpBearerAuthFilter;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMcpOptionalBearerFilterTest {

	private McpProperties mcpProperties;

	@BeforeEach
	void setUp() {
		mcpProperties = new McpProperties();
		mcpProperties.setPublicBaseUrl("https://mcp.example.com");
		mcpProperties.getUser().setPath("/api/mcp-user");
	}

	@AfterEach
	void tearDown() {
		ToolAuthContext.clear();
		UserMcpOAuthChallenge.clear();
	}

	@Test
	void allowsAnonymousWithoutSettingContext() throws Exception {
		UserMcpOptionalBearerFilter filter = new UserMcpOptionalBearerFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<String> duringChain = new AtomicReference<>("unset");
		filter.doFilter(request, response, (req, res) -> duringChain.set(ToolAuthContext.getBearer()));
		assertNull(duringChain.get());
		assertNull(ToolAuthContext.getBearer());
		assertEquals(200, response.getStatus());
	}

	@Test
	void setsContextWhenBearerPresent() throws Exception {
		UserMcpOptionalBearerFilter filter = new UserMcpOptionalBearerFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		request.addHeader("Authorization", "Bearer mem.jwt");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<String> duringChain = new AtomicReference<>();
		filter.doFilter(request, response, (req, res) -> duringChain.set(ToolAuthContext.getBearer()));
		assertEquals("Bearer mem.jwt", duringChain.get());
		assertNull(ToolAuthContext.getBearer());
		assertEquals(200, response.getStatus());
	}

	@Test
	void writes401WhenChallengeRequested() throws Exception {
		UserMcpOptionalBearerFilter filter = new UserMcpOptionalBearerFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, (req, res) -> UserMcpOAuthChallenge.request());
		assertEquals(401, response.getStatus());
		String wwwAuth = response.getHeader("WWW-Authenticate");
		assertTrue(wwwAuth != null && wwwAuth.contains("resource_metadata"));
		assertTrue(wwwAuth.contains("/.well-known/oauth-protected-resource/api/mcp-user"));
	}

	@Test
	void writes401EvenAfterStreamableBodyWritten() throws Exception {
		UserMcpOptionalBearerFilter filter = new UserMcpOptionalBearerFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, (req, res) -> {
			HttpServletResponse http = (HttpServletResponse) res;
			http.setStatus(200);
			http.setContentType("text/event-stream");
			http.getWriter().write("data:{\"need_auth\":true}\n\n");
			http.getWriter().flush();
			UserMcpOAuthChallenge.request();
		});
		assertEquals(401, response.getStatus());
		String wwwAuth = response.getHeader("WWW-Authenticate");
		assertTrue(wwwAuth != null && wwwAuth.contains("realm=\"mcp-user\""));
		assertTrue(response.getContentAsString() == null || response.getContentAsString().isEmpty()
				|| !response.getContentAsString().contains("need_auth"));
	}

	@Test
	void adminFilterStill401WithoutBearer() throws Exception {
		McpBearerAuthFilter filter = new McpBearerAuthFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp");
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, new MockFilterChain());
		assertEquals(401, response.getStatus());
	}
}