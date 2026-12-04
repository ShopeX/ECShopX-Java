package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.auth.TokenKind;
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
import java.util.Map;

@RestController
@RequestMapping("${ecx.mcp.user.path:/api/mcp-user}/oauth/authorize")
public class UserAuthorizeController {

	private final OAuthClientRegistry clientRegistry;

	private final LoginBridgeService loginBridgeService;

	private final AuthorizationCodeStore authorizationCodeStore;

	private final UserAuthorizePageRenderer pageRenderer;

	public UserAuthorizeController(
			OAuthClientRegistry clientRegistry,
			LoginBridgeService loginBridgeService,
			AuthorizationCodeStore authorizationCodeStore,
			UserAuthorizePageRenderer pageRenderer) {
		this.clientRegistry = clientRegistry;
		this.loginBridgeService = loginBridgeService;
		this.authorizationCodeStore = authorizationCodeStore;
		this.pageRenderer = pageRenderer;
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

	@PostMapping(value = "/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
	public ResponseEntity<String> authorizeLogin(
			@RequestParam String response_type,
			@RequestParam String client_id,
			@RequestParam String redirect_uri,
			@RequestParam(required = false) String state,
			@RequestParam String code_challenge,
			@RequestParam(required = false, defaultValue = "S256") String code_challenge_method,
			@RequestParam String mobile,
			@RequestParam String password) {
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

		Map<String, String> credentials = new HashMap<>();
		credentials.put("mobile", mobile);
		credentials.put("password", password);

		LoginBridgeService.LoginResult login = loginBridgeService.login(TokenKind.MEMBER, credentials);
		if (!login.success()) {
			return badRequestHtml(baseView, login.errorMessage());
		}

		return redirectWithCode(client_id, redirect_uri, state, code_challenge, code_challenge_method, login.jwt());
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

	private static ResponseEntity<String> htmlOk(String html) {
		return ResponseEntity.ok()
				.contentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8))
				.body(html);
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