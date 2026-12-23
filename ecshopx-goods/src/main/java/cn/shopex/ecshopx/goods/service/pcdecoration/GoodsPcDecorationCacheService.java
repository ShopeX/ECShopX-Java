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

package cn.shopex.ecshopx.goods.service.pcdecoration;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

/**
 * 商品 PC 端装修骨架 Redis 缓存访问层：
 * 支持空哨兵防缓存穿透、TTL 随机抖动防雪崩、Redis 故障静默降级查库，以及事务提交后精准失效。
 */
@Component
public class GoodsPcDecorationCacheService {

	private static final Logger log = LoggerFactory.getLogger(GoodsPcDecorationCacheService.class);

	private static final String KEY_PREFIX = "goods:pc_dec:v1:";
	private static final long BASE_TTL_SECONDS = 7200L;
	private static final long JITTER_SECONDS = 600L;
	private static final long EMPTY_SENTINEL_TTL_SECONDS = 300L;

	public record CachedSkeleton(
			boolean empty,
			boolean enabled,
			int version,
			List<Map<String, Object>> widgets) {

		public static CachedSkeleton emptySentinel() {
			return new CachedSkeleton(true, false, 0, List.of());
		}
	}

	private final StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper;

	@Autowired
	public GoodsPcDecorationCacheService(
			@Autowired(required = false) @Qualifier("sharedStringRedisTemplate") StringRedisTemplate redisTemplate,
			ObjectMapper objectMapper) {
		this.redisTemplate = redisTemplate;
		this.objectMapper = objectMapper;
	}

	public CachedSkeleton get(long companyId, long goodsId, long distributorId) {
		if (redisTemplate == null || companyId <= 0L || goodsId <= 0L) {
			return null;
		}
		String key = buildKey(companyId, goodsId, distributorId);
		try {
			String raw = redisTemplate.opsForValue().get(key);
			if (!StringUtils.hasText(raw)) {
				return null;
			}
			return objectMapper.readValue(raw, CachedSkeleton.class);
		} catch (Exception ex) {
			log.warn("PC decoration cache read degraded, fallback to DB: key={}", key, ex);
			return null;
		}
	}

	public void put(long companyId, long goodsId, long distributorId, CachedSkeleton skeleton) {
		if (redisTemplate == null || companyId <= 0L || goodsId <= 0L || skeleton == null) {
			return;
		}
		String key = buildKey(companyId, goodsId, distributorId);
		try {
			String raw = objectMapper.writeValueAsString(skeleton);
			long ttl =
					skeleton.empty()
							? EMPTY_SENTINEL_TTL_SECONDS
							: BASE_TTL_SECONDS + ThreadLocalRandom.current().nextLong(JITTER_SECONDS);
			redisTemplate.opsForValue().set(key, raw, Duration.ofSeconds(ttl));
		} catch (Exception ex) {
			log.warn("PC decoration cache write degraded: key={}", key, ex);
		}
	}

	public void evictAfterCommit(long companyId, long goodsId, long distributorId) {
		evictBatchAfterCommit(companyId, goodsId, List.of(distributorId));
	}

	public void evictBatchAfterCommit(
			long companyId, long goodsId, Collection<Long> distributorIds) {
		if (redisTemplate == null || companyId <= 0L || goodsId <= 0L || distributorIds == null || distributorIds.isEmpty()) {
			return;
		}
		List<String> keys =
				distributorIds.stream()
						.map(d -> buildKey(companyId, goodsId, d == null ? 0L : d))
						.distinct()
						.toList();
		Runnable action =
				() -> {
					try {
						redisTemplate.delete(keys);
					} catch (Exception ex) {
						log.warn("PC decoration cache evict failed: keys={}", keys, ex);
					}
				};
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(
					new TransactionSynchronization() {
						@Override
						public void afterCommit() {
							action.run();
						}
					});
		} else {
			action.run();
		}
	}

	public static String buildKey(long companyId, long goodsId, long distributorId) {
		return KEY_PREFIX + companyId + ":" + goodsId + ":" + Math.max(0L, distributorId);
	}
}
