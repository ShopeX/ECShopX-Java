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

package cn.shopex.ecshopx.common.dispatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class InMemoryMerchantPasswordNoticeCredentialStoreTest {

	@Test
	void storeThenConsume_returnsPasswordOnce() {
		MerchantPasswordNoticeCredentialStore store =
				new InMemoryMerchantPasswordNoticeCredentialStore(Duration.ofMinutes(10));
		String token = store.store("SecretPass1!");
		assertEquals("SecretPass1!", store.consume(token).orElseThrow());
		assertTrue(store.consume(token).isEmpty());
	}

	@Test
	void consume_afterTtl_returnsEmpty() {
		AtomicReference<Instant> now = new AtomicReference<>(Instant.parse("2026-12-09T00:00:00Z"));
		MerchantPasswordNoticeCredentialStore store =
				new InMemoryMerchantPasswordNoticeCredentialStore(Duration.ofMinutes(10), now::get);
		String token = store.store("SecretPass1!");
		now.set(Instant.parse("2026-12-09T00:11:00Z"));
		assertTrue(store.consume(token).isEmpty());
	}
}
