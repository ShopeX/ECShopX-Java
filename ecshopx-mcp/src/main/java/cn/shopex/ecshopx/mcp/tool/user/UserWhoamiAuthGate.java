package cn.shopex.ecshopx.mcp.tool.user;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthDecision;
import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpOAuthChallenge;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.loopback.LoopbackRequest;
import cn.shopex.ecshopx.mcp.loopback.LoopbackResponse;
import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UserWhoamiAuthGate {

	static final String MEMBER_WHOAMI_PATH = "/api/v1/h5app/wxapp/member";

	private static final List<String> MEMBER_IDENTITY_FIELDS = List.of(
			"user_id", "mobile", "nickname", "open_id", "unionid");

	private final UserAuthUrlBuilder authUrlBuilder;
	private final ApiLoopbackClient loopbackClient;
	private final ObjectMapper objectMapper;

	public UserWhoamiAuthGate(
			UserAuthUrlBuilder authUrlBuilder,
			ApiLoopbackClient loopbackClient,
			ObjectMapper objectMapper) {
		this.authUrlBuilder = authUrlBuilder;
		this.loopbackClient = loopbackClient;
		this.objectMapper = objectMapper;
	}

	public Map<String, Object> ping() {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("ok", true);
		body.put("server", "ecshopx-user");
		return body;
	}

	public Map<String, Object> whoami(Boolean useExternalAuthorize, String redirect) {
		boolean external = Boolean.TRUE.equals(useExternalAuthorize);
		String bearer = ToolAuthContext.getBearer();
		if (!StringUtils.hasText(bearer)) {
			return unauthorized(external, redirect, "missing_token");
		}
		LoopbackResponse resp = loopbackClient.execute(new LoopbackRequest(
				"GET",
				MEMBER_WHOAMI_PATH,
				null,
				Map.of(HttpHeaders.AUTHORIZATION, normalizeBearer(bearer)),
				null));
		if (resp.status() < 200 || resp.status() >= 300) {
			return unauthorized(external, redirect, "invalid_token");
		}
		try {
			JsonNode root = objectMapper.readTree(resp.body());
			int code = root.path("code").asInt(-1);
			if (code != 200) {
				return unauthorized(external, redirect, "invalid_token");
			}
			Map<String, Object> body = new LinkedHashMap<>();
			body.put("ok", true);
			body.put("member", memberSummary(root.path("data")));
			return body;
		}
		catch (JsonProcessingException ex) {
			return unauthorized(external, redirect, "invalid_token");
		}
	}

	private Map<String, Object> memberSummary(JsonNode data) {
		Map<String, Object> member = new LinkedHashMap<>();
		if (data == null || data.isMissingNode() || data.isNull()) {
			return member;
		}
		for (String field : MEMBER_IDENTITY_FIELDS) {
			JsonNode node = data.get(field);
			if (node != null && !node.isNull()) {
				member.put(field, objectMapper.convertValue(node, Object.class));
			}
		}
		return member;
	}

	private Map<String, Object> unauthorized(boolean external, String redirect, String authError) {
		UserAuthDecision decision = authUrlBuilder.decide(external);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("need_auth", true);
		body.put("message", "Member authorization required");
		body.put("auth_error", authError);
		if (decision == UserAuthDecision.EXTERNAL_A) {
			body.put("auth_url", authUrlBuilder.buildExternalAuthUrl(redirect));
			return body;
		}
		UserMcpOAuthChallenge.request();
		body.put("auth_mode", "oauth");
		if (authUrlBuilder.isAuthUrlFallback(external)) {
			body.put("auth_url_fallback", true);
		}
		return body;
	}

	private static String normalizeBearer(String bearer) {
		String trimmed = bearer.strip();
		if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
			return trimmed;
		}
		return "Bearer " + trimmed;
	}
}