package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.auth.TokenKind;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.loopback.ApiLoopbackClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginBridgeServiceTest {

	private MockWebServer server;

	private LoginBridgeService loginBridge;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() throws Exception {
		server = new MockWebServer();
		server.start();
		McpProperties props = new McpProperties();
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		ApiLoopbackClient client = new ApiLoopbackClient(props, RestClient.builder());
		loginBridge = new LoginBridgeService(client, objectMapper, props);
	}

	@AfterEach
	void tearDown() throws Exception {
		server.shutdown();
	}

	@Test
	void operatorLoginPostsCredentialsAndReadsDataToken() throws Exception {
		server.enqueue(jsonOk("{\"token\":\"op.jwt\"}"));

		LoginBridgeService.LoginResult result = loginBridge.login(
				TokenKind.OPERATOR,
				Map.of("username", "admin", "password", "secret", "logintype", "merchant"));

		assertTrue(result.success());
		assertEquals("op.jwt", result.jwt());

		RecordedRequest req = server.takeRequest();
		assertEquals("POST", req.getMethod());
		assertEquals("/api/v1/operator/login", req.getPath());
		JsonNode body = objectMapper.readTree(req.getBody().readUtf8());
		assertEquals("admin", body.path("username").asText());
		assertEquals("secret", body.path("password").asText());
		assertEquals("merchant", body.path("logintype").asText());
	}

	@Test
	void operatorLoginDefaultsLogintypeToAdmin() throws Exception {
		server.enqueue(jsonOk("{\"token\":\"op.jwt\"}"));

		LoginBridgeService.LoginResult result = loginBridge.login(
				TokenKind.OPERATOR, Map.of("username", "a", "password", "b"));

		assertTrue(result.success());
		JsonNode body = objectMapper.readTree(server.takeRequest().getBody().readUtf8());
		assertEquals("admin", body.path("logintype").asText());
	}

	@Test
	void rejectsUnsupportedLogintype() {
		assertThrows(IllegalArgumentException.class,
				() -> loginBridge.login(TokenKind.OPERATOR,
						Map.of("username", "a", "password", "b", "logintype", "member")));
		assertEquals(0, server.getRequestCount());
	}

	@Test
	void memberLoginPostsToH5NewLoginWithCompanyIdAndReadsDataToken() throws Exception {
		server.enqueue(jsonOk("{\"token\":\"mem.jwt\"}"));
		LoginBridgeService.LoginResult result = loginBridge.login(
				TokenKind.MEMBER, Map.of("mobile", "13800000000", "password", "secret"));
		assertTrue(result.success());
		assertEquals("mem.jwt", result.jwt());
		RecordedRequest req = server.takeRequest();
		assertEquals("/api/v1/h5app/wxapp/new_login?company_id=38", req.getPath());
		JsonNode body = objectMapper.readTree(req.getBody().readUtf8());
		assertEquals("13800000000", body.path("username").asText());
		assertEquals("secret", body.path("password").asText());
		assertEquals("password", body.path("check_type").asText());
		assertEquals("local", body.path("auth_type").asText());
		assertEquals(1, body.path("silent").asInt());
		assertEquals(0, body.path("auto_register").asInt());
	}

	@Test
	void memberLoginAcceptsDataOnlyEnvelopeWithoutTopLevelCode() throws Exception {
		String jwt = unsignedJwt(Map.of("sub", "42", "is_new", 0, "company_id", 1));
		server.enqueue(new MockResponse()
				.setHeader("Content-Type", "application/json")
				.setBody("{\"data\":{\"token\":\"" + jwt + "\",\"status\":1,\"error_message\":null}}"));
		LoginBridgeService.LoginResult result = loginBridge.login(
				TokenKind.MEMBER, Map.of("mobile", "13800138000", "password", "123456"));
		assertTrue(result.success());
		assertEquals(jwt, result.jwt());
	}

	@Test
	void memberLoginRejectsIsNewPlaceholderToken() throws Exception {
		String jwt = unsignedJwt(Map.of("sub", "null_espier_companyid_espier_1", "is_new", 1, "company_id", 1));
		server.enqueue(new MockResponse()
				.setHeader("Content-Type", "application/json")
				.setBody("{\"data\":{\"token\":\"" + jwt + "\",\"status\":1,\"error_message\":null}}"));
		LoginBridgeService.LoginResult result = loginBridge.login(
				TokenKind.MEMBER, Map.of("mobile", "13800138000", "password", "123456"));
		assertFalse(result.success());
		assertEquals("手机号或密码错误", result.errorMessage());
	}

	private static String unsignedJwt(Map<String, Object> claims) throws Exception {
		String header = java.util.Base64.getUrlEncoder().withoutPadding()
				.encodeToString("{\"alg\":\"none\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
		String payload = java.util.Base64.getUrlEncoder().withoutPadding()
				.encodeToString(new ObjectMapper().writeValueAsBytes(claims));
		return header + "." + payload + ".";
	}

	@Test
	void memberLoginUsesConfiguredCompanyId() throws Exception {
		McpProperties props = new McpProperties();
		props.setApiBaseUrl(server.url("/").toString().replaceAll("/$", ""));
		props.getUser().setCompanyId(99L);
		loginBridge = new LoginBridgeService(new ApiLoopbackClient(props, RestClient.builder()), objectMapper, props);
		server.enqueue(jsonOk("{\"token\":\"mem.jwt\"}"));
		assertTrue(loginBridge.login(TokenKind.MEMBER, Map.of("mobile", "13800000000", "password", "x")).success());
		assertEquals("/api/v1/h5app/wxapp/new_login?company_id=99", server.takeRequest().getPath());
	}

	@Test
	void memberRefreshReadsAuthorizationHeader() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setHeader("Authorization", "Bearer mem.refreshed")
				.setBody("{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":true}}"));
		var result = loginBridge.refresh(TokenKind.MEMBER, "mem.jwt");
		assertTrue(result.success());
		assertEquals("mem.refreshed", result.jwt());
		assertEquals("/api/v1/h5app/wxapp/token/refresh", server.takeRequest().getPath());
	}

	@Test
	void stillRejectsPosIdentity() {
		assertThrows(IllegalArgumentException.class,
				() -> loginBridge.login(TokenKind.POS, Map.of("employee_no", "E001", "password", "pwd")));
		assertEquals(0, server.getRequestCount());
	}

	@Test
	void operatorRefreshReadsAuthorizationHeader() throws Exception {
		server.enqueue(new MockResponse()
				.setResponseCode(200)
				.setHeader("Authorization", "Bearer op.refreshed")
				.setBody("{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":true}}"));

		LoginBridgeService.RefreshResult result = loginBridge.refresh(TokenKind.OPERATOR, "op.old");

		assertTrue(result.success());
		assertEquals("op.refreshed", result.jwt());

		RecordedRequest req = server.takeRequest();
		assertEquals("GET", req.getMethod());
		assertEquals("/api/v1/token/refresh", req.getPath());
		assertEquals("Bearer op.old", req.getHeader("Authorization"));
	}

	@Test
	void non2xxResponseIsFailure() {
		server.enqueue(new MockResponse().setResponseCode(401).setBody("{\"code\":401,\"msg\":\"fail\"}"));

		LoginBridgeService.LoginResult result = loginBridge.login(
				TokenKind.OPERATOR, Map.of("username", "a", "password", "b"));

		assertFalse(result.success());
	}

	private MockResponse jsonOk(String dataJson) {
		return new MockResponse()
				.setHeader("Content-Type", "application/json")
				.setBody("{\"code\":200,\"msg\":\"success\",\"data\":" + dataJson + "}");
	}
}
