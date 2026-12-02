package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.config.McpProperties;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class UserAuthUrlBuilder {

	public static final String DEFAULT_H5_REDIRECT = "/pages/member/index";

	private final McpProperties properties;

	public UserAuthUrlBuilder(McpProperties properties) {
		this.properties = properties;
	}

	public UserAuthDecision decide(boolean useExternalAuthorize) {
		if (useExternalAuthorize && StringUtils.hasText(properties.getUser().getAuthorizeUrl())) {
			return UserAuthDecision.EXTERNAL_A;
		}
		return UserAuthDecision.SELF_OAUTH_B;
	}

	public boolean isAuthUrlFallback(boolean useExternalAuthorize) {
		return useExternalAuthorize && !StringUtils.hasText(properties.getUser().getAuthorizeUrl());
	}

	public String buildExternalAuthUrl(String redirect) {
		String authorizeUrl = properties.getUser().getAuthorizeUrl();
		if (!StringUtils.hasText(authorizeUrl)) {
			throw new IllegalStateException("User MCP authorize URL is not configured");
		}
		String base = authorizeUrl.trim();
		String target = StringUtils.hasText(redirect) ? redirect.trim() : DEFAULT_H5_REDIRECT;
		String encoded = URLEncoder.encode(target, StandardCharsets.UTF_8);
		return base.contains("?") ? base + "&redirect=" + encoded : base + "?redirect=" + encoded;
	}

	public String selfAuthorizePath() {
		String path = properties.getUser().getPath();
		if (!path.startsWith("/")) {
			path = "/" + path;
		}
		return path + "/oauth/authorize";
	}
}