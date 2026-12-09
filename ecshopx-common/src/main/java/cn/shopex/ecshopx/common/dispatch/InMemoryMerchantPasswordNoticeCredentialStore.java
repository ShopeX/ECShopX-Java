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

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

/** In-memory credential store for tests and local wiring. */
public final class InMemoryMerchantPasswordNoticeCredentialStore
		implements MerchantPasswordNoticeCredentialStore {

	private final Duration ttl;
	private final Supplier<Instant> clock;
	private final ConcurrentMap<String, Entry> entries = new ConcurrentHashMap<>();

	public InMemoryMerchantPasswordNoticeCredentialStore(Duration ttl) {
		this(ttl, Instant::now);
	}

	public InMemoryMerchantPasswordNoticeCredentialStore(Duration ttl, Supplier<Instant> clock) {
		if (ttl == null || ttl.isNegative() || ttl.isZero()) {
			throw new IllegalArgumentException("ttl must be positive");
		}
		this.ttl = ttl;
		this.clock = clock == null ? Instant::now : clock;
	}

	@Override
	public String store(String plainPassword) {
		if (plainPassword == null || plainPassword.isBlank()) {
			throw new IllegalArgumentException("plainPassword required");
		}
		String token = UUID.randomUUID().toString().replace("-", "");
		entries.put(token, new Entry(plainPassword, clock.get().plus(ttl)));
		return token;
	}

	@Override
	public Optional<String> consume(String token) {
		if (token == null || token.isBlank()) {
			return Optional.empty();
		}
		Entry entry = entries.remove(token);
		if (entry == null) {
			return Optional.empty();
		}
		if (entry.expiresAt().isBefore(clock.get())) {
			return Optional.empty();
		}
		return Optional.of(entry.plainPassword());
	}

	private record Entry(String plainPassword, Instant expiresAt) {}
}
