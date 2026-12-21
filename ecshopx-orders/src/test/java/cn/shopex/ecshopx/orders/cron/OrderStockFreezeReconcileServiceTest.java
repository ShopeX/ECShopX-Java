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

package cn.shopex.ecshopx.orders.cron;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;

import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.service.resource.OrderStockFreezeOccupancyService;
import cn.shopex.ecshopx.orders.service.resource.OrderStockFreezePoolBuckets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderStockFreezeReconcileServiceTest {

	@Mock
	private OrderStockFreezeOccupancyService occupancyService;

	@Mock
	private OrderStockResourcePort orderStockResourcePort;

	@InjectMocks
	private OrderStockFreezeReconcileService reconcileService;

	@Test
	void reconcile_reportsDriftWithoutMutatingStock() {
		OrderResourceLine probe = platformLine(16L);
		OrderStockFreezePoolBuckets.Bucket bucket =
				new OrderStockFreezePoolBuckets.Bucket("PLATFORM:16", "item=16", probe, 3);
		when(occupancyService.expectedBuckets(1L)).thenReturn(Map.of(bucket.bucketKey(), bucket));
		when(orderStockResourcePort.readFrozen(1L, probe)).thenReturn(1);

		List<String> drift = reconcileService.reconcile(1L);

		assertEquals(List.of("item=16 expectedFrozen=3 actualFrozen=1"), drift);
	}

	@Test
	void reconcile_marksBucketUnreadableWhenReadFrozenFails() {
		OrderResourceLine probe = platformLine(16L);
		OrderStockFreezePoolBuckets.Bucket bucket =
				new OrderStockFreezePoolBuckets.Bucket("PLATFORM:16", "item=16", probe, 3);
		when(occupancyService.expectedBuckets(1L)).thenReturn(Map.of(bucket.bucketKey(), bucket));
		when(orderStockResourcePort.readFrozen(1L, probe))
				.thenThrow(new ResourceException("积分商品库存池不存在"));

		List<String> drift = reconcileService.reconcile(1L);

		assertEquals(List.of("item=16 expectedFrozen=3 actualFrozen=unreadable"), drift);
	}

	@Test
	void reconcile_emptyWhenMatched() {
		OrderResourceLine probe = platformLine(16L);
		OrderStockFreezePoolBuckets.Bucket bucket =
				new OrderStockFreezePoolBuckets.Bucket("PLATFORM:16", "item=16", probe, 3);
		when(occupancyService.expectedBuckets(1L)).thenReturn(Map.of(bucket.bucketKey(), bucket));
		when(orderStockResourcePort.readFrozen(1L, probe)).thenReturn(3);

		assertTrue(reconcileService.reconcile(1L).isEmpty());
	}

	private static OrderResourceLine platformLine(long itemId) {
		return new OrderResourceLine(
				0L,
				itemId,
				1,
				"PLATFORM",
				0L,
				0L,
				0,
				"logistics",
				"normal",
				false,
				false,
				"normal");
	}
}