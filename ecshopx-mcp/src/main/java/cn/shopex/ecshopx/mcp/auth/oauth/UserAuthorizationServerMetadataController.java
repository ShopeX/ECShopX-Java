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
public class UserAuthorizationServerMetadataController {

	private final McpProperties mcpProperties;

	public UserAuthorizationServerMetadataController(McpProperties mcpProperties) {
		this.mcpProperties = mcpProperties;
	}

	@GetMapping(
			value = {
				"/.well-known/oauth-authorization-server${ecx.mcp.user.path:/api/mcp-user}",
				"/.well-known/oauth-authorization-server/mcp-user",
				"${ecx.mcp.user.path:/api/mcp-user}/.well-known/oauth-authorization-server"
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> metadata() {
		String base = McpPublicUrls.publicBase(mcpProperties);
		String userPath = McpPublicUrls.userMcpPath(mcpProperties);
		String issuer = base + userPath;
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("issuer", issuer);
		body.put("authorization_endpoint", issuer + "/oauth/authorize");
		body.put("token_endpoint", issuer + "/oauth/token");
		body.put("registration_endpoint", issuer + "/oauth/register");
		body.put("code_challenge_methods_supported", List.of("S256"));
		body.put("response_types_supported", List.of("code"));
		return body;
	}
}