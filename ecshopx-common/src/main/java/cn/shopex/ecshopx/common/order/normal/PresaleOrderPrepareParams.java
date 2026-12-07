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
		String idempotentKey,
		/** 云店下单门店 ID；BBC（platform）为 0 */
		long distributorId) {

	public PresaleOrderPrepareParams(
			long companyId,
			long userId,
			long goodsId,
			Map<Long, Integer> qtyByItemId,
			String idempotentKey) {
		this(companyId, userId, goodsId, qtyByItemId, idempotentKey, 0L);
	}
}
