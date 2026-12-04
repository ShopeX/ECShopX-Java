package cn.shopex.ecshopx.mcp.auth.user;

import org.springframework.util.StringUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Resolves tenant {@code company_id} from the MCP connection URL query
 * ({@code /api/mcp-user?company_id=38}), sticky per MCP session. Default {@code 1}.
 */
public final class UserMcpCompanyContext {

	public static final long DEFAULT_COMPANY_ID = 1L;

	private static final ConcurrentMap<String, Long> BY_SESSION = new ConcurrentHashMap<>();

	private UserMcpCompanyContext() {
	}

	/**
	 * Prefer query value when present (and remember it for the session); else session cache; else default.
	 */
	public static long resolve(String queryCompanyId, String sessionId) {
		Long fromQuery = parse(queryCompanyId);
		if (fromQuery != null) {
			if (StringUtils.hasText(sessionId)) {
				BY_SESSION.put(sessionId.trim(), fromQuery);
			}
			return fromQuery;
		}
		if (StringUtils.hasText(sessionId)) {
			Long cached = BY_SESSION.get(sessionId.trim());
			if (cached != null) {
				return cached;
			}
		}
		return DEFAULT_COMPANY_ID;
	}

	public static void clearSession(String sessionId) {
		if (StringUtils.hasText(sessionId)) {
			BY_SESSION.remove(sessionId.trim());
		}
	}

	public static void clear() {
		BY_SESSION.clear();
	}

	public static Long parse(String raw) {
		if (!StringUtils.hasText(raw)) {
			return null;
		}
		try {
			long value = Long.parseLong(raw.trim());
			return value > 0L ? value : null;
		}
		catch (NumberFormatException ex) {
			return null;
		}
	}

	public static long normalize(Long companyId) {
		return companyId != null && companyId > 0L ? companyId : DEFAULT_COMPANY_ID;
	}
}
