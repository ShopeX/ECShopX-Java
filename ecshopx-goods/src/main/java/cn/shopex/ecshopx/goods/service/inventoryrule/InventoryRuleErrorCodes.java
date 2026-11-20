package cn.shopex.ecshopx.goods.service.inventoryrule;

/** 库存规则稳定错误码（ECX-11182/F-232，ECX-11183） */
public final class InventoryRuleErrorCodes {

	/** F-232 AC-002：线上未选择任何库存来源 */
	public static final String ONLINE_SOURCE_REQUIRED = "INVENTORY_RULE_ONLINE_SOURCE_REQUIRED";

	/** F-232 AC-003：线上双来源但未选择扣减优先级 */
	public static final String ONLINE_PRIORITY_REQUIRED = "INVENTORY_RULE_ONLINE_PRIORITY_REQUIRED";

	/** 线上扣减优先级取值非法 */
	public static final String ONLINE_PRIORITY_INVALID = "INVENTORY_RULE_ONLINE_PRIORITY_INVALID";

	/** 并发保存版本冲突：服务端保留最新规则，客户端刷新后重试 */
	public static final String CONFIG_VERSION_CONFLICT = "INVENTORY_RULE_CONFIG_VERSION_CONFLICT";

	/** 更新缺少 config_version */
	public static final String CONFIG_VERSION_REQUIRED = "INVENTORY_RULE_CONFIG_VERSION_REQUIRED";

	private InventoryRuleErrorCodes() {}
}
