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
import cn.shopex.ecshopx.promotions.domain.SeckillRelGoods;
import cn.shopex.ecshopx.promotions.mapper.SeckillRelGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class SeckillActivityItemStoreWriteService {

	private static final Logger log = LoggerFactory.getLogger(SeckillActivityItemStoreWriteService.class);

	private final StringRedisTemplate stringRedisTemplate;
	private final SeckillRelGoodsMapper seckillRelGoodsMapper;

	public SeckillActivityItemStoreWriteService(
			StringRedisTemplate stringRedisTemplate, SeckillRelGoodsMapper seckillRelGoodsMapper) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.seckillRelGoodsMapper = seckillRelGoodsMapper;
	}

	public void hsetStore(long companyId, long seckillId, long itemId, int store) {
		int frozen = 0;
		SeckillRelGoods rel =
				seckillRelGoodsMapper.selectOne(
						new LambdaQueryWrapper<SeckillRelGoods>()
								.eq(SeckillRelGoods::getCompanyId, companyId)
								.eq(SeckillRelGoods::getSeckillId, seckillId)
								.eq(SeckillRelGoods::getItemId, itemId)
								.last("LIMIT 1"));
		if (rel != null && rel.getActivityStoreFrozen() != null) {
			frozen = rel.getActivityStoreFrozen();
		}
		if (store < frozen) {
			throw new ResourceException("账面库存不能小于冻结数量");
		}
		int available = Math.max(0, store - frozen);
		String key = "seckillActivityItemStore:" + companyId + ":" + seckillId;
		String field = "store_" + itemId;
		log.debug(
				"[DEBUG] SeckillActivityItemStoreWriteService hset companyId={} seckillId={} itemId={} store={}",
				companyId,
				seckillId,
				itemId,
				available);
		stringRedisTemplate.opsForHash().put(key, field, String.valueOf(available));
	}

	public void expireAtEndPlusOneDay(long companyId, long seckillId, int activityEndTimeEpochSeconds) {
		String key = "seckillActivityItemStore:" + companyId + ":" + seckillId;
		long expireAt = activityEndTimeEpochSeconds + 86400L;
		stringRedisTemplate.expireAt(key, Instant.ofEpochSecond(expireAt));
	}
}
