package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleTailTimeoutService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * C 端订单列表：当前阶段应付现金（分），口径与支付单一致（ECX-10800 / F-104）。
 *
 * <p>字段 {@code presale_payable_fee}：仅预售且当前节点待付时写入；付清/关闭不写。
 * 定金已付且未到尾款窗（ADVANCE_PAY）不写，避免首页把尾款现金当成当前应付。
 */
@Service
public class OrderPresaleListPayableEnricher {

	private final OrderPresalePaymentNodeMapper nodeMapper;
	private final OrderPresalePaymentStateService paymentStateService;
	private final OrderPresaleTailTimeoutService tailTimeoutService;

	public OrderPresaleListPayableEnricher(
			OrderPresalePaymentNodeMapper nodeMapper,
			OrderPresalePaymentStateService paymentStateService,
			OrderPresaleTailTimeoutService tailTimeoutService) {
		this.nodeMapper = nodeMapper;
		this.paymentStateService = paymentStateService;
		this.tailTimeoutService = tailTimeoutService;
	}

	public void enrichRows(long companyId, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty() || companyId <= 0) {
			return;
		}
		List<Long> orderIds = new ArrayList<>();
		for (Map<String, Object> row : rows) {
			if (!OrderPresaleSnapshotSupport.isPresaleFlag(row.get("is_presale"))) {
				continue;
			}
			long orderId = longVal(row.get("order_id"));
			if (orderId > 0) {
				orderIds.add(orderId);
			}
		}
		if (orderIds.isEmpty()) {
			return;
		}
		List<OrderPresalePaymentNode> nodes = nodeMapper.selectList(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, companyId)
				.in(OrderPresalePaymentNode::getOrderId, orderIds));
		Map<Long, Map<String, OrderPresalePaymentNode>> byOrder = new HashMap<>();
		for (OrderPresalePaymentNode node : nodes) {
			byOrder.computeIfAbsent(node.getOrderId(), k -> new HashMap<>()).put(node.getNodeType(), node);
		}
		for (Map<String, Object> row : rows) {
			if (!OrderPresaleSnapshotSupport.isPresaleFlag(row.get("is_presale"))) {
				continue;
			}
			long orderId = longVal(row.get("order_id"));
			String nodeType = OrderPresalePayableNodeResolver.resolveFromRow(row);
			if (nodeType == null) {
				continue;
			}
			if ("tail".equals(nodeType) && "ADVANCE_PAY".equalsIgnoreCase(str(row.get("pay_status")))) {
				int now = (int) (System.currentTimeMillis() / 1000L);
				Object snap = row.get("presale_snapshot");
				String snapJson = snap == null ? null : String.valueOf(snap);
				if (!tailTimeoutService.inTailWindow(snapJson, now)) {
					continue;
				}
			}
			Map<String, OrderPresalePaymentNode> nodeMap = byOrder.get(orderId);
			if (nodeMap == null) {
				continue;
			}
			OrderPresalePaymentNode node = nodeMap.get(nodeType);
			if (node == null || !"NOTPAY".equals(node.getPayStatus())) {
				continue;
			}
			int cash = paymentStateService.cashPayable(node);
			if (cash > 0) {
				row.put("presale_payable_fee", cash);
			}
		}
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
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