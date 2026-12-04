package cn.shopex.ecshopx.mcp.config;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthMode;
import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.tool.user.UserProbeTools;
import cn.shopex.ecshopx.mcp.tool.user.UserWhoamiAuthGate;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.json.jackson.JacksonMcpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.WebMvcStreamableServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.mcp.McpToolUtils;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.List;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class UserMcpServerConfiguration {

	@Bean
	UserWhoamiAuthGate userWhoamiAuthGate(
			UserAuthUrlBuilder authUrlBuilder,
			ApiLoopbackClient loopbackClient,
			@Qualifier("objectMapper") ObjectMapper objectMapper) {
		// TODO Task 4: split into mode-specific beans (OAUTH_B / EXTERNAL_A).
		return new UserWhoamiAuthGate(UserAuthMode.OAUTH_B, authUrlBuilder, loopbackClient, objectMapper);
	}

	/**
	 * Build User MCP transport+server in one place. Do <strong>not</strong> expose
	 * {@link WebMvcStreamableServerTransportProvider} or a second {@link McpSyncServer}
	 * as beans — Spring AI Admin autoconfig injects those types and a second bean
	 * steals {@code /api/mcp-user}.
	 */
	@Bean(destroyMethod = "close")
	UserMcpRuntime userMcpRuntime(
			@Qualifier("objectMapper") ObjectMapper objectMapper,
			McpProperties props,
			UserWhoamiAuthGate gate) {
		String endpoint = props.getUser().getPath();
		if (!StringUtils.hasText(endpoint)) {
			endpoint = "/api/mcp-user";
		}
		if (!endpoint.startsWith("/")) {
			endpoint = "/" + endpoint;
		}
		// Cursor sends newer client capability fields (e.g. elicitation.form) that MCP SDK
		// 0.16 schema classes do not declare; ignore unknowns so initialize can succeed.
		ObjectMapper mcpJsonMapper = objectMapper.copy()
				.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		WebMvcStreamableServerTransportProvider transport = WebMvcStreamableServerTransportProvider.builder()
				.jsonMapper(new JacksonMcpJsonMapper(mcpJsonMapper))
				.mcpEndpoint(endpoint)
				.build();
		List<ToolCallback> tools = UserProbeTools.callbacks(gate, objectMapper);
		var specs = McpToolUtils.toSyncToolSpecification(tools);
		McpSyncServer server = McpServer.sync(transport)
				.serverInfo("ecshopx-user", "0.1.0")
				.capabilities(McpSchema.ServerCapabilities.builder().tools(true).build())
				.tools(specs)
				.build();
		return new UserMcpRuntime(transport, server);
	}

	@Bean("userMcpRouterFunction")
	RouterFunction<ServerResponse> userMcpRouterFunction(UserMcpRuntime userMcpRuntime) {
		return userMcpRuntime.routerFunction();
	}
}
