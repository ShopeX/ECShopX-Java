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
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Promotion discovery tools for User MCP (ECX-11544).
 */
public final class UserPromotionTools {

	public static final String PROMOTIONS_LIST_TOOL_NAME = "mcp_user_promotions_list";

	private static final String SECKILL_LIST_PATH = "/api/v1/h5app/wxapp/promotion/seckillactivity/getlist";

	private static final String GROUPS_LIST_PATH = "/api/v1/h5app/wxapp/promotions/groups";

	private static final String BARGAIN_LIST_PATH = "/api/v1/h5app/wxapp/promotion/bargains";

	private static final String PACKAGE_LIST_PATH = "/api/v1/h5app/wxapp/promotions/package";

	private static final Set<String> ENDED_STATUSES = Set.of(
			"ended", "end", "finished", "expire", "expired", "closed", "offline", "0", "2", "3");

	private static final String SCHEMA = """
			{"type":"object","properties":{\
			"limit":{"type":"integer","description":"Max promotions to return; default 10"},\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"additionalProperties":false}""";

	private UserPromotionTools() {
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return List.of(promotionsListCallback(gate, loopbackClient, objectMapper));
	}

	public static ToolCallback promotionsListCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new PromotionsListToolCallback(gate, loopbackClient, objectMapper);
	}

	private static final class PromotionsListToolCallback implements ToolCallback {

		private final UserWhoamiAuthGate gate;
		private final ApiLoopbackClient loopbackClient;
		private final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		private PromotionsListToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			this.gate = gate;
			this.loopbackClient = loopbackClient;
			this.objectMapper = objectMapper;
			this.definition = DefaultToolDefinition.builder()
					.name(PROMOTIONS_LIST_TOOL_NAME)
					.description(
							"List currently valid promotions visible to the member with rules and landing pages; never invent expired rules.")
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
				int limit = intArg(args, "limit", 10, 1, 30);
				return writeJson(invoke(limit, redirect));
			}
			finally {
				UserMcpTransportAuth.unbindToolThread();
			}
		}

		private Map<String, Object> invoke(int limit, String redirect) {
			List<Map<String, Object>> promotions = new ArrayList<>();
			boolean anySourceOk = false;
			boolean anySourceFailed = false;

			SourceResult seckill = fetchList(SECKILL_LIST_PATH, Map.of("page", 1, "pageSize", limit), redirect);
			anySourceOk = anySourceOk || seckill.success();
			anySourceFailed = anySourceFailed || seckill.failure();
			if (seckill.unauthorized()) {
				return gate.invalidAuthResult(redirect);
			}
			appendSeckill(promotions, seckill.items(), limit);

			// Omit view: H5 list omits it so viewForTimeFilter=null (wider set). Sending view=1
			// enables a stricter time filter. group_goods_type defaults to services server-side.
			Map<String, Object> groupsQuery = new LinkedHashMap<>();
			groupsQuery.put("page", 1);
			groupsQuery.put("pageSize", limit);
			groupsQuery.put("group_goods_type", "normal");
			SourceResult groups = fetchList(GROUPS_LIST_PATH, groupsQuery, redirect);
			anySourceOk = anySourceOk || groups.success();
			anySourceFailed = anySourceFailed || groups.failure();
			if (groups.unauthorized()) {
				return gate.invalidAuthResult(redirect);
			}
			appendGeneric(
					promotions,
					groups.items(),
					limit,
					"groups",
					List.of("groups_activity_id", "activity_id", "id"),
					List.of("activity_name", "title", "name"),
					List.of("rule_desc", "activity_desc", "description", "rules"),
					"pages/item/group-detail?id=");

			SourceResult bargains =
					fetchList(BARGAIN_LIST_PATH, Map.of("page", 1, "pageSize", limit), redirect);
			anySourceOk = anySourceOk || bargains.success();
			anySourceFailed = anySourceFailed || bargains.failure();
			if (bargains.unauthorized()) {
				return gate.invalidAuthResult(redirect);
			}
			appendGeneric(
					promotions,
					bargains.items(),
					limit,
					"bargain",
					List.of("bargain_id", "activity_id", "id"),
					List.of("activity_name", "title", "name"),
					List.of("description", "rule_desc", "activity_desc", "rules"),
					"pages/item/bargain-detail?id=");

			SourceResult packages =
					fetchList(PACKAGE_LIST_PATH, Map.of("page", 1, "pageSize", limit), redirect);
			anySourceOk = anySourceOk || packages.success();
			anySourceFailed = anySourceFailed || packages.failure();
			if (packages.unauthorized()) {
				return gate.invalidAuthResult(redirect);
			}
			appendGeneric(
					promotions,
					packages.items(),
					limit,
					"package",
					List.of("package_id", "activity_id", "id"),
					List.of("package_name", "activity_name", "title", "name"),
					List.of("package_desc", "description", "rule_desc", "rules"),
					"pages/item/package-detail?id=");

			if (promotions.size() > limit) {
				promotions = new ArrayList<>(promotions.subList(0, limit));
			}

			Map<String, Object> body = new LinkedHashMap<>();
			body.put("ok", true);
			body.put("promotions", promotions);
			if (promotions.isEmpty()) {
				if (!anySourceOk && anySourceFailed) {
					body.put("ok", false);
					body.put("message", "暂时无法确认当前促销规则，请稍后再试");
				}
				else {
					body.put("message", "当前暂无有效促销活动");
				}
			}
			return body;
		}

		private void appendSeckill(List<Map<String, Object>> out, List<JsonNode> list, int limit) {
			for (JsonNode item : list) {
				if (out.size() >= limit) {
					return;
				}
				if (isEnded(item)) {
					continue;
				}
				String id = firstText(item, "seckill_id", "activity_id", "id");
				String title = firstText(item, "activity_name", "title", "name");
				if (!StringUtils.hasText(title)) {
					continue;
				}
				Map<String, Object> card = new LinkedHashMap<>();
				card.put("type", "seckill");
				if (StringUtils.hasText(id)) {
					card.put("promotion_id", coerceId(id));
					card.put("landing_url", "pages/item/seckill-detail?id=" + id);
				}
				card.put("title", title);
				String rules = firstText(item, "activity_desc", "description", "rule_desc", "rules");
				if (StringUtils.hasText(rules)) {
					card.put("rules", rules);
				}
				copyStatus(card, item);
				out.add(card);
			}
		}

		private void appendGeneric(
				List<Map<String, Object>> out,
				List<JsonNode> list,
				int limit,
				String type,
				List<String> idFields,
				List<String> titleFields,
				List<String> ruleFields,
				String landingPrefix) {
			for (JsonNode item : list) {
				if (out.size() >= limit) {
					return;
				}
				if (isEnded(item)) {
					continue;
				}
				String title = firstText(item, titleFields.toArray(String[]::new));
				if (!StringUtils.hasText(title)) {
					continue;
				}
				Map<String, Object> card = new LinkedHashMap<>();
				card.put("type", type);
				String id = firstText(item, idFields.toArray(String[]::new));
				if (StringUtils.hasText(id)) {
					card.put("promotion_id", coerceId(id));
					card.put("landing_url", landingPrefix + id);
				}
				else {
					card.put("landing_url", landingPrefix.replace("?id=", ""));
				}
				card.put("title", title);
				String rules = firstText(item, ruleFields.toArray(String[]::new));
				if (StringUtils.hasText(rules)) {
					card.put("rules", rules);
				}
				copyStatus(card, item);
				out.add(card);
			}
		}

		private SourceResult fetchList(String path, Map<String, ?> query, String redirect) {
			LoopbackResponse resp = loopbackClient.execute(new LoopbackRequest(
					"GET",
					path,
					query,
					Map.of(HttpHeaders.AUTHORIZATION, normalizeBearer(ToolAuthContext.getBearer())),
					null));
			if (resp.status() == 401 || resp.status() == 403) {
				return SourceResult.unauthorizedResult();
			}
			if (resp.status() < 200 || resp.status() >= 300) {
				return SourceResult.failureResult();
			}
			try {
				JsonNode data = readData(resp);
				if (data == null) {
					return SourceResult.failureResult();
				}
				return SourceResult.successResult(extractList(data));
			}
			catch (JsonProcessingException ex) {
				return SourceResult.failureResult();
			}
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
				else if (data.path("rows").isArray()) {
					arr = data.path("rows");
				}
			}
			if (arr.isArray()) {
				arr.forEach(list::add);
			}
			return list;
		}

		private boolean isEnded(JsonNode item) {
			String status = firstText(item, "status", "activity_status", "state");
			if (!StringUtils.hasText(status)) {
				return false;
			}
			String normalized = status.trim().toLowerCase(Locale.ROOT);
			if (ENDED_STATUSES.contains(normalized)) {
				return true;
			}
			return normalized.contains("end") || normalized.contains("expire") || normalized.contains("close");
		}

		private void copyStatus(Map<String, Object> card, JsonNode item) {
			String status = firstText(item, "status", "activity_status", "state");
			if (StringUtils.hasText(status)) {
				card.put("status", status);
			}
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

		private static Object coerceId(String raw) {
			try {
				return Long.parseLong(raw.trim());
			}
			catch (NumberFormatException ex) {
				return raw.trim();
			}
		}
	}

	private record SourceResult(boolean success, boolean failure, boolean unauthorized, List<JsonNode> items) {

		static SourceResult successResult(List<JsonNode> items) {
			return new SourceResult(true, false, false, items);
		}

		static SourceResult failureResult() {
			return new SourceResult(false, true, false, List.of());
		}

		static SourceResult unauthorizedResult() {
			return new SourceResult(false, true, true, List.of());
		}
	}
}
