package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.config.McpPublicUrls;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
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
				"/.well-known/oauth-authorization-server/api/mcp-user",
				"/.well-known/oauth-authorization-server/mcp-user",
				"/api/mcp-user/.well-known/oauth-authorization-server"
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> metadata() {
		String base = McpPublicUrls.publicBase(mcpProperties);
		String userPath = userMcpPath();
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("issuer", base);
		body.put("authorization_endpoint", base + userPath + "/oauth/authorize");
		body.put("token_endpoint", base + userPath + "/oauth/token");
		body.put("registration_endpoint", base + userPath + "/oauth/register");
		body.put("code_challenge_methods_supported", List.of("S256"));
		body.put("response_types_supported", List.of("code"));
		return body;
	}

	private String userMcpPath() {
		String path = mcpProperties.getUser().getPath();
		if (!StringUtils.hasText(path)) {
			path = "/api/mcp-user";
		}
		if (!path.startsWith("/")) {
			path = "/" + path;
		}
		return path;
	}
}