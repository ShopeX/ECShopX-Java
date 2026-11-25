package cn.shopex.ecshopx.common.goods;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** ECX-11325：预售促销叠加白/黑名单。 */
class PresalePromotionStackPolicyTest {

	@Test
	void stackableTypesAllowPresale() {
		assertThat(PresalePromotionStackPolicy.allowsStackWithPresale("full_minus")).isTrue();
		assertThat(PresalePromotionStackPolicy.allowsStackWithPresale("full_discount")).isTrue();
		assertThat(PresalePromotionStackPolicy.allowsStackWithPresale("FULL_MINUS")).isTrue();
	}

	@Test
	void blockedTypesRejectPresaleOnItemSelect() {
		assertThat(PresalePromotionStackPolicy.blocksPresaleOnItemSelect("full_gift")).isTrue();
		assertThat(PresalePromotionStackPolicy.blocksPresaleOnItemSelect("self_select")).isTrue();
		assertThat(PresalePromotionStackPolicy.blocksPresaleOnItemSelect("plus_price_buy")).isTrue();
		assertThat(PresalePromotionStackPolicy.blocksPresaleOnItemSelect("member_preference")).isTrue();
		assertThat(PresalePromotionStackPolicy.blocksPresaleOnItemSelect(null)).isTrue();
		assertThat(PresalePromotionStackPolicy.blocksPresaleOnItemSelect("")).isTrue();
	}
}
