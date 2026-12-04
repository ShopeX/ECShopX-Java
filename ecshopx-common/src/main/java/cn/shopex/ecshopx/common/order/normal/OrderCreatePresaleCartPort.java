package cn.shopex.ecshopx.common.order.normal;

import java.util.Map;

/**
 * 预售购物车端口（ECX-10797 编排挂载）。
 *
 * <p>接口在 common、实现在 goods（读预售配置）。下单编排接入点：
 * ① 事务前 {@link #checkPresaleCart} 快速失败（窗口/会员/限购）；
 * ② 事务内 {@link #lockPresaleStock} 锁预售额度并产出快照（在 persistOrder 前调用，
 * 普通 store 扣减由 {@code OrderCreateInventoryPortImpl} 按订单 is_presale 跳过）；
 * ③ 普通购物车（无预售商品）三个方法均为无操作/返回 false/null。
 * 口径：预售商品须单独下单（混购拒绝），单商品多 SKU。
 */
public interface OrderCreatePresaleCartPort {

	/** 购物车是否为预售单（含进行中预售商品的购物车）。 */
	boolean isPresaleCart(NormalOrderCreateParams p);

	/**
	 * 首个「进行中」预售商品的 {@code goods_id}；混购/非预售返回 null。
	 *
	 * <p>与 {@link #isPresaleCart} 同口径，供结算 enrich 与储值校验共用。
	 */
	Long firstPresaleGoodsId(NormalOrderCreateParams p);

	/** 事务前快速校验（窗口/会员/限购/单商品），失败抛 ResourceException。 */
	void checkPresaleCart(NormalOrderCreateParams p);

	/** 事务内锁定预售额度并产出快照上下文（重复调用=重复扣减，仅在编排事务内调用一次）。 */
	PresaleOrderContext lockPresaleStock(NormalOrderCreateParams p);

	/** 便捷重载（内部使用）。 */
	Map<Long, Integer> extractQtyByItemId(NormalOrderCreateParams p);
}
