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

package cn.shopex.ecshopx.orders.service.supplier;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleAdminListEnricher;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleDepositRefundEligibility;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleListPayableEnricher;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleSnapshotSupport;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * 供应商订单列表：从母单 {@code normal_orders} 挂载预售字段，口径与 {@code GET /api/v1/orders} 列表一致。
 */
@Component
public class SupplierOrderListPresaleEnricher {

	private final NormalOrdersMapper normalOrdersMapper;
	private final OrderPresaleAdminListEnricher orderPresaleAdminListEnricher;
	private final OrderPresaleListPayableEnricher orderPresaleListPayableEnricher;
	private final OrderPresalePaymentNodeMapper nodeMapper;

	public SupplierOrderListPresaleEnricher(
			NormalOrdersMapper normalOrdersMapper,
			OrderPresaleAdminListEnricher orderPresaleAdminListEnricher,
			OrderPresaleListPayableEnricher orderPresaleListPayableEnricher,
			OrderPresalePaymentNodeMapper nodeMapper) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.orderPresaleAdminListEnricher = orderPresaleAdminListEnricher;
		this.orderPresaleListPayableEnricher = orderPresaleListPayableEnricher;
		this.nodeMapper = nodeMapper;
	}

	public void enrichRows(long companyId, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty() || companyId <= 0) {
			return;
		}
		List<Long> orderIds = new ArrayList<>();
		for (Map<String, Object> row : rows) {
			long orderId = longVal(row.get("order_id"));
			if (orderId > 0) {
				orderIds.add(orderId);
			}
		}
		if (orderIds.isEmpty()) {
			return;
		}
		QueryWrapper<NormalOrders> parentQuery = new QueryWrapper<>();
		parentQuery
				.eq("company_id", companyId)
				.in("order_id", orderIds)
				.select("order_id", "is_presale", "presale_snapshot", "order_status");
		List<NormalOrders> parents = normalOrdersMapper.selectList(parentQuery);
		Map<Long, NormalOrders> parentByOrderId = new LinkedHashMap<>();
		for (NormalOrders parent : parents) {
			if (parent.getOrderId() != null) {
				parentByOrderId.put(parent.getOrderId(), parent);
			}
		}
		List<Long> presaleOrderIds = new ArrayList<>();
		for (NormalOrders parent : parents) {
			if (Boolean.TRUE.equals(parent.getIsPresale()) && parent.getOrderId() != null) {
				presaleOrderIds.add(parent.getOrderId());
			}
		}
		Map<Long, OrderPresalePaymentNode> deposits = new LinkedHashMap<>();
		if (!presaleOrderIds.isEmpty()) {
			List<OrderPresalePaymentNode> nodes = nodeMapper.selectList(
					new LambdaQueryWrapper<OrderPresalePaymentNode>()
							.eq(OrderPresalePaymentNode::getCompanyId, companyId)
							.in(OrderPresalePaymentNode::getOrderId, presaleOrderIds)
							.eq(OrderPresalePaymentNode::getNodeType, "deposit"));
			for (OrderPresalePaymentNode node : nodes) {
				deposits.put(node.getOrderId(), node);
			}
		}
		for (Map<String, Object> row : rows) {
			row.put("can_refund_deposit", false);
			long orderId = longVal(row.get("order_id"));
			NormalOrders parent = parentByOrderId.get(orderId);
			if (parent == null) {
				OrderPresaleSnapshotSupport.putListPresaleFields(row, false, null);
				continue;
			}
			boolean presale = OrderPresaleSnapshotSupport.isPresaleFlag(parent.getIsPresale());
			String snapshot = parent.getPresaleSnapshot();
			OrderPresaleSnapshotSupport.putListPresaleFields(row, presale, snapshot);
			OrderPresalePaymentNode deposit = deposits.get(orderId);
			Map<String, Object> eligibility = new LinkedHashMap<>(row);
			eligibility.put("order_status", parent.getOrderStatus());
			if (longVal(row.get("supplier_id")) > 0
					&& OrderPresaleDepositRefundEligibility.canRefundDeposit(eligibility, deposit)) {
				int amount = deposit.getAmount() == null ? 0 : deposit.getAmount();
				int points = deposit.getPointFee() == null ? 0 : deposit.getPointFee();
				int balance = deposit.getDepositFee() == null ? 0 : deposit.getDepositFee();
				row.put("can_refund_deposit", Math.max(0, amount - points - balance) > 0 || points > 0);
			}
			if (presale && snapshot != null) {
				row.put("presale_snapshot", snapshot);
			}
		}
		orderPresaleAdminListEnricher.enrichRows(companyId, rows);
		orderPresaleListPayableEnricher.enrichRows(companyId, rows);
	}

	private static long longVal(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}