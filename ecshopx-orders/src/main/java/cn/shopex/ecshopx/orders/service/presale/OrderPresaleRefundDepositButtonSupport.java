package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** 后管 app_info：按节点退款态追加 {@code refund_deposit} 按钮。 */
@Component
public class OrderPresaleRefundDepositButtonSupport {

	private final OrderPresalePaymentNodeMapper nodeMapper;

	public OrderPresaleRefundDepositButtonSupport(OrderPresalePaymentNodeMapper nodeMapper) {
		this.nodeMapper = nodeMapper;
	}

	public void maybeAddButton(Map<String, Object> orderInfo, Map<String, Object> appInfo) {
		if (orderInfo == null || appInfo == null) {
			return;
		}
		if ("supplier".equalsIgnoreCase(String.valueOf(orderInfo.get("order_holder")))) {
			return;
		}
		if (!OrderPresaleSnapshotSupport.isPresaleFlag(orderInfo.get("is_presale"))) {
			return;
		}
		long companyId = longVal(orderInfo.get("company_id"));
		long orderId = longVal(orderInfo.get("order_id"));
		if (companyId <= 0 || orderId <= 0) {
			return;
		}
		OrderPresalePaymentNode deposit =
				nodeMapper.selectOne(
						new LambdaQueryWrapper<OrderPresalePaymentNode>()
								.eq(OrderPresalePaymentNode::getCompanyId, companyId)
								.eq(OrderPresalePaymentNode::getOrderId, orderId)
								.eq(OrderPresalePaymentNode::getNodeType, "deposit")
								.last("LIMIT 1"));
		if (!OrderPresaleDepositRefundEligibility.canRefundDeposit(orderInfo, deposit)) {
			return;
		}
		Object raw = appInfo.get("buttons");
		List<Map<String, Object>> buttons = new ArrayList<>();
		if (raw instanceof List<?> list) {
			for (Object row : list) {
				if (row instanceof Map<?, ?> m) {
					@SuppressWarnings("unchecked")
					Map<String, Object> copy = (Map<String, Object>) m;
					if ("refund_deposit".equals(String.valueOf(copy.get("type")))) {
						return;
					}
					buttons.add(copy);
				}
			}
		}
		Map<String, Object> btn = new LinkedHashMap<>();
		btn.put("type", "refund_deposit");
		btn.put("name", "退定金");
		buttons.add(btn);
		appInfo.put("buttons", buttons);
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
