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

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Member order tools for User MCP (ECX-11536 / ECX-11538).
 */
public final class UserOrderTools {

	public static final String ORDERS_LIST_TOOL_NAME = "mcp_user_orders_list";

	public static final String ORDER_GET_TOOL_NAME = "mcp_user_order_get";

	public static final String ORDER_LOGISTICS_TOOL_NAME = "mcp_user_order_logistics";

	public static final String ORDER_ITEMS_STATUS_TOOL_NAME = "mcp_user_order_items_status";

	private static final String ORDERS_PATH = "/api/v1/h5app/wxapp/orders";

	private static final String ORDER_DETAIL_PATH = "/api/v1/h5app/wxapp/order/";

	private static final String TRACKER_PATH = "/api/v1/h5app/wxapp/trackerpull";

	private static final String ITEM_DETAIL_PATH = "/api/v1/h5app/wxapp/goods/items/";

	private static final String ITEM_PRICE_STORE_PATH = "/api/v1/h5app/wxapp/goods/items_price_store/";

	private static final String ITEM_DETAIL_PAGE = "pages/item/espier-detail?id=";

	private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

	private static final DateTimeFormatter DAY = DateTimeFormatter.ISO_LOCAL_DATE;

	private static final String ORDERS_LIST_SCHEMA = """
			{"type":"object","properties":{\
			"months":{"type":"integer","description":"Look back window in months; default 3"},\
			"page":{"type":"integer","description":"Page number; default 1"},\
			"page_size":{"type":"integer","description":"Page size; default 10"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"additionalProperties":false}""";

	private static final String ORDER_GET_SCHEMA = """
			{"type":"object","properties":{\
			"order_id":{"type":"string","description":"Member order id"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"required":["order_id"],"additionalProperties":false}""";

	private static final String ORDER_LOGISTICS_SCHEMA = """
			{"type":"object","properties":{\
			"order_id":{"type":"string","description":"Member order id"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"required":["order_id"],"additionalProperties":false}""";

	private static final String ORDER_ITEMS_STATUS_SCHEMA = """
			{"type":"object","properties":{\
			"order_id":{"type":"string","description":"Historical member order id"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"required":["order_id"],"additionalProperties":false}""";

	private UserOrderTools() {
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return List.of(
				ordersListCallback(gate, loopbackClient, objectMapper),
				orderGetCallback(gate, loopbackClient, objectMapper),
				orderLogisticsCallback(gate, loopbackClient, objectMapper),
				orderItemsStatusCallback(gate, loopbackClient, objectMapper));
	}

	public static ToolCallback ordersListCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new OrdersListToolCallback(gate, loopbackClient, objectMapper);
	}

	public static ToolCallback orderGetCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new OrderGetToolCallback(gate, loopbackClient, objectMapper);
	}

	public static ToolCallback orderLogisticsCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new OrderLogisticsToolCallback(gate, loopbackClient, objectMapper);
	}

	public static ToolCallback orderItemsStatusCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new OrderItemsStatusToolCallback(gate, loopbackClient, objectMapper);
	}

	private abstract static class AuthAwareToolCallback implements ToolCallback {

		protected final UserWhoamiAuthGate gate;
		protected final ApiLoopbackClient loopbackClient;
		protected final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		protected AuthAwareToolCallback(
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

		protected LoopbackResponse get(String path, Map<String, ?> query) {
			return loopbackClient.execute(new LoopbackRequest(
					"GET",
					path,
					query,
					Map.of(HttpHeaders.AUTHORIZATION, normalizeBearer(ToolAuthContext.getBearer())),
					null));
		}

		protected Map<String, Object> parseApiFailure(LoopbackResponse resp, String redirect, String fallback) {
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
				if (root.has("code")) {
					body.put("code", root.path("code").asInt());
				}
			}
			catch (JsonProcessingException ignored) {
				// keep fallback message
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

		private static String normalizeBearer(String bearer) {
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

	private static final class OrdersListToolCallback extends AuthAwareToolCallback {

		private OrdersListToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			super(
					gate,
					loopbackClient,
					objectMapper,
					DefaultToolDefinition.builder()
							.name(ORDERS_LIST_TOOL_NAME)
							.description(
									"List the current member's recent orders (default last 3 months) as desensitized cards.")
							.inputSchema(ORDERS_LIST_SCHEMA)
							.build());
		}

		@Override
		protected Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			int months = intArg(args, "months", 3, 1, 12);
			int page = intArg(args, "page", 1, 1, 100);
			int pageSize = intArg(args, "page_size", 10, 1, 50);
			LocalDate begin = LocalDate.now(ZONE).minusMonths(months);
			Map<String, Object> query = new LinkedHashMap<>();
			query.put("page", page);
			query.put("pageSize", pageSize);
			query.put("order_type", "normal");
			query.put("time_start_begin", DAY.format(begin));
			LoopbackResponse resp = get(ORDERS_PATH, query);
			if (resp.status() < 200 || resp.status() >= 300) {
				return parseApiFailure(resp, redirect, "订单列表查询失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null) {
					return parseApiFailure(resp, redirect, "订单列表查询失败");
				}
				List<Map<String, Object>> orders = new ArrayList<>();
				JsonNode list = data.path("list");
				if (list.isMissingNode() || list.isNull()) {
					list = data.path("orders");
				}
				if (list.isArray()) {
					for (JsonNode item : list) {
						orders.add(toOrderCard(item));
					}
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("orders", orders);
				body.put("months", months);
				body.put("page", page);
				body.put("page_size", pageSize);
				if (data.has("total_count")) {
					body.put("total_count", data.path("total_count").asInt());
				}
				if (orders.isEmpty()) {
					body.put("message", "近" + months + "个月暂无订单");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "订单列表响应解析失败");
				return body;
			}
		}

		private Map<String, Object> toOrderCard(JsonNode item) {
			Map<String, Object> card = new LinkedHashMap<>();
			copyIfPresent(card, item, "order_id");
			copyIfPresent(card, item, "order_status");
			copyIfPresent(card, item, "order_status_msg");
			copyIfPresent(card, item, "status");
			copyIfPresent(card, item, "total_fee");
			copyIfPresent(card, item, "pay_status");
			copyIfPresent(card, item, "create_time");
			copyIfPresent(card, item, "pay_time");
			copyIfPresent(card, item, "title");
			copyIfPresent(card, item, "items");
			copyIfPresent(card, item, "order_items");
			return card;
		}

		private void copyIfPresent(Map<String, Object> target, JsonNode source, String field) {
			JsonNode node = source.get(field);
			if (node != null && !node.isNull()) {
				target.put(field, objectMapper.convertValue(node, Object.class));
			}
		}
	}

	private static final class OrderGetToolCallback extends AuthAwareToolCallback {

		private OrderGetToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			super(
					gate,
					loopbackClient,
					objectMapper,
					DefaultToolDefinition.builder()
							.name(ORDER_GET_TOOL_NAME)
							.description("Get the current member's order detail and latest status by order_id.")
							.inputSchema(ORDER_GET_SCHEMA)
							.build());
		}

		@Override
		protected Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			String orderId = stringArg(args, "order_id");
			if (!StringUtils.hasText(orderId)) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "order_id 不能为空");
				return body;
			}
			LoopbackResponse resp = get(ORDER_DETAIL_PATH + orderId.trim(), Map.of("from", "front_list"));
			if (resp.status() < 200 || resp.status() >= 300) {
				return parseApiFailure(resp, redirect, "订单详情查询失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null) {
					return parseApiFailure(resp, redirect, "订单不存在或无权查看");
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("order_id", orderId.trim());
				body.put("order", objectMapper.convertValue(data, Object.class));
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "订单详情响应解析失败");
				return body;
			}
		}
	}

	private static final class OrderLogisticsToolCallback extends AuthAwareToolCallback {

		private OrderLogisticsToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			super(
					gate,
					loopbackClient,
					objectMapper,
					DefaultToolDefinition.builder()
							.name(ORDER_LOGISTICS_TOOL_NAME)
							.description("Get logistics traces for a member order; multi-package results stay separated.")
							.inputSchema(ORDER_LOGISTICS_SCHEMA)
							.build());
		}

		@Override
		protected Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			String orderId = stringArg(args, "order_id");
			if (!StringUtils.hasText(orderId)) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "order_id 不能为空");
				return body;
			}
			Map<String, Object> query = new LinkedHashMap<>();
			query.put("order_id", orderId.trim());
			LoopbackResponse resp = get(TRACKER_PATH, query);
			if (resp.status() < 200 || resp.status() >= 300) {
				return parseApiFailure(resp, redirect, "物流查询失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null) {
					return parseApiFailure(resp, redirect, "物流查询失败");
				}
				List<Object> packages = new ArrayList<>();
				if (data.isArray()) {
					for (JsonNode node : data) {
						packages.add(objectMapper.convertValue(node, Object.class));
					}
				}
				else if (data.has("list") && data.path("list").isArray()) {
					for (JsonNode node : data.path("list")) {
						packages.add(objectMapper.convertValue(node, Object.class));
					}
				}
				else if (data.has("packages") && data.path("packages").isArray()) {
					for (JsonNode node : data.path("packages")) {
						packages.add(objectMapper.convertValue(node, Object.class));
					}
				}
				else {
					packages.add(objectMapper.convertValue(data, Object.class));
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("order_id", orderId.trim());
				body.put("packages", packages);
				if (packages.isEmpty()) {
					body.put("message", "暂无物流信息");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "物流响应解析失败");
				return body;
			}
		}
	}

	private static final class OrderItemsStatusToolCallback extends AuthAwareToolCallback {

		private OrderItemsStatusToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			super(
					gate,
					loopbackClient,
					objectMapper,
					DefaultToolDefinition.builder()
							.name(ORDER_ITEMS_STATUS_TOOL_NAME)
							.description(
									"Check current sellability, price and stock for items from a historical member order. Never offers purchase actions.")
							.inputSchema(ORDER_ITEMS_STATUS_SCHEMA)
							.build());
		}

		@Override
		protected Map<String, Object> invoke(Map<String, Object> args, String redirect) {
			String orderId = stringArg(args, "order_id");
			if (!StringUtils.hasText(orderId)) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "order_id 不能为空");
				return body;
			}
			LoopbackResponse orderResp = get(ORDER_DETAIL_PATH + orderId.trim(), Map.of("from", "front_list"));
			if (orderResp.status() < 200 || orderResp.status() >= 300) {
				return parseApiFailure(orderResp, redirect, "订单详情查询失败");
			}
			try {
				JsonNode data = readData(orderResp);
				if (data == null || data.isMissingNode() || data.isNull()
						|| (data.isArray() && data.isEmpty())
						|| (data.isObject() && data.isEmpty())) {
					return parseApiFailure(orderResp, redirect, "订单不存在或无权查看");
				}
				JsonNode orderInfo = data.path("orderInfo");
				if (orderInfo.isMissingNode() || orderInfo.isNull() || !orderInfo.isObject()) {
					orderInfo = data;
				}
				JsonNode orderItems = orderInfo.path("items");
				if ((orderItems.isMissingNode() || orderItems.isNull()) && orderInfo.has("order_items")) {
					orderItems = orderInfo.path("order_items");
				}
				List<Map<String, Object>> items = new ArrayList<>();
				if (orderItems.isArray()) {
					for (JsonNode line : orderItems) {
						items.add(resolveItemStatus(line, redirect));
					}
				}
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("order_id", orderId.trim());
				body.put("items", items);
				if (items.isEmpty()) {
					body.put("message", "该订单暂无商品明细");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "订单商品状态解析失败");
				return body;
			}
		}

		private Map<String, Object> resolveItemStatus(JsonNode line, String redirect) {
			String itemId = firstText(line, "item_id", "itemId");
			String itemName = firstText(line, "item_name", "itemName", "title", "name");
			String distributorId = firstText(line, "distributor_id", "distributorId");
			Map<String, Object> card = new LinkedHashMap<>();
			if (StringUtils.hasText(itemId)) {
				card.put("item_id", coerceId(itemId));
			}
			if (StringUtils.hasText(itemName)) {
				card.put("item_name", itemName);
			}
			if (StringUtils.hasText(itemId)) {
				card.put("detail_url", ITEM_DETAIL_PAGE + itemId.trim());
			}
			if (!StringUtils.hasText(itemId)) {
				card.put("sellable", false);
				card.put("unsellable_reason", "订单明细缺少商品 ID");
				return card;
			}

			JsonNode detail = fetchItemJson(ITEM_DETAIL_PATH + itemId.trim(), Map.of(), redirect);
			JsonNode priceStore = fetchItemJson(
					ITEM_PRICE_STORE_PATH + itemId.trim(),
					distributorQuery(distributorId),
					redirect);

			if (detail != null) {
				String currentName = firstText(detail, "item_name", "itemName", "title", "name");
				if (StringUtils.hasText(currentName)) {
					card.put("item_name", currentName);
				}
				copyNumberOrText(card, detail, "goods_id");
				copyNumberOrText(card, detail, "approve_status");
			}
			if (priceStore != null) {
				copyNumberOrText(card, priceStore, "price");
				copyNumberOrText(card, priceStore, "member_price");
				copyNumberOrText(card, priceStore, "market_price");
				copyNumberOrText(card, priceStore, "store");
			}

			String approveStatus = stringValue(card.get("approve_status"));
			long store = longValue(card.get("store"), -1L);
			boolean detailMissing = detail == null;
			boolean priceMissing = priceStore == null;
			boolean onsale = "onsale".equalsIgnoreCase(approveStatus);
			boolean inStock = store > 0L;
			boolean sellable = !detailMissing && !priceMissing && onsale && inStock;
			card.put("sellable", sellable);
			if (!sellable) {
				card.put("unsellable_reason", unsellableReason(detailMissing, priceMissing, approveStatus, store));
			}
			return card;
		}

		private JsonNode fetchItemJson(String path, Map<String, ?> query, String redirect) {
			LoopbackResponse resp = get(path, query);
			if (resp.status() == 401 || resp.status() == 403) {
				return null;
			}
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

		private static Map<String, Object> distributorQuery(String distributorId) {
			Map<String, Object> query = new LinkedHashMap<>();
			if (StringUtils.hasText(distributorId)) {
				query.put("distributor_id", distributorId.trim());
			}
			return query;
		}

		private static String unsellableReason(
				boolean detailMissing, boolean priceMissing, String approveStatus, long store) {
			if (detailMissing) {
				return "商品不存在或已下架";
			}
			if (StringUtils.hasText(approveStatus) && !"onsale".equalsIgnoreCase(approveStatus)) {
				return "商品当前不可售（" + approveStatus + "）";
			}
			if (priceMissing) {
				return "无法获取商品价格库存";
			}
			if (store == 0L) {
				return "库存不足";
			}
			if (store < 0L) {
				return "无法确认库存";
			}
			return "商品当前不可售";
		}

		private void copyNumberOrText(Map<String, Object> target, JsonNode source, String field) {
			JsonNode node = source.get(field);
			if (node == null || node.isNull() || node.isMissingNode()) {
				return;
			}
			target.put(field, objectMapper.convertValue(node, Object.class));
		}

		private static Object coerceId(String raw) {
			try {
				return Long.parseLong(raw.trim());
			}
			catch (NumberFormatException ex) {
				return raw.trim();
			}
		}

		private static String firstText(JsonNode node, String... fields) {
			for (String field : fields) {
				JsonNode value = node.get(field);
				if (value != null && !value.isNull() && !value.isMissingNode()) {
					String text = value.asText(null);
					if (StringUtils.hasText(text)) {
						return text.trim();
					}
				}
			}
			return null;
		}

		private static String stringValue(Object value) {
			return value == null ? null : String.valueOf(value).trim();
		}

		private static long longValue(Object value, long defaultValue) {
			if (value == null) {
				return defaultValue;
			}
			if (value instanceof Number number) {
				return number.longValue();
			}
			try {
				return Long.parseLong(String.valueOf(value).trim());
			}
			catch (NumberFormatException ex) {
				return defaultValue;
			}
		}
	}
}
