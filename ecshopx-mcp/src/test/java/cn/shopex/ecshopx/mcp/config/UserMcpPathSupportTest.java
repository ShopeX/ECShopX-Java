package cn.shopex.ecshopx.mcp.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserMcpPathSupportTest {
	@Test
	void normalizeAddsLeadingSlashAndDefault() {
		assertEquals("/api/mcp-user-ext", UserMcpPathSupport.normalize(null, "/api/mcp-user-ext"));
		assertEquals("/api/mcp-user-ext", UserMcpPathSupport.normalize("api/mcp-user-ext", "/api/mcp-user-ext"));
	}

	@Test
	void requireDistinctRejectsCollision() {
		McpProperties props = new McpProperties();
		props.getUser().setPath("/api/mcp-user");
		props.getUser().setExtPath("/api/mcp-user");
		assertThrows(IllegalStateException.class, () -> UserMcpPathSupport.requireDistinctUserPaths(props));
	}
}