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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderStockFreezePoolBucketsTest {

	@Mock
	private OrderStockResourcePort port;

	@Test
	void dualWarehouseUsesPlatformSupplierItemNotLineSupplierId() {
		when(port.supplierItemIdOfPlatformItem(eq(1L), eq(16L))).thenReturn(99L);
		when(port.stockFreezeBucketKey(eq(1L), any())).thenAnswer(invocation -> {
			OrderResourceLine line = invocation.getArgument(1);
			String pool = line.getPoolType() == null ? "" : line.getPoolType().toUpperCase(Locale.ROOT);
			if ("SUPPLIER".equals(pool)) {
				return "SUPPLIER:99";
			}
			if ("DISTRIBUTOR".equals(pool)) {
				return "DISTRIBUTOR:" + line.getDistributorId() + ":" + line.getItemId();
			}
			return "PLATFORM:" + line.getItemId();
		});

		OrderResourceLine dual =
				new OrderResourceLine(1L, 16L, 3, "DUAL", 5L, 0L, 0, "logistics", "normal", false, false, "normal");

		Map<String, OrderStockFreezePoolBuckets.Bucket> buckets =
				OrderStockFreezePoolBuckets.fromLines(1L, port, List.of(dual));

		assertTrue(buckets.containsKey("SUPPLIER:99"));
		assertEquals(3, buckets.get("SUPPLIER:99").expectedFrozen());
		assertEquals("supplier=99 item=16", buckets.get("SUPPLIER:99").reportLabel());
	}
}