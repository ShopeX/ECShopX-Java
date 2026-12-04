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
 * Cart query tools for User MCP.
 */
public final class UserCartTools {

	public static final String CART_GET_TOOL_NAME = "mcp_user_cart_get";

	private static final String CART_PATH = "/api/v1/h5app/wxapp/cart";

	private static final String SCHEMA = """
			{"type":"object","properties":{\
			"shop_id":{"type":"integer","description":"Optional shop/distributor filter"},\
			"shop_type":{"type":"string","description":"Shop type; default distributor"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"additionalProperties":false}""";

	private UserCartTools() {
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return List.of(cartGetCallback(gate, loopbackClient, objectMapper));
	}

	public static ToolCallback cartGetCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new CartGetToolCallback(gate, loopbackClient, objectMapper);
	}

	private static final class CartGetToolCallback implements ToolCallback {

		private final UserWhoamiAuthGate gate;
		private final ApiLoopbackClient loopbackClient;
		private final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		private CartGetToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			this.gate = gate;
			this.loopbackClient = loopbackClient;
			this.objectMapper = objectMapper;
			this.definition = DefaultToolDefinition.builder()
					.name(CART_GET_TOOL_NAME)
					.description("Get the current member's cart contents (read-only).")
					.inputSchema(SCHEMA)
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

		private Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			Map<String, Object> query = new LinkedHashMap<>();
			Long shopId = longArg(args, "shop_id");
			if (shopId != null) {
				query.put("shop_id", shopId);
			}
			// Align with H5 cart page / CartController default when shop_type omitted.
			String shopType = stringArg(args, "shop_type");
			query.put("shop_type", StringUtils.hasText(shopType) ? shopType : "distributor");
			LoopbackResponse resp = loopbackClient.execute(new LoopbackRequest(
					"GET",
					CART_PATH,
					query.isEmpty() ? null : query,
					Map.of(HttpHeaders.AUTHORIZATION, normalizeBearer(ToolAuthContext.getBearer())),
					null));
			if (resp.status() == 401 || resp.status() == 403) {
				return gate.invalidAuthResult(redirect);
			}
			if (resp.status() < 200 || resp.status() >= 300) {
				return failure(resp, "购物车查询失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null) {
					return failure(resp, "购物车查询失败");
				}
				List<Map<String, Object>> items = new ArrayList<>();
				for (JsonNode row : extractItems(data)) {
					Map<String, Object> card = toCartCard(row);
					if (!card.isEmpty()) {
						items.add(card);
					}
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("items", items);
				copyIfPresent(body, data, "valid_cart");
				copyIfPresent(body, data, "invalid_cart");
				copyIfPresent(body, data, "cart_count");
				copyIfPresent(body, data, "total_price");
				if (items.isEmpty() && !data.isArray()) {
					// keep raw summary keys already copied; empty message when no line items
					if (!body.containsKey("valid_cart") && !body.containsKey("invalid_cart")) {
						body.put("message", "购物车为空");
					}
					else if (items.isEmpty()) {
						body.put("message", "购物车为空");
					}
				}
				else if (items.isEmpty()) {
					body.put("message", "购物车为空");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "购物车响应解析失败");
				return body;
			}
		}

		private Map<String, Object> toCartCard(JsonNode row) {
			Map<String, Object> card = new LinkedHashMap<>();
			copyIfPresent(card, row, "cart_id");
			copyIfPresent(card, row, "item_id");
			copyIfPresent(card, row, "goods_id");
			copyIfPresent(card, row, "item_name");
			if (!card.containsKey("item_name")) {
				copyIfPresent(card, row, "name");
				if (card.containsKey("name")) {
					card.put("item_name", card.remove("name"));
				}
			}
			copyIfPresent(card, row, "num");
			copyIfPresent(card, row, "price");
			copyIfPresent(card, row, "is_checked");
			copyIfPresent(card, row, "shop_id");
			copyIfPresent(card, row, "distributor_id");
			return card;
		}

		private List<JsonNode> extractItems(JsonNode data) {
			List<JsonNode> items = new ArrayList<>();
			if (data == null) {
				return items;
			}
			if (data.isArray()) {
				data.forEach(items::add);
				return items;
			}
			for (String key : List.of("list", "valid_cart", "cart", "items", "validList")) {
				JsonNode arr = data.path(key);
				if (arr.isArray()) {
					arr.forEach(items::add);
					return items;
				}
			}
			JsonNode valid = data.path("valid_cart");
			if (valid.isObject()) {
				JsonNode nested = valid.path("list");
				if (nested.isArray()) {
					nested.forEach(items::add);
				}
			}
			return items;
		}

		private Map<String, Object> failure(LoopbackResponse resp, String fallback) {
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

		private JsonNode readData(LoopbackResponse resp) throws JsonProcessingException {
			JsonNode root = objectMapper.readTree(resp.body() == null ? "{}" : resp.body());
			if (root.hasNonNull("code") && root.path("code").asInt(-1) != 200) {
				return null;
			}
			return root.has("data") ? root.path("data") : root;
		}

		private void copyIfPresent(Map<String, Object> target, JsonNode source, String field) {
			if (source == null || !source.isObject()) {
				return;
			}
			JsonNode node = source.get(field);
			if (node != null && !node.isNull() && !node.isMissingNode()) {
				target.put(field, objectMapper.convertValue(node, Object.class));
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
				throw new IllegalStateException("Unable to serialize tool result", ex);
			}
		}

		private static String normalizeBearer(String bearer) {
			String trimmed = bearer.strip();
			if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
				return trimmed;
			}
			return "Bearer " + trimmed;
		}

		private static String stringArg(Map<String, Object> args, String key) {
			Object v = args.get(key);
			return v == null ? null : String.valueOf(v).trim();
		}

		private static Long longArg(Map<String, Object> args, String key) {
			Object v = args.get(key);
			if (v == null) {
				return null;
			}
			if (v instanceof Number number) {
				return number.longValue();
			}
			try {
				return Long.parseLong(String.valueOf(v).trim());
			}
			catch (NumberFormatException ex) {
				return null;
			}
		}
	}
}
