package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy.Decision;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy.Scenario;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleTailTimeoutService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 预售订单取消退款编排（ECX-10826 / F-207）：矩阵裁决 + {@link OrdersPresaleRefundExecutor} 落地。
 *
 * <p>挂接 {@link cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderFullCancelService}：
 * 未付关单路径处理定金/尾款阶段退款；已付未发取消走节点退款并跳过整单退款金额估算。
 */
@Service
public class OrderPresaleCancelRefundService {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	public record Outcome(boolean presaleOrder, boolean skipStandardPayedRefund, Decision decision) {
		public static Outcome notPresale() {
			return new Outcome(false, false, null);
		}
	}

	private final OrderPresalePaymentNodeMapper nodeMapper;
	private final OrderPresaleTailTimeoutService tailTimeoutService;
	private final OrdersPresaleRefundExecutor refundExecutor;

	public OrderPresaleCancelRefundService(
			OrderPresalePaymentNodeMapper nodeMapper,
			OrderPresaleTailTimeoutService tailTimeoutService,
			OrdersPresaleRefundExecutor refundExecutor) {
		this.nodeMapper = nodeMapper;
		this.tailTimeoutService = tailTimeoutService;
		this.refundExecutor = refundExecutor;
	}

	/** 未支付关单分支：定金已付、尾款未付等（主单 order_status 仍为 NOTPAY）。 */
	public Outcome onNotPayCancel(NormalOrders order, String reason) {
		if (!isPresale(order)) {
			return Outcome.notPresale();
		}
		String payStatus = safe(order.getPayStatus());
		if ("NOTPAY".equals(payStatus)) {
			return new Outcome(true, false, null);
		}
		int now = nowEpoch();
		Decision decision = resolveDepositPhaseDecision(order, now);
		if (decision == null) {
			return new Outcome(true, false, null);
		}
		maybeCloseTailNode(order, decision, now);
		executeRefundIfNeeded(order, decision, reason);
		return new Outcome(true, false, decision);
	}

	/** 已付/待发货等取消分支：全款付清或尾款已付未发。 */
	public Outcome onPayedCancel(NormalOrders order, String deliveryStatus, String reason) {
		if (!isPresale(order)) {
			return Outcome.notPresale();
		}
		String orderStatus = safe(order.getOrderStatus());
		boolean shopadminDone = "DONE".equalsIgnoreCase(orderStatus)
				&& "shopadmin".equalsIgnoreCase(safe(order.getOrderClass()));
		if (!"PAYED".equalsIgnoreCase(orderStatus)
				&& !"REVIEW_PASS".equalsIgnoreCase(orderStatus)
				&& !shopadminDone) {
			return new Outcome(true, false, null);
		}
		boolean pendingDelivery = "PENDING".equalsIgnoreCase(safe(deliveryStatus));
		int now = nowEpoch();
		Decision decision = resolvePayedCancelDecision(order, pendingDelivery);
		if (decision == null) {
			return new Outcome(true, false, null);
		}
		maybeCloseTailNode(order, decision, now);
		boolean skipStandard = shouldSkipStandardPayedRefund(decision);
		executeRefundIfNeeded(order, decision, reason);
		return new Outcome(true, skipStandard, decision);
	}

	private Decision resolveDepositPhaseDecision(NormalOrders order, int now) {
		if ("full".equals(presaleType(order))) {
			return null;
		}
		String payStatus = safe(order.getPayStatus());
		if (!"ADVANCE_PAY".equals(payStatus) && !"TAIL_PAY".equals(payStatus)) {
			return null;
		}
		OrderPresalePaymentNode deposit = requireNode(order, "deposit");
		OrderPresalePaymentNode tail = requireNode(order, "tail");
		boolean depositRefundable = depositRefundable(order.getPresaleSnapshot());
		Scenario scenario =
				tailTimeoutService.inTailWindow(order.getPresaleSnapshot(), now)
						? Scenario.CANCEL_IN_TAIL_WINDOW
						: Scenario.CANCEL_BEFORE_TAIL_WINDOW;
		return OrderPresaleRefundPolicy.decide(scenario, depositRefundable, deposit, tail);
	}

	private Decision resolvePayedCancelDecision(NormalOrders order, boolean pendingDelivery) {
		if ("full".equals(presaleType(order))) {
			OrderPresalePaymentNode full = optionalNode(order, "full");
			if (full == null || !"PAYED".equals(safe(full.getPayStatus()))) {
				return null;
			}
			return OrderPresaleRefundPolicy.forFull(full);
		}
		OrderPresalePaymentNode deposit = optionalNode(order, "deposit");
		OrderPresalePaymentNode tail = optionalNode(order, "tail");
		if (deposit == null || tail == null) {
			return null;
		}
		if (!pendingDelivery) {
			boolean depositRefundable = depositRefundable(order.getPresaleSnapshot());
			return OrderPresaleRefundPolicy.decide(
					Scenario.AFTER_SHIPPED_AFTERSALE, depositRefundable, deposit, tail);
		}
		if (!"PAYED".equals(safe(tail.getPayStatus()))) {
			return null;
		}
		boolean depositRefundable = depositRefundable(order.getPresaleSnapshot());
		return OrderPresaleRefundPolicy.decide(
				Scenario.CANCEL_AFTER_TAIL_PAID_UNSHIPPED, depositRefundable, deposit, tail);
	}

	private static boolean shouldSkipStandardPayedRefund(Decision decision) {
		return decision.refundDeposit()
				|| decision.refundTail()
				|| decision.depositCash() > 0
				|| decision.tailCash() > 0
				|| decision.depositPointFee() > 0
				|| decision.tailPointFee() > 0;
	}

	private void maybeCloseTailNode(NormalOrders order, Decision decision, int now) {
		if (!decision.closeOrder()) {
			return;
		}
		OrderPresalePaymentNode tail = optionalNode(order, "tail");
		if (tail == null || !"NOTPAY".equals(safe(tail.getPayStatus()))) {
			return;
		}
		LambdaUpdateWrapper<OrderPresalePaymentNode> tu = new LambdaUpdateWrapper<>();
		tu.eq(OrderPresalePaymentNode::getId, tail.getId())
				.eq(OrderPresalePaymentNode::getPayStatus, "NOTPAY");
		tu.set(OrderPresalePaymentNode::getPayStatus, "CLOSED");
		tu.set(OrderPresalePaymentNode::getUpdated, now);
		nodeMapper.update(null, tu);
	}

	private void executeRefundIfNeeded(NormalOrders order, Decision decision, String reason) {
		if (!decision.refundDeposit() && !decision.refundTail()) {
			return;
		}
		int cash = (decision.refundDeposit() ? decision.depositCash() : 0)
				+ (decision.refundTail() ? decision.tailCash() : 0);
		int point = (decision.refundDeposit() ? decision.depositPointFee() : 0)
				+ (decision.refundTail() ? decision.tailPointFee() : 0);
		if (cash <= 0 && point <= 0) {
			return;
		}
		String r = StringUtils.hasText(reason) ? reason : "预售订单取消退款";
		refundExecutor.execute(order.getCompanyId(), order.getOrderId(), decision, r);
		markRefunded(order, decision);
	}

	/** 退款执行成功后标记已退节点；避免节点仍显示 PAYED/可重复处理。 */
	private void markRefunded(NormalOrders order, Decision decision) {
		int now = nowEpoch();
		if (decision.refundDeposit()) {
			markNodeRefunded(order, "deposit", now);
		}
		if (decision.refundTail()) {
			markNodeRefunded(order, "full".equals(presaleType(order)) ? "full" : "tail", now);
		}
	}

	private void markNodeRefunded(NormalOrders order, String nodeType, int now) {
		LambdaUpdateWrapper<OrderPresalePaymentNode> update = new LambdaUpdateWrapper<>();
		update.eq(OrderPresalePaymentNode::getCompanyId, order.getCompanyId())
				.eq(OrderPresalePaymentNode::getOrderId, order.getOrderId())
				.eq(OrderPresalePaymentNode::getNodeType, nodeType)
				.eq(OrderPresalePaymentNode::getPayStatus, "PAYED")
				.set(OrderPresalePaymentNode::getPayStatus, "REFUNDED")
				.set(OrderPresalePaymentNode::getUpdated, now);
		nodeMapper.update(null, update);
	}

	private OrderPresalePaymentNode requireNode(NormalOrders order, String nodeType) {
		OrderPresalePaymentNode node = optionalNode(order, nodeType);
		if (node == null) {
			throw new ResourceException("预售支付节点不存在: " + nodeType);
		}
		return node;
	}

	private OrderPresalePaymentNode optionalNode(NormalOrders order, String nodeType) {
		if (order.getCompanyId() == null || order.getOrderId() == null) {
			return null;
		}
		return nodeMapper.selectOne(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, order.getCompanyId())
				.eq(OrderPresalePaymentNode::getOrderId, order.getOrderId())
				.eq(OrderPresalePaymentNode::getNodeType, nodeType)
				.last("LIMIT 1"));
	}

	private static boolean isPresale(NormalOrders order) {
		return order != null && Boolean.TRUE.equals(order.getIsPresale());
	}

	private static String presaleType(NormalOrders order) {
		JsonNode root = readSnapshotRoot(order.getPresaleSnapshot());
		if (root == null) {
			return "deposit";
		}
		String t = root.path("presale_type").asText("deposit").trim();
		return "full".equals(t) ? "full" : "deposit";
	}

	private static boolean depositRefundable(String presaleSnapshotJson) {
		JsonNode root = readSnapshotRoot(presaleSnapshotJson);
		return root != null && root.path("deposit_refundable").asBoolean(false);
	}

	private static JsonNode readSnapshotRoot(String json) {
		if (!StringUtils.hasText(json)) {
			return null;
		}
		try {
			return MAPPER.readTree(json.trim());
		} catch (Exception e) {
			return null;
		}
	}

	private static int nowEpoch() {
		return (int) (System.currentTimeMillis() / 1000L);
	}

	private static String safe(String s) {
		return s == null ? "" : s.trim();
	}
}