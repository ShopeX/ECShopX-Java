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

	/** F-233 AC-003/005：商品已归属其他规则（跨门店也拦截） */
	public static final String ITEM_CONFLICT = "INVENTORY_RULE_ITEM_CONFLICT";

	/** F-233 AC-004：「全部商品」规则与同门店已有覆盖规则冲突 */
	public static final String ALL_ITEMS_CONFLICT = "INVENTORY_RULE_ALL_ITEMS_CONFLICT";

	/** 覆盖规则未指定产品(SPU) */
	public static final String GOODS_EMPTY = "INVENTORY_RULE_GOODS_EMPTY";

	/** 保存防抖：短时间重复提交 */
	public static final String SAVE_DEBOUNCED = "INVENTORY_RULE_SAVE_DEBOUNCED";

	/** @deprecated 使用 {@link #GOODS_EMPTY} */
	@Deprecated
	public static final String ITEM_EMPTY = GOODS_EMPTY;

	/** 覆盖规则未指定门店 */
	public static final String DISTRIBUTOR_EMPTY = "INVENTORY_RULE_DISTRIBUTOR_EMPTY";

	/** 覆盖规则未填写名称 */
	public static final String NAME_EMPTY = "INVENTORY_RULE_NAME_EMPTY";

	/** 商品未同步到所选门店（distribution_distributor_items 无对应行） */
	public static final String ITEM_NOT_SYNCED = "INVENTORY_RULE_ITEM_NOT_SYNCED";

	/** 供应商商品不支持设置库存规则（items.supplier_item_id > 0） */
	public static final String ITEM_SUPPLIER_FORBIDDEN = "INVENTORY_RULE_ITEM_SUPPLIER_FORBIDDEN";

	/** 覆盖规则不存在 */
	public static final String OVERRIDE_NOT_FOUND = "INVENTORY_RULE_OVERRIDE_NOT_FOUND";

	/** 全部商品规则不支持批量移出商品 */
	public static final String ALL_ITEMS_GOODS_REMOVE = "INVENTORY_RULE_ALL_ITEMS_GOODS_REMOVE";

	/** 批量移出未选择任何 ID */
	public static final String REL_REMOVE_IDS_EMPTY = "INVENTORY_RULE_REL_REMOVE_IDS_EMPTY";

	/** 移出后门店不足一条 */
	public static final String REL_MIN_DISTRIBUTOR = "INVENTORY_RULE_REL_MIN_DISTRIBUTOR";

	/** 移出后产品不足一条 */
	public static final String REL_MIN_GOODS = "INVENTORY_RULE_REL_MIN_GOODS";

	/** 所选门店/产品不属于该规则 */
	public static final String REL_NOT_IN_RULE = "INVENTORY_RULE_REL_NOT_IN_RULE";

	/** F-238 AC-003：规则读取或库存服务超时/不可用，禁止用未知库存继续操作 */
	public static final String SERVICE_UNAVAILABLE = "INVENTORY_RULE_SERVICE_UNAVAILABLE";

	private InventoryRuleErrorCodes() {}
}
