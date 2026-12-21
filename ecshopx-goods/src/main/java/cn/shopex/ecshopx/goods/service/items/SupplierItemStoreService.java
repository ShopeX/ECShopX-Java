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

package cn.shopex.ecshopx.goods.service.items;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.mapper.SupplierItemsMapper;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierItemStoreService {

	private final StringRedisTemplate redisTemplate;
	private final SupplierItemsRepository supplierItemsRepository;
	private final SupplierItemsMapper supplierItemsMapper;
	private final SupplierStoreSearchIndexFanout supplierStoreSearchIndexFanout;

	public SupplierItemStoreService(
			@Qualifier("companysRedisTemplate") StringRedisTemplate redisTemplate,
			SupplierItemsRepository supplierItemsRepository,
			SupplierItemsMapper supplierItemsMapper,
			SupplierStoreSearchIndexFanout supplierStoreSearchIndexFanout) {
		this.redisTemplate = redisTemplate;
		this.supplierItemsRepository = supplierItemsRepository;
		this.supplierItemsMapper = supplierItemsMapper;
		this.supplierStoreSearchIndexFanout = supplierStoreSearchIndexFanout;
	}

	public void saveSupplierItemStore(long supplierItemId, int store) {
		if (supplierItemId <= 0L) {
			return;
		}
		redisTemplate.opsForValue().set(redisKey(supplierItemId), String.valueOf(store));
	}

	public void deleteSupplierItemStore(long supplierItemId) {
		if (supplierItemId <= 0L) {
			return;
		}
		redisTemplate.delete(redisKey(supplierItemId));
	}

	/**
	 * Decrements (or increments when {@code num} is negative) Redis {@code supplier_item_store:*}
	 * and writes the resulting store to {@code supplier_items}.
	 * Does not mirror platform {@code items.store}; ES {@code has_stock} is recomputed on index upsert.
	 */
	@Transactional
	public boolean minusSupplierItemStore(long supplierItemId, int num, long companyId) {
		if (supplierItemId <= 0L || companyId <= 0L) {
			return false;
		}
		String redisKey = redisKey(supplierItemId);
		Long newVal = redisTemplate.opsForValue().increment(redisKey, -num);
		if (newVal != null && newVal < 0L) {
			redisTemplate.opsForValue().increment(redisKey, num);
			return false;
		}
		long store = newVal != null ? newVal : 0L;
		int storeInt = (int) Math.min(store, Integer.MAX_VALUE);
		try {
			writeStoreToDb(companyId, supplierItemId, storeInt);
		} catch (RuntimeException ex) {
			redisTemplate.opsForValue().increment(redisKey, num);
			throw ex;
		}
		return true;
	}

	public void writeStoreToDb(long companyId, long supplierItemId, int storeInt) {
		int rows = supplierItemsMapper.update(
				null,
				new LambdaUpdateWrapper<SupplierItems>()
						.eq(SupplierItems::getCompanyId, companyId)
						.eq(SupplierItems::getItemId, supplierItemId)
						.set(SupplierItems::getStore, storeInt));
		if (rows < 1) {
			throw new ResourceException("供应商商品库存记录不存在");
		}
		supplierStoreSearchIndexFanout.scheduleForSupplierItemIds(companyId, List.of(supplierItemId));
	}

	public int getStoreFromDb(long companyId, long supplierItemId) {
		if (companyId <= 0L || supplierItemId <= 0L) {
			return 0;
		}
		SupplierItems row = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
		if (row == null || row.getStore() == null) {
			return 0;
		}
		return row.getStore();
	}

	/**
	 * 读供应商共享库存（Redis 优先，忽略 {@code is_market}）。停售由上架态控制，不把市场开关叠进库存数字。
	 */
	public int resolveSupplierItemStore(long companyId, long supplierItemId) {
		if (supplierItemId <= 0L) {
			return 0;
		}
		String redisKey = redisKey(supplierItemId);
		String cached = redisTemplate.opsForValue().get(redisKey);
		if (cached != null && !cached.isBlank()) {
			try {
				return Integer.parseInt(cached.trim());
			} catch (NumberFormatException ignored) {
				// fall through to DB
			}
		}
		return getAvailableFromDb(companyId, supplierItemId);
	}

	public int getFrozenFromDb(long companyId, long supplierItemId) {
		if (companyId <= 0L || supplierItemId <= 0L) {
			return 0;
		}
		SupplierItems row = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
		if (row == null || row.getStoreFrozen() == null) {
			return 0;
		}
		return row.getStoreFrozen();
	}

	public int getAvailableFromDb(long companyId, long supplierItemId) {
		return Math.max(0, getStoreFromDb(companyId, supplierItemId) - getFrozenFromDb(companyId, supplierItemId));
	}

	private static String redisKey(long supplierItemId) {
		return "supplier_item_store:" + supplierItemId;
	}

	/** 调整 Redis 可售缓存；{@code delta} 为负表示可售减少。 */
	public void adjustAvailableCache(long supplierItemId, int delta) {
		if (supplierItemId <= 0L || delta == 0) {
			return;
		}
		String key = redisKey(supplierItemId);
		Long newVal = redisTemplate.opsForValue().increment(key, delta);
		if (newVal != null && newVal < 0L) {
			redisTemplate.opsForValue().increment(key, -delta);
			throw new ResourceException("供应商商品库存不足");
		}
	}

	public void syncAvailableCache(long supplierItemId, int book, int frozen) {
		if (supplierItemId <= 0L) {
			return;
		}
		int available = Math.max(0, book - frozen);
		redisTemplate.opsForValue().set(redisKey(supplierItemId), String.valueOf(available));
	}

	/** 商家改供应商仓账面，Redis 写成可用库存。 */
	public void adjustBookStock(long companyId, long supplierItemId, int bookStore) {
		if (companyId <= 0L || supplierItemId <= 0L) {
			return;
		}
		SupplierItems row = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
		if (row == null) {
			throw new ResourceException("供应商商品库存记录不存在");
		}
		int frozen = row.getStoreFrozen() == null ? 0 : row.getStoreFrozen();
		if (bookStore < frozen) {
			throw new ResourceException("账面库存不能小于冻结数量");
		}
		int rows = supplierItemsMapper.update(
				null,
				new LambdaUpdateWrapper<SupplierItems>()
						.eq(SupplierItems::getCompanyId, companyId)
						.eq(SupplierItems::getItemId, supplierItemId)
						.set(SupplierItems::getStore, bookStore));
		if (rows < 1) {
			throw new ResourceException("供应商商品库存记录不存在");
		}
		syncAvailableCache(supplierItemId, bookStore, frozen);
		supplierStoreSearchIndexFanout.scheduleForSupplierItemIds(companyId, List.of(supplierItemId));
	}
}
