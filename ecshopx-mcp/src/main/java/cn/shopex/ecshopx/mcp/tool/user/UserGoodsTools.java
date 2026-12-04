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
 * Goods recommendation tools for User MCP (ECX-11534).
 */
public final class UserGoodsTools {

	public static final String GOODS_RECOMMEND_TOOL_NAME = "mcp_user_goods_recommend";

	public static final String GOODS_SEARCH_TOOL_NAME = "mcp_user_goods_search";

	public static final String GOODS_GET_TOOL_NAME = "mcp_user_goods_get";

	private static final String ITEMS_LIST_PATH = "/api/v1/h5app/wxapp/goods/items";

	private static final String ITEM_DETAIL_PATH = "/api/v1/h5app/wxapp/goods/items/";

	private static final String ITEM_PRICE_STORE_PATH = "/api/v1/h5app/wxapp/goods/items_price_store/";

	private static final String ITEM_DETAIL_PAGE = "pages/item/espier-detail?id=";

	/** H5 mall search/list default; API falls back to {@code services} when omitted. */
	private static final String DEFAULT_ITEM_TYPE = "normal";

	private static final String SCHEMA = """
			{"type":"object","properties":{\
			"query":{"type":"string","description":"User need / keyword"},\
			"budget_max":{"type":"number","description":"Budget upper bound in fen"},\
			"limit":{"type":"integer","description":"Max recommendations; default 3, max 3"},\
			"item_type":{"type":"string","description":"Goods item_type; default normal (physical mall)"},\
			"record_impression":{"type":"boolean","description":"Whether to mark recommendation impression; default true"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"required":["query"],"additionalProperties":false}""";

	private static final String SEARCH_SCHEMA = """
			{"type":"object","properties":{\
			"keywords":{"type":"string","description":"Search keywords"},\
			"page":{"type":"integer","description":"Page number; default 1"},\
			"limit":{"type":"integer","description":"Page size; default 10, max 50"},\
			"item_type":{"type":"string","description":"Goods item_type; default normal (physical mall)"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"required":["keywords"],"additionalProperties":false}""";

	private static final String GET_SCHEMA = """
			{"type":"object","properties":{\
			"item_id":{"type":"string","description":"Goods item id"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"required":["item_id"],"additionalProperties":false}""";

	private UserGoodsTools() {
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return List.of(
				goodsRecommendCallback(gate, loopbackClient, objectMapper),
				goodsSearchCallback(gate, loopbackClient, objectMapper),
				goodsGetCallback(gate, loopbackClient, objectMapper));
	}

	public static ToolCallback goodsRecommendCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new GoodsRecommendToolCallback(gate, loopbackClient, objectMapper);
	}

	public static ToolCallback goodsSearchCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new GoodsSearchToolCallback(gate, loopbackClient, objectMapper);
	}

	public static ToolCallback goodsGetCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new GoodsGetToolCallback(gate, loopbackClient, objectMapper);
	}

	private static final class GoodsRecommendToolCallback implements ToolCallback {

		private final UserWhoamiAuthGate gate;
		private final ApiLoopbackClient loopbackClient;
		private final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		private GoodsRecommendToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			this.gate = gate;
			this.loopbackClient = loopbackClient;
			this.objectMapper = objectMapper;
			this.definition = DefaultToolDefinition.builder()
					.name(GOODS_RECOMMEND_TOOL_NAME)
					.description(
							"Recommend up to 3 currently sellable goods matching a query with live price/stock and reasons.")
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
			String query = stringArg(args, "query");
			if (!StringUtils.hasText(query)) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "query 不能为空");
				return body;
			}
			int limit = intArg(args, "limit", 3, 1, 3);
			Long budgetMax = longArg(args, "budget_max");
			boolean recordImpression = booleanArg(args, "record_impression", true);

			Map<String, Object> listQuery = new LinkedHashMap<>();
			listQuery.put("company_id", ToolAuthContext.getCompanyId());
			listQuery.put("keywords", query.trim());
			listQuery.put("item_type", resolveItemType(args));
			listQuery.put("page", 1);
			listQuery.put("pageSize", Math.max(limit * 4, 12));
			LoopbackResponse listResp = get(ITEMS_LIST_PATH, listQuery);
			if (listResp.status() == 401 || listResp.status() == 403) {
				return gate.invalidAuthResult(redirect);
			}
			if (listResp.status() < 200 || listResp.status() >= 300) {
				return failure(listResp, "商品推荐查询失败");
			}

			try {
				JsonNode data = readData(listResp);
				if (data == null) {
					return failure(listResp, "商品推荐查询失败");
				}
				List<Map<String, Object>> items = new ArrayList<>();
				int considered = 0;
				for (JsonNode candidate : extractList(data)) {
					if (items.size() >= limit) {
						break;
					}
					considered++;
					Map<String, Object> card = evaluateCandidate(candidate, query.trim(), budgetMax);
					if (card != null) {
						items.add(card);
					}
					if (considered >= Math.max(limit * 4, 12)) {
						break;
					}
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("items", items);
				body.put("impression_recorded", recordImpression && !items.isEmpty());
				if (items.isEmpty()) {
					body.put("message", "未找到符合条件的可售商品");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "商品推荐响应解析失败");
				return body;
			}
		}

		private Map<String, Object> evaluateCandidate(JsonNode candidate, String query, Long budgetMax) {
			String itemId = firstText(candidate, "item_id", "itemId", "id");
			if (!StringUtils.hasText(itemId)) {
				return null;
			}
			String approveStatus = firstText(candidate, "approve_status");
			JsonNode priceStore = fetchPriceStore(itemId);
			long price = firstLong(priceStore, candidate, "member_price", "price", "act_price", "activity_price");
			long store = firstLong(priceStore, candidate, "store", "item_total_store");
			boolean onsale = !StringUtils.hasText(approveStatus) || "onsale".equalsIgnoreCase(approveStatus);
			boolean sellable = onsale && store > 0L && price >= 0L;
			if (!sellable) {
				return null;
			}
			if (budgetMax != null && price > budgetMax) {
				return null;
			}

			Map<String, Object> card = new LinkedHashMap<>();
			card.put("item_id", coerceId(itemId));
			String goodsId = firstText(candidate, "goods_id", "goodsId");
			if (StringUtils.hasText(goodsId)) {
				card.put("goods_id", coerceId(goodsId));
			}
			String name = firstText(candidate, "item_name", "name", "title");
			card.put("name", StringUtils.hasText(name) ? name : "商品" + itemId);
			card.put("price", price);
			card.put("store", store);
			card.put("sellable", true);
			card.put("detail_url", ITEM_DETAIL_PAGE + itemId);
			card.put("reason", buildReason(query, name, price, budgetMax));
			return card;
		}

		private JsonNode fetchPriceStore(String itemId) {
			LoopbackResponse resp = get(ITEM_PRICE_STORE_PATH + itemId.trim(), Map.of());
			if (resp.status() < 200 || resp.status() >= 300) {
				return null;
			}
			try {
				return readData(resp);
			}
			catch (JsonProcessingException ex) {
				return null;
			}
		}

		private static String buildReason(String query, String name, long price, Long budgetMax) {
			StringBuilder sb = new StringBuilder();
			sb.append("匹配需求「").append(query).append("」");
			if (StringUtils.hasText(name)) {
				sb.append("，推荐「").append(name).append("」");
			}
			if (price >= 0L) {
				sb.append("，当前价 ").append(price).append(" 分");
			}
			if (budgetMax != null) {
				sb.append("，在预算 ").append(budgetMax).append(" 分内");
			}
			sb.append("，且库存可售");
			return sb.toString();
		}

		private LoopbackResponse get(String path, Map<String, ?> query) {
			return loopbackClient.execute(new LoopbackRequest(
					"GET",
					path,
					query,
					Map.of(HttpHeaders.AUTHORIZATION, normalizeBearer(ToolAuthContext.getBearer())),
					null));
		}

		private List<JsonNode> extractList(JsonNode data) {
			List<JsonNode> list = new ArrayList<>();
			JsonNode arr = data;
			if (data.isObject()) {
				if (data.path("list").isArray()) {
					arr = data.path("list");
				}
				else if (data.path("items").isArray()) {
					arr = data.path("items");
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

		private static boolean booleanArg(Map<String, Object> args, String key, boolean defaultValue) {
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

		private static String firstText(JsonNode node, String... fields) {
			if (node == null) {
				return null;
			}
			for (String field : fields) {
				JsonNode value = node.get(field);
				if (value != null && !value.isNull() && StringUtils.hasText(value.asText())) {
					return value.asText().trim();
				}
			}
			return null;
		}

		private static long firstLong(JsonNode primary, JsonNode fallback, String... fields) {
			Long fromPrimary = longFrom(primary, fields);
			if (fromPrimary != null) {
				return fromPrimary;
			}
			Long fromFallback = longFrom(fallback, fields);
			return fromFallback != null ? fromFallback : -1L;
		}

		private static Long longFrom(JsonNode node, String... fields) {
			if (node == null) {
				return null;
			}
			for (String field : fields) {
				JsonNode value = node.get(field);
				if (value == null || value.isNull() || value.isMissingNode()) {
					continue;
				}
				if (value.isNumber()) {
					return value.asLong();
				}
				try {
					return Long.parseLong(value.asText().trim());
				}
				catch (NumberFormatException ignored) {
					// try next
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

		private static String resolveItemType(Map<String, Object> args) {
			String itemType = stringArg(args, "item_type");
			return StringUtils.hasText(itemType) ? itemType : DEFAULT_ITEM_TYPE;
		}
	}

	/**
	 * Suggested-login goods search: works without Bearer; attaches Authorization when present.
	 */
	private static final class GoodsSearchToolCallback implements ToolCallback {

		private final UserWhoamiAuthGate gate;
		private final ApiLoopbackClient loopbackClient;
		private final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		private GoodsSearchToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			this.gate = gate;
			this.loopbackClient = loopbackClient;
			this.objectMapper = objectMapper;
			this.definition = DefaultToolDefinition.builder()
					.name(GOODS_SEARCH_TOOL_NAME)
					.description("Search sellable goods by keywords (login optional for member price).")
					.inputSchema(SEARCH_SCHEMA)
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
				return writeJson(invoke(args, redirect));
			}
			finally {
				UserMcpTransportAuth.unbindToolThread();
			}
		}

		private Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			String keywords = stringArg(args, "keywords");
			if (!StringUtils.hasText(keywords)) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "keywords 不能为空");
				return body;
			}
			int page = intArg(args, "page", 1, 1, 100);
			int limit = intArg(args, "limit", 10, 1, 50);
			Map<String, Object> query = new LinkedHashMap<>();
			query.put("company_id", ToolAuthContext.getCompanyId());
			query.put("keywords", keywords.trim());
			query.put("item_type", resolveItemType(args));
			query.put("page", page);
			query.put("pageSize", limit);
			LoopbackResponse resp = get(ITEMS_LIST_PATH, query);
			if (resp.status() == 401 || resp.status() == 403) {
				if (StringUtils.hasText(ToolAuthContext.getBearer())) {
					return gate.invalidAuthResult(redirect);
				}
				return failure(resp, "商品搜索失败");
			}
			if (resp.status() < 200 || resp.status() >= 300) {
				return failure(resp, "商品搜索失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null) {
					return failure(resp, "商品搜索失败");
				}
				List<Map<String, Object>> items = new ArrayList<>();
				for (JsonNode candidate : extractList(data)) {
					Map<String, Object> card = toSearchCard(candidate);
					if (card != null) {
						items.add(card);
					}
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("items", items);
				body.put("keywords", keywords.trim());
				if (items.isEmpty()) {
					body.put("message", "未找到相关商品");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "商品搜索响应解析失败");
				return body;
			}
		}

		private Map<String, Object> toSearchCard(JsonNode candidate) {
			String itemId = firstText(candidate, "item_id", "itemId", "id");
			if (!StringUtils.hasText(itemId)) {
				return null;
			}
			Map<String, Object> card = new LinkedHashMap<>();
			card.put("item_id", coerceId(itemId));
			String goodsId = firstText(candidate, "goods_id", "goodsId");
			if (StringUtils.hasText(goodsId)) {
				card.put("goods_id", coerceId(goodsId));
			}
			String name = firstText(candidate, "item_name", "name", "title");
			card.put("name", StringUtils.hasText(name) ? name : "商品" + itemId);
			Long price = longFrom(candidate, "member_price", "price", "act_price", "activity_price");
			if (price != null) {
				card.put("price", price);
			}
			card.put("detail_url", ITEM_DETAIL_PAGE + itemId);
			return card;
		}

		private LoopbackResponse get(String path, Map<String, ?> query) {
			Map<String, String> headers = new LinkedHashMap<>();
			String bearer = ToolAuthContext.getBearer();
			if (StringUtils.hasText(bearer)) {
				headers.put(HttpHeaders.AUTHORIZATION, normalizeBearer(bearer));
			}
			return loopbackClient.execute(new LoopbackRequest("GET", path, query, headers, null));
		}

		private List<JsonNode> extractList(JsonNode data) {
			List<JsonNode> list = new ArrayList<>();
			JsonNode arr = data;
			if (data.isObject()) {
				if (data.path("list").isArray()) {
					arr = data.path("list");
				}
				else if (data.path("items").isArray()) {
					arr = data.path("items");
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
			if (node == null) {
				return null;
			}
			for (String field : fields) {
				JsonNode value = node.get(field);
				if (value != null && !value.isNull() && StringUtils.hasText(value.asText())) {
					return value.asText().trim();
				}
			}
			return null;
		}

		private static Long longFrom(JsonNode node, String... fields) {
			if (node == null) {
				return null;
			}
			for (String field : fields) {
				JsonNode value = node.get(field);
				if (value == null || value.isNull() || value.isMissingNode()) {
					continue;
				}
				if (value.isNumber()) {
					return value.asLong();
				}
				try {
					return Long.parseLong(value.asText().trim());
				}
				catch (NumberFormatException ignored) {
					// try next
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

		private static String resolveItemType(Map<String, Object> args) {
			String itemType = stringArg(args, "item_type");
			return StringUtils.hasText(itemType) ? itemType : DEFAULT_ITEM_TYPE;
		}
	}

	/**
	 * Suggested-login goods detail + live price/store.
	 */
	private static final class GoodsGetToolCallback implements ToolCallback {

		private final UserWhoamiAuthGate gate;
		private final ApiLoopbackClient loopbackClient;
		private final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		private GoodsGetToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			this.gate = gate;
			this.loopbackClient = loopbackClient;
			this.objectMapper = objectMapper;
			this.definition = DefaultToolDefinition.builder()
					.name(GOODS_GET_TOOL_NAME)
					.description("Get goods item detail with live price and store (login optional).")
					.inputSchema(GET_SCHEMA)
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
				return writeJson(invoke(args, redirect));
			}
			finally {
				UserMcpTransportAuth.unbindToolThread();
			}
		}

		private Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			String itemId = stringArg(args, "item_id");
			if (!StringUtils.hasText(itemId)) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "item_id 不能为空");
				return body;
			}
			String trimmedId = itemId.trim();
			Map<String, Object> detailQuery = new LinkedHashMap<>();
			detailQuery.put("company_id", ToolAuthContext.getCompanyId());
			LoopbackResponse detailResp = get(ITEM_DETAIL_PATH + trimmedId, detailQuery);
			if (detailResp.status() == 401 || detailResp.status() == 403) {
				if (StringUtils.hasText(ToolAuthContext.getBearer())) {
					return gate.invalidAuthResult(redirect);
				}
				return failure(detailResp, "商品详情查询失败");
			}
			if (detailResp.status() < 200 || detailResp.status() >= 300) {
				return failure(detailResp, "商品详情查询失败");
			}
			try {
				JsonNode detail = readData(detailResp);
				if (detail == null || detail.isMissingNode() || detail.isNull()
						|| (detail.isObject() && detail.isEmpty())) {
					Map<String, Object> body = new LinkedHashMap<>();
					body.put("ok", true);
					body.put("item_id", coerceId(trimmedId));
					body.put("message", "商品不存在或已下架");
					return body;
				}
				JsonNode priceStore = fetchPriceStore(trimmedId);
				Map<String, Object> item = new LinkedHashMap<>();
				item.put("item_id", coerceId(trimmedId));
				String goodsId = firstText(detail, "goods_id", "goodsId");
				if (StringUtils.hasText(goodsId)) {
					item.put("goods_id", coerceId(goodsId));
				}
				String name = firstText(detail, "item_name", "name", "title");
				item.put("name", StringUtils.hasText(name) ? name : "商品" + trimmedId);
				long price = firstLong(priceStore, detail, "member_price", "price", "act_price", "activity_price");
				long store = firstLong(priceStore, detail, "store", "item_total_store");
				if (price >= 0L) {
					item.put("price", price);
				}
				if (store >= 0L) {
					item.put("store", store);
				}
				String approveStatus = firstText(detail, "approve_status");
				boolean onsale = !StringUtils.hasText(approveStatus) || "onsale".equalsIgnoreCase(approveStatus);
				item.put("sellable", onsale && store > 0L);
				item.put("detail_url", ITEM_DETAIL_PAGE + trimmedId);
				copyBrief(item, detail, "brief", "nospec", "item_spec_desc");

				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("item", item);
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "商品详情响应解析失败");
				return body;
			}
		}

		private JsonNode fetchPriceStore(String itemId) {
			LoopbackResponse resp = get(ITEM_PRICE_STORE_PATH + itemId, Map.of());
			if (resp.status() < 200 || resp.status() >= 300) {
				return null;
			}
			try {
				return readData(resp);
			}
			catch (JsonProcessingException ex) {
				return null;
			}
		}

		private void copyBrief(Map<String, Object> target, JsonNode source, String... fields) {
			for (String field : fields) {
				JsonNode node = source.get(field);
				if (node != null && !node.isNull() && !node.isMissingNode()) {
					target.put(field, objectMapper.convertValue(node, Object.class));
				}
			}
		}

		private LoopbackResponse get(String path, Map<String, ?> query) {
			Map<String, String> headers = new LinkedHashMap<>();
			String bearer = ToolAuthContext.getBearer();
			if (StringUtils.hasText(bearer)) {
				headers.put(HttpHeaders.AUTHORIZATION, normalizeBearer(bearer));
			}
			return loopbackClient.execute(new LoopbackRequest("GET", path, query, headers, null));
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

		private static String firstText(JsonNode node, String... fields) {
			if (node == null) {
				return null;
			}
			for (String field : fields) {
				JsonNode value = node.get(field);
				if (value != null && !value.isNull() && StringUtils.hasText(value.asText())) {
					return value.asText().trim();
				}
			}
			return null;
		}

		private static long firstLong(JsonNode primary, JsonNode fallback, String... fields) {
			Long fromPrimary = longFrom(primary, fields);
			if (fromPrimary != null) {
				return fromPrimary;
			}
			Long fromFallback = longFrom(fallback, fields);
			return fromFallback != null ? fromFallback : -1L;
		}

		private static Long longFrom(JsonNode node, String... fields) {
			if (node == null) {
				return null;
			}
			for (String field : fields) {
				JsonNode value = node.get(field);
				if (value == null || value.isNull() || value.isMissingNode()) {
					continue;
				}
				if (value.isNumber()) {
					return value.asLong();
				}
				try {
					return Long.parseLong(value.asText().trim());
				}
				catch (NumberFormatException ignored) {
					// try next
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
