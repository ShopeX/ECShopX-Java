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

import cn.shopex.ecshopx.common.port.goods.GoodsSearchIndexShopDeletePort;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class DistributorItemsDeleteService {

	private final DistributorItemsRepository distributorItemsRepository;
	private final GoodsSearchIndexShopDeletePort goodsSearchIndexShopDeletePort;

	public DistributorItemsDeleteService(
			DistributorItemsRepository distributorItemsRepository,
			GoodsSearchIndexShopDeletePort goodsSearchIndexShopDeletePort) {
		this.distributorItemsRepository = distributorItemsRepository;
		this.goodsSearchIndexShopDeletePort = goodsSearchIndexShopDeletePort;
	}

	public void deleteByFilter(long companyId, long distributorId, List<Long> goodsIds) {
		if (goodsIds == null || goodsIds.isEmpty()) {
			return;
		}
		List<DistributorItems> rows =
				distributorItemsRepository.listByCompanyDistributorAndGoodsIds(companyId, distributorId, goodsIds);
		Set<Long> defaultItemIds = distinctDefaultItemIds(rows);
		if (!defaultItemIds.isEmpty()) {
			goodsSearchIndexShopDeletePort.scheduleDelete(companyId, distributorId, defaultItemIds);
		}
		distributorItemsRepository.deleteByCompanyDistributorAndGoodsIds(companyId, distributorId, goodsIds);
	}

	private static Set<Long> distinctDefaultItemIds(List<DistributorItems> rows) {
		LinkedHashSet<Long> out = new LinkedHashSet<>();
		if (rows == null || rows.isEmpty()) {
			return out;
		}
		for (DistributorItems row : rows) {
			if (row == null) {
				continue;
			}
			Long def = row.getDefaultItemId();
			if (def != null && def > 0) {
				out.add(def);
				continue;
			}
			Long itemId = row.getItemId();
			if (itemId != null && itemId > 0) {
				out.add(itemId);
			}
		}
		return out;
	}
}
