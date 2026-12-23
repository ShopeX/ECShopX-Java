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

package cn.shopex.ecshopx.goods.service.cart.wxapp;

import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.distributor.DistributorItemSkuInfoForStoreService;
import cn.shopex.ecshopx.goods.service.distributor.DistributorSupplierPlatformCommercialPolicy;
import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 结算购物车行店铺库存/门店价覆盖：
 * 门店销售价一律读 {@code distributor_items.price}；
 * standard：{@code is_total_store=false} 时店存/logistics_store 分开展示；platform 不读铺货表 {@code is_total_store}。
 */
@Service
public class CheckoutCartDistributorStoreOverlayService {

	private final DistributorItemSkuInfoForStoreService distributorItemSkuInfoForStoreService;
	private final ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	private final OnlineRuleInventoryService onlineRuleInventoryService;

	public CheckoutCartDistributorStoreOverlayService(
			DistributorItemSkuInfoForStoreService distributorItemSkuInfoForStoreService,
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver,
			OnlineRuleInventoryService onlineRuleInventoryService) {
		this.distributorItemSkuInfoForStoreService = distributorItemSkuInfoForStoreService;
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
		this.onlineRuleInventoryService = onlineRuleInventoryService;
	}

	public void applyForLines(
			long companyId,
			String shopType,
			List<Map<String, Object>> lines,
			Map<Long, Map<String, Object>> skuByItem) {
		if (lines == null || lines.isEmpty() || companyId <= 0L) {
			return;
		}
		String st = shopType == null ? "" : shopType.trim();
		if (!"distributor".equals(st) && !"drug".equals(st)) {
			return;
		}
		for (Map<String, Object> line : lines) {
			long shopId = longVal(line.get("shop_id"), 0L);
			long itemId = longVal(line.get("item_id"), 0L);
			if (shopId <= 0L || itemId <= 0L) {
				continue;
			}
			Map<String, Object> sku = skuByItem != null ? skuByItem.get(itemId) : null;
			applyOne(companyId, shopId, itemId, line, sku, false);
		}
	}

	/**
	 * 满赠/加价购等已加载的平台 SKU map：按店铺关联叠店仓（与结算主品 {@link #applyForLines} 规则一致）。
	 * {@code distributorId&lt;=0} 或无关联行时不改写。缺 {@code approve_status} 时仍写入 {@code logistics_store}。
	 */
	public void applyForSkuMaps(long companyId, long distributorId, List<Map<String, Object>> skuMaps) {
		if (skuMaps == null || skuMaps.isEmpty() || companyId <= 0L || distributorId <= 0L) {
			return;
		}
		for (Map<String, Object> row : skuMaps) {
			if (row == null) {
				continue;
			}
			long itemId = longVal(row.get("item_id"), 0L);
			if (itemId <= 0L) {
				continue;
			}
			applyOne(companyId, distributorId, itemId, row, null, true);
		}
	}

	private void applyOne(
			long companyId,
			long distributorId,
			long itemId,
			Map<String, Object> target,
			Map<String, Object> skuFallback,
			boolean writeLogisticsWhenApproveMissing) {
		DistributorItems di = distributorItemSkuInfoForStoreService.findRow(companyId, itemId, distributorId);
		if (di == null) {
			return;
		}
		boolean ruleConsumer = itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(companyId);
		if (ruleConsumer) {
			applyRuleConsumerOverlay(
					companyId, distributorId, itemId, target, skuFallback, di, writeLogisticsWhenApproveMissing);
			return;
		}
		if (itemsCategoryDistributorIdResolver.isBbcPlatformMenuType(companyId)) {
			applyPlatformOverlay(target, di);
			return;
		}
		boolean supplierSku =
				DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(target)
						|| DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(skuFallback);
		boolean totalStore = Boolean.TRUE.equals(di.getIsTotalStore());
		target.put("is_total_store", totalStore);
		if (!supplierSku && di.getPrice() != null && di.getPrice() > 0L) {
			target.put("price", di.getPrice().intValue());
		}
		if (Boolean.TRUE.equals(target.get("is_presale"))) {
			applyPresaleDisplayStore(target, skuFallback);
			return;
		}
		if (totalStore || supplierSku) {
			return;
		}
		int platformStore =
				skuFallback != null ? intVal(skuFallback.get("store"), 0) : intVal(target.get("store"), 0);
		String approve = stringVal(target.get("approve_status"));
		if (!StringUtils.hasText(approve) && skuFallback != null) {
			approve = stringVal(skuFallback.get("approve_status"));
		}
		boolean writeLogistics =
				"onsale".equals(approve)
						|| "offline_sale".equals(approve)
						|| (writeLogisticsWhenApproveMissing && !StringUtils.hasText(approve));
		if (writeLogistics) {
			target.put("logistics_store", platformStore);
		}
		if (di.getStore() != null) {
			target.put("store", di.getStore().intValue());
		}
		if (di.getStoreFrozen() != null) {
			target.put("store_frozen", di.getStoreFrozen().intValue());
		}
	}

	/** platform：仅覆门店价与可售标记，库存保持 {@code items} 口径，不读铺货表 {@code is_total_store}。 */
	private static void applyPlatformOverlay(Map<String, Object> target, DistributorItems di) {
		if (di.getPrice() != null && di.getPrice() > 0L) {
			target.put("price", di.getPrice().intValue());
		}
		target.remove("is_total_store");
	}

	/** standard：不写行上 {@code is_total_store}；结算展示库存为规则合并可售（与加购/详情一致）。 */
	private void applyRuleConsumerOverlay(
			long companyId,
			long distributorId,
			long itemId,
			Map<String, Object> target,
			Map<String, Object> skuFallback,
			DistributorItems di,
			boolean writeLogisticsWhenApproveMissing) {
		if (di.getPrice() != null && di.getPrice() > 0L) {
			target.put("price", di.getPrice().intValue());
		}
		if (Boolean.TRUE.equals(target.get("is_presale"))) {
			applyPresaleDisplayStore(target, skuFallback);
			return;
		}
		int platformStore =
				skuFallback != null ? intVal(skuFallback.get("store"), 0) : intVal(target.get("store"), 0);
		String approve = stringVal(target.get("approve_status"));
		if (!StringUtils.hasText(approve) && skuFallback != null) {
			approve = stringVal(skuFallback.get("approve_status"));
		}
		boolean writeLogistics =
				"onsale".equals(approve)
						|| "offline_sale".equals(approve)
						|| (writeLogisticsWhenApproveMissing && !StringUtils.hasText(approve));
		if (writeLogistics) {
			target.put("logistics_store", platformStore);
		}
		EffectiveSource src = onlineRuleInventoryService.effectiveSource(companyId, distributorId, itemId);
		int merged = onlineRuleInventoryService.mergedBook(src, companyId, distributorId, itemId);
		target.put("store", merged);
		target.put("store_frozen", onlineRuleInventoryService.mergedFrozen(src, companyId, distributorId, itemId));
	}

	/** 进行中预售：展示库存用 {@code presale_stock}，不用 {@code items.store} / 门店池。 */
	private static void applyPresaleDisplayStore(Map<String, Object> target, Map<String, Object> skuFallback) {
		int presale = intVal(target.get("presale_stock"), -1);
		if (presale < 0 && skuFallback != null) {
			presale = intVal(skuFallback.get("presale_stock"), -1);
		}
		if (presale < 0) {
			return;
		}
		int frozen = intVal(target.get("presale_stock_frozen"), -1);
		if (frozen < 0 && skuFallback != null) {
			frozen = intVal(skuFallback.get("presale_stock_frozen"), 0);
		}
		if (frozen < 0) {
			frozen = 0;
		}
		target.put("store", presale);
		target.put("logistics_store", presale);
		target.put("presale_stock_frozen", frozen);
		target.put("store_frozen", frozen);
		target.put("logistics_store_frozen", frozen);
	}

	private static String stringVal(Object v) {
		return v == null ? "" : v.toString().trim();
	}

	private static long longVal(Object v, long def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static int intVal(Object v, int def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}
}
