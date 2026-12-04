package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.auth.TokenKind;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserAuthorizeControllerTest {

	private static final Pattern CODE_PARAM = Pattern.compile("[?&]code=([^&\"'\\s]+)");

	private MockMvc mockMvc;

	private InMemoryOAuthClientRegistry registry;

	private LoginBridgeService loginBridge;

	private AuthorizationCodeStore codeStore;

	private String clientId;

	@BeforeEach
	void setUp() {
		registry = InMemoryOAuthClientRegistry.ephemeral();
		OAuthClientRegistration client = registry.register(
				List.of("http://localhost:5173/callback"), "user-mcp", "none");
		clientId = client.clientId();
		loginBridge = mock(LoginBridgeService.class);
		codeStore = new AuthorizationCodeStore();
		McpProperties mcpProperties = new McpProperties();
		mockMvc = MockMvcBuilders.standaloneSetup(new UserAuthorizeController(
						registry,
						loginBridge,
						codeStore,
						new UserAuthorizePageRenderer(mcpProperties),
						new CaptchaImageCache(),
						mcpProperties))
				.addPlaceholderValue("ecx.mcp.user.path", "/api/mcp-user")
				.defaultResponseCharacterEncoding(StandardCharsets.UTF_8)
				.build();
	}

	@Test
	void authorizePageUsesConfiguredUserMcpPathForFormAction() throws Exception {
		McpProperties customPathProps = new McpProperties();
		customPathProps.getUser().setPath("api/custom-mcp-user");
		MockMvc customMvc = MockMvcBuilders.standaloneSetup(new UserAuthorizeController(
						registry,
						loginBridge,
						codeStore,
						new UserAuthorizePageRenderer(customPathProps),
						new CaptchaImageCache(),
						customPathProps))
				.addPlaceholderValue("ecx.mcp.user.path", "/api/custom-mcp-user")
				.defaultResponseCharacterEncoding(StandardCharsets.UTF_8)
				.build();

		customMvc.perform(get("/api/custom-mcp-user/oauth/authorize")
						.param("response_type", "code")
						.param("client_id", clientId)
						.param("redirect_uri", "http://localhost:5173/callback")
						.param("code_challenge", "challenge"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString(
						"action=\"/api/custom-mcp-user/oauth/authorize/login\"")));
	}

	@Test
	void authorizePageRendersH5StyleForm() throws Exception {
		mockMvc.perform(get("/api/mcp-user/oauth/authorize")
						.param("response_type", "code")
						.param("client_id", clientId)
						.param("redirect_uri", "http://localhost:5173/callback")
						.param("code_challenge", "challenge"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("data-testid=\"user-mcp-login-form\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString(
						"action=\"/api/mcp-user/oauth/authorize/login\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("page-auth-login")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("欢迎登录")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("手机号登录")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("邮箱登录")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("验证码登录")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"panel-mobile\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"panel-email\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("is-hidden")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"mobile\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"email\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"password\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/oauth/authorize/image-code")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("name=\"logintype\""))));
	}

	@Test
	void authorizePageRecoversUnknownClientId() throws Exception {
		mockMvc.perform(get("/api/mcp-user/oauth/authorize")
						.param("response_type", "code")
						.param("client_id", "88a1c758-8db8-42e2-8cf9-9522680dc291")
						.param("redirect_uri", "http://localhost:8787/callback")
						.param("code_challenge", "challenge"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("data-testid=\"user-mcp-login-form\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("page-auth-login")));
		assertTrue(registry.findByClientId("88a1c758-8db8-42e2-8cf9-9522680dc291").isPresent());
	}

	@Test
	void loginIssuesCodeRedirectWithMemberBridge() throws Exception {
		when(loginBridge.login(eq(TokenKind.MEMBER), any(Map.class)))
				.thenReturn(LoginBridgeService.LoginResult.success("member.jwt"));

		MvcResult result = mockMvc.perform(post("/api/mcp-user/oauth/authorize/login")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("response_type", "code")
						.param("client_id", clientId)
						.param("redirect_uri", "http://localhost:5173/callback")
						.param("code_challenge", "challenge")
						.param("mobile", "13800138000")
						.param("password", "secret"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("授权成功")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("code=")))
				.andReturn();

		verify(loginBridge).login(eq(TokenKind.MEMBER), any(Map.class));

		String body = result.getResponse().getContentAsString();
		Matcher matcher = CODE_PARAM.matcher(body);
		assertTrue(matcher.find());
		String code = URLDecoder.decode(matcher.group(1), StandardCharsets.UTF_8);
		var stored = codeStore.find(code);
		assertTrue(stored.isPresent());
		assertEquals("member.jwt", stored.get().businessJwt());
		assertEquals(TokenKind.MEMBER, stored.get().tokenKind());
	}

	@Test
	void postLoginRerendersPageOnFailure() throws Exception {
		when(loginBridge.login(eq(TokenKind.MEMBER), any(Map.class)))
				.thenReturn(LoginBridgeService.LoginResult.failure("手机号或密码错误"));

		mockMvc.perform(post("/api/mcp-user/oauth/authorize/login")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("response_type", "code")
						.param("client_id", clientId)
						.param("redirect_uri", "http://localhost:5173/callback")
						.param("code_challenge", "challenge")
						.param("mobile", "13800138000")
						.param("password", "bad"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("手机号或密码错误")));
	}

	@Test
	void emailPasswordLoginPassesEmailCredentials() throws Exception {
		when(loginBridge.login(eq(TokenKind.MEMBER), any(Map.class)))
				.thenReturn(LoginBridgeService.LoginResult.success("member.jwt"));

		mockMvc.perform(post("/api/mcp-user/oauth/authorize/login")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("response_type", "code")
						.param("client_id", clientId)
						.param("redirect_uri", "http://localhost:5173/callback")
						.param("code_challenge", "challenge")
						.param("account_mode", "email")
						.param("check_type", "password")
						.param("email", "a@example.com")
						.param("password", "Secret1"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("授权成功")));

		verify(loginBridge).login(eq(TokenKind.MEMBER), org.mockito.ArgumentMatchers.argThat(map ->
				"a@example.com".equals(map.get("email"))
						&& "password".equals(map.get("check_type"))
						&& "Secret1".equals(map.get("password"))));
	}

	@Test
	void mobileOtpLoginPassesVcode() throws Exception {
		when(loginBridge.login(eq(TokenKind.MEMBER), any(Map.class)))
				.thenReturn(LoginBridgeService.LoginResult.success("member.jwt"));

		mockMvc.perform(post("/api/mcp-user/oauth/authorize/login")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("response_type", "code")
						.param("client_id", clientId)
						.param("redirect_uri", "http://localhost:5173/callback")
						.param("code_challenge", "challenge")
						.param("account_mode", "mobile")
						.param("check_type", "mobile")
						.param("mobile", "13800138000")
						.param("vcode", "123456"))
				.andExpect(status().isOk());

		verify(loginBridge).login(eq(TokenKind.MEMBER), org.mockito.ArgumentMatchers.argThat(map ->
				"13800138000".equals(map.get("mobile"))
						&& "mobile".equals(map.get("check_type"))
						&& "123456".equals(map.get("vcode"))));
	}

	@Test
	void imageCodeEndpointReturnsBridgePayload() throws Exception {
		// minimal valid 1x1 PNG
		String dataUrl = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==";
		when(loginBridge.fetchMemberImageCode("login"))
				.thenReturn(LoginBridgeService.ImageCodeResult.success("tok", dataUrl));

		MvcResult result = mockMvc.perform(get("/api/mcp-user/oauth/authorize/image-code")
						.param("client_id", clientId)
						.param("redirect_uri", "http://localhost:5173/callback")
						.param("type", "login"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("\"imageToken\":\"tok\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("imageSrc")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/oauth/authorize/image-code/png?key=")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("imageData")))
				.andReturn();

		Matcher keyMatcher = Pattern.compile("image-code/png\\?key=([a-f0-9]+)").matcher(result.getResponse().getContentAsString());
		assertTrue(keyMatcher.find());
		mockMvc.perform(get("/api/mcp-user/oauth/authorize/image-code/png")
						.param("key", keyMatcher.group(1)))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_PNG));
	}

	@Test
	void smsCodeEndpointRequiresCaptcha() throws Exception {
		when(loginBridge.sendMemberSmsLoginCode("13800138000", "tok", "AB12"))
				.thenReturn(LoginBridgeService.CodeSendResult.success("短信发送成功"));

		mockMvc.perform(get("/api/mcp-user/oauth/authorize/sms-code")
						.param("client_id", clientId)
						.param("redirect_uri", "http://localhost:5173/callback")
						.param("mobile", "13800138000")
						.param("token", "tok")
						.param("yzm", "AB12"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("短信发送成功")));
	}
}