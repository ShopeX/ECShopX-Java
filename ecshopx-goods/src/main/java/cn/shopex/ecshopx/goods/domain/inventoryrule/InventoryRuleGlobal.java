package cn.shopex.ecshopx.goods.domain.inventoryrule;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 店铺全局库存来源规则（ECX-11182/F-232，ECX-11183）。
 *
 * <p>每家公司一条（{@code uk_inventory_rule_global_company}），重复保存按店铺 + {@code config_version}
 * 幂等；行不存在时由服务层返回 PRD 约定默认值并标记「未自定义」。
 *
 * <p>库存来源术语映射：门店库存 = {@code distribution_distributor_items}，仓库库存 = {@code items}（总部/云仓）。
 * 线下优先级固定「门店→仓库」（{@code offline_priority} 恒为 {@code store_first}，落库冗余便于消费端统一取值）。
 */
@Data
@MpTable(
		value = "inventory_rule_global",
		comment = "店铺全局库存来源规则",
		uniqueIndexes = {@MpIndex(name = "uk_inventory_rule_global_company", columns = {"company_id"})})
public class InventoryRuleGlobal {

	public static final String PRIORITY_STORE_FIRST = "store_first";

	public static final String PRIORITY_WAREHOUSE_FIRST = "warehouse_first";

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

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

	/** 线下门店库存启用：恒为 true，不可关闭（F-232 AC-004） */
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

	/** 乐观锁版本，保存成功 +1 */
	@MpField(value = "config_version", columnType = "bigint", comment = "乐观锁版本", defaultValue = "1")
	private Long configVersion = 1L;

	@MpField(value = "created", columnType = "integer")
	private Integer created;

	@MpField(value = "updated", columnType = "integer", nullable = true)
	private Integer updated;
}
