package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import io.modelcontextprotocol.common.McpTransportContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.function.ServerRequest;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMcpTransportAuthTest {

	@AfterEach
	void tearDown() {
		ToolAuthContext.clear();
		UserMcpOAuthChallenge.clear();
		UserMcpOAuthChallenge.clearSession("sess-1");
		UserMcpCompanyContext.clearSession("sess-1");
		UserMcpCompanyContext.clear();
	}

	@Test
	void extractCapturesAuthorizationAndSessionChallengeSlot() {
		MockHttpServletRequest raw = new MockHttpServletRequest("POST", "/api/mcp-user");
		raw.addHeader(HttpHeaders.AUTHORIZATION, "Bearer mem.jwt");
		raw.addHeader("Mcp-Session-Id", "sess-1");
		ServerRequest request = ServerRequest.create(raw, java.util.List.of());

		McpTransportContext ctx = UserMcpTransportAuth.extract(request);
		assertEquals("Bearer mem.jwt", ctx.get(UserMcpTransportAuth.AUTHORIZATION_KEY));
		assertEquals("sess-1", ctx.get(UserMcpTransportAuth.SESSION_ID_KEY));
		assertEquals(1L, ctx.get(UserMcpTransportAuth.COMPANY_ID_KEY));
		AtomicBoolean slot = assertInstanceOf(AtomicBoolean.class, ctx.get(UserMcpTransportAuth.OAUTH_CHALLENGE_KEY));
		assertFalse(slot.get());

		UserMcpOAuthChallenge.bindSlot(slot);
		UserMcpOAuthChallenge.bindSession("sess-1");
		UserMcpOAuthChallenge.request();
		assertTrue(slot.get());
		assertTrue(UserMcpOAuthChallenge.isRequested("sess-1"));
	}

	@Test
	void extractReadsCompanyIdFromQueryAndStickyToSession() {
		MockHttpServletRequest withQuery = new MockHttpServletRequest("POST", "/api/mcp-user");
		withQuery.setParameter("company_id", "38");
		withQuery.addHeader("Mcp-Session-Id", "sess-1");
		McpTransportContext first =
				UserMcpTransportAuth.extract(ServerRequest.create(withQuery, java.util.List.of()));
		assertEquals(38L, first.get(UserMcpTransportAuth.COMPANY_ID_KEY));

		MockHttpServletRequest later = new MockHttpServletRequest("POST", "/api/mcp-user");
		later.addHeader("Mcp-Session-Id", "sess-1");
		McpTransportContext second =
				UserMcpTransportAuth.extract(ServerRequest.create(later, java.util.List.of()));
		assertEquals(38L, second.get(UserMcpTransportAuth.COMPANY_ID_KEY));
	}
}
