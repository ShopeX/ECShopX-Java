package cn.shopex.ecshopx.goods.search.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SearchIndexSkuDisplayStoreResolverTest {

	@Mock ItemLogisticsStoreEnricher itemLogisticsStoreEnricher;
	@Mock OnlineRuleInventoryService onlineRuleInventoryService;
	@Mock ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	SearchIndexSkuDisplayStoreResolver resolver;

	@BeforeEach
	void setUp() {
		resolver =
				new SearchIndexSkuDisplayStoreResolver(
						itemLogisticsStoreEnricher,
						onlineRuleInventoryService,
						itemsCategoryDistributorIdResolver);
	}

	@Test
	void supplier_combinesLocalAndLogisticsByDocumentDistributor() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(38L)).thenReturn(false);
		Items item = new Items();
		item.setItemId(100L);
		item.setSupplierItemId(282);
		item.setDistributorId(0);
		when(itemLogisticsStoreEnricher.resolveLogisticsAvailable(38L, item)).thenReturn(30);
		when(itemLogisticsStoreEnricher.combineEffectiveStore(38L, 9L, 10, 30)).thenReturn(40);

		assertThat(resolver.resolve(38L, 9L, item, 10L)).isEqualTo(40L);
		verify(onlineRuleInventoryService, never()).mergedSellable(org.mockito.ArgumentMatchers.any(), anyLong(), anyLong(), anyLong());
	}

	@Test
	void standardNonSupplier_usesMergedSellable() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(38L)).thenReturn(true);
		Items item = new Items();
		item.setItemId(100L);
		item.setSupplierItemId(0);
		item.setSupplierId(0);
		EffectiveSource src = new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(38L, 9L, 100L)).thenReturn(src);
		when(onlineRuleInventoryService.mergedSellable(src, 38L, 9L, 100L)).thenReturn(55);

		assertThat(resolver.resolve(38L, 9L, item, 3L)).isEqualTo(55L);
		verify(itemLogisticsStoreEnricher, never()).resolveLogisticsAvailable(anyLong(), org.mockito.ArgumentMatchers.any());
		verify(itemLogisticsStoreEnricher, never()).combineEffectiveStore(anyLong(), anyLong(), anyInt(), anyInt());
	}

	@Test
	void nonStandardLocalStore_fullyFrozenBookIsNotSellable() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(38L)).thenReturn(false);
		Items item = new Items();
		item.setItemId(100L);
		item.setSupplierItemId(0);
		item.setSupplierId(0);
		item.setStore(10);
		item.setStoreFrozen(10);

		assertThat(resolver.resolve(38L, 0L, item, 10L)).isEqualTo(0L);
		verify(onlineRuleInventoryService, never())
				.mergedSellable(org.mockito.ArgumentMatchers.any(), anyLong(), anyLong(), anyLong());
	}

	@Test
	void standardSupplier_usesInventoryRuleIncludingSupplierWarehouse() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(38L)).thenReturn(true);
		Items item = new Items();
		item.setItemId(100L);
		item.setSupplierItemId(282);
		EffectiveSource source = new EffectiveSource(false, true, true, EffectiveSource.SOURCE_GLOBAL);
		when(onlineRuleInventoryService.effectiveSource(38L, 0L, 100L)).thenReturn(source);
		when(onlineRuleInventoryService.mergedSellable(source, 38L, 0L, 100L)).thenReturn(12);

		assertThat(resolver.resolve(38L, 0L, item, 0L)).isEqualTo(12L);
		verify(onlineRuleInventoryService).effectiveSource(38L, 0L, 100L);
	}
}
