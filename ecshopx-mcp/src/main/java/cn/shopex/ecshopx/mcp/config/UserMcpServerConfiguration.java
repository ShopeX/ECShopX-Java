package cn.shopex.ecshopx.mcp.config;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthMode;
import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpTransportAuth;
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
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.List;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class UserMcpServerConfiguration {

	@Bean
	UserWhoamiAuthGate userWhoamiAuthGateB(
			UserAuthUrlBuilder authUrlBuilder,
			ApiLoopbackClient loopbackClient,
			@Qualifier("objectMapper") ObjectMapper objectMapper) {
		return new UserWhoamiAuthGate(UserAuthMode.OAUTH_B, authUrlBuilder, loopbackClient, objectMapper);
	}

	@Bean
	UserWhoamiAuthGate userWhoamiAuthGateA(
			UserAuthUrlBuilder authUrlBuilder,
			ApiLoopbackClient loopbackClient,
			@Qualifier("objectMapper") ObjectMapper objectMapper) {
		return new UserWhoamiAuthGate(UserAuthMode.EXTERNAL_A, authUrlBuilder, loopbackClient, objectMapper);
	}

	/**
	 * Build User MCP transport+server in one place. Do <strong>not</strong> expose
	 * {@link WebMvcStreamableServerTransportProvider} or a second {@link McpSyncServer}
	 * as beans — Spring AI Admin autoconfig injects those types and a second bean
	 * steals {@code /api/mcp-user}.
	 */
	@Bean(value = "userMcpRuntime", destroyMethod = "close")
	UserMcpRuntime userMcpRuntime(
			@Qualifier("objectMapper") ObjectMapper objectMapper,
			McpProperties props,
			ApiLoopbackClient loopbackClient,
			@Qualifier("userWhoamiAuthGateB") UserWhoamiAuthGate gateB) {
		UserMcpPathSupport.requireDistinctUserPaths(props);
		return createRuntime(
				objectMapper,
				loopbackClient,
				UserMcpPathSupport.oauthPath(props),
				"ecshopx-user",
				gateB,
				props.getUser().getCompanyId());
	}

	@Bean(value = "userMcpExtRuntime", destroyMethod = "close")
	UserMcpRuntime userMcpExtRuntime(
			@Qualifier("objectMapper") ObjectMapper objectMapper,
			McpProperties props,
			ApiLoopbackClient loopbackClient,
			@Qualifier("userWhoamiAuthGateA") UserWhoamiAuthGate gateA) {
		return createRuntime(
				objectMapper,
				loopbackClient,
				UserMcpPathSupport.extPath(props),
				"ecshopx-user-ext",
				gateA,
				props.getUser().getCompanyId());
	}

	static UserMcpRuntime createRuntime(
			ObjectMapper objectMapper,
			ApiLoopbackClient loopbackClient,
			String endpoint,
			String serverName,
			UserWhoamiAuthGate gate,
			long companyId) {
		// Cursor sends newer client capability fields (e.g. elicitation.form) that MCP SDK
		// 0.16 schema classes do not declare; ignore unknowns so initialize can succeed.
		ObjectMapper mcpJsonMapper = objectMapper.copy()
				.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		WebMvcStreamableServerTransportProvider transport = WebMvcStreamableServerTransportProvider.builder()
				.jsonMapper(new JacksonMcpJsonMapper(mcpJsonMapper))
				.mcpEndpoint(endpoint)
				.contextExtractor(UserMcpTransportAuth.contextExtractor())
				.build();
		List<ToolCallback> tools = UserProbeTools.callbacks(gate, loopbackClient, objectMapper, companyId);
		var specs = McpToolUtils.toSyncToolSpecification(tools);
		McpSyncServer server = McpServer.sync(transport)
				.serverInfo(serverName, "0.1.0")
				.capabilities(McpSchema.ServerCapabilities.builder().tools(true).build())
				.tools(specs)
				.build();
		return new UserMcpRuntime(transport, server);
	}

	@Bean("userMcpRouterFunction")
	RouterFunction<ServerResponse> userMcpRouterFunction(@Qualifier("userMcpRuntime") UserMcpRuntime userMcpRuntime) {
		return userMcpRuntime.routerFunction();
	}

	@Bean("userMcpExtRouterFunction")
	RouterFunction<ServerResponse> userMcpExtRouterFunction(
			@Qualifier("userMcpExtRuntime") UserMcpRuntime userMcpExtRuntime) {
		return userMcpExtRuntime.routerFunction();
	}
}