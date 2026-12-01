package cn.shopex.ecshopx.goods.mapper.inventoryrule;

import lombok.Data;

/** 覆盖规则参与门店列表行（SQL join 结果）。 */
@Data
public class InventoryRuleOverrideDistributorRow {

	private Long distributorId;

	private String name;

	private String shopCode;

	private String isValid;
}