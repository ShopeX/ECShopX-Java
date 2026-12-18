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
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 预售订单取消退款编排（ECX-10826 / F-207）：矩阵裁决后由 FullCancel 建 READY 退款，
 * 与普通单一致走取消审批（confirmcancel），不在此自动售后退款。
 *
 * <p>挂接 {@link cn.shopex.ecshopx.orders.service.admin.AdminNormalOrderFullCancelService}：
 * 定金/全款未付走未付关单；待付尾款（定金已付）、全款已付待发货、定金+尾款已付待发货等
 * 一律按矩阵建 READY 退款等审。超时未付尾款等系统关单仍由 {@link OrdersPresaleRefundExecutor} 处理。
 */
@Service
public class OrderPresaleCancelRefundService {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	/**
	 * @param needsReadyRefund true 时由 FullCancel 按矩阵金额建 READY 退款单（待审），不走自动通过售后
	 */
	public record Outcome(
			boolean presaleOrder,
			boolean skipStandardPayedRefund,
			Decision decision,
			boolean needsReadyRefund) {
		public static Outcome notPresale() {
			return new Outcome(false, false, null, false);
		}
	}

	private final OrderPresalePaymentNodeMapper nodeMapper;
	private final OrderPresaleTailTimeoutService tailTimeoutService;
	private final OrderPresaleNodeRefundMarker nodeRefundMarker;

	public OrderPresaleCancelRefundService(
			OrderPresalePaymentNodeMapper nodeMapper,
			OrderPresaleTailTimeoutService tailTimeoutService,
			OrderPresaleNodeRefundMarker nodeRefundMarker) {
		this.nodeMapper = nodeMapper;
		this.tailTimeoutService = tailTimeoutService;
		this.nodeRefundMarker = nodeRefundMarker;
	}

	/**
	 * 未支付关单分支：仅定金/全款未付（{@code pay_status=NOTPAY}）。
	 * 待付尾款已改走已付取消审批，不再在此立刻退款。
	 */
	public Outcome onNotPayCancel(NormalOrders order, String reason) {
		if (!isPresale(order)) {
			return Outcome.notPresale();
		}
		// 定金已付/待付尾款：由 onPayedCancel 处理，此处不退
		return new Outcome(true, false, null, false);
	}

	/**
	 * 已付/待发货/待付尾款等取消分支：与普通单一致，只裁决并标记 needsReadyRefund，
	 * 由 FullCancel 建 READY 退款，等 confirmcancel / 自动审通过后再打款关单。
	 *
	 * @param forceRefundDeposit true=后管取消：无视快照 {@code deposit_refundable}，一律按可退定金裁决；
	 *     false=C/买家：仍读快照（待发货不可退只退尾款；尾款期内不可退为 closeOnly 且不建 READY）
	 */
	public Outcome onPayedCancel(
			NormalOrders order, String deliveryStatus, String reason, boolean forceRefundDeposit) {
		if (!isPresale(order)) {
			return Outcome.notPresale();
		}
		String orderStatus = safe(order.getOrderStatus());
		String payStatus = safe(order.getPayStatus());
		// 待付尾款：主单仍为 NOTPAY，但定金已付 → 裁决后建 READY 退款，等取消审批
		if ("NOTPAY".equalsIgnoreCase(orderStatus)
				&& ("ADVANCE_PAY".equalsIgnoreCase(payStatus) || "TAIL_PAY".equalsIgnoreCase(payStatus))) {
			int now = nowEpoch();
			Decision decision = resolveDepositPhaseDecision(order, now, forceRefundDeposit);
			if (decision == null) {
				return new Outcome(true, true, null, false);
			}
			maybeCloseTailNode(order, decision, now);
			return outcomeForDecision(order, decision);
		}
		boolean shopadminDone = "DONE".equalsIgnoreCase(orderStatus)
				&& "shopadmin".equalsIgnoreCase(safe(order.getOrderClass()));
		if (!"PAYED".equalsIgnoreCase(orderStatus)
				&& !"REVIEW_PASS".equalsIgnoreCase(orderStatus)
				&& !shopadminDone) {
			return new Outcome(true, false, null, false);
		}
		boolean pendingDelivery = "PENDING".equalsIgnoreCase(safe(deliveryStatus));
		int now = nowEpoch();
		Decision decision = resolvePayedCancelDecision(order, pendingDelivery, forceRefundDeposit);
		if (decision == null) {
			return new Outcome(true, false, null, false);
		}
		maybeCloseTailNode(order, decision, now);
		return outcomeForDecision(order, decision);
	}

	/** closeOnly（无可退现金/积分）不建 READY，避免 0 元定金退款单。 */
	private static Outcome outcomeForDecision(NormalOrders order, Decision decision) {
		boolean hasRefund = cashOf(decision) > 0 || refundPointsForCancel(order, decision) > 0;
		return new Outcome(true, true, decision, hasRefund);
	}

	/** 矩阵现金合计（供 FullCancel 建 READY 退款）。 */
	public static int cashOf(Decision decision) {
		if (decision == null) {
			return 0;
		}
		return (decision.refundDeposit() ? decision.depositCash() : 0)
				+ (decision.refundTail() ? decision.tailCash() : 0);
	}

	/**
	 * 矩阵节点积分数合计（历史/对账）；售前退款应退个数见 {@link #refundPointsForCancel}。
	 */
	public static int pointOf(Decision decision) {
		if (decision == null) {
			return 0;
		}
		return (decision.refundDeposit() ? decision.depositPointFee() : 0)
				+ (decision.refundTail() ? decision.tailPointFee() : 0);
	}

	/**
	 * 售前取消应退积分数（ECX-11760）：创单已扣主单 {@code point_use}，退积分挂在定金/全款退款单，
	 * 尾款退款单积分为 0。
	 */
	public static int refundPointsForCancel(NormalOrders order, Decision decision) {
		if (order == null || decision == null) {
			return 0;
		}
		int main = mainOrderPointUse(order);
		if (main <= 0) {
			return 0;
		}
		if (decision.refundDeposit()) {
			return main;
		}
		if (decision.refundTail() && "full".equals(presaleType(order))) {
			return main;
		}
		return 0;
	}

	static int mainOrderPointUse(NormalOrders order) {
		if (order == null) {
			return 0;
		}
		Integer use = order.getPointUse();
		if (use != null && use > 0) {
			return use;
		}
		Integer point = order.getPoint();
		return point == null ? 0 : Math.max(0, point);
	}

	/**
	 * 按可退节点拆 READY 退款蓝图：每节点一张，绑定节点上的 trade_id。
	 * 现金大于 0 却无 trade_id 时抛错；closeOnly（无可退）返回空列表（不建 0 元单）。
	 */
	public List<NodeReadyRefundSlice> buildReadyRefundSlices(NormalOrders order, Decision decision) {
		if (decision == null) {
			return List.of();
		}
		List<NodeReadyRefundSlice> slices = new ArrayList<>();
		boolean fullType = "full".equals(presaleType(order));
		if (decision.refundDeposit()) {
			slices.add(
					requireSlice(
							order,
							"deposit",
							decision.depositCash(),
							refundPointsForCancel(order, decision)));
		}
		if (decision.refundTail()) {
			String nodeType = fullType ? "full" : "tail";
			int tailPoint =
					fullType
							? refundPointsForCancel(order, decision)
							: 0;
			slices.add(requireSlice(order, nodeType, decision.tailCash(), tailPoint));
		}
		return slices;
	}

	/** 单节点 READY 退款切片。 */
	public record NodeReadyRefundSlice(String nodeType, int refundFee, int refundPoint, String tradeId) {}

	private NodeReadyRefundSlice requireSlice(
			NormalOrders order, String nodeType, int refundFee, int refundPoint) {
		OrderPresalePaymentNode node = requireNode(order, nodeType);
		String tid = node.getTradeId() == null ? "" : node.getTradeId().trim();
		if (refundFee > 0 && tid.isEmpty()) {
			throw new ResourceException("预售节点缺少支付单，无法退款: " + nodeType);
		}
		return new NodeReadyRefundSlice(nodeType, refundFee, refundPoint, tid.isEmpty() ? null : tid);
	}

	private Decision resolveDepositPhaseDecision(
			NormalOrders order, int now, boolean forceRefundDeposit) {
		if ("full".equals(presaleType(order))) {
			return null;
		}
		String payStatus = safe(order.getPayStatus());
		if (!"ADVANCE_PAY".equals(payStatus) && !"TAIL_PAY".equals(payStatus)) {
			return null;
		}
		OrderPresalePaymentNode deposit = requireNode(order, "deposit");
		OrderPresalePaymentNode tail = requireNode(order, "tail");
		boolean depositRefundable =
				forceRefundDeposit || depositRefundable(order.getPresaleSnapshot());
		Scenario scenario =
				tailTimeoutService.inTailWindow(order.getPresaleSnapshot(), now)
						? Scenario.CANCEL_IN_TAIL_WINDOW
						: Scenario.CANCEL_BEFORE_TAIL_WINDOW;
		return OrderPresaleRefundPolicy.decide(scenario, depositRefundable, deposit, tail);
	}

	private Decision resolvePayedCancelDecision(
			NormalOrders order, boolean pendingDelivery, boolean forceRefundDeposit) {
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
		boolean depositRefundable =
				forceRefundDeposit || depositRefundable(order.getPresaleSnapshot());
		if (!pendingDelivery) {
			return OrderPresaleRefundPolicy.decide(
					Scenario.AFTER_SHIPPED_AFTERSALE, depositRefundable, deposit, tail);
		}
		if (!"PAYED".equals(safe(tail.getPayStatus()))) {
			return null;
		}
		return OrderPresaleRefundPolicy.decide(
				Scenario.CANCEL_AFTER_TAIL_PAID_UNSHIPPED, depositRefundable, deposit, tail);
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

	/** 建定金退款单后写节点 {@code refund_status=PROCESSING}，隐藏后管「退定金」。 */
	public void markDepositRefundProcessing(long companyId, long orderId) {
		nodeRefundMarker.markDepositProcessing(companyId, orderId);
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
