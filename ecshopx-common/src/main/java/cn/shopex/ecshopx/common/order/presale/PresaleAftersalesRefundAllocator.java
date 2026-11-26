package cn.shopex.ecshopx.common.order.presale;

import java.util.ArrayList;
import java.util.List;

/**
 * 定金预售已发货售后退款金额分摊：优先耗尽尾款，再定金；运费只落尾款单。
 *
 * <p>不判断「退不退运费」——调用方传入的 {@code freight} 已是现有售后规则结果。
 */
public final class PresaleAftersalesRefundAllocator {

	private PresaleAftersalesRefundAllocator() {
	}

	/**
	 * @param refundFee   货款现金（分），不含运费
	 * @param refundPoint 退款积分
	 * @param freight     运费（现有规则算出的值；0 表示不退运费）
	 * @param depositCashCap 定金节点可退现金上限
	 * @param depositPointCap 定金节点可退积分上限
	 * @param tailCashCap 尾款节点可退现金上限
	 * @param tailPointCap 尾款节点可退积分上限
	 * @param includeDeposit 是否含定金节点
	 * @param includeTail 是否含尾款节点
	 */
	public static List<Slice> splitPreferTail(
			int refundFee,
			int refundPoint,
			int freight,
			int depositCashCap,
			int depositPointCap,
			int tailCashCap,
			int tailPointCap,
			boolean includeDeposit,
			boolean includeTail) {
		int fee = Math.max(0, refundFee);
		int point = Math.max(0, refundPoint);
		int fr = Math.max(0, freight);
		int dCash = Math.max(0, depositCashCap);
		int dPoint = Math.max(0, depositPointCap);
		int tCash = Math.max(0, tailCashCap);
		int tPoint = Math.max(0, tailPointCap);

		int tailFee = 0;
		int depositFee = 0;
		int tailPoint = 0;
		int depositPoint = 0;
		int tailFreight = 0;

		if (includeTail) {
			tailFee = Math.min(tCash, fee);
			fee -= tailFee;
			tailPoint = Math.min(tPoint, point);
			point -= tailPoint;
			tailFreight = fr;
		}
		if (includeDeposit) {
			depositFee = Math.min(dCash, fee);
			depositPoint = Math.min(dPoint, point);
		}

		List<Slice> out = new ArrayList<>(2);
		if (includeTail) {
			out.add(new Slice("tail", tailFee, tailPoint, tailFreight, tailFreight != 0 ? 1 : 0));
		}
		if (includeDeposit) {
			out.add(new Slice("deposit", depositFee, depositPoint, 0, 0));
		}
		return out;
	}

	public record Slice(String nodeType, int refundFee, int refundPoint, int freight, int returnFreight) {}
}
