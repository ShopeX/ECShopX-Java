package cn.shopex.ecshopx.goods.search.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.SearchIndexSourceMapper;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsTagsRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MybatisSearchIndexSourceLoaderPresaleAvailableTest {

	@Mock private SearchIndexSourceMapper searchIndexSourceMapper;
	@Mock private ItemsMapper itemsMapper;
	@Mock private DistributorItemsMapper distributorItemsMapper;
	@Mock private SearchIndexMemberActivityRepository memberActivityRepository;
	@Mock private ItemsRelTagsRepository itemsRelTagsRepository;
	@Mock private ItemsTagsRepository itemsTagsRepository;
	@Mock private ItemsRelCatsRepository itemsRelCatsRepository;
	@Mock private cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository goodsPresaleConfigRepository;
	@Mock private SearchIndexSkuDisplayStoreResolver searchIndexSkuDisplayStoreResolver;

	@Test
	void fetchOne_presaleStockTotalUsesAvailableNotBook() {
		MybatisSearchIndexSourceLoader loader =
				new MybatisSearchIndexSourceLoader(
						searchIndexSourceMapper,
						itemsMapper,
						distributorItemsMapper,
						memberActivityRepository,
						itemsRelTagsRepository,
						itemsTagsRepository,
						itemsRelCatsRepository,
						goodsPresaleConfigRepository,
						searchIndexSkuDisplayStoreResolver,
						org.mockito.Mockito.mock(
								cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver.class));

		Items anchor = new Items();
		anchor.setItemId(16L);
		anchor.setCompanyId(38L);
		anchor.setGoodsId(9L);
		anchor.setDefaultItemId(16L);
		anchor.setItemName("presale sku");
		anchor.setApproveStatus("onsale");
		anchor.setAuditStatus("approved");
		anchor.setPrice(100);
		anchor.setStore(10);
		anchor.setPresaleStock(10);
		anchor.setPresaleStockFrozen(3);

		when(itemsMapper.selectOne(any())).thenReturn(anchor);
		when(itemsMapper.selectList(any())).thenReturn(List.of(anchor));
		when(memberActivityRepository.loadMemberPrices(38L, 16L, List.of(16L)))
				.thenReturn(new SearchIndexMemberPriceMaterializer.Buckets(java.util.Map.of(), java.util.Map.of()));
		when(memberActivityRepository.loadActivities(38L, 0L, List.of(16L))).thenReturn(List.of());
		when(itemsRelTagsRepository.listRowsByCompanyIdAndItemIdIn(38L, List.of(16L))).thenReturn(List.of());
		when(itemsRelCatsRepository.listByCompanyIdAndItemId(38L, 16L)).thenReturn(List.of());

		Optional<SearchIndexSource> doc = loader.fetchOne(38L, 0L, 16L);

		assertThat(doc).isPresent();
		assertThat(doc.get().presaleStockTotal()).isEqualTo(7L);
	}
}
