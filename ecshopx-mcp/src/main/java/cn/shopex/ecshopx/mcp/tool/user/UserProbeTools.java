package cn.shopex.ecshopx.mcp.tool.user;

import cn.shopex.ecshopx.mcp.auth.user.UserMcpTransportAuth;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.DefaultToolDefinition;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UserProbeTools {

	public static final String PING_TOOL_NAME = "mcp_user_ping";
	public static final String WHOAMI_TOOL_NAME = "mcp_user_whoami";

	private static final String WHOAMI_INPUT_SCHEMA = """
			{"type":"object","properties":{"redirect":{"type":"string",\
			"description":"H5 redirect path after external login"}},\
			"additionalProperties":false}""";

	private UserProbeTools() {
	}

	public static List<ToolCallback> callbacks(UserWhoamiAuthGate gate, ObjectMapper objectMapper) {
		return List.of(new PingToolCallback(gate, objectMapper), new WhoamiToolCallback(gate, objectMapper));
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return callbacks(gate, loopbackClient, objectMapper, 38L);
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate,
			ApiLoopbackClient loopbackClient,
			ObjectMapper objectMapper,
			long companyId) {
		List<ToolCallback> tools = new ArrayList<>(callbacks(gate, objectMapper));
		tools.addAll(UserOrderTools.callbacks(gate, loopbackClient, objectMapper));
		tools.addAll(UserMemberTools.callbacks(gate, loopbackClient, objectMapper));
		tools.addAll(UserPromotionTools.callbacks(gate, loopbackClient, objectMapper));
		tools.addAll(UserStoreTools.callbacks(gate, loopbackClient, objectMapper, companyId));
		tools.addAll(UserGoodsTools.callbacks(gate, loopbackClient, objectMapper, companyId));
		return tools;
	}

	private static final class PingToolCallback implements ToolCallback {

		private final UserWhoamiAuthGate gate;
		private final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		private PingToolCallback(UserWhoamiAuthGate gate, ObjectMapper objectMapper) {
			this.gate = gate;
			this.objectMapper = objectMapper;
			this.definition = DefaultToolDefinition.builder()
					.name(PING_TOOL_NAME)
					.description("Public health probe for the ECShopX user MCP server.")
					.inputSchema("{\"type\":\"object\",\"additionalProperties\":false}")
					.build();
		}

		@Override
		public ToolDefinition getToolDefinition() {
			return definition;
		}

		@Override
		public String call(String toolInput) {
			return call(toolInput, null);
		}

		@Override
		public String call(String toolInput, ToolContext toolContext) {
			return writeJson(gate.ping());
		}

		private String writeJson(Map<String, Object> payload) {
			try {
				return objectMapper.writeValueAsString(payload);
			}
			catch (JsonProcessingException ex) {
				throw new IllegalStateException("Unable to serialize probe tool result", ex);
			}
		}
	}

	private static final class WhoamiToolCallback implements ToolCallback {

		private final UserWhoamiAuthGate gate;
		private final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		private WhoamiToolCallback(UserWhoamiAuthGate gate, ObjectMapper objectMapper) {
			this.gate = gate;
			this.objectMapper = objectMapper;
			this.definition = DefaultToolDefinition.builder()
					.name(WHOAMI_TOOL_NAME)
					.description("Resolve the current member identity or return need_auth guidance for user MCP.")
					.inputSchema(WHOAMI_INPUT_SCHEMA)
					.build();
		}

		@Override
		public ToolDefinition getToolDefinition() {
			return definition;
		}

		@Override
		public String call(String toolInput) {
			return call(toolInput, null);
		}

		@Override
		public String call(String toolInput, ToolContext toolContext) {
			UserMcpTransportAuth.bindFromToolContext(toolContext);
			try {
				Map<String, Object> args = parseArgs(toolInput);
				String redirect = args.get("redirect") != null ? String.valueOf(args.get("redirect")) : null;
				return writeJson(gate.whoami(redirect));
			}
			finally {
				UserMcpTransportAuth.unbindToolThread();
			}
		}

		private Map<String, Object> parseArgs(String toolInput) {
			if (!StringUtils.hasText(toolInput) || "{}".equals(toolInput.trim())) {
				return new LinkedHashMap<>();
			}
			try {
				return objectMapper.readValue(toolInput, new TypeReference<>() {
				});
			}
			catch (JsonProcessingException ex) {
				throw new IllegalArgumentException("Invalid tool arguments JSON", ex);
			}
		}

		private String writeJson(Map<String, Object> payload) {
			try {
				return objectMapper.writeValueAsString(payload);
			}
			catch (JsonProcessingException ex) {
				throw new IllegalStateException("Unable to serialize probe tool result", ex);
			}
		}
	}
}