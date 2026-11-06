package cn.shopex.ecshopx.common.order.normal;

/**
 * 预售限购已购数量统计端口（ECX-10797 / F-103，2026-11-05 拍板口径）。
 *
 * <p>同一用户在该 SPU 全部 SKU 的预售订单数量合计；「已支付定金及以后」计入
 * （deposit/full 节点 PAYED）；取消/交易关闭不计；售后退款不回退。
 * 接口在 common、实现在 orders（订单表归属 orders 模块）。
 */
public interface PresalePurchasedQtyPort {

	/** 返回该用户在该商品（SPU）已支付定金及以后的预售购买数量合计。 */
	long purchasedQtyAfterDepositPaid(long companyId, long userId, long goodsId);
}
