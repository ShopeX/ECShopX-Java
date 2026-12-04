package cn.shopex.ecshopx.mcp.auth.oauth;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Base64;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Short-lived same-origin captcha PNG store so authorize pages can use {@code <img src>}
 * without relying on {@code data:} URLs (blocked in some OAuth webviews).
 */
@Component
public class CaptchaImageCache {

	private static final long TTL_MS = 120_000L;

	private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<>();

	public String putDataUrl(String imageData) {
		DecodedImage decoded = decodeDataUrl(imageData);
		return put(decoded.bytes(), decoded.contentType());
	}

	public String put(byte[] bytes, String contentType) {
		purgeExpired();
		String key = UUID.randomUUID().toString().replace("-", "");
		entries.put(key, new Entry(bytes, contentType, System.currentTimeMillis() + TTL_MS));
		return key;
	}

	public Entry get(String key) {
		if (!StringUtils.hasText(key)) {
			return null;
		}
		Entry entry = entries.get(key.trim());
		if (entry == null) {
			return null;
		}
		if (entry.expiresAt() < System.currentTimeMillis()) {
			entries.remove(key.trim(), entry);
			return null;
		}
		return entry;
	}

	static DecodedImage decodeDataUrl(String imageData) {
		if (!StringUtils.hasText(imageData)) {
			throw new IllegalArgumentException("imageData is blank");
		}
		String raw = imageData.trim();
		String contentType = "image/png";
		String base64 = raw;
		if (raw.startsWith("data:")) {
			int comma = raw.indexOf(',');
			if (comma < 0) {
				throw new IllegalArgumentException("invalid data URL");
			}
			String header = raw.substring(5, comma);
			base64 = raw.substring(comma + 1);
			int semi = header.indexOf(';');
			String typePart = semi >= 0 ? header.substring(0, semi) : header;
			if (StringUtils.hasText(typePart)) {
				contentType = typePart;
			}
		}
		return new DecodedImage(Base64.getDecoder().decode(base64), contentType);
	}

	private void purgeExpired() {
		long now = System.currentTimeMillis();
		Iterator<Map.Entry<String, Entry>> it = entries.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, Entry> entry = it.next();
			if (entry.getValue().expiresAt() < now) {
				it.remove();
			}
		}
	}

	public record Entry(byte[] bytes, String contentType, long expiresAt) {
	}

	public record DecodedImage(byte[] bytes, String contentType) {
	}
}
