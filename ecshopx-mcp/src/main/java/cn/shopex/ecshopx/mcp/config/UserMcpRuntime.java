package cn.shopex.ecshopx.mcp.config;

import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.WebMvcStreamableServerTransportProvider;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * Owns the User MCP Streamable transport + sync server without exposing the transport
 * as a {@code WebMvcStreamableServerTransportProvider} bean (that type collides with
 * Spring AI Admin autoconfig injection).
 */
public final class UserMcpRuntime implements AutoCloseable {

	private final WebMvcStreamableServerTransportProvider transport;

	private final McpSyncServer server;

	public UserMcpRuntime(WebMvcStreamableServerTransportProvider transport, McpSyncServer server) {
		this.transport = transport;
		this.server = server;
	}

	public McpSyncServer server() {
		return server;
	}

	public RouterFunction<ServerResponse> routerFunction() {
		return transport.getRouterFunction();
	}

	@Override
	public void close() {
		try {
			transport.closeGracefully();
		}
		catch (Exception ignored) {
			// best-effort shutdown
		}
		try {
			server.closeGracefully();
		}
		catch (Exception ignored) {
			// best-effort shutdown
		}
	}
}
