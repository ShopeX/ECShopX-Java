package cn.shopex.ecshopx.goods.service.items;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.search.sync.GoodsSearchIndexDirtyFanout;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SupplierStoreSearchIndexFanoutTest {

	@Mock ItemsRepository itemsRepository;
	@Mock GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;

	SupplierStoreSearchIndexFanout fanout;

	@BeforeEach
	void setUp() {
		fanout = new SupplierStoreSearchIndexFanout(itemsRepository, goodsSearchIndexDirtyFanout);
	}

	@Test
	void scheduleForSupplierItemIds_fansOutDistinctDefaultItemIds() {
		Items a = new Items();
		a.setItemId(1001L);
		a.setDefaultItemId(2001L);
		Items b = new Items();
		b.setItemId(1002L);
		b.setDefaultItemId(2001L);
		Items c = new Items();
		c.setItemId(1003L);
		c.setDefaultItemId(2003L);
		when(itemsRepository.listByCompanyIdAndSupplierItemIds(38L, List.of(282L, 283L)))
				.thenReturn(List.of(a, b, c));

		fanout.scheduleForSupplierItemIds(38L, List.of(282L, 283L));

		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(38L, 2001L);
		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(38L, 2003L);
	}

	@Test
	void scheduleForSupplierItemIds_skipsEmpty() {
		fanout.scheduleForSupplierItemIds(38L, List.of());
		verifyNoInteractions(itemsRepository, goodsSearchIndexDirtyFanout);
	}
}
