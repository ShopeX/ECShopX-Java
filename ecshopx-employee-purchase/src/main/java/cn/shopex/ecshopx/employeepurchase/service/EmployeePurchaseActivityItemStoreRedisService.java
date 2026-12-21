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

package cn.shopex.ecshopx.employeepurchase.service;

import cn.shopex.ecshopx.common.exception.ResourceException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/** 内购独立活动库存 Redis 可售缓存：可用 = 账面 − 冻结。 */
@Service
public class EmployeePurchaseActivityItemStoreRedisService {

	private final StringRedisTemplate companysRedisTemplate;

	public EmployeePurchaseActivityItemStoreRedisService(
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate) {
		this.companysRedisTemplate = companysRedisTemplate;
	}

	public void syncAvailable(long companyId, long activityId, long itemId, int book, int frozen) {
		if (companyId <= 0L || activityId <= 0L || itemId <= 0L) {
			return;
		}
		if (book < frozen) {
			throw new ResourceException("账面库存不能小于冻结数量");
		}
		int available = Math.max(0, book - frozen);
		companysRedisTemplate
				.opsForHash()
				.put(redisKey(companyId, activityId), redisField(itemId), String.valueOf(available));
	}

	static String redisKey(long companyId, long activityId) {
		return "employeePurchaseActivityItemStore:" + companyId + ":" + activityId;
	}

	static String redisField(long itemId) {
		return "store_" + itemId;
	}
}
