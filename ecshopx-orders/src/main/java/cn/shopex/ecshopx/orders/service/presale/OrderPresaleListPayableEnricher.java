package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * C 端订单列表：当前阶段应付现金（分），口径与支付单一致（ECX-10800 / F-104）。
 *
 * <p>字段 {@code presale_payable_fee}：仅预售且当前节点待付时写入；付清/关闭不写。
 */
@Service
public class OrderPresaleListPayableEnricher {

	private final OrderPresalePaymentNodeMapper nodeMapper;
	private final OrderPresalePaymentStateService paymentStateService;

	public OrderPresaleListPayableEnricher(
			OrderPresalePaymentNodeMapper nodeMapper, OrderPresalePaymentStateService paymentStateService) {
		this.nodeMapper = nodeMapper;
		this.paymentStateService = paymentStateService;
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
			String nodeType = resolvePayableNodeType(row);
			if (nodeType == null) {
				continue;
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

	static String resolvePayableNodeType(Map<String, Object> row) {
		String payStatus = str(row.get("pay_status"));
		if ("NOTPAY".equals(payStatus)) {
			return "full".equals(presaleTypeOf(row)) ? "full" : "deposit";
		}
		if ("ADVANCE_PAY".equals(payStatus) || "TAIL_PAY".equals(payStatus)) {
			return "tail";
		}
		return null;
	}

	private static String presaleTypeOf(Map<String, Object> row) {
		String type = str(row.get("presale_type"));
		if (StringUtils.hasText(type)) {
			return type;
		}
		Object snap = row.get("presale_snapshot");
		return snap == null ? "" : OrderPresaleSnapshotSupport.presaleType(String.valueOf(snap));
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