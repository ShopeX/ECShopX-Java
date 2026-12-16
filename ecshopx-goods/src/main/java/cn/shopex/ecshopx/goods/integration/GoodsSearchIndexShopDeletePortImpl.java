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

import cn.shopex.ecshopx.common.port.goods.GoodsSearchIndexShopDeletePort;
import cn.shopex.ecshopx.goods.search.sync.SearchIndexSyncScheduler;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
public class GoodsSearchIndexShopDeletePortImpl implements GoodsSearchIndexShopDeletePort {

	private final SearchIndexSyncScheduler searchIndexSyncScheduler;

	public GoodsSearchIndexShopDeletePortImpl(SearchIndexSyncScheduler searchIndexSyncScheduler) {
		this.searchIndexSyncScheduler = searchIndexSyncScheduler;
	}

	@Override
	public void scheduleDelete(long companyId, long distributorId, Collection<Long> defaultItemIds) {
		if (companyId <= 0 || distributorId <= 0 || CollectionUtils.isEmpty(defaultItemIds)) {
			return;
		}
		Set<Long> distinct = new LinkedHashSet<>();
		for (Long id : defaultItemIds) {
			if (id != null && id > 0) {
				distinct.add(id);
			}
		}
		for (long defaultItemId : distinct) {
			searchIndexSyncScheduler.scheduleDelete(companyId, distributorId, defaultItemId);
		}
	}
}
