package cn.shopex.ecshopx.mcp.auth.user;

import org.springframework.util.StringUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Cross-thread OAuth challenge flag for User MCP B.
 * Streamable tool handlers run off the servlet thread, so a plain ThreadLocal is not enough
 * for {@link UserMcpBearerRequiredFilter} to observe a late challenge.
 */
public final class UserMcpOAuthChallenge {

	private static final ThreadLocal<Boolean> REQUESTED = new ThreadLocal<>();

	private static final ThreadLocal<AtomicBoolean> SLOT = new ThreadLocal<>();

	private static final ThreadLocal<String> SESSION = new ThreadLocal<>();

	private static final ConcurrentMap<String, AtomicBoolean> BY_SESSION = new ConcurrentHashMap<>();

	private UserMcpOAuthChallenge() {
	}

	public static void attach(String sessionId, AtomicBoolean challenge) {
		if (!StringUtils.hasText(sessionId) || challenge == null) {
			return;
		}
		BY_SESSION.put(sessionId, challenge);
	}

	public static void bindSlot(AtomicBoolean challenge) {
		if (challenge != null) {
			SLOT.set(challenge);
		}
	}

	public static void bindSession(String sessionId) {
		if (StringUtils.hasText(sessionId)) {
			SESSION.set(sessionId);
		}
	}

	public static void unbindSlot() {
		SLOT.remove();
		SESSION.remove();
	}

	public static void request() {
		REQUESTED.set(Boolean.TRUE);
		AtomicBoolean slot = SLOT.get();
		if (slot != null) {
			slot.set(true);
		}
		String sessionId = SESSION.get();
		if (StringUtils.hasText(sessionId)) {
			AtomicBoolean bySession = BY_SESSION.get(sessionId);
			if (bySession != null) {
				bySession.set(true);
			}
		}
	}

	public static boolean isRequested() {
		if (Boolean.TRUE.equals(REQUESTED.get())) {
			return true;
		}
		AtomicBoolean slot = SLOT.get();
		if (slot != null && slot.get()) {
			return true;
		}
		String sessionId = SESSION.get();
		return isRequested(sessionId);
	}

	public static boolean isRequested(String sessionId) {
		if (!StringUtils.hasText(sessionId)) {
			return false;
		}
		AtomicBoolean bySession = BY_SESSION.get(sessionId);
		return bySession != null && bySession.get();
	}

	public static void clear() {
		REQUESTED.remove();
		SLOT.remove();
		String sessionId = SESSION.get();
		SESSION.remove();
		if (StringUtils.hasText(sessionId)) {
			BY_SESSION.remove(sessionId);
		}
	}

	public static void clearSession(String sessionId) {
		if (StringUtils.hasText(sessionId)) {
			BY_SESSION.remove(sessionId);
		}
	}
}
