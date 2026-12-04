package cn.shopex.ecshopx.mcp.tool;

import org.springframework.util.StringUtils;

/**
 * Optional request-scoped bearer; {@link LoopbackToolExecutor} prefers an explicit bearer argument.
 */
public final class ToolAuthContext {

	private static final ThreadLocal<String> BEARER = new ThreadLocal<>();

	private static final ThreadLocal<Long> COMPANY_ID = new ThreadLocal<>();

	private ToolAuthContext() {
	}

	public static void setBearer(String bearerToken) {
		if (StringUtils.hasText(bearerToken)) {
			BEARER.set(bearerToken);
		}
	}

	public static String getBearer() {
		return BEARER.get();
	}

	public static void setCompanyId(long companyId) {
		COMPANY_ID.set(companyId > 0L ? companyId : 1L);
	}

	/**
	 * Tenant id from MCP connection {@code ?company_id=}; defaults to {@code 1}.
	 */
	public static long getCompanyId() {
		Long value = COMPANY_ID.get();
		return value != null && value > 0L ? value : 1L;
	}

	public static void clearCompanyId() {
		COMPANY_ID.remove();
	}

	public static void clear() {
		BEARER.remove();
		COMPANY_ID.remove();
	}
}