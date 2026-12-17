package cn.shopex.ecshopx.orders.service.normal.create;

/**
 * 预售节点金额与抵扣分摊数学（ECX-10824 / F-206 + 开发逻辑整理 §7，纯函数便于验证）。
 *
 * <p>口径（2026-11-04/05 产品拍板 + ECX-11325 金额定金优惠分摊）：
 * · 优惠后应付总额 A = 原价合计 − 营销优惠（优惠券/满减/满折；会员折扣排除，记 0）；
 * · 定金 D：
 *   比例模式 = floor(A × 比例 / 100)；
 *   金额模式 = 配置定金按「配置额:原价」比例分摊营销优惠后，D = 配置额 − 定金分摊优惠，
 *   差额归尾款（与积分 D:A 分摊同形，舍入向下）；
 *   A&gt;0 时 D 至少 1 分；尾款 T = A − D（D+T=A，AC-002）；
 * · 积分分摊 {@link #splitPoints}：同一公式分别用于「积分数」(point_use) 与「抵扣金额分」(point_fee)
 *   （ECX-11760；不再假定 1 积分=1 分）；P=0 时 P定金=0；P&gt;0 时
 *   P定金 = min(D, max(1, floor(P × D / A)))，P尾款 = P − P定金（尾款节点不再用积分，预写快照）；
 *   P ≥ A 时定金/尾款节点全额覆盖（P定金=D、P尾款=A−D）；
 * · 储值：节点级抵扣，单节点抵扣 ≤ 该节点积分后现金应付（AC-005，无负数/找零）。
 */
public final class PresaleNodeMath {

	private PresaleNodeMath() {
	}

	/** 拆分应付总额：返回 [A, D, T]；全款预售 D=0、T=0（单 full 节点）。 */
	public static int[] splitPayable(
			String presaleType, int baseItemFee, int marketingDiscount,
			String depositMode, Integer depositRatio, Integer depositAmountConfig) {
		int base = Math.max(0, baseItemFee);
		int discount = Math.max(0, Math.min(Math.max(0, marketingDiscount), base));
		int a = base - discount;
		if (!"deposit".equals(presaleType)) {
			return new int[] {a, 0, 0};
		}
		int d;
		if ("amount".equals(depositMode) && depositAmountConfig != null) {
			d = splitAmountModeDeposit(base, discount, a, depositAmountConfig);
		} else if (depositRatio != null) {
			d = (int) Math.floor((long) a * depositRatio / 100.0);
		} else {
			d = 0;
		}
		if (a > 0 && d < 1) {
			d = 1;
		}
		d = Math.min(d, a);
		return new int[] {a, d, a - d};
	}

	/**
	 * 金额定金：按配置额占原价比例分摊营销优惠；定金应付 = 配置额 − 定金分摊额。
	 * 配置额先钳到原价；无原价时定金 0。
	 */
	static int splitAmountModeDeposit(int base, int discount, int a, int depositAmountConfig) {
		if (base <= 0 || a <= 0) {
			return 0;
		}
		int d0 = Math.min(Math.max(0, depositAmountConfig), base);
		if (d0 <= 0) {
			return 0;
		}
		if (discount <= 0) {
			return Math.min(d0, a);
		}
		int dDiscount = (int) Math.floor((long) discount * d0 / (double) base);
		dDiscount = Math.min(dDiscount, discount);
		return Math.max(0, d0 - dDiscount);
	}

		/**
	 * 积分分摊：P 需先 cap 到 A；返回 [pDeposit, pTail]。
	 * P 可为积分数或抵扣金额（分），由调用方分别调用两次（ECX-11760）。D=0 时全归尾款。
	 */
	public static int[] splitPoints(int a, int p, int d) {
		int point = Math.max(0, Math.min(p, a));
		if (d <= 0) {
			return new int[] {0, point};
		}
		if (point >= a) {
			return new int[] {d, a - d};
		}
		int pDeposit = 0;
		if (point > 0) {
			pDeposit = (int) Math.floor((long) point * d / (double) a);
			pDeposit = Math.min(d, Math.max(1, pDeposit));
		}
		int pTail = point - pDeposit;
		pTail = Math.min(pTail, Math.max(0, a - d));
		return new int[] {pDeposit, pTail};
	}

	/** 储值抵扣上限钳制（AC-005）：抵扣 ≤ 节点积分后现金应付，无负数。 */
	public static int clampBalance(int nodeAmount, int pointFee, int balanceUse) {
		int cash = Math.max(0, nodeAmount - Math.max(0, pointFee));
		return Math.max(0, Math.min(Math.max(0, balanceUse), cash));
	}
}
