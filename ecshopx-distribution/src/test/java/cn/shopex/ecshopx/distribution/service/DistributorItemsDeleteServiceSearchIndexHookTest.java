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

package cn.shopex.ecshopx.distribution.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.goods.GoodsSearchIndexShopDeletePort;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-11751：店铺移除商品后须调度该店搜索索引 DELETE。 */
@ExtendWith(MockitoExtension.class)
class DistributorItemsDeleteServiceSearchIndexHookTest {

	private static final long COMPANY_ID = 38L;
	private static final long DISTRIBUTOR_ID = 3382L;

	@Mock
	private DistributorItemsRepository distributorItemsRepository;
	@Mock
	private GoodsSearchIndexShopDeletePort goodsSearchIndexShopDeletePort;

	private DistributorItemsDeleteService service;

	@BeforeEach
	void setUp() {
		service = new DistributorItemsDeleteService(distributorItemsRepository, goodsSearchIndexShopDeletePort);
	}

	@Test
	void deleteByFilter_schedulesShopSearchDeleteForDistinctDefaultItemIds() {
		DistributorItems skuA = new DistributorItems();
		skuA.setGoodsId(10711L);
		skuA.setItemId(10711L);
		skuA.setDefaultItemId(10711L);
		DistributorItems skuB = new DistributorItems();
		skuB.setGoodsId(10711L);
		skuB.setItemId(10712L);
		skuB.setDefaultItemId(10711L);
		when(distributorItemsRepository.listByCompanyDistributorAndGoodsIds(
						COMPANY_ID, DISTRIBUTOR_ID, List.of(10711L)))
				.thenReturn(List.of(skuA, skuB));

		service.deleteByFilter(COMPANY_ID, DISTRIBUTOR_ID, List.of(10711L));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Collection<Long>> defaultIds = ArgumentCaptor.forClass(Collection.class);
		verify(goodsSearchIndexShopDeletePort)
				.scheduleDelete(eq(COMPANY_ID), eq(DISTRIBUTOR_ID), defaultIds.capture());
		org.assertj.core.api.Assertions.assertThat(defaultIds.getValue()).containsExactly(10711L);
		verify(distributorItemsRepository)
				.deleteByCompanyDistributorAndGoodsIds(COMPANY_ID, DISTRIBUTOR_ID, List.of(10711L));
	}

	@Test
	void deleteByFilter_fallsBackToItemIdWhenDefaultItemIdMissing() {
		DistributorItems row = new DistributorItems();
		row.setGoodsId(200L);
		row.setItemId(201L);
		row.setDefaultItemId(0L);
		when(distributorItemsRepository.listByCompanyDistributorAndGoodsIds(
						COMPANY_ID, DISTRIBUTOR_ID, List.of(200L)))
				.thenReturn(List.of(row));

		service.deleteByFilter(COMPANY_ID, DISTRIBUTOR_ID, List.of(200L));

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Collection<Long>> defaultIds = ArgumentCaptor.forClass(Collection.class);
		verify(goodsSearchIndexShopDeletePort)
				.scheduleDelete(eq(COMPANY_ID), eq(DISTRIBUTOR_ID), defaultIds.capture());
		org.assertj.core.api.Assertions.assertThat(defaultIds.getValue()).containsExactly(201L);
	}

	@Test
	void deleteByFilter_emptyGoodsIds_skipsScheduleAndDelete() {
		service.deleteByFilter(COMPANY_ID, DISTRIBUTOR_ID, List.of());

		verify(goodsSearchIndexShopDeletePort, never()).scheduleDelete(anyLong(), anyLong(), any());
		verify(distributorItemsRepository, never())
				.deleteByCompanyDistributorAndGoodsIds(anyLong(), anyLong(), any());
	}

	@Test
	void deleteByFilter_noMatchingRows_skipsScheduleButStillDeletes() {
		when(distributorItemsRepository.listByCompanyDistributorAndGoodsIds(
						COMPANY_ID, DISTRIBUTOR_ID, List.of(999L)))
				.thenReturn(List.of());

		service.deleteByFilter(COMPANY_ID, DISTRIBUTOR_ID, List.of(999L));

		verify(goodsSearchIndexShopDeletePort, never()).scheduleDelete(anyLong(), anyLong(), any());
		verify(distributorItemsRepository)
				.deleteByCompanyDistributorAndGoodsIds(COMPANY_ID, DISTRIBUTOR_ID, List.of(999L));
	}
}
