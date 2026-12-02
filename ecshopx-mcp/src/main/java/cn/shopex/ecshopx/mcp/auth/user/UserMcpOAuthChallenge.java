package cn.shopex.ecshopx.mcp.auth.user;

public final class UserMcpOAuthChallenge {

	private static final ThreadLocal<Boolean> REQUESTED = new ThreadLocal<>();

	private UserMcpOAuthChallenge() {
	}

	public static void request() {
		REQUESTED.set(Boolean.TRUE);
	}

	public static boolean isRequested() {
		return Boolean.TRUE.equals(REQUESTED.get());
	}

	public static void clear() {
		REQUESTED.remove();
	}
}