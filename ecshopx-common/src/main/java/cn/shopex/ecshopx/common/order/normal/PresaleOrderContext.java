package cn.shopex.ecshopx.common.order.normal;

import java.util.List;
import java.util.Map;

/**
 * 预售下单准备上下文（ECX-10797 / F-103）。
 *
 * <p>goods 侧 {@code OrderCreatePresalePortImpl} 校验+锁额度后产出；orders 侧据此
 * 回填订单列（is_presale / presale_snapshot / tail_pay_deadline）并落支付节点。
 */
public record PresaleOrderContext(
		long companyId,
		long userId,
		long goodsId,
		/** presale_type：deposit=定金预售 full=全款预售 */
		String presaleType,
		/** 商品原价合计（优惠前，分） */
		int itemTotalFee,
		/** 定金节点应付（优惠前基准，分；全款为 0） */
		int depositAmount,
		/** 尾款节点应付基准（分；全款为 0） */
		int tailAmount,
		/** 全款/定金+尾款合计（=itemTotalFee 基准） */
		int totalFee,
		/** 尾款支付截止 epoch 秒（仅定金预售；全款为 null） */
		Integer tailPayDeadline,
		/** 支付窗口起止 epoch 秒（deposit: deposit_start/deposit_end；full: full_start/full_end） */
		Long windowStart,
		Long windowEnd,
		/** 预售规则 + 金额快照 JSON（含每 SKU 价格/数量与节点拆分） */
		String snapshotJson,
		/** 下单幂等键（透传，重复请求返回原结果） */
		String idempotentKey,
		/** 每 SKU 数量（itemId → qty） */
		Map<Long, Integer> qtyByItemId,
		/** 限购：剩余可购（null=不限购） */
		Integer limitRemain,
		/** 会员等级校验是否通过（special_user_only=false 时恒 true） */
		boolean memberQualified,
		/** 快照用会员等级说明（可空） */
		List<String> notes) {
}
