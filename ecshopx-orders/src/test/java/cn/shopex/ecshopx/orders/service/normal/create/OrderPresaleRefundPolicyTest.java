package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy.Decision;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy.Scenario;
import org.junit.jupiter.api.Test;

/** ECX-10826 / F-207 退款策略矩阵（AC-001～007）。 */
class OrderPresaleRefundPolicyTest {

	private OrderPresalePaymentNode node(String type, String payStatus, int amount, int pointFee) {
		return node(type, payStatus, amount, pointFee, pointFee);
	}

	private OrderPresalePaymentNode node(
			String type, String payStatus, int amount, int pointUse, int pointFee) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setNodeType(type);
		n.setPayStatus(payStatus);
		n.setAmount(amount);
		n.setPointUse(pointUse);
		n.setPointFee(pointFee);
		n.setDepositFee(0);
		return n;
	}

	/** AC-001：尾款超时 + 定金可退 → 退定金（含积分分摊）并关尾款节点。 */
	@Test
	void tailTimeoutRefundableRefundsDeposit() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 14000, 700);

		Decision d = OrderPresaleRefundPolicy.decide(Scenario.TAIL_TIMEOUT, true, deposit, tail);

		assertThat(d.refundDeposit()).isTrue();
		assertThat(d.depositCash()).isEqualTo(5700);
		assertThat(d.depositPointFee()).isEqualTo(300);
		assertThat(d.closeOrder()).isTrue();
		assertThat(d.refundTail()).isFalse();
	}

	/** AC-002：尾款超时 + 定金不可退 → 关单不退定金。 */
	@Test
	void tailTimeoutNonRefundableClosesWithoutDepositRefund() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 14000, 700);

		Decision d = OrderPresaleRefundPolicy.decide(Scenario.TAIL_TIMEOUT, false, deposit, tail);

		assertThat(d.refundDeposit()).isFalse();
		assertThat(d.closeOrder()).isTrue();
	}

	/** AC-006 前半：不可退但尾款周期开始前取消 → 仍退定金（C2 拍板）。 */
	@Test
	void cancelBeforeTailWindowAlwaysRefundsDeposit() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 14000, 700);

		Decision d = OrderPresaleRefundPolicy.decide(Scenario.CANCEL_BEFORE_TAIL_WINDOW, false, deposit, tail);

		assertThat(d.refundDeposit()).isTrue();
		assertThat(d.depositCash()).isEqualTo(5700);
	}

	/** AC-006 后半：不可退且尾款周期内取消 → 不退定金。 */
	@Test
	void cancelInTailWindowNonRefundableKeepsDeposit() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 14000, 700);

		Decision d = OrderPresaleRefundPolicy.decide(Scenario.CANCEL_IN_TAIL_WINDOW, false, deposit, tail);

		assertThat(d.refundDeposit()).isFalse();
		assertThat(d.closeOrder()).isTrue();
	}

	/** AC-003：尾款已付未发货取消 + 可退 → 退定金+尾款。 */
	@Test
	void cancelAfterTailPaidRefundableRefundsBoth() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "PAYED", 14000, 700);

		Decision d = OrderPresaleRefundPolicy.decide(Scenario.CANCEL_AFTER_TAIL_PAID_UNSHIPPED, true, deposit, tail);

		assertThat(d.refundDeposit()).isTrue();
		assertThat(d.refundTail()).isTrue();
		assertThat(d.tailCash()).isEqualTo(13300);
		assertThat(d.tailPointFee()).isEqualTo(700);
		assertThat(d.transferToAftersale()).isTrue();
	}

	/** AC-004：尾款已付未发货取消 + 不可退 → 只退尾款。 */
	@Test
	void cancelAfterTailPaidNonRefundableRefundsTailOnly() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "PAYED", 14000, 700);

		Decision d = OrderPresaleRefundPolicy.decide(Scenario.CANCEL_AFTER_TAIL_PAID_UNSHIPPED, false, deposit, tail);

		assertThat(d.refundDeposit()).isFalse();
		assertThat(d.refundTail()).isTrue();
	}

	/** 已发货售后：无视 deposit_refundable，定金+尾款均可申请。 */
	@Test
	void afterShippedAftersaleIncludesDepositEvenWhenNonRefundableConfig() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 6000, 300);
		OrderPresalePaymentNode tail = node("tail", "PAYED", 14000, 700);

		Decision d = OrderPresaleRefundPolicy.decide(Scenario.AFTER_SHIPPED_AFTERSALE, false, deposit, tail);

		assertThat(d.transferToAftersale()).isTrue();
		assertThat(d.refundDeposit()).isTrue();
		assertThat(d.depositCash()).isEqualTo(5700);
		assertThat(d.depositPointFee()).isEqualTo(300);
		assertThat(d.refundTail()).isTrue();
		assertThat(d.tailCash()).isEqualTo(13300);
	}

	/** 全款预售：整单原路退。 */
	@Test
	void fullPresaleRefundsFullNode() {
		OrderPresalePaymentNode full = node("full", "PAYED", 17000, 500);

		Decision d = OrderPresaleRefundPolicy.forFull(full);

		assertThat(d.refundTail()).isTrue();
		assertThat(d.tailCash()).isEqualTo(16500);
		assertThat(d.tailPointFee()).isEqualTo(500);
	}

	/** ECX-11760：应退积分数取 point_use，现金仍扣 point_fee。 */
	@Test
	void refundPointsUsePointUseNotPointFee() {
		OrderPresalePaymentNode deposit = node("deposit", "PAYED", 165, 1, 90);
		OrderPresalePaymentNode tail = node("tail", "NOTPAY", 435, 2, 210);

		Decision d = OrderPresaleRefundPolicy.decide(Scenario.CANCEL_BEFORE_TAIL_WINDOW, true, deposit, tail);

		assertThat(d.refundDeposit()).isTrue();
		assertThat(d.depositCash()).isEqualTo(75);
		assertThat(d.depositPointFee()).isEqualTo(1);
	}
}
