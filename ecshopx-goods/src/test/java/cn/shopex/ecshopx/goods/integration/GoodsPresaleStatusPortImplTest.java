package cn.shopex.ecshopx.goods.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10977 商品预售状态端口实现。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GoodsPresaleStatusPortImplTest {

	private static final long COMPANY_ID = 1001L;

	@Mock ItemsRepository itemsRepository;

	@Mock GoodsPresaleConfigRepository presaleConfigRepository;

	GoodsPresaleStatusPortImpl port;

	@BeforeEach
	void setUp() {
		port = new GoodsPresaleStatusPortImpl(itemsRepository, presaleConfigRepository);
	}

	private Items sku(long itemId, long goodsId) {
		Items it = new Items();
		it.setItemId(itemId);
		it.setGoodsId(goodsId);
		return it;
	}

	/** 进行中预售商品的 item_id 命中；普通商品不命中。 */
	@Test
	void resolvesActivePresaleItems() {
		when(itemsRepository.listByCompanyAndItemIds(COMPANY_ID, List.of(1L, 2L)))
				.thenReturn(List.of(sku(1L, 10L), sku(2L, 20L)));
		GoodsPresaleConfig active = new GoodsPresaleConfig();
		active.setGoodsId(10L);
		active.setEnabled(true);
		active.setEndStatus("running");
		when(presaleConfigRepository.findActivePresaleGoodsIds(eq(COMPANY_ID), any()))
				.thenReturn(Set.of(10L));

		assertThat(port.activePresaleItemIds(COMPANY_ID, List.of(1L, 2L))).containsExactly(1L);
	}

	/** 空入参返回空集合。 */
	@Test
	void emptyInputReturnsEmpty() {
		assertThat(port.activePresaleItemIds(COMPANY_ID, List.of())).isEmpty();
	}
}
