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

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.EmployeePurchaseOrderCancelRestorePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 履约入口：先按条件更新写入本次履约数量，再按增量调用 {@code fulfillStock} 扣账面和冻结。
 */
@Service
public class OrderFulfillResourceService {

	private final NormalOrdersMapper normalOrdersMapper;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderResourceLineFactory orderResourceLineFactory;
	private final OrderStockResourcePort orderStockResourcePort;
	private EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort;

	public OrderFulfillResourceService(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderResourceLineFactory orderResourceLineFactory,
			OrderStockResourcePort orderStockResourcePort) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderResourceLineFactory = orderResourceLineFactory;
		this.orderStockResourcePort = orderStockResourcePort;
	}

	@Autowired(required = false)
	public void setEmployeePurchaseOrderCancelRestorePort(
			EmployeePurchaseOrderCancelRestorePort employeePurchaseOrderCancelRestorePort) {
		this.employeePurchaseOrderCancelRestorePort = employeePurchaseOrderCancelRestorePort;
	}

	/** 按给定增量 CAS 增加 {@code delivery_item_num}，再按本次增量扣账面。 */
	public void casAndFulfillIncrements(long companyId, long orderId, Map<Long, Integer> incrementByItemRowId) {
		if (incrementByItemRowId == null || incrementByItemRowId.isEmpty()) {
			return;
		}
		NormalOrders order = loadOrder(companyId, orderId);
		List<NormalOrdersItems> before = loadItems(companyId, orderId);
		Map<Long, Integer> claimed = new LinkedHashMap<>();
		for (NormalOrdersItems item : before) {
			if (item == null || item.getId() == null) {
				continue;
			}
			Integer increment = incrementByItemRowId.get(item.getId());
			if (increment == null || increment <= 0) {
				continue;
			}
			casIncreaseDeliveryQty(item, increment);
			claimed.put(item.getId(), increment);
		}
		if (!claimed.isEmpty()) {
			for (NormalOrdersItems item : before) {
				if (item == null || item.getId() == null || claimed.containsKey(item.getId())) {
					continue;
				}
				if (!isGiftLine(item)) {
					continue;
				}
				int remaining = remainingFulfillable(item);
				if (remaining <= 0) {
					continue;
				}
				casIncreaseDeliveryQty(item, remaining);
				claimed.put(item.getId(), remaining);
			}
		}
		fulfillClaimed(order, before, claimed);
	}

	/** 将尚未履约数量写入 {@code delivery_item_num} 后按本次增量扣账面。 */
	public void fulfillRemaining(long companyId, long orderId) {
		fulfillRemaining(companyId, orderId, null);
	}

	/**
	 * 将指定订单行尚未履约数量写入 {@code delivery_item_num} 后扣账面。
	 * {@code itemRowIds} 为空时处理整单。
	 */
	public void fulfillRemaining(long companyId, long orderId, Set<Long> itemRowIds) {
		NormalOrders order = loadOrderOrNull(companyId, orderId);
		if (order == null) {
			return;
		}
		List<NormalOrdersItems> before = loadItems(companyId, orderId);
		Map<Long, Integer> claimed = new LinkedHashMap<>();
		for (NormalOrdersItems item : before) {
			if (item == null || item.getId() == null) {
				continue;
			}
			if (itemRowIds != null && !itemRowIds.contains(item.getId())) {
				continue;
			}
			int remaining = remainingFulfillable(item);
			if (remaining <= 0) {
				continue;
			}
			casIncreaseDeliveryQty(item, remaining);
			claimed.put(item.getId(), remaining);
		}
		fulfillClaimed(order, before, claimed);
	}

	private void fulfillClaimed(
			NormalOrders order, List<NormalOrdersItems> beforeItems, Map<Long, Integer> claimed) {
		if (order == null || claimed == null || claimed.isEmpty() || orderStockResourcePort == null) {
			return;
		}
		long companyId = order.getCompanyId() == null ? 0L : order.getCompanyId();
		long orderId = order.getOrderId() == null ? 0L : order.getOrderId();
		boolean shareStore =
				"employee_purchase".equalsIgnoreCase(safe(order.getOrderClass()))
						&& employeePurchaseOrderCancelRestorePort != null
						&& employeePurchaseOrderCancelRestorePort.isShareStore(companyId, orderId);
		List<NormalOrdersItems> scoped = new ArrayList<>();
		for (NormalOrdersItems item : beforeItems) {
			if (item != null && item.getId() != null && claimed.containsKey(item.getId())) {
				scoped.add(item);
			}
		}
		List<OrderResourceLine> lines =
				orderResourceLineFactory.fromPersistedOrder(
						order,
						scoped,
						List.of(),
						shareStore,
						item -> claimed.getOrDefault(item.getId(), 0),
						true);
		List<OrderResourceLine> stockLines = stockLinesOf(lines);
		if (!stockLines.isEmpty()) {
			orderStockResourcePort.fulfillStock(companyId, orderId, stockLines);
		}
	}

	private void casIncreaseDeliveryQty(NormalOrdersItems item, int increment) {
		int oldSent = nz(item.getDeliveryItemNum());
		int cancelled = nz(item.getCancelItemNum());
		int rows =
				normalOrdersItemsMapper.update(
						null,
						new LambdaUpdateWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getId, item.getId())
								.apply("IFNULL(delivery_item_num,0) = {0}", oldSent)
								.apply("IFNULL(cancel_item_num,0) = {0}", cancelled)
								.apply(
										"IFNULL(num,0) - IFNULL(delivery_item_num,0) - IFNULL(cancel_item_num,0) >= {0}",
										increment)
								.set(NormalOrdersItems::getDeliveryItemNum, oldSent + increment));
		if (rows <= 0) {
			throw new ResourceException("发货数量已变更，无法履约");
		}
	}

	private NormalOrders loadOrder(long companyId, long orderId) {
		NormalOrders order = loadOrderOrNull(companyId, orderId);
		if (order == null) {
			throw new ResourceException("订单号为" + orderId + "的订单不存在");
		}
		return order;
	}

	private NormalOrders loadOrderOrNull(long companyId, long orderId) {
		if (companyId <= 0L || orderId <= 0L) {
			return null;
		}
		return normalOrdersMapper.selectOne(
				new LambdaQueryWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, companyId)
						.eq(NormalOrders::getOrderId, orderId)
						.last("LIMIT 1"));
	}

	private List<NormalOrdersItems> loadItems(long companyId, long orderId) {
		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getCompanyId, companyId)
								.eq(NormalOrdersItems::getOrderId, orderId));
		return items == null ? List.of() : items;
	}

	static int remainingFulfillable(NormalOrdersItems item) {
		int num = item == null || item.getNum() == null ? 0 : Math.max(0, item.getNum());
		int sent = nz(item == null ? null : item.getDeliveryItemNum());
		int cancelled = nz(item == null ? null : item.getCancelItemNum());
		return Math.max(0, num - sent - cancelled);
	}

	private static boolean isGiftLine(NormalOrdersItems item) {
		return item != null && "gift".equalsIgnoreCase(safe(item.getOrderItemType()));
	}

	private static List<OrderResourceLine> stockLinesOf(List<OrderResourceLine> lines) {
		List<OrderResourceLine> stock = new ArrayList<>();
		if (lines == null) {
			return stock;
		}
		for (OrderResourceLine line : lines) {
			if (line == null) {
				continue;
			}
			String pool = line.getPoolType() == null ? "" : line.getPoolType().trim();
			if ("LIMIT".equalsIgnoreCase(pool) || "SECKILL_QUOTA".equalsIgnoreCase(pool)) {
				continue;
			}
			stock.add(line);
		}
		return stock;
	}

	private static int nz(Integer v) {
		return v == null ? 0 : Math.max(0, v);
	}

	private static String safe(String s) {
		return s == null ? "" : s.trim();
	}
}
