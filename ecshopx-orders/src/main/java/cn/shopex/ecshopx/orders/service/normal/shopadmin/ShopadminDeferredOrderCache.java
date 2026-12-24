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

package cn.shopex.ecshopx.orders.service.normal.shopadmin;

import cn.shopex.ecshopx.common.exception.ResourceException;
import java.time.Duration;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class ShopadminDeferredOrderCache {

	private static final String LOCK_PREFIX = "shopadmin:deferred:lock:";
	private static final Duration LOCK_TTL = Duration.ofSeconds(120);

	private final StringRedisTemplate sharedStringRedisTemplate;

	public ShopadminDeferredOrderCache(
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate sharedStringRedisTemplate) {
		this.sharedStringRedisTemplate = sharedStringRedisTemplate;
	}

	/** Serializes occupy/pay/materialize for one shopadmin reserved order id. */
	public <T> T withCollectLock(long companyId, long reservedOrderId, java.util.function.Supplier<T> action) {
		return runWithLock(LOCK_PREFIX + "collect:" + companyId + ":" + reservedOrderId, action);
	}

	private <T> T runWithLock(String lockKey, java.util.function.Supplier<T> action) {
		String token = UUID.randomUUID().toString();
		Boolean locked;
		try {
			locked = sharedStringRedisTemplate.opsForValue().setIfAbsent(lockKey, token, LOCK_TTL);
		} catch (DataAccessException e) {
			throw new ResourceException("订单处理繁忙，请稍后查询");
		}
		if (!Boolean.TRUE.equals(locked)) {
			throw new ResourceException("订单处理中，请稍后查询");
		}
		try {
			return action.get();
		} finally {
			try {
				String current = sharedStringRedisTemplate.opsForValue().get(lockKey);
				if (token.equals(current)) {
					sharedStringRedisTemplate.delete(lockKey);
				}
			} catch (RuntimeException ignored) {
				// best-effort unlock
			}
		}
	}
}
