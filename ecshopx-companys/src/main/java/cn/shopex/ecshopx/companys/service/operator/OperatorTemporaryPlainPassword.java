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

package cn.shopex.ecshopx.companys.service.operator;

import java.security.SecureRandom;

/** Temporary operator login passwords aligned with dealer reset strength. */
public final class OperatorTemporaryPlainPassword {

	static final String PASSWORD_ALPHABET =
			"ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#";

	static final int DEFAULT_LENGTH = 12;

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private OperatorTemporaryPlainPassword() {}

	public static String generate() {
		return generate(DEFAULT_LENGTH);
	}

	public static String generate(int length) {
		if (length < 1) {
			throw new IllegalArgumentException("length must be positive");
		}
		StringBuilder sb = new StringBuilder(length);
		int bound = PASSWORD_ALPHABET.length();
		for (int i = 0; i < length; i++) {
			sb.append(PASSWORD_ALPHABET.charAt(SECURE_RANDOM.nextInt(bound)));
		}
		return sb.toString();
	}

	public static boolean usesDealerCharset(String plain) {
		if (plain == null || plain.length() != DEFAULT_LENGTH) {
			return false;
		}
		for (int i = 0; i < plain.length(); i++) {
			if (PASSWORD_ALPHABET.indexOf(plain.charAt(i)) < 0) {
				return false;
			}
		}
		return true;
	}
}
