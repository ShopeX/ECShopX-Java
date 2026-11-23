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

package cn.shopex.ecshopx.orders.integration;

import cn.shopex.ecshopx.common.port.order.AftersalesPresaleRefundScopePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;
import java.util.StringJoiner;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 复用 {@link OrderPresaleRefundPolicy} 的已发货售后裁决，作为售后退款上限。 */
@Service
public class AftersalesPresaleRefundScopePortImpl implements AftersalesPresaleRefundScopePort {

	private final NormalOrdersMapper normalOrdersMapper;

	private final OrderPresalePaymentNodeMapper nodeMapper;

	private final ObjectMapper objectMapper;

	public AftersalesPresaleRefundScopePortImpl(
			NormalOrdersMapper normalOrdersMapper,
			OrderPresalePaymentNodeMapper nodeMapper,
			ObjectMapper objectMapper) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.nodeMapper = nodeMapper;
		this.objectMapper = objectMapper;
	}

	@Override
	public Optional<PresaleRefundScope> resolveScope(long companyId, long orderId) {
		NormalOrders order = normalOrdersMapper.selectOne(new LambdaQueryWrapper<NormalOrders>()
				.eq(NormalOrders::getCompanyId, companyId)
				.eq(NormalOrders::getOrderId, orderId)
				.last("LIMIT 1"));
		if (order == null || !Boolean.TRUE.equals(order.getIsPresale())) {
			return Optional.empty();
		}
		OrderPresalePaymentNode deposit = node(companyId, orderId, "deposit");
		OrderPresalePaymentNode tail = node(companyId, orderId, "tail");
		boolean full = "full".equals(presaleType(order));
		OrderPresalePaymentNode fullNode = full ? node(companyId, orderId, "full") : null;
		if (full ? fullNode == null : (deposit == null || tail == null)) {
			return Optional.empty();
		}
		if (full) {
			int cash = cash(fullNode);
			int point = point(fullNode);
			return Optional.of(new PresaleRefundScope(cash, point, false, "full"));
		}
		OrderPresaleRefundPolicy.Decision decision = OrderPresaleRefundPolicy.decide(
				OrderPresaleRefundPolicy.Scenario.AFTER_SHIPPED_AFTERSALE,
				depositRefundable(order.getPresaleSnapshot()),
				deposit,
				tail);
		int cash = (decision.refundDeposit() ? decision.depositCash() : 0)
				+ (decision.refundTail() ? decision.tailCash() : 0);
		int point = (decision.refundDeposit() ? decision.depositPointFee() : 0)
				+ (decision.refundTail() ? decision.tailPointFee() : 0);
		boolean withheld = "PAYED".equals(deposit.getPayStatus()) && !decision.refundDeposit();
		StringJoiner nodes = new StringJoiner(",");
		if (decision.refundDeposit()) nodes.add("deposit");
		if (decision.refundTail()) nodes.add("tail");
		return Optional.of(new PresaleRefundScope(cash, point, withheld, nodes.toString()));
	}

	private int cash(OrderPresalePaymentNode node) {
		return Math.max(0, nz(node.getAmount()) - nz(node.getPointFee()) - nz(node.getDepositFee()));
	}

	private int point(OrderPresalePaymentNode node) { return nz(node.getPointFee()); }
	private int nz(Integer value) { return value == null ? 0 : value; }

	private String presaleType(NormalOrders order) {
		return order.getPresaleSnapshot() != null && order.getPresaleSnapshot().contains("\"presale_type\":\"full\"") ? "full" : "deposit";
	}

	private OrderPresalePaymentNode node(long companyId, long orderId, String nodeType) {
		return nodeMapper.selectOne(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, companyId)
				.eq(OrderPresalePaymentNode::getOrderId, orderId)
				.eq(OrderPresalePaymentNode::getNodeType, nodeType)
				.last("LIMIT 1"));
	}

	private boolean depositRefundable(String presaleSnapshotJson) {
		if (!StringUtils.hasText(presaleSnapshotJson)) {
			return false;
		}
		try {
			JsonNode root = objectMapper.readTree(presaleSnapshotJson.trim());
			return root.path("deposit_refundable").asBoolean(false);
		} catch (Exception e) {
			return false;
		}
	}
}
