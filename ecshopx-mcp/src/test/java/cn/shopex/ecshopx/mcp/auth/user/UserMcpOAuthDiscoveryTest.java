package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.auth.oauth.UserAuthorizationServerMetadataController;
import cn.shopex.ecshopx.mcp.auth.oauth.UserProtectedResourceMetadataController;
import cn.shopex.ecshopx.mcp.config.McpProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserMcpOAuthDiscoveryTest {

	private McpProperties mcpProperties;

	private MockMvc discoveryMvc;

	@BeforeEach
	void setUp() {
		mcpProperties = new McpProperties();
		mcpProperties.setPublicBaseUrl("https://mcp.example.com");
		mcpProperties.getUser().setPath("/api/mcp-user");
		discoveryMvc = MockMvcBuilders.standaloneSetup(
						new UserProtectedResourceMetadataController(mcpProperties),
						new UserAuthorizationServerMetadataController(mcpProperties))
				.addPlaceholderValue("ecx.mcp.user.path", "/api/mcp-user")
				.build();
	}

	@Test
	void userPrmAndAsMetadataPointAtUserPaths() throws Exception {
		discoveryMvc.perform(get("/.well-known/oauth-protected-resource/api/mcp-user"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.resource").value("https://mcp.example.com/api/mcp-user"))
				.andExpect(jsonPath("$.authorization_servers[0]").value("https://mcp.example.com/api/mcp-user"))
				.andExpect(jsonPath("$.bearer_methods_supported[0]").value("header"));

		discoveryMvc.perform(get("/.well-known/oauth-authorization-server/api/mcp-user"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.issuer").value("https://mcp.example.com/api/mcp-user"))
				.andExpect(jsonPath("$.authorization_endpoint")
						.value("https://mcp.example.com/api/mcp-user/oauth/authorize"))
				.andExpect(jsonPath("$.token_endpoint")
						.value("https://mcp.example.com/api/mcp-user/oauth/token"))
				.andExpect(jsonPath("$.registration_endpoint")
						.value("https://mcp.example.com/api/mcp-user/oauth/register"))
				.andExpect(jsonPath("$.code_challenge_methods_supported[0]").value("S256"))
				.andExpect(jsonPath("$.response_types_supported[0]").value("code"));
	}

	@Test
	void protectedResourceMetadataAtUserMcpPathSuffix() throws Exception {
		discoveryMvc.perform(get("/api/mcp-user/.well-known/oauth-protected-resource"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.resource").value("https://mcp.example.com/api/mcp-user"));
	}

	@Test
	void authorizationServerMetadataAtUserMcpPathSuffix() throws Exception {
		discoveryMvc.perform(get("/api/mcp-user/.well-known/oauth-authorization-server"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token_endpoint")
						.value("https://mcp.example.com/api/mcp-user/oauth/token"));
	}

	@Test
	void discoveryWellKnownRoutesFollowConfiguredUserPath() throws Exception {
		mcpProperties.getUser().setPath("/api/acme-mcp-user");
		MockMvc customMvc = MockMvcBuilders.standaloneSetup(
						new UserProtectedResourceMetadataController(mcpProperties),
						new UserAuthorizationServerMetadataController(mcpProperties))
				.addPlaceholderValue("ecx.mcp.user.path", "/api/acme-mcp-user")
				.build();

		customMvc.perform(get("/.well-known/oauth-protected-resource/api/acme-mcp-user"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.resource").value("https://mcp.example.com/api/acme-mcp-user"))
				.andExpect(jsonPath("$.authorization_servers[0]")
						.value("https://mcp.example.com/api/acme-mcp-user"));

		customMvc.perform(get("/api/acme-mcp-user/.well-known/oauth-authorization-server"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.issuer").value("https://mcp.example.com/api/acme-mcp-user"))
				.andExpect(jsonPath("$.authorization_endpoint")
						.value("https://mcp.example.com/api/acme-mcp-user/oauth/authorize"));
	}

	@Test
	void externalOptionalPathDoesNotServeUserAuthorizationServerMetadata() throws Exception {
		discoveryMvc.perform(get("/.well-known/oauth-authorization-server/api/mcp-user-ext"))
				.andExpect(status().isNotFound());
		discoveryMvc.perform(get("/api/mcp-user-ext/.well-known/oauth-authorization-server"))
				.andExpect(status().isNotFound());
	}
}