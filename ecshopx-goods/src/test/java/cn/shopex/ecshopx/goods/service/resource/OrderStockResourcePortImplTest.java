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

@ExtendWith(MockitoExtension.class)
class OrderStockResourcePortImplTest {

	@Mock
	private ItemsMapper itemsMapper;

	@Mock
	private DistributorItemsMapper distributorItemsMapper;

	@Mock
	private SupplierItemsMapper supplierItemsMapper;

	@Mock
	private OnlineRuleInventoryService onlineRuleInventoryService;

	@InjectMocks
	private OrderStockResourcePortImpl port;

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
	void freezeFailsWhenAvailableInsufficient() {
		when(itemsMapper.selectOne(any())).thenReturn(item(16L, 10, 8));
		assertThrows(ResourceException.class, () -> port.freezeStock(1L, 100L, List.of(line(16L, 3))));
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
	void distributorPoolFreezeUsesDistributorItems() {
		when(distributorItemsMapper.selectOne(any())).thenReturn(distributorItem(16L, 7, 1));
		when(distributorItemsMapper.update(any(), any())).thenReturn(1);
		port.freezeStock(1L, 100L, List.of(distributorLine(16L, 2, 5L)));
		assertEquals(7, port.lastBook());
		assertEquals(3, port.lastFrozen());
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

	private static OrderResourceLine line(long itemId, int qty) {
		return new OrderResourceLine(1L, itemId, qty, "PLATFORM", 0L, 0L, 0, "logistics", "normal", false, false);
	}

	private static OrderResourceLine distributorLine(long itemId, int qty, long distributorId) {
		return new OrderResourceLine(
				1L, itemId, qty, "DISTRIBUTOR", distributorId, 0L, 0, "ziti", "normal", false, false);
	}
}