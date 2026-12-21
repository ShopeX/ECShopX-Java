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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 将未完成订单占用行按物理库存池汇总，供迁移与对账使用。 */
public final class OrderStockFreezePoolBuckets {

	private OrderStockFreezePoolBuckets() {}

	static Map<String, Bucket> fromLines(long companyId, OrderStockResourcePort port, List<OrderResourceLine> lines) {
		Map<String, Bucket> buckets = new LinkedHashMap<>();
		if (lines == null || lines.isEmpty() || port == null || companyId <= 0L) {
			return buckets;
		}
		for (OrderResourceLine line : lines) {
			if (line == null || line.getQty() <= 0 || line.getItemId() <= 0L) {
				continue;
			}
			for (Part part : expand(companyId, port, line)) {
				String bucketKey = port.stockFreezeBucketKey(companyId, part.probe);
				if (bucketKey == null || bucketKey.isBlank()) {
					continue;
				}
				buckets.merge(
						bucketKey,
						new Bucket(bucketKey, part.reportLabel, part.probe, part.qty),
						(a, b) ->
								new Bucket(
										a.bucketKey,
										a.reportLabel,
										a.probe,
										a.expectedFrozen + b.expectedFrozen));
			}
		}
		return buckets;
	}

	private static List<Part> expand(long companyId, OrderStockResourcePort port, OrderResourceLine line) {
		String poolSkip = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
		if ("LIMIT".equals(poolSkip) || "SECKILL_QUOTA".equals(poolSkip)) {
			return List.of();
		}
		if (line.isPresale()) {
			return List.of(partOf(line, line.getQty(), presaleLabel(line)));
		}
		String orderClass = line.getOrderClass() == null ? "" : line.getOrderClass().toLowerCase(Locale.ROOT);
		if ("pointsmall".equals(orderClass)) {
			return List.of(partOf(line, line.getQty(), "item=" + line.getItemId()));
		}
		if ("seckill".equals(orderClass)) {
			return List.of(
					partOf(
							line,
							line.getQty(),
							"seckill="
									+ line.getSupplierId()
									+ " item="
									+ line.getItemId()));
		}
		if ("groups".equals(orderClass)) {
			return List.of(
					partOf(
							line,
							line.getQty(),
							"group="
									+ line.getSupplierId()
									+ " item="
									+ line.getItemId()));
		}
		if ("employee_purchase".equals(orderClass) || "normal_employee_purchase".equals(orderClass)) {
			long activityId = line.getSupplierId();
			if (activityId <= 0L) {
				return List.of(partOf(line, line.getQty(), "item=" + line.getItemId()));
			}
			return List.of(
					partOf(
							line,
							line.getQty(),
							"employee="
									+ activityId
									+ " item="
									+ line.getItemId()));
		}
		String pool = poolSkip;
		if ("DUAL".equals(pool) || "MERGED".equals(pool)) {
			List<Part> parts = new ArrayList<>();
			int storeQty = Math.min(line.getQty(), Math.max(0, line.getStorePoolNum()));
			int warehouseQty = Math.max(0, line.getQty() - storeQty);
			if (storeQty > 0 && line.getDistributorId() > 0L) {
				OrderResourceLine storeLine = copyLine(line, storeQty, "DISTRIBUTOR");
				parts.add(
						partOf(
								storeLine,
								storeQty,
								"distributor="
										+ line.getDistributorId()
										+ " item="
										+ line.getItemId()));
			}
			if (warehouseQty > 0) {
				long supplierItemId = port.supplierItemIdOfPlatformItem(companyId, line.getItemId());
				String whPool = supplierItemId > 0L ? "SUPPLIER" : "PLATFORM";
				OrderResourceLine whLine = copyLine(line, warehouseQty, whPool);
				String whLabel =
						"SUPPLIER".equals(whPool)
								? "supplier=" + supplierItemId + " item=" + line.getItemId()
								: "item=" + line.getItemId();
				parts.add(partOf(whLine, warehouseQty, whLabel));
			}
			return parts;
		}
		if ("DISTRIBUTOR".equals(pool) || "SHOP".equals(pool)) {
			return List.of(
					partOf(
							line,
							line.getQty(),
							"distributor="
									+ line.getDistributorId()
									+ " item="
									+ line.getItemId()));
		}
		if ("SUPPLIER".equals(pool)) {
			return List.of(
					partOf(
							line,
							line.getQty(),
							"supplier="
									+ line.getSupplierId()
									+ " item="
									+ line.getItemId()));
		}
		if ("POINTSMALL".equals(pool)) {
			return List.of(partOf(line, line.getQty(), "item=" + line.getItemId()));
		}
		return List.of(partOf(line, line.getQty(), "item=" + line.getItemId()));
	}

	private static String presaleLabel(OrderResourceLine line) {
		return "presale item=" + line.getItemId();
	}

	private static Part partOf(OrderResourceLine template, int qty, String reportLabel) {
		OrderResourceLine probe = copyLine(template, 1, template.getPoolType());
		return new Part(reportLabel, probe, qty);
	}

	private static OrderResourceLine copyLine(OrderResourceLine source, int qty, String poolType) {
		OrderResourceLine copy =
				new OrderResourceLine(
						source.getOrderItemId(),
						source.getItemId(),
						qty,
						poolType,
						source.getDistributorId(),
						source.getSupplierId(),
						source.getStorePoolNum(),
						source.getReceiptType(),
						source.getOrderClass(),
						source.isPresale(),
						source.isGift(),
						source.getOrderItemType());
		copy.setStorePoolSplitPersisted(source.isStorePoolSplitPersisted());
		return copy;
	}

	public record Bucket(String bucketKey, String reportLabel, OrderResourceLine probe, int expectedFrozen) {}

	private record Part(String reportLabel, OrderResourceLine probe, int qty) {}
}