/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.search.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsRelCats;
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
class MybatisSearchIndexSourceLoaderCategoryIdsFromRelCatsTest {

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
	void fetchOne_prefersSalesCategoryIdsFromRelCatsOverItemCategory() {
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
						searchIndexSkuDisplayStoreResolver, org.mockito.Mockito.mock(cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver.class));

		Items anchor = new Items();
		anchor.setItemId(8218L);
		anchor.setCompanyId(141L);
		anchor.setDistributorId(3358);
		anchor.setDefaultItemId(8218L);
		anchor.setItemName("供应商商品A_复制");
		anchor.setItemCategory("6432");
		anchor.setApproveStatus("onsale");
		anchor.setAuditStatus("approved");
		anchor.setPrice(100);
		anchor.setStore(101);

		ItemsRelCats rel = new ItemsRelCats();
		rel.setCompanyId(141L);
		rel.setItemId(8218L);
		rel.setCategoryId(6435L);

		when(itemsMapper.selectOne(any())).thenReturn(anchor);
		when(itemsMapper.selectList(any())).thenReturn(List.of(anchor));
		when(distributorItemsMapper.selectList(any())).thenReturn(List.of());
		when(memberActivityRepository.loadMemberPrices(141L, 8218L, List.of(8218L)))
				.thenReturn(new SearchIndexMemberPriceMaterializer.Buckets(java.util.Map.of(), java.util.Map.of()));
		when(memberActivityRepository.loadActivities(141L, 3358L, List.of(8218L))).thenReturn(List.of());
		when(itemsRelTagsRepository.listRowsByCompanyIdAndItemIdIn(141L, List.of(8218L))).thenReturn(List.of());
		when(itemsRelCatsRepository.listByCompanyIdAndItemId(141L, 8218L)).thenReturn(List.of(rel));

		Optional<SearchIndexSource> doc = loader.fetchOne(141L, 3358L, 8218L);

		assertThat(doc).isPresent();
		assertThat(doc.get().categoryIds()).containsExactly(6435L, 6432L);
	}
}
