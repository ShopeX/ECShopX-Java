package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.auth.McpBearerAuthFilter;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserMcpOptionalBearerFilterTest {

	private static final String EXT_PATH = "/api/mcp-user-ext";

	private McpProperties mcpProperties;

	@BeforeEach
	void setUp() {
		mcpProperties = new McpProperties();
		mcpProperties.setPublicBaseUrl("https://mcp.example.com");
		mcpProperties.getUser().setPath("/api/mcp-user");
		mcpProperties.getUser().setExtPath(EXT_PATH);
	}

	@AfterEach
	void tearDown() {
		ToolAuthContext.clear();
	}

	@Test
	void allowsAnonymousWithoutSettingContext() throws Exception {
		UserMcpOptionalBearerFilter filter = new UserMcpOptionalBearerFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", EXT_PATH);
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<String> duringChain = new AtomicReference<>("unset");
		filter.doFilter(request, response, (req, res) -> duringChain.set(ToolAuthContext.getBearer()));
		assertNull(duringChain.get());
		assertNull(ToolAuthContext.getBearer());
		assertEquals(200, response.getStatus());
		assertNull(response.getHeader("WWW-Authenticate"));
	}

	@Test
	void setsContextWhenBearerPresent() throws Exception {
		UserMcpOptionalBearerFilter filter = new UserMcpOptionalBearerFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", EXT_PATH);
		request.addHeader("Authorization", "Bearer mem.jwt");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<String> duringChain = new AtomicReference<>();
		filter.doFilter(request, response, (req, res) -> duringChain.set(ToolAuthContext.getBearer()));
		assertEquals("Bearer mem.jwt", duringChain.get());
		assertNull(ToolAuthContext.getBearer());
		assertEquals(200, response.getStatus());
		assertNull(response.getHeader("WWW-Authenticate"));
	}

	@Test
	void anonymousWhoamiBodyDoesNot401() throws Exception {
		UserMcpOptionalBearerFilter filter = new UserMcpOptionalBearerFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", EXT_PATH);
		request.setContentType("application/json");
		request.setContent("""
				{"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"mcp_user_whoami","arguments":{}}}
				""".getBytes());
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, (req, res) -> ((HttpServletResponse) res).setStatus(200));
		assertEquals(200, response.getStatus());
		assertNull(response.getHeader("WWW-Authenticate"));
	}

	@Test
	void doesNotFilterOAuthPath() throws Exception {
		UserMcpOptionalBearerFilter filter = new UserMcpOptionalBearerFilter(mcpProperties);
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mcp-user");
		MockHttpServletResponse response = new MockHttpServletResponse();
		AtomicReference<Boolean> chainRan = new AtomicReference<>(false);
		filter.doFilter(request, response, (req, res) -> chainRan.set(true));
		assertEquals(true, chainRan.get());
		assertNull(ToolAuthContext.getBearer());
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