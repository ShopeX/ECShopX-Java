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

package cn.shopex.ecshopx.promotions.service;

import cn.shopex.ecshopx.common.exception.ResourceException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

/**
 * 限时特惠/秒杀用户已购件数与金额（Redis seckill_buy_data:{companyId}）。
 */
@Service
public class SeckillUserBuysStoreService {

	private static final DefaultRedisScript<Long> RELEASE_ORDER_QUOTA_SCRIPT = new DefaultRedisScript<>();

	static {
		RELEASE_ORDER_QUOTA_SCRIPT.setResultType(Long.class);
		RELEASE_ORDER_QUOTA_SCRIPT.setScriptText(
				"local already = tonumber(redis.call('HGET', KEYS[1], ARGV[1]) or '0') or 0 "
						+ "local cancelStore = tonumber(ARGV[2]) or 0 "
						+ "local cancelPrice = tonumber(ARGV[3]) or 0 "
						+ "local remainQty = cancelStore - already "
						+ "if remainQty <= 0 then return 0 end "
						+ "local remainPrice = 0 "
						+ "if cancelStore > 0 then remainPrice = math.floor(cancelPrice * remainQty / cancelStore) end "
						+ "redis.call('HINCRBY', KEYS[1], ARGV[4], -remainQty) "
						+ "redis.call('HINCRBY', KEYS[1], ARGV[5], -remainPrice) "
						+ "redis.call('HINCRBY', KEYS[1], ARGV[6], -remainQty) "
						+ "redis.call('HINCRBY', KEYS[1], ARGV[7], -remainPrice) "
						+ "redis.call('HSET', KEYS[1], ARGV[1], tostring(already + remainQty)) "
						+ "return 1");
	}

	private final StringRedisTemplate companysRedisTemplate;

	public SeckillUserBuysStoreService(
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate) {
		this.companysRedisTemplate = companysRedisTemplate;
	}

	/** 下单占坑：累加用户已购件数与金额。 */
	public void reserveUserBuys(long seckillId, long companyId, long userId, long itemId, int store, long priceFen) {
		validateSeckillIds(seckillId, companyId, userId, itemId);
		if (store <= 0) {
			throw new ResourceException("限时特惠参数无效");
		}
		applyUserBuysDelta(seckillId, companyId, userId, itemId, store, priceFen);
	}

	/** 支付确认：限时特惠 Redis 占坑无需额外动作。 */
	public void confirmUserBuys(long companyId, long orderId) {
		if (companyId <= 0L || orderId <= 0L) {
			return;
		}
	}

	/** 取消释放：按数量与金额回退（传正数，内部取负增量）。 */
		public void releaseUserBuys(
				long seckillId, long companyId, long userId, long itemId, int cancelStore, long cancelPriceFen) {
			releaseUserBuys(seckillId, companyId, userId, 0L, itemId, cancelStore, cancelPriceFen);
		}

		/** 按订单幂等释放：同一订单同一行已释放数量不再扣减用户活动汇总。 */
		public void releaseUserBuys(
				long seckillId,
				long companyId,
				long userId,
				long orderId,
				long itemId,
				int cancelStore,
				long cancelPriceFen) {
			validateSeckillIds(seckillId, companyId, userId, itemId);
			if (cancelStore == 0 && cancelPriceFen == 0L) {
				return;
			}
			if (orderId > 0L && companysRedisTemplate != null) {
				String hashKey = "seckill_buy_data:" + companyId;
				String releasedKey = "order_quota_released:" + orderId + ":" + seckillId + ":" + itemId;
				String buyStoreKey = "user_buy_store:" + seckillId + ":" + userId + ":" + itemId;
				String buyPriceKey = "user_buy_price:" + seckillId + ":" + userId + ":" + itemId;
				String buyTotalStore = "user_buy_total_store:" + seckillId + ":" + userId;
				String buyTotalPrice = "user_buy_total_price:" + seckillId + ":" + userId;
				Long applied =
						companysRedisTemplate.execute(
								RELEASE_ORDER_QUOTA_SCRIPT,
								List.of(hashKey),
								releasedKey,
								String.valueOf(cancelStore),
								String.valueOf(cancelPriceFen),
								buyStoreKey,
								buyPriceKey,
								buyTotalStore,
								buyTotalPrice);
				if (applied == null) {
					throw new ResourceException("限时特惠占坑失败");
				}
				return;
			}
			applyUserBuysDelta(seckillId, companyId, userId, itemId, -cancelStore, -cancelPriceFen);
		}

	/** 该订单该秒杀行已释放的数量。 */
	public int releasedOrderQty(long companyId, long orderId, long seckillId, long itemId) {
		if (companysRedisTemplate == null
				|| companyId <= 0L
				|| orderId <= 0L
				|| seckillId <= 0L
				|| itemId <= 0L) {
			return 0;
		}
		Object raw =
				companysRedisTemplate
						.opsForHash()
						.get(
								"seckill_buy_data:" + companyId,
								"order_quota_released:" + orderId + ":" + seckillId + ":" + itemId);
		return (int) Math.max(0L, Math.min(redisLongValue(raw), Integer.MAX_VALUE));
	}

	public void setUserBuysStore(long seckillId, long companyId, long userId, long itemId, int store, long price) {
		if (store == 0 && price == 0L) {
			return;
		}
		applyUserBuysDelta(seckillId, companyId, userId, itemId, store, price);
	}

	private void applyUserBuysDelta(
			long seckillId, long companyId, long userId, long itemId, int storeDelta, long priceDelta) {
		if (companysRedisTemplate == null) {
			throw new ResourceException("限时特惠占坑失败");
		}
		String hashKey = "seckill_buy_data:" + companyId;
		String buyStoreKey = "user_buy_store:" + seckillId + ":" + userId + ":" + itemId;
		String buyPriceKey = "user_buy_price:" + seckillId + ":" + userId + ":" + itemId;
		String buyTotalStore = "user_buy_total_store:" + seckillId + ":" + userId;
		String buyTotalPrice = "user_buy_total_price:" + seckillId + ":" + userId;
		var hash = companysRedisTemplate.opsForHash();
		if (hash == null) {
			throw new ResourceException("限时特惠占坑失败");
		}
		hash.increment(hashKey, buyStoreKey, storeDelta);
		hash.increment(hashKey, buyPriceKey, priceDelta);
		hash.increment(hashKey, buyTotalStore, storeDelta);
		hash.increment(hashKey, buyTotalPrice, priceDelta);
	}

	private static void validateSeckillIds(long seckillId, long companyId, long userId, long itemId) {
		if (seckillId <= 0L || companyId <= 0L || userId <= 0L || itemId <= 0L) {
			throw new ResourceException("限时特惠参数无效");
		}
	}

	public Map<String, Object> getUserBuysData(long seckillId, long companyId, long userId, long itemId) {
		String buyStoreKey = "user_buy_store:" + seckillId + ":" + userId + ":" + itemId;
		String buyPriceKey = "user_buy_price:" + seckillId + ":" + userId + ":" + itemId;
		String buyTotalStore = "user_buy_total_store:" + seckillId + ":" + userId;
		String buyTotalPrice = "user_buy_total_price:" + seckillId + ":" + userId;
		String hashKey = "seckill_buy_data:" + companyId;
		List<Object> result =
				companysRedisTemplate
						.opsForHash()
						.multiGet(hashKey, List.of(buyStoreKey, buyPriceKey, buyTotalStore, buyTotalPrice));
		long userBuyStore = redisLong(result, 0);
		long userBuyPrice = redisLong(result, 1);
		long userBuyTotalStore = redisLong(result, 2);
		long userBuyTotalPrice = redisLong(result, 3);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("userBuyStore", userBuyStore);
		data.put("userBuyPrice", userBuyPrice);
		data.put("userBuyTotalStore", userBuyTotalStore);
		data.put("userBuyTotalPrcie", userBuyTotalPrice);
		return data;
	}

	private static long redisLongValue(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long redisLong(List<Object> result, int index) {
		if (result == null || index >= result.size()) {
			return 0L;
		}
		Object v = result.get(index);
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
