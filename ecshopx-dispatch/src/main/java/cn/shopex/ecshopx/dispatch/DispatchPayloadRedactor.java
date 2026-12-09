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

package cn.shopex.ecshopx.dispatch;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Redacts known sensitive keys before persisting dispatch payloads. */
public final class DispatchPayloadRedactor {

	private static final Set<String> SENSITIVE_KEYS =
			Set.of("password", "plainpassword", "plain_password", "pwd");

	private static final String REDACTED = "***";

	private DispatchPayloadRedactor() {}

	public static Map<String, Object> redact(Map<String, Object> payload) {
		if (payload == null || payload.isEmpty()) {
			return Map.of();
		}
		Map<String, Object> out = new LinkedHashMap<>(payload.size());
		for (Map.Entry<String, Object> e : payload.entrySet()) {
			String key = e.getKey();
			if (key != null && SENSITIVE_KEYS.contains(key.toLowerCase(Locale.ROOT))) {
				out.put(key, REDACTED);
			} else {
				out.put(key, e.getValue());
			}
		}
		return out;
	}
}
