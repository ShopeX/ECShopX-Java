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

package cn.shopex.ecshopx.config;

import cn.shopex.ecshopx.common.dispatch.MerchantPasswordNoticeCredentialStore;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

final class RedisMerchantPasswordNoticeCredentialStore implements MerchantPasswordNoticeCredentialStore {

	static final String KEY_PREFIX = "merchant:pwd-notice:";
	static final Duration DEFAULT_TTL = Duration.ofMinutes(10);

	private final StringRedisTemplate redis;
	private final Duration ttl;

	RedisMerchantPasswordNoticeCredentialStore(StringRedisTemplate redis) {
		this(redis, DEFAULT_TTL);
	}

	RedisMerchantPasswordNoticeCredentialStore(StringRedisTemplate redis, Duration ttl) {
		this.redis = redis;
		this.ttl = ttl == null ? DEFAULT_TTL : ttl;
	}

	@Override
	public String store(String plainPassword) {
		if (!StringUtils.hasText(plainPassword)) {
			throw new IllegalArgumentException("plainPassword required");
		}
		String token = UUID.randomUUID().toString().replace("-", "");
		redis.opsForValue().set(KEY_PREFIX + token, plainPassword, ttl);
		return token;
	}

	@Override
	public Optional<String> consume(String token) {
		if (!StringUtils.hasText(token)) {
			return Optional.empty();
		}
		String value = redis.opsForValue().getAndDelete(KEY_PREFIX + token.trim());
		if (!StringUtils.hasText(value)) {
			return Optional.empty();
		}
		return Optional.of(value);
	}
}
