package cn.shopex.ecshopx.common.goods;

import java.util.Locale;
import java.util.Set;

/**
 * 预售与促销叠加策略（ECX-11325）：仅满减 / 满折可与预售叠品；其余营销类型选品/赠品排斥预售。
 *
 * <p>优惠券不走 marketing_type，由券模块自行决定（本策略不拦）。独立模块（秒杀/套餐/拼团/砍价/限购）
 * 亦不在本集合内，各自入口硬校验。
 */
public final class PresalePromotionStackPolicy {

	/** 可与预售叠加的营销类型（创建选主品时放行）。 */
	public static final Set<String> STACKABLE_MARKETING_TYPES = Set.of("full_minus", "full_discount");

	private PresalePromotionStackPolicy() {}

	/** 主品选品是否允许包含进行中预售商品。 */
	public static boolean allowsStackWithPresale(String marketingType) {
		if (marketingType == null || marketingType.isBlank()) {
			return false;
		}
		return STACKABLE_MARKETING_TYPES.contains(marketingType.trim().toLowerCase(Locale.ROOT));
	}

	/** 主品选品是否必须排斥预售商品。 */
	public static boolean blocksPresaleOnItemSelect(String marketingType) {
		return !allowsStackWithPresale(marketingType);
	}
}
