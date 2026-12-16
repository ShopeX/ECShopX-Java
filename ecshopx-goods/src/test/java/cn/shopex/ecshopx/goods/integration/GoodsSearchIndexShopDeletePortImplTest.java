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

package cn.shopex.ecshopx.goods.integration;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.goods.search.sync.SearchIndexSyncScheduler;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GoodsSearchIndexShopDeletePortImplTest {

	@Mock
	private SearchIndexSyncScheduler searchIndexSyncScheduler;

	private GoodsSearchIndexShopDeletePortImpl port;

	@BeforeEach
	void setUp() {
		port = new GoodsSearchIndexShopDeletePortImpl(searchIndexSyncScheduler);
	}

	@Test
	void scheduleDelete_forwardsDistinctPositiveDefaultItemIds() {
		port.scheduleDelete(38L, 3382L, Arrays.asList(10711L, 10711L, 0L, null));

		verify(searchIndexSyncScheduler).scheduleDelete(38L, 3382L, 10711L);
	}

	@Test
	void scheduleDelete_skipsWhenDistributorIdNonPositive() {
		port.scheduleDelete(38L, 0L, List.of(10711L));

		verify(searchIndexSyncScheduler, never()).scheduleDelete(38L, 0L, 10711L);
	}
}
