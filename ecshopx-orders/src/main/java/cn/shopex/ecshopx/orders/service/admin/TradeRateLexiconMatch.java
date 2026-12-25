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

package cn.shopex.ecshopx.orders.service.admin;

/** 评价词库匹配：去空白、英文小写、全角转半角后做子串包含。 */
public final class TradeRateLexiconMatch {

	private TradeRateLexiconMatch() {}

	public static String normalize(String raw) {
		if (raw == null || raw.isEmpty()) {
			return "";
		}
		StringBuilder sb = new StringBuilder(raw.length());
		for (int i = 0; i < raw.length(); i++) {
			char c = raw.charAt(i);
			if (Character.isWhitespace(c)) {
				continue;
			}
			if (c >= 0xFF01 && c <= 0xFF5E) {
				c = (char) (c - 0xFEE0);
			} else if (c == 0x3000) {
				continue;
			}
			sb.append(Character.toLowerCase(c));
		}
		return sb.toString();
	}

	public static boolean contains(String content, String keyword) {
		String needle = normalize(keyword);
		if (needle.isEmpty()) {
			return false;
		}
		return normalize(content).contains(needle);
	}
}
