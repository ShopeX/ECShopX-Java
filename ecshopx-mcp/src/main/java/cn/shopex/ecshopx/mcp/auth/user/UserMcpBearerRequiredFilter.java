package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.config.McpPublicUrls;
import cn.shopex.ecshopx.mcp.config.UserMcpPathSupport;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class UserMcpBearerRequiredFilter extends OncePerRequestFilter {

	private static final String BEARER_PREFIX = "Bearer ";

	private final McpProperties mcpProperties;

	public UserMcpBearerRequiredFilter(McpProperties mcpProperties) {
		this.mcpProperties = mcpProperties;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = normalizePath(request);
		return !UserMcpPathSupport.oauthPath(mcpProperties).equals(path);
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (!hasBearerCredential(authorization)) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setHeader(HttpHeaders.WWW_AUTHENTICATE, wwwAuthenticate());
			return;
		}

		ToolAuthContext.setBearer(authorization.trim());
		String sessionId = request.getHeader("Mcp-Session-Id");
		if (StringUtils.hasText(sessionId)) {
			UserMcpOAuthChallenge.bindSession(sessionId.trim());
		}
		ChallengeAwareResponse buffered = new ChallengeAwareResponse(response);
		try {
			filterChain.doFilter(request, buffered);
			if (UserMcpOAuthChallenge.isRequested() || UserMcpOAuthChallenge.isRequested(sessionId)) {
				buffered.sendUnauthorized(wwwAuthenticate());
			}
			else {
				buffered.copyToClient();
			}
		}
		catch (UserMcpOAuthRequiredException ex) {
			buffered.sendUnauthorized(wwwAuthenticate());
		}
		catch (ServletException | RuntimeException ex) {
			if (isOAuthRequired(ex)) {
				buffered.sendUnauthorized(wwwAuthenticate());
			}
			else {
				throw ex;
			}
		}
		finally {
			ToolAuthContext.clear();
			UserMcpOAuthChallenge.clear();
			UserMcpOAuthChallenge.clearSession(sessionId);
		}
	}

	private static boolean isOAuthRequired(Throwable ex) {
		for (Throwable cur = ex; cur != null; cur = cur.getCause()) {
			if (cur instanceof UserMcpOAuthRequiredException) {
				return true;
			}
		}
		return false;
	}

	private String wwwAuthenticate() {
		return "Bearer realm=\"mcp-user\", resource_metadata=\""
				+ McpPublicUrls.userResourceMetadataUrl(mcpProperties) + "\"";
	}

	private static boolean hasBearerCredential(String authorization) {
		if (!StringUtils.hasText(authorization) || authorization.length() < BEARER_PREFIX.length()) {
			return false;
		}
		if (!authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
			return false;
		}
		return StringUtils.hasText(authorization.substring(BEARER_PREFIX.length()).trim());
	}

	private static String normalizePath(HttpServletRequest request) {
		String path = request.getRequestURI();
		String contextPath = request.getContextPath();
		if (StringUtils.hasText(contextPath) && path.startsWith(contextPath)) {
			path = path.substring(contextPath.length());
		}
		if (path.isEmpty()) {
			return "/";
		}
		return path;
	}
}