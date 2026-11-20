package cn.shopex.ecshopx.goods.domain.inventoryrule;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 门店+商品库存规则的门店关联（ECX-11182/F-233，ECX-11185）。
 *
 * <p>门店可重复出现在多个规则中（F-233：不做数量或唯一性限制），唯一键只落在
 * `uk(rule_id, distributor_id)` 防同规则重复；规则只影响其关联的（门店， 商品）对。
 */
@Data
@MpTable(
		value = "inventory_rule_override_distributor",
		comment = "门店+商品库存规则门店关联",
		uniqueIndexes = {@MpIndex(name = "uk_inventory_rule_override_distributor", columns = {"rule_id", "distributor_id"})},
		indexes = {@MpIndex(name = "ix_inventory_rule_override_dist", columns = {"company_id", "distributor_id"})})
public class InventoryRuleOverrideDistributor {

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(value = "rule_id", columnType = "bigint", comment = "规则头ID")
	private Long ruleId;

	@MpField(value = "distributor_id", columnType = "bigint", comment = "门店ID")
	private Long distributorId;

	@MpField(value = "created", columnType = "integer")
	private Integer created;
}
