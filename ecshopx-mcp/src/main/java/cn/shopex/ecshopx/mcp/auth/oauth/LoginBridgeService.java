package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.auth.TokenKind;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import cn.shopex.ecshopx.mcp.loopback.LoopbackRequest;
import cn.shopex.ecshopx.mcp.loopback.LoopbackResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bridges MCP OAuth login/refresh: Admin {@link TokenKind#OPERATOR}, User {@link TokenKind#MEMBER}.
 */
@Service
public class LoginBridgeService {

	private static final String OPERATOR_LOGIN_PATH = "/api/v1/operator/login";

	private static final String OPERATOR_REFRESH_PATH = "/api/v1/token/refresh";

	private static final String MEMBER_LOGIN_PATH = "/api/v1/h5app/wxapp/login";

	private static final String MEMBER_REFRESH_PATH = "/api/v1/h5app/wxapp/token/refresh";

	private final ApiLoopbackClient loopbackClient;

	private final ObjectMapper objectMapper;

	public LoginBridgeService(ApiLoopbackClient loopbackClient, ObjectMapper objectMapper) {
		this.loopbackClient = loopbackClient;
		this.objectMapper = objectMapper;
	}

	public LoginResult login(TokenKind tokenKind, Map<String, String> credentials) {
		if (tokenKind == TokenKind.OPERATOR) {
			String body = buildOperatorLoginBody(credentials);
			LoopbackResponse response = loopbackClient.execute(
					new LoopbackRequest("POST", OPERATOR_LOGIN_PATH, null, null, body));
			return parseLoginResponse(response);
		}
		if (tokenKind == TokenKind.MEMBER) {
			String body = buildMemberLoginBody(credentials);
			LoopbackResponse response = loopbackClient.execute(
					new LoopbackRequest("POST", MEMBER_LOGIN_PATH, null, null, body));
			return parseLoginResponse(response);
		}
		throw new IllegalArgumentException("unsupported token kind: " + tokenKind);
	}

	public RefreshResult refresh(TokenKind tokenKind, String bearerJwt) {
		if (!StringUtils.hasText(bearerJwt)) {
			return RefreshResult.failure("refresh_token is empty");
		}
		Map<String, String> headers = Map.of(HttpHeaders.AUTHORIZATION, "Bearer " + bearerJwt.trim());
		if (tokenKind == TokenKind.OPERATOR) {
			LoopbackResponse response = loopbackClient.execute(
					new LoopbackRequest("GET", OPERATOR_REFRESH_PATH, null, headers, null));
			return parseRefreshResponse(response);
		}
		if (tokenKind == TokenKind.MEMBER) {
			LoopbackResponse response = loopbackClient.execute(
					new LoopbackRequest("GET", MEMBER_REFRESH_PATH, null, headers, null));
			return parseRefreshResponse(response);
		}
		throw new IllegalArgumentException("unsupported token kind: " + tokenKind);
	}

	static String refreshPath(TokenKind tokenKind) {
		if (tokenKind == TokenKind.OPERATOR) {
			return OPERATOR_REFRESH_PATH;
		}
		if (tokenKind == TokenKind.MEMBER) {
			return MEMBER_REFRESH_PATH;
		}
		throw new IllegalArgumentException("unsupported token kind: " + tokenKind);
	}

	static String loginPath(TokenKind tokenKind) {
		if (tokenKind == TokenKind.OPERATOR) {
			return OPERATOR_LOGIN_PATH;
		}
		if (tokenKind == TokenKind.MEMBER) {
			return MEMBER_LOGIN_PATH;
		}
		throw new IllegalArgumentException("unsupported token kind: " + tokenKind);
	}

	private String buildOperatorLoginBody(Map<String, String> credentials) {
		Map<String, Object> body = new LinkedHashMap<>();
		putIfPresent(body, "username", credentials.get("username"));
		putIfPresent(body, "password", credentials.get("password"));
		String logintype = OperatorLoginTypes.normalize(credentials.get("logintype"));
		body.put("logintype", logintype);
		try {
			return objectMapper.writeValueAsString(body);
		}
		catch (JsonProcessingException ex) {
			throw new IllegalArgumentException("unable to serialize login body", ex);
		}
	}

	private String buildMemberLoginBody(Map<String, String> credentials) {
		Map<String, Object> body = new LinkedHashMap<>();
		putIfPresent(body, "mobile", credentials.get("mobile"));
		putIfPresent(body, "username", credentials.get("username"));
		putIfPresent(body, "password", credentials.get("password"));
		putIfPresent(body, "auth_type", credentials.get("auth_type"));
		putIfPresent(body, "user_type", credentials.get("user_type"));
		try {
			return objectMapper.writeValueAsString(body);
		}
		catch (JsonProcessingException ex) {
			throw new IllegalArgumentException("unable to serialize login body", ex);
		}
	}

	private static void putIfPresent(Map<String, Object> body, String key, String value) {
		if (StringUtils.hasText(value)) {
			body.put(key, value);
		}
	}

	RefreshResult parseRefreshResponse(LoopbackResponse response) {
		if (response.status() < 200 || response.status() >= 300) {
			return RefreshResult.failure("Refresh failed (HTTP " + response.status() + ")");
		}
		String authorization = response.header(HttpHeaders.AUTHORIZATION);
		if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
			String jwt = authorization.substring(7).trim();
			if (StringUtils.hasText(jwt)) {
				return RefreshResult.success(jwt);
			}
		}
		return RefreshResult.failure("Refresh response did not contain a token");
	}

	LoginResult parseLoginResponse(LoopbackResponse response) {
		if (response.status() < 200 || response.status() >= 300) {
			return LoginResult.failure("Login failed (HTTP " + response.status() + ")");
		}
		try {
			JsonNode root = objectMapper.readTree(response.body());
			int code = root.path("code").asInt(-1);
			if (code != 200) {
				String msg = root.path("msg").asText("Login failed");
				return LoginResult.failure(msg);
			}
			JsonNode tokenNode = root.path("data").path("token");
			if (tokenNode.isTextual() && StringUtils.hasText(tokenNode.asText())) {
				return LoginResult.success(tokenNode.asText());
			}
			if (tokenNode.isBoolean() && !tokenNode.booleanValue()) {
				return LoginResult.failure("Invalid username or password");
			}
			return LoginResult.failure("Login response did not contain a token");
		}
		catch (JsonProcessingException ex) {
			return LoginResult.failure("Unable to parse login response");
		}
	}

	public record RefreshResult(boolean success, String jwt, String errorMessage) {

		public static RefreshResult success(String jwt) {
			return new RefreshResult(true, jwt, null);
		}

		public static RefreshResult failure(String message) {
			return new RefreshResult(false, null, message);
		}
	}

	public record LoginResult(boolean success, String jwt, String errorMessage) {

		public static LoginResult success(String jwt) {
			return new LoginResult(true, jwt, null);
		}

		public static LoginResult failure(String message) {
			return new LoginResult(false, null, message);
		}
	}
}
