package cn.shopex.ecshopx.common.order.normal;

/**
 * 预售下单准备端口（ECX-10797 / F-103）。
 *
 * <p>接口在 common，实现在 goods（读预售配置、校验窗口/会员/限购资格、原子扣减预售库存、
 * 产出台账快照）。窗口未开启/已截止、会员不符、限购不足、库存不足均抛
 * {@code ResourceException}，库存扣减带多 SKU 回滚（AC-004）。
 */
public interface OrderCreatePresalePort {

	/**
	 * 校验并锁定预售额度。
	 *
	 * <p>幂等：同一 idempotentKey 的重复请求由调用方（下单编排）复用原结果；
	 * 库存扣减本身为条件原子更新，重复请求不会二次扣减（幂等键比对在订单层）。
	 */
	PresaleOrderContext preparePresaleOrder(PresaleOrderPrepareParams params);
}
