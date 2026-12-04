package cn.shopex.ecshopx.mcp.auth.oauth;

final class OAuthAuthorizeSupport {

	private OAuthAuthorizeSupport() {
	}

	static boolean isS256ChallengeMethod(String method) {
		String effective = (method == null || method.isBlank()) ? "S256" : method.trim();
		return "S256".equalsIgnoreCase(effective);
	}

	static void assertS256ChallengeMethod(String method) {
		if (!isS256ChallengeMethod(method)) {
			throw new IllegalArgumentException("code_challenge_method must be S256");
		}
	}

	static OAuthClientRegistration requireClient(OAuthClientRegistry registry, String clientId) {
		return registry.findByClientId(clientId)
				.orElseThrow(() -> new IllegalArgumentException("Unknown client_id"));
	}

	/**
	 * Resolve a registered client, or re-bind a cached public {@code client_id} to the
	 * current redirect URI when the in-memory DCR table was wiped by a restart.
	 */
	static OAuthClientRegistration requireClientOrRecover(
			OAuthClientRegistry registry,
			String clientId,
			String redirectUri) {
		return registry.findByClientId(clientId)
				.orElseGet(() -> registry.registerWithClientId(
						clientId,
						java.util.List.of(redirectUri),
						"mcp-client",
						"none"));
	}

	static void assertRedirectUriRegistered(OAuthClientRegistration registration, String redirectUri) {
		String normalized = RedirectUriPolicy.validateOne(redirectUri);
		if (!registration.redirectUris().contains(normalized)) {
			throw new IllegalArgumentException("redirect_uri does not match client registration");
		}
	}

	static String appendQuery(String redirectUri, String code, String state) {
		StringBuilder target = new StringBuilder(redirectUri);
		target.append(redirectUri.contains("?") ? '&' : '?');
		target.append("code=").append(urlEncode(code));
		if (state != null && !state.isBlank()) {
			target.append("&state=").append(urlEncode(state));
		}
		return target.toString();
	}

	private static String urlEncode(String value) {
		return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
	}
}