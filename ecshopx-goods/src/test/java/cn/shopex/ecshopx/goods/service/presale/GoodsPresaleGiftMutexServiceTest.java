package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.promotions.service.ItemCreatePromotionGuardService;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10835 / F-210 预售 × 赠品互斥服务。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GoodsPresaleGiftMutexServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;

	@Mock GoodsPresaleConfigRepository presaleConfigRepository;

	@Mock ItemsRepository itemsRepository;

	@Mock ItemCreatePromotionGuardService promotionGuardService;

	GoodsPresaleGiftMutexService service;

	@BeforeEach
	void setUp() {
		service = new GoodsPresaleGiftMutexService(presaleConfigRepository, itemsRepository, promotionGuardService);
	}

	private Items sku(boolean gift) {
		Items it = new Items();
		it.setItemId(3001L);
		it.setIsGift(gift);
		return it;
	}

	/** F-210 AC-001：SKU 赠品标记开启时拒绝开预售。 */
	@Test
	void enablePresaleRejectedWhenGiftFlagOn() {
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(false), sku(true)));

		assertThatThrownBy(() -> service.assertCanEnablePresale(COMPANY_ID, GOODS_ID))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("当前商品已开启赠品");
	}

	/** F-210（摸底 §15.2）：被未结束满赠活动引用时拒绝开预售；无引用时放行。 */
	@Test
	void enablePresaleRejectedWhenActiveFullGiftRef() {
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(false)));
		when(promotionGuardService.hasActiveFullGiftBinding(eq(COMPANY_ID), anyList(), anyInt()))
				.thenReturn(true);
		assertThatThrownBy(() -> service.assertCanEnablePresale(COMPANY_ID, GOODS_ID))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("请先关闭赠品");

		when(promotionGuardService.hasActiveFullGiftBinding(eq(COMPANY_ID), anyList(), anyInt()))
				.thenReturn(false);
		assertThatCode(() -> service.assertCanEnablePresale(COMPANY_ID, GOODS_ID)).doesNotThrowAnyException();
	}

	/** ECX-11325：非满赠黑名单促销引用时开预售硬拒绝。 */
	@Test
	void enablePresaleRejectedWhenBlockedPromotionBinding() {
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(false)));
		when(promotionGuardService.hasActiveFullGiftBinding(eq(COMPANY_ID), anyList(), anyInt()))
				.thenReturn(false);
		org.mockito.Mockito.doThrow(new ResourceException("当前商品仍在促销活动中，请先移出后再开启预售"))
				.when(promotionGuardService)
				.assertNoBlockingPromotionsForEnablePresale(eq(COMPANY_ID), anyList(), anyList(), anyInt());

		assertThatThrownBy(() -> service.assertCanEnablePresale(COMPANY_ID, GOODS_ID))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("仍在促销活动中");
	}

	/** F-210 AC-002/003：预售进行中时开启赠品被拒绝；未开预售时放行。 */
	@Test
	void enableGiftRejectedWhenPresaleActive() {
		when(presaleConfigRepository.findActivePresaleGoodsIds(eq(COMPANY_ID), any()))
				.thenReturn(Set.of(GOODS_ID));
		assertThatThrownBy(() -> service.assertCanEnableGift(COMPANY_ID, GOODS_ID))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("预售商品不支持设置为赠品");

		when(presaleConfigRepository.findActivePresaleGoodsIds(eq(COMPANY_ID), any()))
				.thenReturn(Set.of());
		assertThatCode(() -> service.assertCanEnableGift(COMPANY_ID, GOODS_ID)).doesNotThrowAnyException();
	}
}
