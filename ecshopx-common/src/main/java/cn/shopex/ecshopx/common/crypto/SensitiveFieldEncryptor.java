/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.common.crypto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Encrypts and decrypts string values when {@code common.encrypt-sensitive-data} is true, using the
 * configured application key and AES-CBC with a fixed IV (deterministic ciphertext for equality
 * lookups), HMAC-SHA256 over IV and ciphertext, and a length-prefixed quoted-string encoding for
 * plaintext payloads.
 *
 * <p>ECX-11668: when the switch is on, encryption failures no longer fall back to plaintext.
 * Decrypt accepts legacy plaintext rows; recognizable ciphertext that fails integrity/key checks
 * throws. Key rotation is out of scope here — replace {@code ecshopx.compat-crypto.app-key} and
 * re-encrypt offline if the key must change.
 */
@Component
public class SensitiveFieldEncryptor {

	private static final byte[] FIXED_IV_RAW = "X3xMx3dnoCtSprda".getBytes(StandardCharsets.UTF_8);

	private static final ObjectMapper JSON = new ObjectMapper();

	private final boolean encryptSensitive;

	private final byte[] cipherKey;

	public SensitiveFieldEncryptor(
			@Value("${common.encrypt-sensitive-data:false}") boolean encryptSensitive,
			@Value("${ecshopx.compat-crypto.app-key:}") String appKeyConfig,
			@Value("${ecshopx.compat-crypto.cipher:AES-128-CBC}") String cipherName) {
		this.encryptSensitive = encryptSensitive;
		this.cipherKey = resolveKey(appKeyConfig, cipherName);
	}

	private static byte[] resolveKey(String appKeyConfig, String cipherName) {
		if (appKeyConfig == null || appKeyConfig.isEmpty()) {
			return null;
		}
		String k = appKeyConfig.trim();
		if (k.startsWith("base64:")) {
			k = k.substring(7);
		}
		byte[] raw = Base64.getDecoder().decode(k);
		int need = cipherName.contains("256") ? 32 : 16;
		if (raw.length != need) {
			return null;
		}
		return raw;
	}

	public String encrypt(String value) {
		if (!encryptSensitive || value == null || value.isEmpty()) {
			return value;
		}
		if (cipherKey == null) {
			throw new IllegalStateException("compat-crypto.app-key missing");
		}
		try {
			doDecrypt(value);
			return value;
		} catch (Exception ignored) {
			try {
				return doEncrypt(value);
			} catch (Exception e) {
				throw new IllegalStateException("encrypt failed", e);
			}
		}
	}

	public String decrypt(String stored) {
		if (!encryptSensitive || stored == null || stored.isEmpty()) {
			return stored;
		}
		if (cipherKey == null) {
			if (looksLikeEncryptedPayload(stored)) {
				throw new IllegalStateException("compat-crypto.app-key missing");
			}
			return stored;
		}
		try {
			return doDecrypt(stored);
		} catch (Exception e) {
			if (looksLikeEncryptedPayload(stored)) {
				throw new IllegalStateException("decrypt failed", e);
			}
			return stored;
		}
	}

	public String encryptAlways(String value) {
		if (value == null || value.isEmpty()) {
			throw new IllegalArgumentException("password required");
		}
		if (cipherKey == null) {
			throw new IllegalStateException("compat-crypto.app-key missing");
		}
		try {
			return doEncrypt(value);
		} catch (Exception e) {
			throw new IllegalStateException("encrypt failed", e);
		}
	}

	public String decryptAlways(String stored) {
		if (stored == null || stored.isEmpty()) {
			throw new IllegalArgumentException("cipher required");
		}
		if (cipherKey == null) {
			throw new IllegalStateException("compat-crypto.app-key missing");
		}
		try {
			return doDecrypt(stored);
		} catch (Exception e) {
			throw new IllegalStateException("decrypt failed", e);
		}
	}

	private String doEncrypt(String plain) throws Exception {
		byte[] serialized = serializeString(plain).getBytes(StandardCharsets.UTF_8);
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(cipherKey, "AES"), new IvParameterSpec(FIXED_IV_RAW));
		byte[] enc = cipher.doFinal(serialized);
		String valueB64 = Base64.getEncoder().encodeToString(enc);
		String ivB64 = Base64.getEncoder().encodeToString(FIXED_IV_RAW);
		String mac = hmacSha256(ivB64 + valueB64, cipherKey);
		String json = JSON.createObjectNode().put("iv", ivB64).put("value", valueB64).put("mac", mac).toString();
		return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
	}

	private String doDecrypt(String payloadB64) throws Exception {
		byte[] jsonBytes = Base64.getDecoder().decode(payloadB64);
		JsonNode root = JSON.readTree(jsonBytes);
		String ivB64 = root.get("iv").asText();
		String valueB64 = root.get("value").asText();
		String mac = root.get("mac").asText();
		String expectMac = hmacSha256(ivB64 + valueB64, cipherKey);
		if (!constantTimeEquals(mac, expectMac)) {
			throw new IllegalArgumentException("mac");
		}
		byte[] iv = Base64.getDecoder().decode(ivB64);
		byte[] enc = Base64.getDecoder().decode(valueB64);
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(cipherKey, "AES"), new IvParameterSpec(iv));
		byte[] decrypted = cipher.doFinal(enc);
		String s = new String(decrypted, StandardCharsets.UTF_8);
		return unserializeString(s);
	}

	/**
	 * True when {@code stored} matches the Laravel-compat ciphertext envelope (Base64 JSON with iv/value/mac).
	 */
	static boolean looksLikeEncryptedPayload(String stored) {
		try {
			byte[] jsonBytes = Base64.getDecoder().decode(stored);
			JsonNode root = JSON.readTree(jsonBytes);
			return root != null
					&& root.hasNonNull("iv")
					&& root.hasNonNull("value")
					&& root.hasNonNull("mac");
		} catch (Exception e) {
			return false;
		}
	}

	private static boolean constantTimeEquals(String a, String b) {
		if (a == null || b == null || a.length() != b.length()) {
			return false;
		}
		int r = 0;
		for (int i = 0; i < a.length(); i++) {
			r |= a.charAt(i) ^ b.charAt(i);
		}
		return r == 0;
	}

	private static String hmacSha256(String data, byte[] key) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(key, "HmacSHA256"));
		byte[] out = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
		return bytesToHex(out);
	}

	private static String bytesToHex(byte[] raw) {
		StringBuilder sb = new StringBuilder(raw.length * 2);
		for (byte b : raw) {
			sb.append(String.format("%02x", b));
		}
		return sb.toString();
	}

	static String serializeString(String s) {
		byte[] utf8 = s.getBytes(StandardCharsets.UTF_8);
		String escaped = s.replace("\\", "\\\\").replace("\"", "\\\"");
		return "s:" + utf8.length + ":\"" + escaped + "\";";
	}

	static String unserializeString(String raw) {
		if (!raw.startsWith("s:")) {
			throw new IllegalArgumentException("expected string");
		}
		int colon1 = raw.indexOf(':', 2);
		int len = Integer.parseInt(raw.substring(2, colon1));
		int q = raw.indexOf('"', colon1);
		if (q < 0) {
			throw new IllegalArgumentException("quote");
		}
		int start = q + 1;
		String inner = raw.substring(start, start + len);
		return inner.replace("\\\\", "\\").replace("\\\"", "\"");
	}
}
