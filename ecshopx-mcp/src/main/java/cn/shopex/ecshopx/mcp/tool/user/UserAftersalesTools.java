package cn.shopex.ecshopx.mcp.tool.user;

import cn.shopex.ecshopx.mcp.auth.user.UserMcpTransportAuth;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.loopback.LoopbackRequest;
import cn.shopex.ecshopx.mcp.loopback.LoopbackResponse;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.DefaultToolDefinition;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aftersales query tools for User MCP.
 */
public final class UserAftersalesTools {

	public static final String AFTERSALES_LIST_TOOL_NAME = "mcp_user_aftersales_list";

	public static final String AFTERSALES_GET_TOOL_NAME = "mcp_user_aftersales_get";

	private static final String LIST_PATH = "/api/v1/h5app/wxapp/aftersales";

	private static final String DETAIL_PATH = "/api/v1/h5app/wxapp/aftersales/info";

	private static final String LIST_SCHEMA = """
			{"type":"object","properties":{\
			"page":{"type":"integer","description":"Page number; default 1"},\
			"limit":{"type":"integer","description":"Page size; default 10"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"additionalProperties":false}""";

	private static final String GET_SCHEMA = """
			{"type":"object","properties":{\
			"aftersales_bn":{"type":"string","description":"Aftersales bill number"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"required":["aftersales_bn"],"additionalProperties":false}""";

	private UserAftersalesTools() {
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return List.of(
				aftersalesListCallback(gate, loopbackClient, objectMapper),
				aftersalesGetCallback(gate, loopbackClient, objectMapper));
	}

	public static ToolCallback aftersalesListCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new AftersalesListToolCallback(gate, loopbackClient, objectMapper);
	}

	public static ToolCallback aftersalesGetCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new AftersalesGetToolCallback(gate, loopbackClient, objectMapper);
	}

	private abstract static class AuthTool implements ToolCallback {

		protected final UserWhoamiAuthGate gate;
		protected final ApiLoopbackClient loopbackClient;
		protected final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		protected AuthTool(
				UserWhoamiAuthGate gate,
				ApiLoopbackClient loopbackClient,
				ObjectMapper objectMapper,
				ToolDefinition definition) {
			this.gate = gate;
			this.loopbackClient = loopbackClient;
			this.objectMapper = objectMapper;
			this.definition = definition;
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
				String redirect = stringArg(args, "redirect");
				Map<String, Object> missing = gate.missingAuthResult(redirect);
				if (missing != null) {
					return writeJson(missing);
				}
				return writeJson(invoke(args, redirect));
			}
			finally {
				UserMcpTransportAuth.unbindToolThread();
			}
		}

		protected abstract Map<String, Object> invoke(Map<String, Object> args, String redirect);

		protected LoopbackResponse get(String path, Map<String, ?> query) {
			return loopbackClient.execute(new LoopbackRequest(
					"GET",
					path,
					query,
					Map.of(HttpHeaders.AUTHORIZATION, normalizeBearer(ToolAuthContext.getBearer())),
					null));
		}

		protected Map<String, Object> apiFailure(LoopbackResponse resp, String redirect, String fallback) {
			if (resp.status() == 401 || resp.status() == 403) {
				return gate.invalidAuthResult(redirect);
			}
			Map<String, Object> body = new LinkedHashMap<>();
			body.put("ok", false);
			body.put("message", fallback);
			try {
				JsonNode root = objectMapper.readTree(resp.body() == null ? "{}" : resp.body());
				if (root.hasNonNull("msg")) {
					body.put("message", root.path("msg").asText(fallback));
				}
			}
			catch (JsonProcessingException ignored) {
				// keep fallback
			}
			return body;
		}

		protected JsonNode readData(LoopbackResponse resp) throws JsonProcessingException {
			JsonNode root = objectMapper.readTree(resp.body() == null ? "{}" : resp.body());
			if (root.hasNonNull("code") && root.path("code").asInt(-1) != 200) {
				return null;
			}
			return root.has("data") ? root.path("data") : root;
		}

		protected Map<String, Object> parseArgs(String toolInput) {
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

		protected String writeJson(Map<String, Object> payload) {
			try {
				return objectMapper.writeValueAsString(payload);
			}
			catch (JsonProcessingException ex) {
				throw new IllegalStateException("Unable to serialize tool result", ex);
			}
		}

		protected static String normalizeBearer(String bearer) {
			String trimmed = bearer.strip();
			if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
				return trimmed;
			}
			return "Bearer " + trimmed;
		}

		protected static String stringArg(Map<String, Object> args, String key) {
			Object v = args.get(key);
			return v == null ? null : String.valueOf(v).trim();
		}

		protected static int intArg(Map<String, Object> args, String key, int defaultValue, int min, int max) {
			Object v = args.get(key);
			if (v == null) {
				return defaultValue;
			}
			int n;
			if (v instanceof Number number) {
				n = number.intValue();
			}
			else {
				try {
					n = Integer.parseInt(String.valueOf(v).trim());
				}
				catch (NumberFormatException ex) {
					return defaultValue;
				}
			}
			if (n < min) {
				return min;
			}
			return Math.min(n, max);
		}
	}

	private static final class AftersalesListToolCallback extends AuthTool {

		private AftersalesListToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			super(
					gate,
					loopbackClient,
					objectMapper,
					DefaultToolDefinition.builder()
							.name(AFTERSALES_LIST_TOOL_NAME)
							.description("List the current member's aftersales tickets.")
							.inputSchema(LIST_SCHEMA)
							.build());
		}

		@Override
		protected Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			int page = intArg(args, "page", 1, 1, 100);
			int limit = intArg(args, "limit", 10, 1, 50);
			Map<String, Object> query = new LinkedHashMap<>();
			query.put("page", page);
			query.put("pageSize", limit);
			LoopbackResponse resp = get(LIST_PATH, query);
			if (resp.status() < 200 || resp.status() >= 300) {
				return apiFailure(resp, redirect, "售后列表查询失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null) {
					return apiFailure(resp, redirect, "售后列表查询失败");
				}
				List<Map<String, Object>> rows = new ArrayList<>();
				JsonNode list = data.path("list");
				if (!list.isArray() && data.isArray()) {
					list = data;
				}
				if (list.isArray()) {
					for (JsonNode item : list) {
						Map<String, Object> card = new LinkedHashMap<>();
						copy(card, item, "aftersales_bn", "order_id", "aftersales_status", "progress",
								"aftersales_type", "create_time", "refund_fee");
						if (!card.isEmpty()) {
							rows.add(card);
						}
					}
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("aftersales", rows);
				if (rows.isEmpty()) {
					body.put("message", "暂无售后单");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "售后列表响应解析失败");
				return body;
			}
		}

		private void copy(Map<String, Object> target, JsonNode source, String... fields) {
			for (String field : fields) {
				JsonNode node = source.get(field);
				if (node != null && !node.isNull() && !node.isMissingNode()) {
					target.put(field, objectMapper.convertValue(node, Object.class));
				}
			}
		}
	}

	private static final class AftersalesGetToolCallback extends AuthTool {

		private AftersalesGetToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			super(
					gate,
					loopbackClient,
					objectMapper,
					DefaultToolDefinition.builder()
							.name(AFTERSALES_GET_TOOL_NAME)
							.description("Get aftersales ticket detail by aftersales_bn for the current member.")
							.inputSchema(GET_SCHEMA)
							.build());
		}

		@Override
		protected Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			String bn = stringArg(args, "aftersales_bn");
			if (!StringUtils.hasText(bn)) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "aftersales_bn 不能为空");
				return body;
			}
			LoopbackResponse resp = get(DETAIL_PATH, Map.of("aftersales_bn", bn.trim()));
			if (resp.status() < 200 || resp.status() >= 300) {
				return apiFailure(resp, redirect, "售后详情查询失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null || data.isMissingNode() || data.isNull()
						|| (data.isObject() && data.isEmpty())) {
					return apiFailure(resp, redirect, "售后单不存在或无权查看");
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("aftersales_bn", bn.trim());
				body.put("aftersales", objectMapper.convertValue(data, Object.class));
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "售后详情响应解析失败");
				return body;
			}
		}
	}
}
