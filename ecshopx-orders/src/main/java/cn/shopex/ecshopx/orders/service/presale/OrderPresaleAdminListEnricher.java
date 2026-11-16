package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/** 管理端订单列表：批量挂载 {@code presaleDetail}（ECX-11173 / F-212）。 */
@Service
public class OrderPresaleAdminListEnricher {

	private final OrderPresalePaymentNodeMapper nodeMapper;
	private final OrderPresaleDetailViewService orderPresaleDetailViewService;

	public OrderPresaleAdminListEnricher(
			OrderPresalePaymentNodeMapper nodeMapper, OrderPresaleDetailViewService orderPresaleDetailViewService) {
		this.nodeMapper = nodeMapper;
		this.orderPresaleDetailViewService = orderPresaleDetailViewService;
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
				.in(OrderPresalePaymentNode::getOrderId, orderIds)
				.orderByAsc(OrderPresalePaymentNode::getId));
		Map<Long, List<OrderPresalePaymentNode>> byOrder = new HashMap<>();
		for (OrderPresalePaymentNode node : nodes) {
			byOrder.computeIfAbsent(node.getOrderId(), k -> new ArrayList<>()).add(node);
		}
		for (Map<String, Object> row : rows) {
			if (!OrderPresaleSnapshotSupport.isPresaleFlag(row.get("is_presale"))) {
				continue;
			}
			long orderId = longVal(row.get("order_id"));
			Map<String, Object> block =
					orderPresaleDetailViewService.adminListPresaleDetail(row, byOrder.getOrDefault(orderId, List.of()));
			if (block != null && !block.isEmpty()) {
				row.put("presaleDetail", block);
			}
		}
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