package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.auth.TokenKind;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserTokenControllerTest {

	private static final String VERIFIER =
			"dBjftJeZ4CVP-mB92K27uhbUJU1p1r_w5WNFgzU-Ws1FlsrnSFNuGmh7-S-lEb6-G_0w4vK96Tw17kFKVSfqJzQ";

	private final ObjectMapper objectMapper = new ObjectMapper();

	private MockMvc mockMvc;

	private InMemoryOAuthClientRegistry registry;

	private AuthorizationCodeStore codeStore;

	private IssuedTokenSessionStore sessionStore;

	private LoginBridgeService loginBridge;

	private PkceVerifier pkceVerifier;

	private String clientId;

	private String redirectUri;

	@BeforeEach
	void setUp() {
		registry = InMemoryOAuthClientRegistry.ephemeral();
		OAuthClientRegistration client = registry.register(
				List.of("http://localhost:5173/callback"), "test", "none");
		clientId = client.clientId();
		redirectUri = "http://localhost:5173/callback";
		codeStore = new AuthorizationCodeStore();
		sessionStore = new IssuedTokenSessionStore();
		loginBridge = mock(LoginBridgeService.class);
		pkceVerifier = new PkceVerifier();
		mockMvc = MockMvcBuilders.standaloneSetup(new UserTokenController(
						registry, codeStore, sessionStore, loginBridge, pkceVerifier))
				.addPlaceholderValue("ecx.mcp.user.path", "/api/mcp-user")
				.defaultResponseCharacterEncoding(StandardCharsets.UTF_8)
				.build();
	}

	@Test
	void authorizationCodeGrantReturnsAccessTokenForMemberWithPkce() throws Exception {
		String challenge = s256(VERIFIER);
		String jwt = jwtWithExp(System.currentTimeMillis() / 1000L + 3600);
		String code = codeStore.issue(
				clientId, redirectUri, challenge, "S256", TokenKind.MEMBER, jwt);

		MvcResult result = mockMvc.perform(post("/api/mcp-user/oauth/token")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("grant_type", "authorization_code")
						.param("code", code)
						.param("client_id", clientId)
						.param("redirect_uri", redirectUri)
						.param("code_verifier", VERIFIER))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.access_token").value(jwt))
				.andExpect(jsonPath("$.token_type").value("Bearer"))
				.andExpect(jsonPath("$.refresh_token").value(jwt))
				.andReturn();

		JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
		assertTrue(body.has("expires_in"));
		assertTrue(codeStore.find(code).isEmpty(), "code must be single-use");
		assertEquals(TokenKind.MEMBER, sessionStore.resolve(jwt).orElseThrow());
	}

	@Test
	void refreshTokenGrantDelegatesToLoginBridgeMemberRefresh() throws Exception {
		String oldJwt = "old.member.jwt";
		String newJwt = jwtWithExp(System.currentTimeMillis() / 1000L + 7200);
		sessionStore.register(oldJwt, TokenKind.MEMBER);
		when(loginBridge.refresh(eq(TokenKind.MEMBER), eq(oldJwt)))
				.thenReturn(LoginBridgeService.RefreshResult.success(newJwt));

		mockMvc.perform(post("/api/mcp-user/oauth/token")
						.contentType(MediaType.APPLICATION_FORM_URLENCODED)
						.param("grant_type", "refresh_token")
						.param("refresh_token", oldJwt))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.access_token").value(newJwt))
				.andExpect(jsonPath("$.refresh_token").value(newJwt));

		verify(loginBridge).refresh(eq(TokenKind.MEMBER), eq(oldJwt));
		assertFalse(sessionStore.resolve(oldJwt).isPresent());
		assertEquals(TokenKind.MEMBER, sessionStore.resolve(newJwt).orElseThrow());
	}

	private static String s256(String verifier) throws Exception {
		var digest = java.security.MessageDigest.getInstance("SHA-256");
		byte[] hash = digest.digest(verifier.getBytes(StandardCharsets.US_ASCII));
		return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
	}

	private static String jwtWithExp(long expEpochSec) {
		String payload = Base64.getUrlEncoder()
				.withoutPadding()
				.encodeToString(("{\"exp\":" + expEpochSec + "}").getBytes(StandardCharsets.UTF_8));
		return "hdr." + payload + ".sig";
	}
}