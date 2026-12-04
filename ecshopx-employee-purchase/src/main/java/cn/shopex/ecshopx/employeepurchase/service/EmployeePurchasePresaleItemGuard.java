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

package cn.shopex.ecshopx.employeepurchase.service;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.goods.GoodsPresaleStatusPort;
import cn.shopex.ecshopx.goods.domain.Items;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 员工内购写路径预售商品校验（口径同 F-211 / {@link GoodsPresaleStatusPort}：进行中预售不可加入）。
 */
@Service
public class EmployeePurchasePresaleItemGuard {

	public static final String MESSAGE = "预售商品不可加入内购活动";

	private final GoodsPresaleStatusPort goodsPresaleStatusPort;

	public EmployeePurchasePresaleItemGuard(GoodsPresaleStatusPort goodsPresaleStatusPort) {
		this.goodsPresaleStatusPort = goodsPresaleStatusPort;
	}

	/** 导入单行：进行中预售 SKU 拒绝。 */
	public void assertNotActivePresale(long companyId, long itemId) {
		Set<Long> presale =
				goodsPresaleStatusPort.activePresaleItemIds(companyId, List.of(itemId));
		if (presale != null && presale.contains(itemId)) {
			throw new BadRequestException(MESSAGE);
		}
	}

	/** 批量添加：剔除进行中预售 SKU，不抛错。 */
	public List<Items> withoutActivePresale(long companyId, List<Items> itemRows) {
		if (itemRows == null || itemRows.isEmpty()) {
			return List.of();
		}
		List<Long> itemIds = new ArrayList<>();
		for (Items row : itemRows) {
			if (row.getItemId() != null) {
				itemIds.add(row.getItemId());
			}
		}
		if (itemIds.isEmpty()) {
			return List.of();
		}
		Set<Long> presale = goodsPresaleStatusPort.activePresaleItemIds(companyId, itemIds);
		if (presale == null || presale.isEmpty()) {
			return itemRows;
		}
		List<Items> kept = new ArrayList<>();
		for (Items row : itemRows) {
			Long iid = row.getItemId();
			if (iid == null || !presale.contains(iid)) {
				kept.add(row);
			}
		}
		return kept;
	}
}