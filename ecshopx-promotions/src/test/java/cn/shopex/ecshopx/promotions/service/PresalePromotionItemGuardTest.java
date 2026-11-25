package cn.shopex.ecshopx.promotions.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.GoodsPresaleStatusPort;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-11325：促销选品预售硬校验。 */
@ExtendWith(MockitoExtension.class)
class PresalePromotionItemGuardTest {

	@Mock GoodsPresaleStatusPort goodsPresaleStatusPort;

	PresalePromotionItemGuard guard;

	@BeforeEach
	void setUp() {
		guard = new PresalePromotionItemGuard(goodsPresaleStatusPort);
	}

	@Test
	void rejectsWhenActivePresaleItemPresent() {
		when(goodsPresaleStatusPort.activePresaleItemIds(eq(1L), eq(List.of(10L, 20L))))
				.thenReturn(Set.of(20L));
		assertThatThrownBy(() -> guard.assertNoActivePresaleItems(1L, List.of(10L, 20L), "预售商品不可加入该促销活动"))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("预售商品不可加入该促销活动");
	}

	@Test
	void allowsWhenNoActivePresale() {
		when(goodsPresaleStatusPort.activePresaleItemIds(eq(1L), eq(List.of(10L)))).thenReturn(Set.of());
		assertThatCode(() -> guard.assertNoActivePresaleItems(1L, List.of(10L), "x")).doesNotThrowAnyException();
	}

	@Test
	void skipsEmptyItemIds() {
		assertThatCode(() -> guard.assertNoActivePresaleItems(1L, List.of(), "x")).doesNotThrowAnyException();
	}
}
