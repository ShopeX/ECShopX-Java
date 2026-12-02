package cn.shopex.ecshopx.goods.mapper.inventoryrule;

import lombok.Data;

/** 覆盖规则适用产品列表行（SQL 锚点 SKU 展示）。 */
@Data
public class InventoryRuleOverrideGoodsRow {

	private Long goodsId;

	/** 锚点 SKU（与 item_name / goods_bn 同源：is_default DESC, item_id ASC）。 */
	private Long itemId;

	private String itemName;

	private String goodsBn;

	/** items.pics JSON 列原始串；出参经 {@link cn.shopex.ecshopx.goods.service.items.GoodsItemsListRowMapper#resolvePicsForListRow} 转数组。 */
	private String pics;
}