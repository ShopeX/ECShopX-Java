package cn.shopex.ecshopx.common.order.normal;

import java.util.Map;

/** 预售下单准备入参（ECX-10797 / F-103）。 */
public record PresaleOrderPrepareParams(
		long companyId,
		long userId,
		long goodsId,
		/** 每 SKU 购买数量（itemId → qty），均须大于 0 */
		Map<Long, Integer> qtyByItemId,
		/** 下单幂等键（可空） */
		String idempotentKey) {
}
