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

import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.service.resource.OrderStockFreezeOccupancyService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/** 对比各库存池冻结量与未完成订单剩余占用之和，只报告漂移。 */
@Service
public class OrderStockFreezeReconcileService {

	private final OrderStockFreezeOccupancyService occupancyService;
	private final OrderStockResourcePort orderStockResourcePort;

	public OrderStockFreezeReconcileService(
			OrderStockFreezeOccupancyService occupancyService, OrderStockResourcePort orderStockResourcePort) {
		this.occupancyService = occupancyService;
		this.orderStockResourcePort = orderStockResourcePort;
	}

	public List<String> reconcile(long companyId) {
		if (companyId <= 0L) {
			return List.of();
		}
		var buckets = occupancyService.expectedBuckets(companyId);
		List<String> drift = new ArrayList<>();
		for (var bucket : buckets.values()) {
			int actual;
			try {
				actual = orderStockResourcePort.readFrozen(companyId, bucket.probe());
			} catch (RuntimeException ex) {
				drift.add(
						bucket.reportLabel()
								+ " expectedFrozen="
								+ bucket.expectedFrozen()
								+ " actualFrozen=unreadable");
				continue;
			}
			if (actual == bucket.expectedFrozen()) {
				continue;
			}
			drift.add(
					bucket.reportLabel()
							+ " expectedFrozen="
							+ bucket.expectedFrozen()
							+ " actualFrozen="
							+ actual);
		}
		return drift;
	}
}