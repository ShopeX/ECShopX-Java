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

package cn.shopex.ecshopx.pointsmall.service;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.pointsmall.domain.PointsmallItems;
import cn.shopex.ecshopx.pointsmall.mapper.PointsmallItemsMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PointsmallItemStoreRedisWriteService {

	private final StringRedisTemplate companysRedisTemplate;
	private final PointsmallItemsMapper pointsmallItemsMapper;

	public PointsmallItemStoreRedisWriteService(
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate,
			PointsmallItemsMapper pointsmallItemsMapper) {
		this.companysRedisTemplate = companysRedisTemplate;
		this.pointsmallItemsMapper = pointsmallItemsMapper;
	}

	public void save(long itemId, int store) {
		if (itemId <= 0) {
			return;
		}
		int frozen = 0;
		PointsmallItems row = pointsmallItemsMapper.selectById(itemId);
		if (row != null && row.getStoreFrozen() != null) {
			frozen = row.getStoreFrozen();
		}
		if (store < frozen) {
			throw new ResourceException("账面库存不能小于冻结数量");
		}
		int available = Math.max(0, store - frozen);
		String key = "pointsmall_item_store:" + itemId;
		companysRedisTemplate.opsForValue().set(key, String.valueOf(available));
	}

	public void deleteItemStore(long itemId) {
		if (itemId <= 0) {
			return;
		}
		String key = "pointsmall_item_store:" + itemId;
		companysRedisTemplate.delete(key);
	}
}
