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

package cn.shopex.ecshopx.orders.service.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;

import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderStockFreezeMigrationServiceTest {

	@Mock
	private OrderStockFreezeOccupancyService occupancyService;

	@Mock
	private OrderStockResourcePort orderStockResourcePort;

	@InjectMocks
	private OrderStockFreezeMigrationService migrationService;

	@Test
	void migrateCompany_appliesOnlyPositiveGap() {
		OrderResourceLine probe = platformLine(16L);
		OrderStockFreezePoolBuckets.Bucket bucket =
				new OrderStockFreezePoolBuckets.Bucket("PLATFORM:16", "item=16", probe, 3);
		when(occupancyService.expectedBuckets(1L)).thenReturn(Map.of(bucket.bucketKey(), bucket));
		when(orderStockResourcePort.readFrozen(1L, probe)).thenReturn(1);

		var summary = migrationService.migrateCompany(1L);

		assertEquals(1, summary.poolsTouched());
		assertEquals(2, summary.unitsMigrated());
		verify(orderStockResourcePort).migrateLegacyOpenFreeze(eq(1L), any(OrderResourceLine.class), eq(2));
	}

	@Test
	void migrateCompany_isIdempotentWhenFrozenAlreadyMatches() {
		OrderResourceLine probe = platformLine(16L);
		OrderStockFreezePoolBuckets.Bucket bucket =
				new OrderStockFreezePoolBuckets.Bucket("PLATFORM:16", "item=16", probe, 3);
		when(occupancyService.expectedBuckets(1L)).thenReturn(Map.of(bucket.bucketKey(), bucket));
		when(orderStockResourcePort.readFrozen(1L, probe)).thenReturn(3);

		var summary = migrationService.migrateCompany(1L);

		assertEquals(0, summary.poolsTouched());
		assertEquals(0, summary.unitsMigrated());
		verify(orderStockResourcePort, never()).migrateLegacyOpenFreeze(anyLong(), any(), anyInt());
	}

	@Test
	void migrateCompany_skipsBucketWhenReadFrozenFails() {
		OrderResourceLine probe = platformLine(16L);
		OrderStockFreezePoolBuckets.Bucket bucket =
				new OrderStockFreezePoolBuckets.Bucket("PLATFORM:16", "item=16", probe, 3);
		when(occupancyService.expectedBuckets(1L)).thenReturn(Map.of(bucket.bucketKey(), bucket));
		when(orderStockResourcePort.readFrozen(1L, probe))
				.thenThrow(new ResourceException("积分商品库存池不存在"));

		var summary = migrationService.migrateCompany(1L);

		assertEquals(0, summary.poolsTouched());
		assertEquals(0, summary.unitsMigrated());
		assertEquals(1, summary.bucketsSkippedUnreadable());
		verify(orderStockResourcePort, never()).migrateLegacyOpenFreeze(anyLong(), any(), anyInt());
	}

	@Test
	void migrateCompany_secondRunSkipsAfterGapClosed() {
		OrderResourceLine probe = platformLine(16L);
		OrderStockFreezePoolBuckets.Bucket bucket =
				new OrderStockFreezePoolBuckets.Bucket("PLATFORM:16", "item=16", probe, 3);
		when(occupancyService.expectedBuckets(1L)).thenReturn(Map.of(bucket.bucketKey(), bucket));
		when(orderStockResourcePort.readFrozen(1L, probe)).thenReturn(1, 3);

		migrationService.migrateCompany(1L);
		var second = migrationService.migrateCompany(1L);

		assertEquals(0, second.poolsTouched());
		verify(orderStockResourcePort, times(1)).migrateLegacyOpenFreeze(eq(1L), any(OrderResourceLine.class), eq(2));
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