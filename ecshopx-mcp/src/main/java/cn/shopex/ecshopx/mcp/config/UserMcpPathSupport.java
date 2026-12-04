package cn.shopex.ecshopx.mcp.config;

public final class UserMcpPathSupport {
	private UserMcpPathSupport() {}

	public static String normalize(String path, String defaultPath) {
		String value = (path == null || path.isBlank()) ? defaultPath : path.trim();
		if (!value.startsWith("/")) {
			value = "/" + value;
		}
		return value;
	}

	public static String oauthPath(McpProperties props) {
		return normalize(props.getUser().getPath(), "/api/mcp-user");
	}

	public static String extPath(McpProperties props) {
		return normalize(props.getUser().getExtPath(), "/api/mcp-user-ext");
	}

	public static void requireDistinctUserPaths(McpProperties props) {
		String b = oauthPath(props);
		String a = extPath(props);
		if (b.equals(a)) {
			throw new IllegalStateException("ecx.mcp.user.path and ecx.mcp.user.ext-path must differ; both are " + b);
		}
	}
}