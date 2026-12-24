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

package cn.shopex.ecshopx.goods.service.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.mapper.SupplierItemsMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class OrderStockResourcePortImplTest {

	@Mock
	private ItemsMapper itemsMapper;

	@Mock
	private DistributorItemsMapper distributorItemsMapper;

	@Mock
	private SupplierItemsMapper supplierItemsMapper;

	@Mock
	private cn.shopex.ecshopx.promotions.mapper.SeckillRelGoodsMapper seckillRelGoodsMapper;

	@Mock
	private OnlineRuleInventoryService onlineRuleInventoryService;

	@Mock
	private JdbcTemplate jdbcTemplate;

	@Mock
	private StringRedisTemplate companysRedisTemplate;

	@Mock
	private HashOperations<String, Object, Object> hashOperations;

	@Mock
	private cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;

	@InjectMocks
	private OrderStockResourcePortImpl port;

	@Test
	void freezeStock_schedulesSearchIndexUpsertForPlatformItem() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 10, 0));
		when(itemsMapper.update(any(), any())).thenReturn(1);
		port.freezeStock(1L, 100L, List.of(line(16L, 3)));
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(1L, 16L);
	}

	@Test
	void releaseStock_schedulesSearchIndexUpsertForPlatformItem() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 8, 1));
		when(itemsMapper.update(any(), any())).thenReturn(1);
		port.releaseStock(1L, 100L, List.of(line(16L, 1)));
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(1L, 16L);
	}

	@Test
	void fulfillStock_schedulesSearchIndexUpsertForPlatformItem() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 10, 3));
		when(itemsMapper.update(any(), any())).thenReturn(1);
		port.fulfillStock(1L, 100L, List.of(line(16L, 2)));
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(1L, 16L);
	}

	@Test
	void freezeStock_doesNotScheduleSearchIndexWhenAvailableInsufficient() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 10, 8));
		assertThrows(ResourceException.class, () -> port.freezeStock(1L, 100L, List.of(line(16L, 3))));
		verify(goodsSearchIndexDirtyFanout, never()).scheduleUpsertForDefaultItem(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyLong());
	}

	@Test
	void employeeActivityFreeze_doesNotScheduleGoodsSearchIndex() {
		when(jdbcTemplate.queryForObject(any(String.class), eq(Integer.class), eq(1L), eq(7L), eq(16L)))
				.thenReturn(10, 2);
		when(jdbcTemplate.update(any(String.class), eq(3), eq(1L), eq(7L), eq(16L), eq(3))).thenReturn(1);
		when(companysRedisTemplate.opsForHash()).thenReturn(hashOperations);
		when(hashOperations.get("employeePurchaseActivityItemStore:1:7", "store_16")).thenReturn("8");
		when(hashOperations.increment("employeePurchaseActivityItemStore:1:7", "store_16", -3L)).thenReturn(5L);
		OrderResourceLine line = new OrderResourceLine(
				1L, 16L, 3, "PLATFORM", 0L, 7L, 0, "logistics", "employee_purchase", false, false);
		port.freezeStock(1L, 100L, List.of(line));
		verify(goodsSearchIndexDirtyFanout, never()).scheduleUpsertForDefaultItem(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyLong());
	}

	@Test
	void freezeIncreasesFrozenAndKeepsBook() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 10, 0));
		when(itemsMapper.update(any(), any())).thenReturn(1);
		port.freezeStock(1L, 100L, List.of(line(16L, 3)));
		assertEquals(10, port.lastBook());
		assertEquals(3, port.lastFrozen());
	}

	@Test
	void fulfillDecreasesBookAndFrozen() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 10, 3));
		when(itemsMapper.update(any(), any())).thenReturn(1);
		port.fulfillStock(1L, 100L, List.of(line(16L, 2)));
		assertEquals(8, port.lastBook());
		assertEquals(1, port.lastFrozen());
	}

	@Test
	void releaseDecreasesFrozenOnly() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 8, 1));
		when(itemsMapper.update(any(), any())).thenReturn(1);
		port.releaseStock(1L, 100L, List.of(line(16L, 1)));
		assertEquals(8, port.lastBook());
		assertEquals(0, port.lastFrozen());
	}

	@Test
	void migrateLegacyOpenFreezeIncreasesBookAndFrozen() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 7, 1));
		when(itemsMapper.update(any(), any())).thenReturn(1);
		port.migrateLegacyOpenFreeze(1L, line(16L, 2), 2);
		assertEquals(9, port.lastBook());
		assertEquals(3, port.lastFrozen());
	}

	@Test
	void cacheReadFailureDoesNotReportReleaseCacheAsSynced() {
		when(itemsMapper.selectOne(any())).thenThrow(new RuntimeException("pool read failed"));

		assertThrows(
				RuntimeException.class, () -> port.hasUnreleasedReleaseCache(1L, line(16L, 1)));
	}

	@Test
	void freezeFailsWhenAvailableInsufficient() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 10, 8));
		ResourceException ex =
				assertThrows(ResourceException.class, () -> port.freezeStock(1L, 100L, List.of(line(16L, 3))));
		assertEquals("商品库存不足", ex.getMessage());
	}

	@Test
	void releaseFailsWhenFrozenInsufficientDoesNotReportStockShortage() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 8, 0));
		ResourceException ex =
				assertThrows(ResourceException.class, () -> port.releaseStock(1L, 100L, List.of(line(16L, 1))));
		assertEquals("库存释放失败", ex.getMessage());
		verify(itemsMapper, never()).update(any(), any());
	}

	@Test
	void distributorReleaseFailsWhenFrozenInsufficientDoesNotReportStockShortage() {
		when(distributorItemsMapper.selectOne(any())).thenReturn(distributorItem(16L, 7, 0));
		ResourceException ex =
				assertThrows(
						ResourceException.class,
						() -> port.releaseStock(1L, 100L, List.of(distributorLine(16L, 1, 5L))));
		assertEquals("库存释放失败", ex.getMessage());
		verify(distributorItemsMapper, never()).update(any(), any());
	}

	@Test
	void releaseUpdateMissDoesNotReportStockShortage() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 8, 1));
		when(itemsMapper.update(any(), any())).thenReturn(0);
		ResourceException ex =
				assertThrows(ResourceException.class, () -> port.releaseStock(1L, 100L, List.of(line(16L, 1))));
		assertEquals("库存释放失败", ex.getMessage());
	}

	@Test
	void failedFreezeCanBeRetried() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 10, 0));
		when(itemsMapper.update(any(), any())).thenReturn(0, 1);
		assertThrows(ResourceException.class, () -> port.freezeStock(1L, 100L, List.of(line(16L, 3))));
		port.freezeStock(1L, 100L, List.of(line(16L, 3)));
		assertEquals(3, port.lastFrozen());
	}

	@Test
	void dualFulfillFailsWhenStorePoolSplitNotPersisted() {
		OrderResourceLine dual =
				new OrderResourceLine(1L, 16L, 3, "DUAL", 5L, 0L, 0, "logistics", "normal", false, false);
		assertThrows(ResourceException.class, () -> port.fulfillStock(1L, 100L, List.of(dual)));
	}

	@Test
	void dualReleaseWithMissingSplitDoesNotDumpQtyOntoWarehouse() {
		OrderResourceLine dual =
				new OrderResourceLine(1L, 16L, 3, "DUAL", 5L, 0L, 0, "logistics", "normal", false, false);
		assertThrows(ResourceException.class, () -> port.releaseStock(1L, 100L, List.of(dual)));
		verify(itemsMapper, never()).update(any(), any());
		verify(distributorItemsMapper, never()).update(any(), any());
	}

	@Test
	void distributorPoolFreezeUsesDistributorItems() {
		when(distributorItemsMapper.selectOne(any())).thenReturn(distributorItem(16L, 7, 1));
		when(distributorItemsMapper.update(any(), any())).thenReturn(1);
		port.freezeStock(1L, 100L, List.of(distributorLine(16L, 2, 5L)));
		assertEquals(7, port.lastBook());
		assertEquals(3, port.lastFrozen());
	}

	@Test
	void employeeActivityFreezeDecrementsRedisAvailable() {
		when(jdbcTemplate.queryForObject(any(String.class), eq(Integer.class), eq(1L), eq(7L), eq(16L)))
				.thenReturn(10, 2);
		when(jdbcTemplate.update(any(String.class), eq(3), eq(1L), eq(7L), eq(16L), eq(3))).thenReturn(1);
		when(companysRedisTemplate.opsForHash()).thenReturn(hashOperations);
		when(hashOperations.get("employeePurchaseActivityItemStore:1:7", "store_16")).thenReturn("8");
		when(hashOperations.increment("employeePurchaseActivityItemStore:1:7", "store_16", -3L)).thenReturn(5L);
		OrderResourceLine line = new OrderResourceLine(
				1L, 16L, 3, "PLATFORM", 0L, 7L, 0, "logistics", "employee_purchase", false, false);
		port.freezeStock(1L, 100L, List.of(line));
		verify(hashOperations).increment("employeePurchaseActivityItemStore:1:7", "store_16", -3L);
		assertEquals(5, port.lastFrozen());
	}

	@Test
	void dualReleaseAfterPartialFulfillUsesRemainingStoreSplit() {
		when(distributorItemsMapper.selectOne(any())).thenReturn(distributorItem(16L, 5, 1));
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 5, 1));
		when(distributorItemsMapper.update(any(), any())).thenReturn(1);
		when(itemsMapper.update(any(), any())).thenReturn(1);

		OrderResourceLine remaining =
				new OrderResourceLine(1L, 16L, 2, "DUAL", 5L, 0L, 1, "logistics", "normal", false, false);
		remaining.setStorePoolSplitPersisted(true);
		port.releaseStock(1L, 100L, List.of(remaining));

		verify(distributorItemsMapper).update(any(), any());
		verify(itemsMapper).update(any(), any());
		assertEquals(0, port.lastFrozen());
	}

	@Test
	void freezeStockSkipsLimitAndSeckillQuotaLines() {
		OrderResourceLine limit =
				new OrderResourceLine(1L, 16L, 2, "LIMIT", 0L, 88L, 0, "logistics", "normal", false, false);
		OrderResourceLine seckillQuota =
				new OrderResourceLine(2L, 16L, 1, "SECKILL_QUOTA", 0L, 77L, 1990, "logistics", "seckill", false, false);
		port.freezeStock(1L, 100L, List.of(limit, seckillQuota));
		verify(itemsMapper, never()).selectOne(any());
		verify(itemsMapper, never()).update(any(), any());
	}

	@Test
	void readFrozen_propagatesWhenPoolMissing() {
		OrderResourceLine line =
				new OrderResourceLine(1L, 16L, 1, "PLATFORM", 0L, 0L, 0, "logistics", "normal", false, false);
		when(itemsMapper.selectOne(any())).thenReturn(null);
		assertThrows(ResourceException.class, () -> port.readFrozen(1L, line));
	}

	@Test
	void supplierItemIdOfPlatformItem_readsFromPlatformSku() {
		Items platform = item(16L, 10, 0);
		platform.setSupplierItemId(99);
		when(itemsMapper.selectOne(any())).thenReturn(platform);
		assertEquals(99L, port.supplierItemIdOfPlatformItem(1L, 16L));
	}

	@Test
	void supplierPresaleFreeze_mirrorsFrozenOntoPlatformSku() {
		Items platform = item(16L, 0, 0);
		platform.setSupplierItemId(99);
		platform.setPresaleStock(10);
		platform.setPresaleStockFrozen(0);
		when(itemsMapper.selectOne(any())).thenReturn(platform);
		when(supplierItemsMapper.selectOne(any())).thenReturn(supplierPresaleItem(99L, 10, 0));
		when(supplierItemsMapper.update(any(), any())).thenReturn(1);
		when(itemsMapper.update(any(), any())).thenReturn(1);
		OrderResourceLine line =
				new OrderResourceLine(1L, 16L, 4, "SUPPLIER", 0L, 0L, 0, "logistics", "normal", true, false);
		port.freezeStock(1L, 100L, List.of(line));
		verify(itemsMapper).update(any(), any());
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(1L, 16L);
	}

	@Test
	void supplierPoolFreezeUsesSupplierItems() {
		Items platform = item(16L, 0, 0);
		platform.setSupplierItemId(99);
		when(itemsMapper.selectOne(any())).thenReturn(platform);
		when(supplierItemsMapper.selectOne(any())).thenReturn(supplierItem(99L, 12, 0));
		when(supplierItemsMapper.update(any(), any())).thenReturn(1);
		OrderResourceLine line =
				new OrderResourceLine(1L, 16L, 4, "SUPPLIER", 0L, 0L, 0, "logistics", "normal", false, false);
		port.freezeStock(1L, 100L, List.of(line));
		assertEquals(12, port.lastBook());
		assertEquals(4, port.lastFrozen());
	}

	private static Items item(long itemId, int store, int frozen) {
		Items row = new Items();
		row.setItemId(itemId);
		row.setCompanyId(1L);
		row.setStore(store);
		row.setStoreFrozen(frozen);
		return row;
	}

	private static DistributorItems distributorItem(long itemId, int store, int frozen) {
		DistributorItems row = new DistributorItems();
		row.setItemId(itemId);
		row.setCompanyId(1L);
		row.setDistributorId(5L);
		row.setStore((long) store);
		row.setStoreFrozen((long) frozen);
		return row;
	}

	private static SupplierItems supplierItem(long supplierItemId, int store, int frozen) {
		SupplierItems row = new SupplierItems();
		row.setItemId(supplierItemId);
		row.setCompanyId(1L);
		row.setStore(store);
		row.setStoreFrozen(frozen);
		return row;
	}

	private static SupplierItems supplierPresaleItem(long supplierItemId, int store, int frozen) {
		SupplierItems row = supplierItem(supplierItemId, store, frozen);
		row.setPresaleStock(store);
		row.setPresaleStockFrozen(frozen);
		return row;
	}

	private static OrderResourceLine line(long itemId, int qty) {
		return new OrderResourceLine(1L, itemId, qty, "PLATFORM", 0L, 0L, 0, "logistics", "normal", false, false);
	}

	private static OrderResourceLine distributorLine(long itemId, int qty, long distributorId) {
		return new OrderResourceLine(
				1L, itemId, qty, "DISTRIBUTOR", distributorId, 0L, 0, "ziti", "normal", false, false);
	}
}