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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SensitiveFieldEncryptorFailClosedTest {

	private static final String APP_KEY = "base64:MTIzNDU2Nzg5MDEyMzQ1Ng==";

	@Test
	void switchOff_returnsPlaintextWithoutRequiringKey() {
		SensitiveFieldEncryptor enc = new SensitiveFieldEncryptor(false, "", "AES-128-CBC");
		assertEquals("13800138000", enc.encrypt("13800138000"));
		assertEquals("13800138000", enc.decrypt("13800138000"));
	}

	@Test
	void switchOn_encryptWithoutKey_throwsInsteadOfPlaintext() {
		SensitiveFieldEncryptor enc = new SensitiveFieldEncryptor(true, "", "AES-128-CBC");
		assertThrows(IllegalStateException.class, () -> enc.encrypt("13800138000"));
	}

	@Test
	void switchOn_roundTrip_andDecryptLegacyPlaintext() {
		SensitiveFieldEncryptor enc = new SensitiveFieldEncryptor(true, APP_KEY, "AES-128-CBC");
		String cipher = enc.encrypt("13800138000");
		assertNotEquals("13800138000", cipher);
		assertEquals("13800138000", enc.decrypt(cipher));
		assertEquals("13900139000", enc.decrypt("13900139000"));
	}

	@Test
	void switchOn_ciphertextWithWrongKey_throws() {
		SensitiveFieldEncryptor writer = new SensitiveFieldEncryptor(true, APP_KEY, "AES-128-CBC");
		String cipher = writer.encrypt("13800138000");
		SensitiveFieldEncryptor wrongKey =
				new SensitiveFieldEncryptor(true, "base64:YWJjZGVmZ2hpamtsbW5vcA==", "AES-128-CBC");
		assertThrows(IllegalStateException.class, () -> wrongKey.decrypt(cipher));
	}

	@Test
	void switchOn_missingKey_legacyPlaintextStillReadable() {
		SensitiveFieldEncryptor enc = new SensitiveFieldEncryptor(true, "", "AES-128-CBC");
		assertEquals("13800138000", enc.decrypt("13800138000"));
	}
}
