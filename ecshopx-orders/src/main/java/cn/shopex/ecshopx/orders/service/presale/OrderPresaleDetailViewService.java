package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 预售订单详情数据与开票资格（ECX-10805 / F-106 + ECX-10811 / F-109）。
 *
 * <p>详情输出：支付节点（金额/抵扣/状态/时间）、流程进度（当前节点高亮）、尾款窗口、
 * 履约后续（配送/自提）与开票资格。开票口径（F-109）：定金预售尾款未付 → disabled；
 * 全部应付节点付清 → enabled；交易关闭/取消/退款处理中 → blocked（沿用现有规则）。
 */
@Service
public class OrderPresaleDetailViewService {

	private final NormalOrdersMapper orderMapper;

	private final OrderPresalePaymentNodeMapper nodeMapper;

	private final OrderPresaleInvoiceEligibilityService invoiceEligibilityService;

	private final OrderPresaleEstimatedShipService orderPresaleEstimatedShipService;

	public OrderPresaleDetailViewService(
			NormalOrdersMapper orderMapper,
			OrderPresalePaymentNodeMapper nodeMapper,
			OrderPresaleInvoiceEligibilityService invoiceEligibilityService,
			OrderPresaleEstimatedShipService orderPresaleEstimatedShipService) {
		this.orderMapper = orderMapper;
		this.nodeMapper = nodeMapper;
		this.invoiceEligibilityService = invoiceEligibilityService;
		this.orderPresaleEstimatedShipService = orderPresaleEstimatedShipService;
	}

	/**
	 * 管理端列表行：与详情同结构的节点/进度/尾款窗（不含开票；非预售返回 null）。
	 */
	public Map<String, Object> adminListPresaleDetail(Map<String, Object> orderRow, List<OrderPresalePaymentNode> nodes) {
		if (!OrderPresaleSnapshotSupport.isPresaleFlag(orderRow.get("is_presale"))) {
			return null;
		}
		if (nodes == null) {
			nodes = List.of();
		}
		String presaleType = str(orderRow.get("presale_type"));
		if (!StringUtils.hasText(presaleType)) {
			presaleType = "full".equals(firstNodeType(nodes)) ? "full" : "deposit";
		}
		Map<String, Object> view = new LinkedHashMap<>();
		view.put("is_presale", true);
		view.put("presale_type", presaleType);
		view.put("pay_status", orderRow.get("pay_status"));
		view.put("order_status", orderRow.get("order_status"));
		Object snap = orderRow.get("presale_snapshot");
		String snapshotJson = snap == null ? "" : String.valueOf(snap);
		Object depositRefundableRaw = orderRow.get("deposit_refundable");
		boolean depositRefundable =
				depositRefundableRaw instanceof Boolean b
						? b
						: OrderPresaleSnapshotSupport.depositRefundable(snapshotJson);
		view.put("deposit_refundable", depositRefundable);
		view.put("nodes", nodeViews(nodes));
		view.put("progress", progress(nodes));
		view.put("tail_window", tailWindowFromRow(orderRow));
		view.put("shipping", orderPresaleEstimatedShipService.buildShipping(snapshotJson, nodes));
		return view;
	}

	/** 组装预售订单详情数据（前端渲染进度条/节点/提醒/开票入口）。 */
	public Map<String, Object> detail(long companyId, long orderId) {
		NormalOrders order = orderMapper.selectOne(new LambdaQueryWrapper<NormalOrders>()
				.eq(NormalOrders::getCompanyId, companyId)
				.eq(NormalOrders::getOrderId, orderId));
		if (order == null || !Boolean.TRUE.equals(order.getIsPresale())) {
			throw new ResourceException("预售订单不存在");
		}
		List<OrderPresalePaymentNode> nodes = nodes(companyId, orderId);
		String presaleType = "full".equals(firstNodeType(nodes)) ? "full" : "deposit";

		Map<String, Object> view = new LinkedHashMap<>();
		view.put("order_id", orderId);
		view.put("is_presale", true);
		view.put("presale_type", presaleType);
		view.put("pay_status", order.getPayStatus());
		view.put("order_status", order.getOrderStatus());
		view.put("deposit_refundable", OrderPresaleSnapshotSupport.depositRefundable(order.getPresaleSnapshot()));
		view.put("nodes", nodeViews(nodes));
		view.put("progress", progress(nodes));
		view.put("tail_window", tailWindow(order.getPresaleSnapshot()));
		view.put(
				"shipping",
				orderPresaleEstimatedShipService.buildShipping(order.getPresaleSnapshot(), nodes));
		view.put("invoice", invoiceEligibilityService.evaluate(order, nodes, presaleType));
		return view;
	}

	/** 流程进度：节点顺序 + 当前高亮（首个待付节点；全部付清则进入履约段）。 */
	public Map<String, Object> progress(List<OrderPresalePaymentNode> nodes) {
		List<String> stage = new ArrayList<>();
		String current = null;
		for (OrderPresalePaymentNode node : nodes) {
			stage.add(node.getNodeType());
			if (current == null && !"PAYED".equals(node.getPayStatus())) {
				current = node.getNodeType();
			}
		}
		if (current == null) {
			current = "delivery_or_ziti";
		}
		if (nodes.stream().anyMatch(n -> "CLOSED".equals(n.getPayStatus()))) {
			current = "closed";
		}
		Map<String, Object> progress = new LinkedHashMap<>();
		progress.put("stages", stage);
		progress.put("current", current);
		return progress;
	}

	private List<Map<String, Object>> nodeViews(List<OrderPresalePaymentNode> nodes) {
		List<Map<String, Object>> views = new ArrayList<>();
		for (OrderPresalePaymentNode node : nodes) {
			Map<String, Object> v = new LinkedHashMap<>();
			v.put("node_type", node.getNodeType());
			v.put("amount", node.getAmount());
			v.put("point_fee", node.getPointFee());
			v.put("deposit_fee", node.getDepositFee());
			v.put("pay_status", node.getPayStatus());
			v.put("pay_time", node.getPayTime());
			int amount = node.getAmount() == null ? 0 : node.getAmount();
			int pointFee = node.getPointFee() == null ? 0 : node.getPointFee();
			int balanceFee = node.getDepositFee() == null ? 0 : node.getDepositFee();
			v.put("cash_payable", Math.max(0, amount - pointFee - balanceFee));
			views.add(v);
		}
		return views;
	}

	private Map<String, Object> tailWindow(String presaleSnapshotJson) {
		Map<String, Object> row = new LinkedHashMap<>();
		Integer tailStart = OrderPresaleSnapshotSupport.tailStartEpoch(presaleSnapshotJson);
		Integer tailEnd = OrderPresaleSnapshotSupport.tailEndEpoch(presaleSnapshotJson);
		if (tailStart != null) {
			row.put("presale_tail_start", tailStart);
		}
		if (tailEnd != null) {
			row.put("presale_tail_end", tailEnd);
		}
		return tailWindowFromRow(row);
	}

	private static Map<String, Object> tailWindowFromRow(Map<String, Object> orderRow) {
		Map<String, Object> window = new LinkedHashMap<>();
		Integer tailStart = intOrNull(orderRow.get("presale_tail_start"));
		Integer tailEnd = intOrNull(orderRow.get("presale_tail_end"));
		if (tailStart == null && tailEnd == null) {
			Object snap = orderRow.get("presale_snapshot");
			String json = snap == null ? "" : String.valueOf(snap);
			if (StringUtils.hasText(json)) {
				tailStart = OrderPresaleSnapshotSupport.tailStartEpoch(json);
				tailEnd = OrderPresaleSnapshotSupport.tailEndEpoch(json);
			}
		}
		if (tailStart != null) {
			window.put("tail_start", tailStart);
		}
		if (tailEnd != null) {
			window.put("tail_end", tailEnd);
		}
		return window;
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
	}

	private static Integer intOrNull(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private List<OrderPresalePaymentNode> nodes(long companyId, long orderId) {
		return nodeMapper.selectList(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, companyId)
				.eq(OrderPresalePaymentNode::getOrderId, orderId)
				.orderByAsc(OrderPresalePaymentNode::getId));
	}

	private String firstNodeType(List<OrderPresalePaymentNode> nodes) {
		return nodes.isEmpty() ? "" : nodes.get(0).getNodeType();
	}

	private boolean nodePayed(List<OrderPresalePaymentNode> nodes, String nodeType) {
		return nodes.stream()
				.anyMatch(n -> nodeType.equals(n.getNodeType()) && "PAYED".equals(n.getPayStatus()));
	}
}
