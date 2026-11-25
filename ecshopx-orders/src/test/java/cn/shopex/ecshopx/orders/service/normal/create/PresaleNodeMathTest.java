package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** ECX-10824 / F-206 节点拆分数学（随记样例：A=200，D=60，T=140，P=1000 → P定金=300、P尾款=700）。 */
class PresaleNodeMathTest {

	/** 比例模式：D=floor(A×20%)，T=A−D（AC-002 合计一致）。 */
	@Test
	void splitPayableRatioMode() {
		int[] r = PresaleNodeMath.splitPayable("deposit", 37035, 0, "ratio", 20, null);
		assertThat(r).containsExactly(37035, 7407, 29628);
	}

	/** 比例模式命中优惠：先优惠后拆分，差额归尾款。 */
	@Test
	void splitPayableWithMarketingDiscount() {
		int[] r = PresaleNodeMath.splitPayable("deposit", 20000, 3000, "ratio", 30, null);
		assertThat(r).containsExactly(17000, 5100, 11900);
	}

	/**
	 * 金额模式：营销优惠按「配置定金:原价」比例分摊；原价 100、定金配置 5、优惠 90 →
	 * 定金分摊 4.5→4（分）、D=1、A=10、T=9。
	 */
	@Test
	void splitPayableAmountModeAllocatesDiscountByDepositShare() {
		int[] r = PresaleNodeMath.splitPayable("deposit", 10000, 9000, "amount", null, 500);
		assertThat(r).containsExactly(1000, 50, 950);

		int[] r2 = PresaleNodeMath.splitPayable("deposit", 10000, 9999, "amount", null, 500);
		assertThat(r2).containsExactly(1, 1, 0);
	}

	/** 金额模式：原价 10、定金 5、券 5 → 定金/尾款各吃 2.5，D=T=2.5。 */
	@Test
	void splitPayableAmountModeHalfDepositWithHalfCoupon() {
		int[] r = PresaleNodeMath.splitPayable("deposit", 1000, 500, "amount", null, 500);
		assertThat(r).containsExactly(500, 250, 250);
	}

	/** 金额模式：定金很小且优惠极大时 A&gt;0 仍保底 1 分。 */
	@Test
	void splitPayableAmountModeKeepsMinimumOneFen() {
		int[] r = PresaleNodeMath.splitPayable("deposit", 1000, 999, "amount", null, 10);
		assertThat(r).containsExactly(1, 1, 0);
	}

	/** 全款预售：单节点，D=T=0。 */
	@Test
	void splitPayableFullPresale() {
		int[] r = PresaleNodeMath.splitPayable("full", 20000, 3000, "ratio", 30, null);
		assertThat(r).containsExactly(17000, 0, 0);
	}

	/** A>0 且比例拆分不足 1 分时定金保底 1 分。 */
	@Test
	void splitPayableMinimumOneFenDeposit() {
		int[] r = PresaleNodeMath.splitPayable("deposit", 3, 0, "ratio", 10, null);
		assertThat(r).containsExactly(3, 1, 2);
	}

	/** 随记样例：A=200，D=60，P=1000 → P定金=300、P尾款=700（积分1积分=1分）。 */
	@Test
	void splitPointsSampleFromNotes() {
		int[] r = PresaleNodeMath.splitPoints(20000, 1000, 6000);
		assertThat(r).containsExactly(300, 700);
	}

	/** 全额积分覆盖：P ≥ A 时 P定金=D、P尾款=A−D（尾款现金 0）。 */
	@Test
	void splitPointsFullCoverage() {
		int[] r = PresaleNodeMath.splitPoints(20000, 20000, 6000);
		assertThat(r).containsExactly(6000, 14000);
	}

	/** 小额定金保底 1 分：P 定金至少 1 分（可追溯快照）。 */
	@Test
	void splitPointsMinimumOneFen() {
		int[] r = PresaleNodeMath.splitPoints(100000, 2, 99999);
		assertThat(r[0]).isGreaterThanOrEqualTo(1);
		assertThat(r[0] + r[1]).isEqualTo(2);
	}

	/** D=0（全款/全优惠）时积分全归尾款节点（快照口径）。 */
	@Test
	void splitPointsZeroDeposit() {
		int[] r = PresaleNodeMath.splitPoints(10000, 500, 0);
		assertThat(r).containsExactly(0, 500);
	}

	/** P=0 时定金节点不分摊积分，避免 presale_payable_fee 比 D 少 1 分。 */
	@Test
	void splitPointsZeroPointsNoDepositAllocation() {
		int[] r = PresaleNodeMath.splitPoints(10000, 0, 3000);
		assertThat(r).containsExactly(0, 0);
	}

	/** AC-005：储值抵扣钳制到积分后现金应付。 */
	@Test
	void clampBalanceCapsAtCash() {
		assertThat(PresaleNodeMath.clampBalance(6000, 30000, 50000)).isZero();
		assertThat(PresaleNodeMath.clampBalance(6000, 1000, 99999)).isEqualTo(5000);
		assertThat(PresaleNodeMath.clampBalance(6000, 1000, 3000)).isEqualTo(3000);
		assertThat(PresaleNodeMath.clampBalance(6000, 1000, -5)).isZero();
	}
}
