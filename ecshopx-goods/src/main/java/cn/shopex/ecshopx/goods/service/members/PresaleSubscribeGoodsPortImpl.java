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

package cn.shopex.ecshopx.goods.service.members;

import cn.shopex.ecshopx.common.goods.PresaleSubscribeGoodsPort;
import cn.shopex.ecshopx.common.goods.PresaleSubscribeWxaDetailLink;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.ItemsListMultiLangApplier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PresaleSubscribeGoodsPortImpl implements PresaleSubscribeGoodsPort {

	private final ItemsRepository itemsRepository;
	private final ItemsListMultiLangApplier itemsListMultiLangApplier;

	public PresaleSubscribeGoodsPortImpl(
			ItemsRepository itemsRepository, ItemsListMultiLangApplier itemsListMultiLangApplier) {
		this.itemsRepository = itemsRepository;
		this.itemsListMultiLangApplier = itemsListMultiLangApplier;
	}

	@Override
	public boolean goodsExists(long companyId, long goodsId) {
		if (goodsId <= 0L) {
			return false;
		}
		return pickDefaultSku(companyId, goodsId) != null;
	}

	@Override
	public String resolveGoodsName(long companyId, long goodsId, String acceptLanguageHeader) {
		Items pick = pickDefaultSku(companyId, goodsId);
		if (pick == null) {
			return "";
		}
		String lang = StringUtils.hasText(acceptLanguageHeader) ? acceptLanguageHeader.trim() : "zh-CN";
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("item_id", pick.getItemId());
		row.put("item_name", pick.getItemName() == null ? "" : pick.getItemName());
		List<Map<String, Object>> rows = new ArrayList<>(1);
		rows.add(row);
		itemsListMultiLangApplier.applyToRows(companyId, lang, rows);
		Object name = rows.get(0).get("item_name");
		return name == null ? "" : String.valueOf(name);
	}

	@Override
	public PresaleSubscribeWxaDetailLink resolveWxaDetailLink(long companyId, long goodsId) {
		Items pick = pickDefaultSku(companyId, goodsId);
		if (pick == null || pick.getItemId() == null || pick.getItemId() <= 0L) {
			return null;
		}
		long detailId = resolveDetailPageItemId(pick);
		if (detailId <= 0L) {
			return null;
		}
		long dtid = pick.getDistributorId() == null ? 0L : Math.max(0L, pick.getDistributorId());
		return new PresaleSubscribeWxaDetailLink(detailId, dtid);
	}

	/** 详情页 query {@code id} 取 {@code default_item_id}，与商品码 / vshop espier-detail 一致。 */
	private static long resolveDetailPageItemId(Items pick) {
		Long defaultItemId = pick.getDefaultItemId();
		if (defaultItemId != null && defaultItemId > 0L) {
			return defaultItemId;
		}
		return pick.getItemId();
	}

	private Items pickDefaultSku(long companyId, long goodsId) {
		if (goodsId <= 0L) {
			return null;
		}
		List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
		if (skus == null || skus.isEmpty()) {
			return null;
		}
		Items pick = skus.get(0);
		for (Items sku : skus) {
			if (Boolean.TRUE.equals(sku.getIsDefault())) {
				return sku;
			}
		}
		return pick;
	}
}
