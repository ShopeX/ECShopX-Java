package cn.shopex.ecshopx.orders.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 预售限购已购数量统计（ECX-10797 / F-103，2026-11-05 拍板口径）。 */
@Mapper
public interface OrdersPresalePurchasedQtyMapper {

	/**
	 * 同一用户在该 SPU 全部 SKU 的预售订单数量合计，「已支付定金及以后」计入：
	 * 订单为预售单且 deposit 或 full 节点已付；取消/交易关闭不计（canceled/close 过滤）。
	 * 售后退款不回退计数（无退款过滤，按拍板口径）。
	 */
	@Select("""
			SELECT COALESCE(SUM(oti.num), 0)
			FROM orders_normal_orders o
			JOIN orders_normal_orders_items oti ON oti.order_id = o.order_id
			JOIN orders_presale_payment_node n ON n.order_id = o.order_id
				AND n.node_type IN ('deposit', 'full')
				AND n.pay_status = 'PAYED'
			WHERE o.company_id = #{companyId}
			  AND o.user_id = #{userId}
			  AND o.is_presale = 1
			  AND o.order_class = 'normal'
			  AND oti.goods_id = #{goodsId}
			  AND o.cancel_status <> 'SUCCESS'
			  AND o.order_status <> 'CANCEL'
			""")
	long sumPurchasedQty(@Param("companyId") long companyId,
			@Param("userId") long userId,
			@Param("goodsId") long goodsId);
}
