package cn.shopex.ecshopx.mcp.auth.user;

/**
 * Thrown when User MCP self-OAuth (B) is required. Paired with
 * {@link UserMcpOAuthChallenge}; the filter converts the request to HTTP 401.
 */
public final class UserMcpOAuthRequiredException extends RuntimeException {

	public UserMcpOAuthRequiredException() {
		super("Member OAuth authorization required");
	}
}
