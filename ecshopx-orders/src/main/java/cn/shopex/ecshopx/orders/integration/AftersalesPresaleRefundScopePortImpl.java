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
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;
import org.springframework.stereotype.Service;

/** 复用 {@link OrderPresaleRefundPolicy} 的已发货售后裁决，作为售后退款上限。 */
@Service
public class AftersalesPresaleRefundScopePortImpl implements AftersalesPresaleRefundScopePort {

	private final NormalOrdersMapper normalOrdersMapper;

	private final OrderPresalePaymentNodeMapper nodeMapper;

	public AftersalesPresaleRefundScopePortImpl(
			NormalOrdersMapper normalOrdersMapper,
			OrderPresalePaymentNodeMapper nodeMapper,
			ObjectMapper objectMapper) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.nodeMapper = nodeMapper;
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
			String tid = tradeId(fullNode);
			return Optional.of(new PresaleRefundScope(
					cash, point, false, "full", List.of(new NodeCap("full", cash, point, tid))));
		}
		// depositRefundable 传 false 亦会被 AFTER_SHIPPED 忽略，恒含已付定金
		OrderPresaleRefundPolicy.Decision decision = OrderPresaleRefundPolicy.decide(
				OrderPresaleRefundPolicy.Scenario.AFTER_SHIPPED_AFTERSALE,
				false,
				deposit,
				tail);
		int cash = (decision.refundDeposit() ? decision.depositCash() : 0)
				+ (decision.refundTail() ? decision.tailCash() : 0);
		int point = (decision.refundDeposit() ? decision.depositPointFee() : 0)
				+ (decision.refundTail() ? decision.tailPointFee() : 0);
		StringJoiner nodes = new StringJoiner(",");
		List<NodeCap> caps = new ArrayList<>(2);
		if (decision.refundDeposit()) {
			nodes.add("deposit");
			caps.add(new NodeCap(
					"deposit", decision.depositCash(), decision.depositPointFee(), tradeId(deposit)));
		}
		if (decision.refundTail()) {
			nodes.add("tail");
			caps.add(new NodeCap("tail", decision.tailCash(), decision.tailPointFee(), tradeId(tail)));
		}
		return Optional.of(new PresaleRefundScope(cash, point, false, nodes.toString(), caps));
	}

	private int cash(OrderPresalePaymentNode node) {
		return Math.max(0, nz(node.getAmount()) - nz(node.getPointFee()) - nz(node.getDepositFee()));
	}

	/** 应退积分数（ECX-11760）：节点 point_use，非 point_fee 金额分。 */
	private int point(OrderPresalePaymentNode node) {
		return nz(node.getPointUse());
	}

	private int nz(Integer value) {
		return value == null ? 0 : value;
	}

	private static String tradeId(OrderPresalePaymentNode node) {
		if (node == null || node.getTradeId() == null) {
			return "";
		}
		return node.getTradeId().trim();
	}

	private String presaleType(NormalOrders order) {
		return order.getPresaleSnapshot() != null
						&& order.getPresaleSnapshot().contains("\"presale_type\":\"full\"")
				? "full"
				: "deposit";
	}

	private OrderPresalePaymentNode node(long companyId, long orderId, String nodeType) {
		return nodeMapper.selectOne(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, companyId)
				.eq(OrderPresalePaymentNode::getOrderId, orderId)
				.eq(OrderPresalePaymentNode::getNodeType, nodeType)
				.last("LIMIT 1"));
	}
}
