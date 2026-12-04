package cn.shopex.ecshopx.mcp.auth.oauth;

import java.util.List;
import java.util.Optional;

public interface OAuthClientRegistry {

	OAuthClientRegistration register(List<String> redirectUris, String clientName, String tokenEndpointAuthMethod);

	/**
	 * Register a public client under a caller-chosen {@code clientId} when missing.
	 * Used to recover after process restarts while Cursor still caches the prior DCR id.
	 */
	OAuthClientRegistration registerWithClientId(
			String clientId,
			List<String> redirectUris,
			String clientName,
			String tokenEndpointAuthMethod);

	Optional<OAuthClientRegistration> findByClientId(String clientId);
}