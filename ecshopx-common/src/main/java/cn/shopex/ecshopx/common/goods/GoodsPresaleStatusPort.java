package cn.shopex.ecshopx.common.goods;

import java.util.Collection;
import java.util.Set;

/**
 * 商品预售状态查询端口（ECX-10977 / F-211，§5.1 设计：promotions/espier 侧拦截用）。
 *
 * <p>接口在 common、实现在 goods（查 goods_presale_config）。进行中预售口径 =
 * enabled=1 且 end_status != ended（与推荐/赠品互斥一致）。
 */
public interface GoodsPresaleStatusPort {

	/** 返回 itemIds 中处于进行中预售的商品 item_id 集合。 */
	Set<Long> activePresaleItemIds(long companyId, Collection<Long> itemIds);
}
