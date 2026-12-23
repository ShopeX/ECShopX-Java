package cn.shopex.ecshopx.goods.search.sync;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.goods.ItemCompanyIdResolver;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemStoreUpdatedSearchIndexDispatchListenerTest {

	@Mock private ItemCompanyIdResolver itemCompanyIdResolver;
	@Mock private ItemsRepository itemsRepository;
	@Mock private SearchIndexSyncScheduler searchIndexSyncScheduler;
	@Mock private GoodsSearchIndexDirtyFanout goodsSearchIndexDirtyFanout;

	@Test
	void warehouseStoreUpdate_fanoutsAllShopDocuments() {
		ItemStoreUpdatedSearchIndexDispatchListener listener =
				new ItemStoreUpdatedSearchIndexDispatchListener(
						itemCompanyIdResolver, itemsRepository, searchIndexSyncScheduler, goodsSearchIndexDirtyFanout);
		Items row = new Items();
		row.setItemId(16L);
		row.setCompanyId(38L);
		row.setDefaultItemId(16L);
		when(itemCompanyIdResolver.findCompanyIdByItemId(16L)).thenReturn(Optional.of(38L));
		when(itemsRepository.findByItemId(16L)).thenReturn(row);

		listener.onEvent(Map.of("item_id", 16L, "distributor_id", 0L, "store", 9));

		verify(goodsSearchIndexDirtyFanout).scheduleUpsertForDefaultItem(38L, 16L);
		verify(searchIndexSyncScheduler, never()).scheduleUpsert(38L, 0L, 16L);
	}

	@Test
	void shopStoreUpdate_upsertsThatShopDocument() {
		ItemStoreUpdatedSearchIndexDispatchListener listener =
				new ItemStoreUpdatedSearchIndexDispatchListener(
						itemCompanyIdResolver, itemsRepository, searchIndexSyncScheduler, goodsSearchIndexDirtyFanout);
		Items row = new Items();
		row.setItemId(16L);
		row.setCompanyId(38L);
		row.setDefaultItemId(16L);
		when(itemCompanyIdResolver.findCompanyIdByItemId(16L)).thenReturn(Optional.of(38L));
		when(itemsRepository.findByItemId(16L)).thenReturn(row);

		listener.onEvent(Map.of("item_id", 16L, "distributor_id", 129L, "store", 7));

		verify(searchIndexSyncScheduler).scheduleUpsert(38L, 129L, 16L);
		verify(goodsSearchIndexDirtyFanout, never()).scheduleUpsertForDefaultItem(38L, 16L);
	}
}
