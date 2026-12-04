package cn.shopex.ecshopx.mcp.tool.user;

import cn.shopex.ecshopx.mcp.auth.user.UserAuthMode;
import cn.shopex.ecshopx.mcp.auth.user.UserAuthUrlBuilder;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpOAuthChallenge;
import cn.shopex.ecshopx.mcp.auth.user.UserMcpOAuthRequiredException;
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
			"user_id", "mobile", "nickname", "username", "name", "open_id", "unionid");

	private final UserAuthMode mode;
	private final UserAuthUrlBuilder authUrlBuilder;
	private final ApiLoopbackClient loopbackClient;
	private final ObjectMapper objectMapper;

	public UserWhoamiAuthGate(
			UserAuthMode mode,
			UserAuthUrlBuilder authUrlBuilder,
			ApiLoopbackClient loopbackClient,
			ObjectMapper objectMapper) {
		this.mode = mode;
		this.authUrlBuilder = authUrlBuilder;
		this.loopbackClient = loopbackClient;
		this.objectMapper = objectMapper;
	}

	public Map<String, Object> ping() {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("ok", true);
		body.put("server", mode == UserAuthMode.EXTERNAL_A ? "ecshopx-user-ext" : "ecshopx-user");
		return body;
	}

	/**
	 * @return {@code null} when a Bearer is present; otherwise A-path {@code need_auth} map
	 *         or throws {@link UserMcpOAuthRequiredException} on B-path
	 */
	public Map<String, Object> missingAuthResult(String redirect) {
		if (StringUtils.hasText(ToolAuthContext.getBearer())) {
			return null;
		}
		return unauthorized(redirect, "missing_token");
	}

	/**
	 * Map loopback/member auth failures to the same A/B unauthorized surface as whoami.
	 */
	public Map<String, Object> invalidAuthResult(String redirect) {
		return unauthorized(redirect, "invalid_token");
	}

	public Map<String, Object> whoami(String redirect) {
		String bearer = ToolAuthContext.getBearer();
		if (!StringUtils.hasText(bearer)) {
			return unauthorized(redirect, "missing_token");
		}
		LoopbackResponse resp = loopbackClient.execute(new LoopbackRequest(
				"GET",
				MEMBER_WHOAMI_PATH,
				null,
				Map.of(HttpHeaders.AUTHORIZATION, normalizeBearer(bearer)),
				null));
		if (resp.status() < 200 || resp.status() >= 300) {
			return unauthorized(redirect, "invalid_token");
		}
		try {
			JsonNode root = objectMapper.readTree(resp.body());
			int code = root.path("code").asInt(-1);
			if (code != 200) {
				return unauthorized(redirect, "invalid_token");
			}
			Map<String, Object> body = new LinkedHashMap<>();
			body.put("ok", true);
			body.put("member", memberSummary(root.path("data")));
			return body;
		}
		catch (JsonProcessingException ex) {
			return unauthorized(redirect, "invalid_token");
		}
	}

	private Map<String, Object> memberSummary(JsonNode data) {
		Map<String, Object> member = new LinkedHashMap<>();
		if (data == null || data.isMissingNode() || data.isNull()) {
			return member;
		}
		// H5 /wxapp/member nests identity under memberInfo.
		JsonNode identity = data.path("memberInfo");
		if (identity.isMissingNode() || identity.isNull()) {
			identity = data;
		}
		for (String field : MEMBER_IDENTITY_FIELDS) {
			JsonNode node = identity.get(field);
			if (node != null && !node.isNull()) {
				member.put(field, objectMapper.convertValue(node, Object.class));
			}
		}
		if (!member.containsKey("nickname")) {
			Object username = member.get("username");
			Object name = member.get("name");
			if (name != null) {
				member.put("nickname", name);
			}
			else if (username != null) {
				member.put("nickname", username);
			}
		}
		return member;
	}

	private Map<String, Object> unauthorized(String redirect, String authError) {
		if (mode == UserAuthMode.EXTERNAL_A) {
			Map<String, Object> body = new LinkedHashMap<>();
			body.put("need_auth", true);
			body.put("message", "Member authorization required");
			if (!authUrlBuilder.hasExternalAuthorizeUrl()) {
				if ("missing_token".equals(authError)) {
					body.put("auth_error", "authorize_url_unconfigured");
				}
				else {
					body.put("auth_error", authError);
				}
				return body;
			}
			body.put("auth_error", authError);
			body.put("auth_url", authUrlBuilder.buildExternalAuthUrl(redirect));
			return body;
		}
		UserMcpOAuthChallenge.request();
		throw new UserMcpOAuthRequiredException();
	}

	private static String normalizeBearer(String bearer) {
		String trimmed = bearer.strip();
		if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
			return trimmed;
		}
		return "Bearer " + trimmed;
	}
}