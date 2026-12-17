package cn.shopex.ecshopx.orders.service.normal.create;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;

/**
 * 预售退款策略（ECX-10826 / F-207 + 开发逻辑整理 §8 退款矩阵，2026-11-04 产品拍板）。
 *
 * <p>矩阵（定金预售）：
 * <pre>
 * 时点（买家/超时读快照；后管取消由编排层 forceRefundDeposit=true 按可退列裁决）
 * 时点                          | 定金可退=true        | 定金不可退=false
 * 尾款窗口开始前取消             | 退定金               | 退定金（无视配置一律退）
 * 尾款窗口内超时未付             | 退定金（关单）        | 不退定金（关单，不建退款单）
 * 尾款窗口内取消                 | 退定金               | 不退定金（C 无取消按钮；后管走可退列）
 * 尾款已付+未发货取消            | 退定金+尾款          | 只退尾款（C）；后管走可退列=两张单
 * 已发货售后                    | 定金+尾款均可申请（无视配置） | 定金+尾款均可申请（无视配置）
 * </pre>
 * 退款金额以节点支付快照为准；应退积分数取节点 {@code point_use}（ECX-11760），
 * 现金仍按 {@code amount - point_fee - deposit_fee}；不重新计算（AC-007）。
 */
public final class OrderPresaleRefundPolicy {

	/** 退款场景。 */
	public enum Scenario {
		/** 尾款支付窗口内超时未付（定时任务触发） */
		TAIL_TIMEOUT,
		/** 尾款支付周期开始前取消 */
		CANCEL_BEFORE_TAIL_WINDOW,
		/** 尾款支付周期开始后、尾款支付前取消 */
		CANCEL_IN_TAIL_WINDOW,
		/** 尾款已支付、商品未发货时取消 */
		CANCEL_AFTER_TAIL_PAID_UNSHIPPED,
		/** 商品已发货进入售后 */
		AFTER_SHIPPED_AFTERSALE
	}

	/**
	 * 退款裁决：节点是否退、退多少（含节点积分分摊快照）、是否关单、是否转售后。
	 *
	 * <p>{@code depositPointFee}/{@code tailPointFee} 字段名为历史命名，实际为应退<strong>积分数</strong>
	 * （来自节点 {@code point_use}），写入售后 {@code refund_point}。
	 */
	public record Decision(
			boolean refundDeposit,
			int depositCash,
			int depositPointFee,
			boolean refundTail,
			int tailCash,
			int tailPointFee,
			boolean closeOrder,
			boolean transferToAftersale) {
	}

	private OrderPresaleRefundPolicy() {
	}

	/** 全款预售：节点金额原路退（转现有退款）。 */
	public static Decision forFull(OrderPresalePaymentNode fullNode) {
		int cash = cashOf(fullNode);
		return new Decision(false, 0, 0, true, cash, pointOf(fullNode), false, true);
	}

	/** 定金预售按场景裁决。 */
	public static Decision decide(
			Scenario scenario, boolean depositRefundable, OrderPresalePaymentNode deposit, OrderPresalePaymentNode tail) {
		int depositCash = cashOf(deposit);
		int depositPoint = pointOf(deposit);
		int tailCash = cashOf(tail);
		int tailPoint = pointOf(tail);
		boolean depositPaid = isPayed(deposit);
		boolean tailPaid = isPayed(tail);
		return switch (scenario) {
			// C2 拍板：未进入付尾款期前取消一律退定金（无视配置）
			case CANCEL_BEFORE_TAIL_WINDOW -> refundDepositOnly(depositPaid, depositCash, depositPoint);
			// 尾款窗口内（超时/取消）：可退退定金；不可退关单不退
			// 尾款窗口内超时：可退退定金并关单；不可退关单不退（尾款节点同时关闭）
			case TAIL_TIMEOUT -> depositRefundable
					? new Decision(depositPaid, depositCash, depositPoint, false, 0, 0, true, true)
					: closeOnly();
			case CANCEL_IN_TAIL_WINDOW -> depositRefundable
					? refundDepositOnly(depositPaid, depositCash, depositPoint)
					: closeOnly();
			// 尾款已付未发货取消：可退=定金+尾款；不可退=只退尾款（AC-003/004）
			case CANCEL_AFTER_TAIL_PAID_UNSHIPPED -> tailPaid
					? (depositRefundable
							? new Decision(depositPaid, depositCash, depositPoint, true, tailCash, tailPoint, false, true)
							: new Decision(false, 0, 0, true, tailCash, tailPoint, false, true))
					: closeOnly();
			// 已发货售后：转现有售后；定金+尾款均可申请，不看 deposit_refundable（产品拍板）
			case AFTER_SHIPPED_AFTERSALE -> new Decision(
					depositPaid, depositPaid ? depositCash : 0, depositPaid ? depositPoint : 0,
					tailPaid, tailCash, tailPoint, false, true);
		};
	}

	private static Decision refundDepositOnly(boolean depositPaid, int depositCash, int depositPoint) {
		return new Decision(depositPaid, depositCash, depositPoint, false, 0, 0, false, true);
	}

	private static Decision closeOnly() {
		return new Decision(false, 0, 0, false, 0, 0, true, false);
	}

	private static int cashOf(OrderPresalePaymentNode node) {
		if (node == null) {
			return 0;
		}
		int amount = node.getAmount() == null ? 0 : node.getAmount();
		int pointFee = node.getPointFee() == null ? 0 : node.getPointFee();
		int depositFee = node.getDepositFee() == null ? 0 : node.getDepositFee();
		return Math.max(0, amount - pointFee - depositFee);
	}

	/** 应退积分数：节点 {@code point_use}（勿用 {@code point_fee} 金额分，ECX-11760）。 */
	private static int pointOf(OrderPresalePaymentNode node) {
		return node == null || node.getPointUse() == null ? 0 : Math.max(0, node.getPointUse());
	}

	private static boolean isPayed(OrderPresalePaymentNode node) {
		return node != null && "PAYED".equals(node.getPayStatus());
	}
}
