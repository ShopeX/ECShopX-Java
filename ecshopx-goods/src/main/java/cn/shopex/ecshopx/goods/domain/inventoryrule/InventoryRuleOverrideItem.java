package cn.shopex.ecshopx.goods.domain.inventoryrule;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 门店+商品库存规则的商品关联（ECX-11182/F-233，ECX-11185）。
 *
 * <p>`uk(company_id, item_id)`：同一商品同一时间只能归属一个覆盖规则，跨门店不放宽
 * （F-233 AC-003/005）——数据库层兜底，应用层保存前另做「设置重复」校验。
 */
@Data
@MpTable(
		value = "inventory_rule_override_item",
		comment = "门店+商品库存规则商品关联",
		uniqueIndexes = {@MpIndex(name = "uk_inventory_rule_override_item", columns = {"company_id", "item_id"})},
		indexes = {@MpIndex(name = "ix_inventory_rule_override_item_rule", columns = {"rule_id"})})
public class InventoryRuleOverrideItem {

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(value = "rule_id", columnType = "bigint", comment = "规则头ID")
	private Long ruleId;

	@MpField(value = "item_id", columnType = "bigint", comment = "商品SKU ID(items.item_id)")
	private Long itemId;

	@MpField(value = "created", columnType = "integer")
	private Integer created;
}
