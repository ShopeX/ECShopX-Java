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

import cn.shopex.ecshopx.common.port.order.EmployeePurchaseOrderCancelRestorePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/** 加载未取消且仍有剩余未履约占用的订单库存行。 */
@Service
public class OrderStockFreezeOccupancyService {

	private static final String OPEN_ITEM_SQL =
			"IFNULL(num,0) - IFNULL(delivery_item_num,0) - IFNULL(cancel_item_num,0) > 0";

	private final NormalOrdersMapper normalOrdersMapper;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderPromotionsMapper orderPromotionsMapper;
	private final OrderResourceLineFactory orderResourceLineFactory;
	private final EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort;
	private final OrderStockResourcePort orderStockResourcePort;

	public OrderStockFreezeOccupancyService(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderPromotionsMapper orderPromotionsMapper,
			OrderResourceLineFactory orderResourceLineFactory,
			EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort,
			OrderStockResourcePort orderStockResourcePort) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderPromotionsMapper = orderPromotionsMapper;
		this.orderResourceLineFactory = orderResourceLineFactory;
		this.employeePurchaseOrderCancelRestorePort = employeePurchaseOrderCancelRestorePort;
		this.orderStockResourcePort = orderStockResourcePort;
	}

	public Map<String, OrderStockFreezePoolBuckets.Bucket> expectedBuckets(long companyId) {
		return OrderStockFreezePoolBuckets.fromLines(companyId, orderStockResourcePort, openStockLines(companyId));
	}

	List<OrderResourceLine> openStockLines(long companyId) {
		if (companyId <= 0L) {
			return List.of();
		}
		List<NormalOrdersItems> rows =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getCompanyId, companyId)
								.apply(OPEN_ITEM_SQL));
		if (rows == null || rows.isEmpty()) {
			return List.of();
		}
		Map<Long, List<NormalOrdersItems>> byOrder = new LinkedHashMap<>();
		for (NormalOrdersItems item : rows) {
			if (item == null || item.getOrderId() == null) {
				continue;
			}
			int remaining = OrderCancelResourceReleaseService.remainingFreezeQty(item);
			if (remaining <= 0) {
				continue;
			}
			byOrder.computeIfAbsent(item.getOrderId(), key -> new ArrayList<>()).add(item);
		}
		List<OrderResourceLine> lines = new ArrayList<>();
		for (Map.Entry<Long, List<NormalOrdersItems>> entry : byOrder.entrySet()) {
			NormalOrders order = loadOrder(companyId, entry.getKey());
			if (order == null || "CANCEL".equalsIgnoreCase(safe(order.getOrderStatus()))) {
				continue;
			}
			List<OrderPromotions> promotions =
					orderPromotionsMapper.selectList(
							new LambdaQueryWrapper<OrderPromotions>().eq(OrderPromotions::getMoid, entry.getKey()));
			boolean shareStore =
					"employee_purchase".equalsIgnoreCase(safe(order.getOrderClass()))
							&& employeePurchaseOrderCancelRestorePort != null
							&& employeePurchaseOrderCancelRestorePort.isShareStore(companyId, entry.getKey());
			lines.addAll(
					OrderResourceLineFactory.stockLinesOf(
							orderResourceLineFactory.fromPersistedOrder(
									order,
									entry.getValue(),
									promotions == null ? List.of() : promotions,
									shareStore,
									OrderCancelResourceReleaseService::remainingFreezeQty,
									true)));
		}
		return lines;
	}

	private NormalOrders loadOrder(long companyId, long orderId) {
		return normalOrdersMapper.selectOne(
				new LambdaQueryWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, companyId)
						.eq(NormalOrders::getOrderId, orderId)
						.last("LIMIT 1"));
	}

	private static String safe(String value) {
		return value == null ? "" : value.trim();
	}
}