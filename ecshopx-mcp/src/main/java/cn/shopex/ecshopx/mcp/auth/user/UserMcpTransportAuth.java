package cn.shopex.ecshopx.mcp.auth.user;

import cn.shopex.ecshopx.mcp.tool.ToolAuthContext;
import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.server.McpSyncServerExchange;
import io.modelcontextprotocol.server.McpTransportContextExtractor;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.mcp.McpToolUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.function.ServerRequest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Bridges HTTP Authorization into MCP tool threads via {@link McpTransportContext}.
 * Streamable MCP runs tools off the servlet thread, so ThreadLocal alone is not enough.
 */
public final class UserMcpTransportAuth {

	public static final String AUTHORIZATION_KEY = "authorization";

	public static final String OAUTH_CHALLENGE_KEY = "oauthChallenge";

	public static final String SESSION_ID_KEY = "sessionId";

	public static final String COMPANY_ID_KEY = "companyId";

	private UserMcpTransportAuth() {
	}

	public static McpTransportContextExtractor<ServerRequest> contextExtractor() {
		return UserMcpTransportAuth::extract;
	}

	public static McpTransportContext extract(ServerRequest request) {
		Map<String, Object> metadata = new LinkedHashMap<>(4);
		String authorization = request.headers().firstHeader(HttpHeaders.AUTHORIZATION);
		if (StringUtils.hasText(authorization)) {
			metadata.put(AUTHORIZATION_KEY, authorization.trim());
		}
		String sessionId = request.headers().firstHeader("Mcp-Session-Id");
		AtomicBoolean challenge = new AtomicBoolean(false);
		metadata.put(OAUTH_CHALLENGE_KEY, challenge);
		if (StringUtils.hasText(sessionId)) {
			metadata.put(SESSION_ID_KEY, sessionId.trim());
			UserMcpOAuthChallenge.attach(sessionId.trim(), challenge);
		}
		String queryCompanyId = request.param("company_id").orElse(null);
		long companyId = UserMcpCompanyContext.resolve(queryCompanyId, sessionId);
		metadata.put(COMPANY_ID_KEY, companyId);
		return McpTransportContext.create(metadata);
	}

	/**
	 * Copy transport Authorization / company_id (+ challenge slot) onto ThreadLocal for the tool call.
	 */
	public static void bindFromToolContext(ToolContext toolContext) {
		Optional<McpSyncServerExchange> exchange = McpToolUtils.getMcpExchange(toolContext);
		if (exchange.isEmpty()) {
			return;
		}
		McpTransportContext transport = exchange.get().transportContext();
		if (transport == null || transport == McpTransportContext.EMPTY) {
			return;
		}
		Object authorization = transport.get(AUTHORIZATION_KEY);
		if (authorization instanceof String bearer && StringUtils.hasText(bearer)) {
			ToolAuthContext.setBearer(bearer);
		}
		Object challenge = transport.get(OAUTH_CHALLENGE_KEY);
		if (challenge instanceof AtomicBoolean slot) {
			UserMcpOAuthChallenge.bindSlot(slot);
		}
		Object sessionId = transport.get(SESSION_ID_KEY);
		if (sessionId instanceof String sid && StringUtils.hasText(sid)) {
			UserMcpOAuthChallenge.bindSession(sid);
		}
		Object companyId = transport.get(COMPANY_ID_KEY);
		if (companyId instanceof Number number) {
			ToolAuthContext.setCompanyId(number.longValue());
		}
		else {
			ToolAuthContext.setCompanyId(UserMcpCompanyContext.DEFAULT_COMPANY_ID);
		}
	}

	public static void unbindToolThread() {
		UserMcpOAuthChallenge.unbindSlot();
		ToolAuthContext.clearCompanyId();
	}
}
