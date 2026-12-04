package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.config.McpPublicUrls;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class UserProtectedResourceMetadataController {

	private final McpProperties mcpProperties;

	public UserProtectedResourceMetadataController(McpProperties mcpProperties) {
		this.mcpProperties = mcpProperties;
	}

	@GetMapping(
			value = {
				"/.well-known/oauth-protected-resource${ecx.mcp.user.path:/api/mcp-user}",
				"/.well-known/oauth-protected-resource/mcp-user",
				"${ecx.mcp.user.path:/api/mcp-user}/.well-known/oauth-protected-resource"
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> metadata() {
		Map<String, Object> body = new LinkedHashMap<>();
		// Advertise the user MCP path as AS identifier so clients resolve
		// /.well-known/oauth-authorization-server/api/mcp-user (not the Admin root AS).
		String userIssuer = McpPublicUrls.userMcpResourceUrl(mcpProperties);
		body.put("resource", userIssuer);
		body.put("authorization_servers", List.of(userIssuer));
		body.put("bearer_methods_supported", List.of("header"));
		return body;
	}
}