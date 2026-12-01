package cn.shopex.ecshopx.goods.mapper.inventoryrule;

import lombok.Data;

/** 覆盖规则适用产品列表行（SQL 锚点 SKU 展示）。 */
@Data
public class InventoryRuleOverrideGoodsRow {

	private Long goodsId;

	private String itemName;

	private String goodsBn;
}