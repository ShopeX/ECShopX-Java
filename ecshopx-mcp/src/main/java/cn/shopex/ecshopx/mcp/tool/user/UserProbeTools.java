package cn.shopex.ecshopx.mcp.tool.user;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.DefaultToolDefinition;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UserProbeTools {

	public static final String PING_TOOL_NAME = "mcp_user_ping";
	public static final String WHOAMI_TOOL_NAME = "mcp_user_whoami";

	private static final String WHOAMI_INPUT_SCHEMA = """
			{"type":"object","properties":{"use_external_authorize":{"type":"boolean",\
			"description":"Prefer the configured external H5 authorize page when true"},\
			"redirect":{"type":"string","description":"H5 redirect path after external login"}},\
			"additionalProperties":false}""";

	private UserProbeTools() {
	}

	public static List<ToolCallback> callbacks(UserWhoamiAuthGate gate, ObjectMapper objectMapper) {
		return List.of(new PingToolCallback(gate, objectMapper), new WhoamiToolCallback(gate, objectMapper));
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
			Map<String, Object> args = parseArgs(toolInput);
			Boolean useExternal = args.get("use_external_authorize") instanceof Boolean flag ? flag : null;
			String redirect = args.get("redirect") != null ? String.valueOf(args.get("redirect")) : null;
			return writeJson(gate.whoami(useExternal, redirect));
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