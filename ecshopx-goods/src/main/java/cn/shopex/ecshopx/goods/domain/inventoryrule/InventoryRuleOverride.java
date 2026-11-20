package cn.shopex.ecshopx.goods.domain.inventoryrule;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 门店+商品库存覆盖规则头（ECX-11182/F-233，ECX-11185）。
 *
 * <p>字段语义与 {@link InventoryRuleGlobal} 一致（PRD：选择自定义时复用全局规则字段）。
 * 门店关联见 {@link InventoryRuleOverrideDistributor}（无跨规则唯一约束），商品关联见
 * {@link InventoryRuleOverrideItem}（`uk(company_id, item_id)` 商品维度唯一）。
 * 「全部商品」规则与任何已有覆盖规则互斥（AC-004）。
 */
@Data
@MpTable(
		value = "inventory_rule_override",
		comment = "门店+商品库存覆盖规则头",
		indexes = {@MpIndex(name = "ix_inventory_rule_override_company", columns = {"company_id"})})
public class InventoryRuleOverride {

	public static final String PRIORITY_STORE_FIRST = "store_first";

	public static final String PRIORITY_WAREHOUSE_FIRST = "warehouse_first";

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	/** 是否全部商品规则：与任何已有覆盖规则互斥（AC-004），同公司最多 1 条 */
	@MpField(value = "is_all_items", columnType = "boolean", comment = "是否全部商品规则", defaultValue = "False")
	private Boolean isAllItems = false;

	/** 线上门店库存启用（云店），默认开 */
	@MpField(value = "online_store_enabled", columnType = "boolean", comment = "线上门店库存启用(云店)", defaultValue = "True")
	private Boolean onlineStoreEnabled = true;

	/** 线上仓库库存启用（总部/云仓），默认关 */
	@MpField(value = "online_warehouse_enabled", columnType = "boolean", comment = "线上仓库库存启用(总部/云仓)", defaultValue = "False")
	private Boolean onlineWarehouseEnabled = false;

	/** 线上扣减优先级：双来源时必为 store_first/warehouse_first，单来源时为 NULL */
	@MpField(
			value = "online_priority",
			columnType = "string",
			length = 15,
			nullable = true,
			comment = "线上扣减优先级 store_first/warehouse_first(单来源时为NULL)")
	private String onlinePriority;

	/** 线下门店库存启用：恒为 true，不可关闭（F-232 AC-004 同口径） */
	@MpField(value = "offline_store_enabled", columnType = "boolean", comment = "线下门店库存启用(恒为1不可关闭)", defaultValue = "True")
	private Boolean offlineStoreEnabled = true;

	/** 线下仓库库存启用：默认关，可由店铺管理员开启 */
	@MpField(value = "offline_warehouse_enabled", columnType = "boolean", comment = "线下仓库库存启用", defaultValue = "False")
	private Boolean offlineWarehouseEnabled = false;

	/** 线下扣减优先级：固定门店→仓库，落库冗余供消费端统一取值 */
	@MpField(
			value = "offline_priority",
			columnType = "string",
			length = 15,
			comment = "线下扣减优先级,固定 store_first=门店→仓库",
			defaultValue = "store_first")
	private String offlinePriority = PRIORITY_STORE_FIRST;

	/** 乐观锁版本（规则粒度，F-233 AC-007），保存成功 +1 */
	@MpField(value = "config_version", columnType = "bigint", comment = "乐观锁版本", defaultValue = "1")
	private Long configVersion = 1L;

	@MpField(value = "created", columnType = "integer")
	private Integer created;

	@MpField(value = "updated", columnType = "integer", nullable = true)
	private Integer updated;
}
