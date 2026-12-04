package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMcpBearerRequiredFilterTest {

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
	void rejectsMissingBearerWithUserPrm() throws Exception {
		UserMcpBearerRequiredFilter filter = new UserMcpBearerRequiredFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, new MockFilterChain());
		assertEquals(401, response.getStatus());
		assertTrue(response.getHeader("WWW-Authenticate").contains("/.well-known/oauth-protected-resource/api/mcp-user"));
	}

	@Test
	void setsContextAndForwardsWithBearer() throws Exception {
		UserMcpBearerRequiredFilter filter = new UserMcpBearerRequiredFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		request.addHeader("Authorization", "Bearer mem.jwt");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<String> during = new AtomicReference<>();
		filter.doFilter(request, response, (req, res) -> during.set(ToolAuthContext.getBearer()));
		assertEquals("Bearer mem.jwt", during.get());
		assertEquals(200, response.getStatus());
	}

	@Test
	void convertsOAuthRequiredExceptionTo401() throws Exception {
		UserMcpBearerRequiredFilter filter = new UserMcpBearerRequiredFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		request.addHeader("Authorization", "Bearer mem.jwt");
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, (req, res) -> {
			throw new UserMcpOAuthRequiredException();
		});
		assertEquals(401, response.getStatus());
	}

	@Test
	void convertsCrossThreadSessionChallengeTo401() throws Exception {
		UserMcpBearerRequiredFilter filter = new UserMcpBearerRequiredFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		request.addHeader("Authorization", "Bearer mem.jwt");
		request.addHeader("Mcp-Session-Id", "sess-cross");
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, (req, res) -> {
			java.util.concurrent.atomic.AtomicBoolean slot = new java.util.concurrent.atomic.AtomicBoolean(false);
			UserMcpOAuthChallenge.attach("sess-cross", slot);
			Thread worker = new Thread(() -> {
				UserMcpOAuthChallenge.bindSlot(slot);
				UserMcpOAuthChallenge.bindSession("sess-cross");
				UserMcpOAuthChallenge.request();
			});
			worker.start();
			try {
				worker.join();
			}
			catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
				throw new IllegalStateException(ex);
			}
			((jakarta.servlet.http.HttpServletResponse) res).setStatus(200);
			res.getWriter().write("{\"isError\":true}");
		});
		assertEquals(401, response.getStatus());
		assertTrue(response.getHeader("WWW-Authenticate").contains("mcp-user"));
	}
}