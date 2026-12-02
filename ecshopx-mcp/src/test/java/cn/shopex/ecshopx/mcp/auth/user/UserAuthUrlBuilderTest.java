package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.config.McpProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserAuthUrlBuilderTest {

	@Test
	void externalWhenFlagTrueAndBaseConfigured() {
		McpProperties props = new McpProperties();
		props.getUser().setAuthorizeUrl("https://h5.example.com/subpages/auth/login");
		UserAuthUrlBuilder builder = new UserAuthUrlBuilder(props);

		assertEquals(UserAuthDecision.EXTERNAL_A, builder.decide(true));
		String url = builder.buildExternalAuthUrl("/pages/cart/index");
		assertTrue(url.startsWith("https://h5.example.com/subpages/auth/login?"));
		assertTrue(url.contains("redirect="));
		assertTrue(url.contains(java.net.URLEncoder.encode("/pages/cart/index", java.nio.charset.StandardCharsets.UTF_8)));
	}

	@Test
	void fallbackSelfWhenExternalRequestedButBaseEmpty() {
		McpProperties props = new McpProperties();
		UserAuthUrlBuilder builder = new UserAuthUrlBuilder(props);
		assertEquals(UserAuthDecision.SELF_OAUTH_B, builder.decide(true));
		assertTrue(builder.isAuthUrlFallback(true));
	}

	@Test
	void selfWhenFlagFalseOrOmitted() {
		McpProperties props = new McpProperties();
		props.getUser().setAuthorizeUrl("https://h5.example.com/login");
		UserAuthUrlBuilder builder = new UserAuthUrlBuilder(props);
		assertEquals(UserAuthDecision.SELF_OAUTH_B, builder.decide(false));
		assertFalse(builder.isAuthUrlFallback(false));
	}

	@Test
	void defaultRedirectWhenBlank() {
		McpProperties props = new McpProperties();
		props.getUser().setAuthorizeUrl("https://h5.example.com/subpages/auth/login");
		UserAuthUrlBuilder builder = new UserAuthUrlBuilder(props);
		String url = builder.buildExternalAuthUrl("  ");
		assertTrue(url.contains(java.net.URLEncoder.encode(
				UserAuthUrlBuilder.DEFAULT_H5_REDIRECT, java.nio.charset.StandardCharsets.UTF_8)));
	}

	@Test
	void buildExternalAuthUrlThrowsWhenAuthorizeUrlBlank() {
		McpProperties props = new McpProperties();
		props.getUser().setAuthorizeUrl("   ");
		UserAuthUrlBuilder builder = new UserAuthUrlBuilder(props);

		IllegalStateException ex = assertThrows(IllegalStateException.class,
				() -> builder.buildExternalAuthUrl("/pages/cart/index"));
		assertTrue(ex.getMessage().contains("authorize"));
	}

	@Test
	void appendsRedirectWithAmpersandWhenBaseAlreadyHasQuery() {
		McpProperties props = new McpProperties();
		props.getUser().setAuthorizeUrl("https://h5.example.com/login?from=mcp");
		UserAuthUrlBuilder builder = new UserAuthUrlBuilder(props);

		String url = builder.buildExternalAuthUrl("/pages/cart/index");
		assertFalse(url.contains("??"));
		assertTrue(url.startsWith("https://h5.example.com/login?from=mcp&redirect="));
	}
}