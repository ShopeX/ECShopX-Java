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
 * Member profile / benefits tools for User MCP (ECX-11546).
 */
public final class UserMemberTools {

	public static final String MEMBER_BENEFITS_TOOL_NAME = "mcp_user_member_benefits";

	private static final String MEMBER_PATH = "/api/v1/h5app/wxapp/member";

	private static final String MEMBER_BENEFITS_SCHEMA = """
			{"type":"object","properties":{\
			"redirect":{"type":"string","description":"H5 redirect after external login"}},\
			"additionalProperties":false}""";

	private UserMemberTools() {
	}

	public static List<ToolCallback> callbacks(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return List.of(memberBenefitsCallback(gate, loopbackClient, objectMapper));
	}

	public static ToolCallback memberBenefitsCallback(
			UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		return new MemberBenefitsToolCallback(gate, loopbackClient, objectMapper);
	}

	private static final class MemberBenefitsToolCallback implements ToolCallback {

		private final UserWhoamiAuthGate gate;
		private final ApiLoopbackClient loopbackClient;
		private final ObjectMapper objectMapper;
		private final ToolDefinition definition;

		private MemberBenefitsToolCallback(
				UserWhoamiAuthGate gate, ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
			this.gate = gate;
			this.loopbackClient = loopbackClient;
			this.objectMapper = objectMapper;
			this.definition = DefaultToolDefinition.builder()
					.name(MEMBER_BENEFITS_TOOL_NAME)
					.description(
							"Get the current member grade and only currently available benefits; never invent expired privileges.")
					.inputSchema(MEMBER_BENEFITS_SCHEMA)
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
				return writeJson(invoke(redirect));
			}
			finally {
				UserMcpTransportAuth.unbindToolThread();
			}
		}

		private Map<String, Object> invoke(String redirect) {
			LoopbackResponse resp = loopbackClient.execute(new LoopbackRequest(
					"GET",
					MEMBER_PATH,
					null,
					Map.of(HttpHeaders.AUTHORIZATION, normalizeBearer(ToolAuthContext.getBearer())),
					null));
			if (resp.status() == 401 || resp.status() == 403) {
				return gate.invalidAuthResult(redirect);
			}
			if (resp.status() < 200 || resp.status() >= 300) {
				return failure(resp, "会员信息查询失败");
			}
			try {
				JsonNode data = readData(resp);
				if (data == null || !data.isObject() || data.isEmpty() || !hasMemberIdentity(data)) {
					Map<String, Object> body = new LinkedHashMap<>();
					body.put("ok", true);
					body.put("is_member", false);
					body.put("grade", Map.of());
					body.put("benefits", List.of());
					body.put("message", "当前账号不是会员或会员资料缺失");
					return body;
				}
				Map<String, Object> grade = extractGrade(data);
				List<Map<String, Object>> benefits = extractBenefits(data, grade);
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", true);
				body.put("is_member", true);
				body.put("grade", grade);
				body.put("benefits", benefits);
				if (benefits.isEmpty()) {
					body.put("message", "暂无可用会员权益");
				}
				return body;
			}
			catch (JsonProcessingException ex) {
				Map<String, Object> body = new LinkedHashMap<>();
				body.put("ok", false);
				body.put("message", "会员权益响应解析失败");
				return body;
			}
		}

		private Map<String, Object> extractGrade(JsonNode data) {
			Map<String, Object> grade = new LinkedHashMap<>();
			JsonNode gradeInfo = data.path("gradeInfo");
			if (gradeInfo.isObject() && !gradeInfo.isEmpty()) {
				copyIfPresent(grade, gradeInfo, "grade_id");
				copyIfPresent(grade, gradeInfo, "grade_name");
				copyIfPresent(grade, gradeInfo, "description");
				copyIfPresent(grade, gradeInfo, "default_grade");
			}
			if (!grade.containsKey("grade_id")) {
				copyIfPresent(grade, data, "grade_id");
			}
			if (!grade.containsKey("grade_name")) {
				copyIfPresent(grade, data, "grade_name");
			}
			return grade;
		}

		private List<Map<String, Object>> extractBenefits(JsonNode data, Map<String, Object> grade) {
			List<Map<String, Object>> benefits = new ArrayList<>();
			JsonNode gradeInfo = data.path("gradeInfo");
			if (gradeInfo.isObject()) {
				JsonNode privileges = gradeInfo.path("privileges");
				if (privileges.isObject() && privileges.size() > 0) {
					Map<String, Object> benefit = new LinkedHashMap<>();
					benefit.put("type", "grade");
					benefit.put("name", stringOr(grade.get("grade_name"), "会员等级权益"));
					benefit.put("available", true);
					benefit.put("conditions", "当前会员等级有效");
					benefit.put("privileges", objectMapper.convertValue(privileges, Object.class));
					if (gradeInfo.hasNonNull("description")) {
						benefit.put("description", gradeInfo.path("description").asText());
					}
					benefits.add(benefit);
				}
				else if (gradeInfo.hasNonNull("description")
						&& StringUtils.hasText(gradeInfo.path("description").asText())) {
					Map<String, Object> benefit = new LinkedHashMap<>();
					benefit.put("type", "grade");
					benefit.put("name", stringOr(grade.get("grade_name"), "会员等级权益"));
					benefit.put("available", true);
					benefit.put("conditions", "当前会员等级有效");
					benefit.put("description", gradeInfo.path("description").asText());
					benefits.add(benefit);
				}
			}

			JsonNode vip = data.path("vipgrade");
			if (vip.isObject() && !vip.isEmpty()) {
				boolean available = truthy(vip.get("is_vip")) && truthy(vip.get("valid"), true);
				if (vip.has("is_vip") && !truthy(vip.get("is_vip"))) {
					available = false;
				}
				if (vip.has("valid") && !truthy(vip.get("valid"))) {
					available = false;
				}
				boolean hadVip = truthy(vip.get("is_had_vip")) || vip.hasNonNull("grade_name")
						|| vip.hasNonNull("end_time") || vip.hasNonNull("vip_grade_id");
				if (available || hadVip) {
					Map<String, Object> benefit = new LinkedHashMap<>();
					benefit.put("type", "vip_grade");
					benefit.put("name", firstNonBlank(vip, "grade_name", "guide_title", "vip_type"));
					if (!StringUtils.hasText((String) benefit.get("name"))) {
						benefit.put("name", "付费会员");
					}
					benefit.put("available", available);
					if (vip.hasNonNull("discount")) {
						benefit.put("discount", objectMapper.convertValue(vip.get("discount"), Object.class));
					}
					if (vip.hasNonNull("end_time")) {
						benefit.put("expires_at", vip.path("end_time").asText());
					}
					else if (vip.hasNonNull("end_date")) {
						benefit.put("expires_at", vip.path("end_date").asText());
					}
					if (!available) {
						benefit.put("conditions", "付费会员已过期或当前不可用");
					}
					else {
						benefit.put("conditions", "付费会员有效期内可用");
					}
					benefits.add(benefit);
				}
			}
			return benefits;
		}

		private boolean hasMemberIdentity(JsonNode data) {
			return data.hasNonNull("user_id")
					|| data.hasNonNull("mobile")
					|| data.hasNonNull("grade_id")
					|| (data.path("gradeInfo").isObject() && !data.path("gradeInfo").isEmpty())
					|| (data.path("vipgrade").isObject() && !data.path("vipgrade").isEmpty());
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
				if (root.has("code")) {
					body.put("code", root.path("code").asInt());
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

		private static String stringOr(Object value, String fallback) {
			if (value == null) {
				return fallback;
			}
			String text = String.valueOf(value).trim();
			return StringUtils.hasText(text) ? text : fallback;
		}

		private static String firstNonBlank(JsonNode node, String... fields) {
			for (String field : fields) {
				JsonNode value = node.get(field);
				if (value != null && !value.isNull() && StringUtils.hasText(value.asText())) {
					return value.asText().trim();
				}
			}
			return null;
		}

		private static boolean truthy(JsonNode node) {
			return truthy(node, false);
		}

		private static boolean truthy(JsonNode node, boolean defaultWhenMissing) {
			if (node == null || node.isNull() || node.isMissingNode()) {
				return defaultWhenMissing;
			}
			if (node.isBoolean()) {
				return node.asBoolean();
			}
			if (node.isNumber()) {
				return node.asDouble() != 0d;
			}
			String text = node.asText("").trim();
			if (!StringUtils.hasText(text)) {
				return defaultWhenMissing;
			}
			return !"0".equals(text) && !"false".equalsIgnoreCase(text) && !"null".equalsIgnoreCase(text);
		}
	}
}
