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

import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 将未完成订单剩余占用一次性补记到账面与冻结，可重复执行。 */
@Service
public class OrderStockFreezeMigrationService {

	private static final Logger log = LoggerFactory.getLogger(OrderStockFreezeMigrationService.class);

	private final OrderStockFreezeOccupancyService occupancyService;
	private final OrderStockResourcePort orderStockResourcePort;

	public OrderStockFreezeMigrationService(
			OrderStockFreezeOccupancyService occupancyService, OrderStockResourcePort orderStockResourcePort) {
		this.occupancyService = occupancyService;
		this.orderStockResourcePort = orderStockResourcePort;
	}

	@Transactional
	public MigrationSummary migrateCompany(long companyId) {
		if (companyId <= 0L) {
			return MigrationSummary.empty();
		}
		Map<String, OrderStockFreezePoolBuckets.Bucket> buckets = occupancyService.expectedBuckets(companyId);
		int poolsTouched = 0;
		int unitsMigrated = 0;
		int bucketsSkippedUnreadable = 0;
		for (OrderStockFreezePoolBuckets.Bucket bucket : buckets.values()) {
			int actual;
			try {
				actual = orderStockResourcePort.readFrozen(companyId, bucket.probe());
			} catch (RuntimeException ex) {
				bucketsSkippedUnreadable++;
				log.error(
						"[stock-freeze-migration] companyId={} bucket={} readFrozen failed, skip bucket",
						companyId,
						bucket.bucketKey(),
						ex);
				continue;
			}
			int gap = bucket.expectedFrozen() - actual;
			if (gap <= 0) {
				continue;
			}
			OrderResourceLine gapLine = gapLine(bucket.probe(), gap);
			orderStockResourcePort.migrateLegacyOpenFreeze(companyId, gapLine, gap);
			poolsTouched++;
			unitsMigrated += gap;
			log.info(
					"[stock-freeze-migration] companyId={} bucket={} gap={} expected={} actualBefore={}",
					companyId,
					bucket.bucketKey(),
					gap,
					bucket.expectedFrozen(),
					actual);
		}
		return new MigrationSummary(poolsTouched, unitsMigrated, buckets.size(), bucketsSkippedUnreadable);
	}

	private static OrderResourceLine gapLine(OrderResourceLine probe, int gap) {
		OrderResourceLine line =
				new OrderResourceLine(
						probe.getOrderItemId(),
						probe.getItemId(),
						gap,
						probe.getPoolType(),
						probe.getDistributorId(),
						probe.getSupplierId(),
						probe.getStorePoolNum(),
						probe.getReceiptType(),
						probe.getOrderClass(),
						probe.isPresale(),
						probe.isGift(),
						probe.getOrderItemType());
		line.setStorePoolSplitPersisted(probe.isStorePoolSplitPersisted());
		return line;
	}

	public record MigrationSummary(
			int poolsTouched, int unitsMigrated, int bucketsSeen, int bucketsSkippedUnreadable) {
		static MigrationSummary empty() {
			return new MigrationSummary(0, 0, 0, 0);
		}
	}
}