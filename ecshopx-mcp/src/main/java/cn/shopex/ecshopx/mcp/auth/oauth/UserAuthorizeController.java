package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.auth.TokenKind;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.config.McpPublicUrls;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("${ecx.mcp.user.path:/api/mcp-user}/oauth/authorize")
public class UserAuthorizeController {

	private final OAuthClientRegistry clientRegistry;

	private final LoginBridgeService loginBridgeService;

	private final AuthorizationCodeStore authorizationCodeStore;

	private final UserAuthorizePageRenderer pageRenderer;

	private final CaptchaImageCache captchaImageCache;

	private final String imageCodePngPath;

	public UserAuthorizeController(
			OAuthClientRegistry clientRegistry,
			LoginBridgeService loginBridgeService,
			AuthorizationCodeStore authorizationCodeStore,
			UserAuthorizePageRenderer pageRenderer,
			CaptchaImageCache captchaImageCache,
			McpProperties mcpProperties) {
		this.clientRegistry = clientRegistry;
		this.loginBridgeService = loginBridgeService;
		this.authorizationCodeStore = authorizationCodeStore;
		this.pageRenderer = pageRenderer;
		this.captchaImageCache = captchaImageCache;
		this.imageCodePngPath = McpPublicUrls.userMcpPath(mcpProperties) + "/oauth/authorize/image-code/png";
	}

	@GetMapping(produces = MediaType.TEXT_HTML_VALUE)
	public ResponseEntity<String> authorizePage(
			@RequestParam String response_type,
			@RequestParam String client_id,
			@RequestParam String redirect_uri,
			@RequestParam(required = false) String state,
			@RequestParam String code_challenge,
			@RequestParam(required = false, defaultValue = "S256") String code_challenge_method) {
		try {
			assertAuthorizeParams(response_type, client_id, redirect_uri, code_challenge);
			OAuthAuthorizeSupport.assertS256ChallengeMethod(code_challenge_method);
			OAuthClientRegistration registration = OAuthAuthorizeSupport.requireClientOrRecover(
					clientRegistry, client_id, redirect_uri);
			OAuthAuthorizeSupport.assertRedirectUriRegistered(registration, redirect_uri);
		}
		catch (IllegalArgumentException ex) {
			return ResponseEntity.badRequest().body(escapePlain(ex.getMessage()));
		}
		String html = pageRenderer.render(new UserAuthorizePageRenderer.AuthorizeViewModel(
				client_id, redirect_uri, state, code_challenge, code_challenge_method, null));
		return htmlOk(html);
	}

	@GetMapping(value = "/image-code", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> imageCode(
			@RequestParam String client_id,
			@RequestParam String redirect_uri,
			@RequestParam(required = false, defaultValue = "login") String type,
			@RequestParam(required = false) Long company_id) {
		try {
			assertClientRedirect(client_id, redirect_uri);
		}
		catch (IllegalArgumentException ex) {
			return jsonError(400, ex.getMessage());
		}
		LoginBridgeService.ImageCodeResult result = loginBridgeService.fetchMemberImageCode(type, company_id);
		if (!result.success()) {
			return jsonError(400, result.errorMessage());
		}
		String imageKey;
		try {
			imageKey = captchaImageCache.putDataUrl(result.imageData());
		}
		catch (RuntimeException ex) {
			return jsonError(400, "图形验证码解析失败");
		}
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("imageToken", result.imageToken());
		// Prefer same-origin PNG URL: some OAuth webviews block data: img sources.
		data.put("imageSrc", imageCodePngPath + "?key=" + imageKey);
		data.put("imageData", result.imageData());
		return jsonOk(data);
	}

	@GetMapping(value = "/image-code/png")
	public ResponseEntity<byte[]> imageCodePng(@RequestParam String key) {
		CaptchaImageCache.Entry entry = captchaImageCache.get(key);
		if (entry == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok()
				.header(HttpHeaders.CACHE_CONTROL, "no-store")
				.contentType(MediaType.parseMediaType(entry.contentType()))
				.body(entry.bytes());
	}

	@GetMapping(value = "/sms-code", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> smsCode(
			@RequestParam String client_id,
			@RequestParam String redirect_uri,
			@RequestParam String mobile,
			@RequestParam String token,
			@RequestParam String yzm,
			@RequestParam(required = false) Long company_id) {
		try {
			assertClientRedirect(client_id, redirect_uri);
		}
		catch (IllegalArgumentException ex) {
			return jsonError(400, ex.getMessage());
		}
		LoginBridgeService.CodeSendResult result =
				loginBridgeService.sendMemberSmsLoginCode(mobile, token, yzm, company_id);
		if (!result.success()) {
			return jsonError(400, result.errorMessage());
		}
		return jsonOk(Map.of("message", result.message()));
	}

	@PostMapping(
			value = "/email-code",
			consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> emailCode(
			@RequestParam String client_id,
			@RequestParam String redirect_uri,
			@RequestParam String email,
			@RequestParam String token,
			@RequestParam String yzm,
			@RequestParam(required = false) Long company_id) {
		try {
			assertClientRedirect(client_id, redirect_uri);
		}
		catch (IllegalArgumentException ex) {
			return jsonError(400, ex.getMessage());
		}
		LoginBridgeService.CodeSendResult result =
				loginBridgeService.sendMemberEmailLoginCode(email, token, yzm, company_id);
		if (!result.success()) {
			return jsonError(400, result.errorMessage());
		}
		return jsonOk(Map.of("message", result.message()));
	}

	@PostMapping(value = "/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
	public ResponseEntity<String> authorizeLogin(
			@RequestParam String response_type,
			@RequestParam String client_id,
			@RequestParam String redirect_uri,
			@RequestParam(required = false) String state,
			@RequestParam String code_challenge,
			@RequestParam(required = false, defaultValue = "S256") String code_challenge_method,
			@RequestParam(required = false, defaultValue = "mobile") String account_mode,
			@RequestParam(required = false, defaultValue = "password") String check_type,
			@RequestParam(required = false) String mobile,
			@RequestParam(required = false) String email,
			@RequestParam(required = false) String password,
			@RequestParam(required = false) String vcode,
			@RequestParam(required = false) Long company_id) {
		UserAuthorizePageRenderer.AuthorizeViewModel baseView = new UserAuthorizePageRenderer.AuthorizeViewModel(
				client_id, redirect_uri, state, code_challenge, code_challenge_method, null);
		try {
			assertAuthorizeParams(response_type, client_id, redirect_uri, code_challenge);
			OAuthAuthorizeSupport.assertS256ChallengeMethod(code_challenge_method);
			OAuthClientRegistration registration = OAuthAuthorizeSupport.requireClientOrRecover(
					clientRegistry, client_id, redirect_uri);
			OAuthAuthorizeSupport.assertRedirectUriRegistered(registration, redirect_uri);
		}
		catch (IllegalArgumentException ex) {
			return badRequestHtml(baseView, ex.getMessage());
		}

		Map<String, String> credentials;
		try {
			credentials = buildMemberCredentials(account_mode, check_type, mobile, email, password, vcode);
			if (company_id != null && company_id > 0L) {
				credentials.put("company_id", String.valueOf(company_id));
			}
		}
		catch (IllegalArgumentException ex) {
			return badRequestHtml(baseView, ex.getMessage());
		}

		LoginBridgeService.LoginResult login = loginBridgeService.login(TokenKind.MEMBER, credentials);
		if (!login.success()) {
			return badRequestHtml(baseView, login.errorMessage());
		}

		return redirectWithCode(client_id, redirect_uri, state, code_challenge, code_challenge_method, login.jwt());
	}

	static Map<String, String> buildMemberCredentials(
			String accountMode,
			String checkType,
			String mobile,
			String email,
			String password,
			String vcode) {
		String mode = StringUtils.hasText(accountMode) ? accountMode.trim() : "mobile";
		String type = StringUtils.hasText(checkType) ? checkType.trim() : "password";
		Map<String, String> credentials = new HashMap<>();
		credentials.put("check_type", type);
		credentials.put("auth_type", "local");
		if ("email".equals(mode)) {
			if (!StringUtils.hasText(email)) {
				throw new IllegalArgumentException("请输入邮箱");
			}
			credentials.put("email", email.trim());
		}
		else {
			if (!StringUtils.hasText(mobile)) {
				throw new IllegalArgumentException("请输入手机号");
			}
			credentials.put("mobile", mobile.trim());
		}
		if ("password".equals(type)) {
			if (!StringUtils.hasText(password)) {
				throw new IllegalArgumentException("请输入密码");
			}
			credentials.put("password", password);
			return credentials;
		}
		if ("mobile".equals(type) || "email_otp".equals(type)) {
			if ("email".equals(mode) && !"email_otp".equals(type)) {
				throw new IllegalArgumentException("邮箱验证码登录类型有误");
			}
			if (!"email".equals(mode) && !"mobile".equals(type)) {
				throw new IllegalArgumentException("手机验证码登录类型有误");
			}
			if (!StringUtils.hasText(vcode)) {
				throw new IllegalArgumentException("请输入验证码");
			}
			credentials.put("vcode", vcode.trim());
			return credentials;
		}
		throw new IllegalArgumentException("不支持的登录方式");
	}

	private ResponseEntity<String> redirectWithCode(
			String clientId,
			String redirectUri,
			String state,
			String codeChallenge,
			String codeChallengeMethod,
			String jwt) {
		String code = authorizationCodeStore.issue(
				clientId,
				RedirectUriPolicy.validateOne(redirectUri),
				codeChallenge,
				codeChallengeMethod,
				TokenKind.MEMBER,
				jwt);
		String location = OAuthAuthorizeSupport.appendQuery(
				RedirectUriPolicy.validateOne(redirectUri), code, state);
		String html = pageRenderer.renderSuccess(new UserAuthorizePageRenderer.SuccessViewModel(location));
		return htmlOk(html);
	}

	private ResponseEntity<String> badRequestHtml(UserAuthorizePageRenderer.AuthorizeViewModel base, String error) {
		String html = pageRenderer.render(new UserAuthorizePageRenderer.AuthorizeViewModel(
				base.clientId(),
				base.redirectUri(),
				base.state(),
				base.codeChallenge(),
				base.codeChallengeMethod(),
				error));
		return htmlOk(html);
	}

	private void assertClientRedirect(String clientId, String redirectUri) {
		if (!StringUtils.hasText(clientId)) {
			throw new IllegalArgumentException("client_id is required");
		}
		if (!StringUtils.hasText(redirectUri)) {
			throw new IllegalArgumentException("redirect_uri is required");
		}
		OAuthClientRegistration registration = OAuthAuthorizeSupport.requireClientOrRecover(
				clientRegistry, clientId, redirectUri);
		OAuthAuthorizeSupport.assertRedirectUriRegistered(registration, redirectUri);
	}

	private static ResponseEntity<String> htmlOk(String html) {
		return ResponseEntity.ok()
				.contentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8))
				.body(html);
	}

	private static ResponseEntity<Map<String, Object>> jsonOk(Map<String, Object> data) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("code", 200);
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	private static ResponseEntity<Map<String, Object>> jsonError(int status, String message) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("code", status);
		body.put("msg", message == null ? "error" : message);
		return ResponseEntity.badRequest().body(body);
	}

	private static void assertAuthorizeParams(
			String responseType, String clientId, String redirectUri, String codeChallenge) {
		if (!"code".equals(responseType)) {
			throw new IllegalArgumentException("response_type must be code");
		}
		if (!StringUtils.hasText(clientId)) {
			throw new IllegalArgumentException("client_id is required");
		}
		if (!StringUtils.hasText(redirectUri)) {
			throw new IllegalArgumentException("redirect_uri is required");
		}
		if (!StringUtils.hasText(codeChallenge)) {
			throw new IllegalArgumentException("code_challenge is required");
		}
	}

	private static String escapePlain(String message) {
		return message == null ? "Bad request" : message;
	}
}
