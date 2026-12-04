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
 * Nearby store tools for User MCP (ECX-11542).
 */
public final class UserStoreTools {

	public static final String STORES_NEARBY_TOOL_NAME = "mcp_user_stores_nearby";

	private static final String DISTRIBUTOR_ALL_LIST_PATH = "/api/v1/h5app/wxapp/distributor/alllist";

	private static final String SCHEMA = """
			{"type":"object","properties":{\
			"lat":{"type":"number","description":"Latitude"},\
			"lng":{"type":"number","description":"Longitude"},\
			"region":{"type":"string","description":"Region/address text when location is unavailable"},\
			"limit":{"type":"integer","description":"Max stores; default 10"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"additionalProperties":false}""";

	private UserStoreTools() {
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate,
			ApiLoopbackClient loopbackClient,
			ObjectMapper objectMapper,
			long companyId) {
		return List.of(storesNearbyCallback(gate, loopbackClient, objectMapper, companyId));
	}

	public static ToolCallback storesNearbyCallback(
			UserWhoamiAuthGate gate,
			ApiLoopbackClient loopbackClient,
			ObjectMapper objectMapper,
			long companyId) {
		return new StoresNearbyToolCallback(gate, loopbackClient, objectMapper, companyId);
	}

	private static final class StoresNearbyToolCallback implements ToolCallback {

		private final UserWhoamiAuthGate gate;
		private final ApiLoopbackClient loopbackClient;
		private final ObjectMapper objectMapper;
		private final long companyId;
		private final ToolDefinition definition;

		private StoresNearbyToolCallback(
				UserWhoamiAuthGate gate,
				ApiLoopbackClient loopbackClient,
				ObjectMapper objectMapper,
				long companyId) {
			this.gate = gate;
			this.loopbackClient = loopbackClient;
			this.objectMapper = objectMapper;
			this.companyId = companyId;
			this.definition = DefaultToolDefinition.builder()
					.name(STORES_NEARBY_TOOL_NAME)
					.description(
							"Find nearby stores by coordinates or region text; asks for location when neither is provided.")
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
				return writeJson(invoke(args));
			}
			finally {
				UserMcpTransportAuth.unbindToolThread();
			}
		}

		private Map<String, Object> invoke(Map<String, Object> args) {
			String lat = numberArg(args, "lat");
			String lng = numberArg(args, "lng");
			String region = stringArg(args, "region");
			int limit = intArg(args, "limit", 10, 1, 50);
			boolean hasCoords = StringUtils.hasText(lat) && StringUtils.hasText(lng);
			boolean hasRegion = StringUtils.hasText(region);
			if (!hasCoords && !hasRegion) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("need_location", true);
				body.put("stores", List.of());
				body.put("message", "请提供定位坐标或区域信息后再查询附近门店");
				return body;
			}

			Map<String, Object> query = new LinkedHashMap<>();
			query.put("company_id", companyId);
			query.put("page", 1);
			query.put("pageSize", limit);
			if (hasCoords) {
				query.put("lat", lat);
				query.put("lng", lng);
			}
			if (hasRegion) {
				applyRegion(query, region.trim());
			}

			Map<String, String> headers = new LinkedHashMap<>();
			String bearer = ToolAuthContext.getBearer();
			if (StringUtils.hasText(bearer)) {
				headers.put(HttpHeaders.AUTHORIZATION, normalizeBearer(bearer));
			}
			LoopbackResponse resp = loopbackClient.execute(new LoopbackRequest(
					"GET", DISTRIBUTOR_ALL_LIST_PATH, query, headers, null));
			if (resp.status() == 401 || resp.status() == 403) {
				return gate.invalidAuthResult(stringArg(args, "redirect"));
			}
			if (resp.status() < 200 || resp.status() >= 300) {
				return failure(resp, "附近门店查询失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null) {
					return failure(resp, "附近门店查询失败");
				}
				List<Map<String, Object>> stores = new ArrayList<>();
				for (JsonNode item : extractList(data)) {
					if (stores.size() >= limit) {
						break;
					}
					Map<String, Object> card = toStoreCard(item);
					if (!card.isEmpty()) {
						stores.add(card);
					}
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("need_location", false);
				body.put("stores", stores);
				if (stores.isEmpty()) {
					body.put("message", "附近暂无门店");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "门店响应解析失败");
				return body;
			}
		}

		private Map<String, Object> toStoreCard(JsonNode item) {
			Map<String, Object> card = new LinkedHashMap<>();
			String id = firstText(item, "distributor_id", "shop_id", "store_id", "id");
			String name = firstText(item, "name", "distributor_name", "shop_name", "store_name", "title");
			if (!StringUtils.hasText(name) && !StringUtils.hasText(id)) {
				return card;
			}
			if (StringUtils.hasText(id)) {
				card.put("store_id", coerceId(id));
			}
			if (StringUtils.hasText(name)) {
				card.put("name", name);
			}
			copyIfPresent(card, item, "address");
			copyIfPresent(card, item, "mobile");
			copyIfPresent(card, item, "phone");
			copyIfPresent(card, item, "lat");
			copyIfPresent(card, item, "lng");
			copyIfPresent(card, item, "distance");
			copyIfPresent(card, item, "province");
			copyIfPresent(card, item, "city");
			copyIfPresent(card, item, "area");
			copyIfPresent(card, item, "business_hours");
			return card;
		}

		private static void applyRegion(Map<String, Object> query, String region) {
			String[] parts = region.split("[\\s,，/]+");
			List<String> tokens = new ArrayList<>();
			for (String part : parts) {
				if (StringUtils.hasText(part)) {
					tokens.add(part.trim());
				}
			}
			if (tokens.isEmpty()) {
				query.put("name", region);
				return;
			}
			if (tokens.size() == 1) {
				String only = tokens.get(0);
				if (only.endsWith("省") || only.endsWith("市") || only.endsWith("区") || only.endsWith("县")) {
					if (only.endsWith("省")) {
						query.put("province", only);
					}
					else if (only.endsWith("市")) {
						query.put("city", only);
					}
					else {
						query.put("city", only);
					}
				}
				else {
					query.put("name", only);
					query.put("city", only);
				}
				return;
			}
			query.put("province", tokens.get(0));
			query.put("city", tokens.get(1));
			if (tokens.size() > 2) {
				query.put("name", String.join(" ", tokens.subList(2, tokens.size())));
			}
		}

		private List<JsonNode> extractList(JsonNode data) {
			List<JsonNode> list = new ArrayList<>();
			JsonNode arr = data;
			if (data.isObject()) {
				if (data.path("list").isArray()) {
					arr = data.path("list");
				}
				else if (data.path("distributor_list").isArray()) {
					arr = data.path("distributor_list");
				}
				else if (data.path("stores").isArray()) {
					arr = data.path("stores");
				}
			}
			if (arr.isArray()) {
				arr.forEach(list::add);
			}
			return list;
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

		private static String numberArg(Map<String, Object> args, String key) {
			Object v = args.get(key);
			if (v == null) {
				return null;
			}
			if (v instanceof Number number) {
				return String.valueOf(number);
			}
			String text = String.valueOf(v).trim();
			return StringUtils.hasText(text) ? text : null;
		}

		private static int intArg(Map<String, Object> args, String key, int defaultValue, int min, int max) {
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

		private static String firstText(JsonNode node, String... fields) {
			for (String field : fields) {
				JsonNode value = node.get(field);
				if (value != null && !value.isNull() && StringUtils.hasText(value.asText())) {
					return value.asText().trim();
				}
			}
			return null;
		}

		private static Object coerceId(String raw) {
			try {
				return Long.parseLong(raw.trim());
			}
			catch (NumberFormatException ex) {
				return raw.trim();
			}
		}
	}
}
