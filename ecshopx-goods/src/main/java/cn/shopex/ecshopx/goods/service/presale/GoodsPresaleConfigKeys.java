package cn.shopex.ecshopx.goods.service.presale;

/** goods_presale_config 保存 payload 的键常量（ECX-10814）。 */
public final class GoodsPresaleConfigKeys {

	private GoodsPresaleConfigKeys() {
	}

	public static final String ENABLED = "enabled";
	public static final String PRESALE_TYPE = "presale_type";
	public static final String PRESALE_TYPE_FULL = "full";
	public static final String PRESALE_TYPE_DEPOSIT = "deposit";
	public static final String DEPOSIT_MODE = "deposit_mode";
	public static final String DEPOSIT_MODE_RATIO = "ratio";
	public static final String DEPOSIT_MODE_AMOUNT = "amount";
	public static final String DEPOSIT_RATIO = "deposit_ratio";
	public static final String DEPOSIT_AMOUNT = "deposit_amount";
	public static final String DEPOSIT_REFUNDABLE = "deposit_refundable";
	public static final String DEPOSIT_START = "deposit_start";
	public static final String DEPOSIT_END = "deposit_end";
	public static final String TAIL_START = "tail_start";
	public static final String TAIL_END = "tail_end";
	public static final String FULL_START = "full_start";
	public static final String FULL_END = "full_end";
	public static final String END_ACTION = "end_action";
	public static final String SHIP_RULE = "ship_rule";
	public static final String SHIP_RULE_SPECIFIED_DATE = "specified_date";
	public static final String SHIP_RULE_TAIL_DAYS = "tail_days";
	public static final String SHIP_DATE = "ship_date";
	public static final String SHIP_DAYS = "ship_days";
	public static final String LIMIT_ENABLED = "limit_enabled";
	public static final String LIMIT_NUM = "limit_num";
	public static final String SPECIAL_USER_ONLY = "special_user_only";
	public static final String GRADE_IDS = "grade_ids";
	public static final String CONFIRM_REMOVE_FROM_LIMIT_ACTIVITIES = "confirm_remove_from_limit_activities";
}
