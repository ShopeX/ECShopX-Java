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
 * Coupon / points query tools for User MCP.
 */
public final class UserAssetTools {

	public static final String COUPONS_LIST_TOOL_NAME = "mcp_user_coupons_list";

	public static final String POINTS_GET_TOOL_NAME = "mcp_user_points_get";

	/** Align with H5 coupon center / usage-history page (`getUserCardList`, not `getCardList`). */
	private static final String COUPONS_PATH = "/api/v1/h5app/wxapp/user/getUserCardList";

	private static final String POINTS_INFO_PATH = "/api/v1/h5app/wxapp/point/member/info";

	private static final String POINTS_LEDGER_PATH = "/api/v1/h5app/wxapp/point/member";

	private static final String COUPONS_SCHEMA = """
			{"type":"object","properties":{\
			"status":{"type":"string","description":"Coupon tab: 1 available, 2 used, 3 expired; default 1"},\
			"limit":{"type":"integer","description":"Page size; default 20"},\
			"page":{"type":"integer","description":"Page number; default 1"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"additionalProperties":false}""";

	private static final String POINTS_SCHEMA = """
			{"type":"object","properties":{\
			"include_ledger":{"type":"boolean","description":"Include recent point ledger; default false"},\
			"ledger_limit":{"type":"integer","description":"Ledger page size; default 10"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"additionalProperties":false}""";

	private UserAssetTools() {
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return List.of(
				couponsListCallback(gate, loopbackClient, objectMapper),
				pointsGetCallback(gate, loopbackClient, objectMapper));
	}

	public static ToolCallback couponsListCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new CouponsListToolCallback(gate, loopbackClient, objectMapper);
	}

	public static ToolCallback pointsGetCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new PointsGetToolCallback(gate, loopbackClient, objectMapper);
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

		protected List<JsonNode> extractList(JsonNode data) {
			List<JsonNode> list = new ArrayList<>();
			JsonNode arr = data;
			if (data != null && data.isObject()) {
				if (data.path("list").isArray()) {
					arr = data.path("list");
				}
				else if (data.path("cards").isArray()) {
					arr = data.path("cards");
				}
			}
			if (arr != null && arr.isArray()) {
				arr.forEach(list::add);
			}
			return list;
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

		protected static boolean boolArg(Map<String, Object> args, String key, boolean defaultValue) {
			Object v = args.get(key);
			if (v == null) {
				return defaultValue;
			}
			if (v instanceof Boolean b) {
				return b;
			}
			String text = String.valueOf(v).trim();
			if (!StringUtils.hasText(text)) {
				return defaultValue;
			}
			return !"0".equals(text) && !"false".equalsIgnoreCase(text);
		}
	}

	private static final class CouponsListToolCallback extends AuthTool {

		private CouponsListToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			super(
					gate,
					loopbackClient,
					objectMapper,
					DefaultToolDefinition.builder()
							.name(COUPONS_LIST_TOOL_NAME)
							.description(
									"List the current member's coupons via the same H5 getUserCardList API as the coupon center (1 available / 2 used / 3 expired).")
							.inputSchema(COUPONS_SCHEMA)
							.build());
		}

		@Override
		protected Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			String status = stringArg(args, "status");
			if (!StringUtils.hasText(status)) {
				status = "1";
			}
			int page = intArg(args, "page", 1, 1, 100);
			int limit = intArg(args, "limit", 20, 1, 50);
			Map<String, Object> query = new LinkedHashMap<>();
			query.put("status", status);
			query.put("page", page);
			query.put("pageSize", limit);
			LoopbackResponse resp = get(COUPONS_PATH, query);
			if (resp.status() < 200 || resp.status() >= 300) {
				return apiFailure(resp, redirect, "优惠券查询失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null) {
					return apiFailure(resp, redirect, "优惠券查询失败");
				}
				List<Map<String, Object>> coupons = new ArrayList<>();
				for (JsonNode item : extractList(data)) {
					Map<String, Object> card = new LinkedHashMap<>();
					copy(card, item, "card_id", "user_card_id", "title", "card_name", "status", "end_date",
							"begin_date", "description", "card_type", "discount", "least_cost", "reduce_cost",
							"tagClass", "code");
					JsonNode nested = item.get("coupon");
					if (nested != null && nested.isObject()) {
						copy(card, nested, "card_id", "title", "card_type", "discount", "least_cost", "reduce_cost",
								"code");
					}
					if (!card.isEmpty()) {
						coupons.add(card);
					}
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("coupons", coupons);
				body.put("status", status);
				if (data.has("total_count")) {
					body.put("total_count", data.path("total_count").asInt());
				}
				if (coupons.isEmpty()) {
					body.put("message", "暂无优惠券");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "优惠券响应解析失败");
				return body;
			}
		}

		private void copy(Map<String, Object> target, JsonNode source, String... fields) {
			for (String field : fields) {
				JsonNode node = source.get(field);
				if (node != null && !node.isNull() && !node.isMissingNode()) {
					if ("title".equals(field) && target.containsKey("title")) {
						continue;
					}
					if ("card_name".equals(field) && !target.containsKey("title")) {
						target.put("title", objectMapper.convertValue(node, Object.class));
						continue;
					}
					if (target.containsKey(field)) {
						continue;
					}
					target.put(field, objectMapper.convertValue(node, Object.class));
				}
			}
		}
	}

	private static final class PointsGetToolCallback extends AuthTool {

		private PointsGetToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			super(
					gate,
					loopbackClient,
					objectMapper,
					DefaultToolDefinition.builder()
							.name(POINTS_GET_TOOL_NAME)
							.description("Get the current member's point balance and optionally recent ledger entries.")
							.inputSchema(POINTS_SCHEMA)
							.build());
		}

		@Override
		protected Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			boolean includeLedger = boolArg(args, "include_ledger", false);
			int ledgerLimit = intArg(args, "ledger_limit", 10, 1, 50);
			LoopbackResponse infoResp = get(POINTS_INFO_PATH, Map.of());
			if (infoResp.status() < 200 || infoResp.status() >= 300) {
				return apiFailure(infoResp, redirect, "积分查询失败");
			}
			try {
				JsonNode info = readData(infoResp);
				if (info == null) {
					return apiFailure(infoResp, redirect, "积分查询失败");
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				copyNumber(body, info, "point");
				copyNumber(body, info, "expired_point");
				copyNumber(body, info, "freeze_point");
				if (includeLedger) {
					Map<String, Object> query = new LinkedHashMap<>();
					query.put("page_no", 1);
					query.put("page_size", ledgerLimit);
					LoopbackResponse ledgerResp = get(POINTS_LEDGER_PATH, query);
					if (ledgerResp.status() == 401 || ledgerResp.status() == 403) {
						return gate.invalidAuthResult(redirect);
					}
					List<Object> ledger = new ArrayList<>();
					if (ledgerResp.status() >= 200 && ledgerResp.status() < 300) {
						JsonNode ledgerData = readData(ledgerResp);
						if (ledgerData != null) {
							for (JsonNode row : extractList(ledgerData)) {
								ledger.add(objectMapper.convertValue(row, Object.class));
							}
						}
					}
					body.put("ledger", ledger);
				}
				if (!body.containsKey("point")) {
					body.put("message", "暂无积分数据");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "积分响应解析失败");
				return body;
			}
		}

		private void copyNumber(Map<String, Object> target, JsonNode source, String field) {
			JsonNode node = source.get(field);
			if (node != null && !node.isNull() && !node.isMissingNode()) {
				target.put(field, objectMapper.convertValue(node, Object.class));
			}
		}
	}
}
