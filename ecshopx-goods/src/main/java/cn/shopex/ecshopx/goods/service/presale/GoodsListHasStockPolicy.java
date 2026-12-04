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

package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import java.util.Collection;
import java.util.Set;

/**
 * C 端商品列表「有货 / 沉底」口径：非预售支付窗内走门店+平台 {@code store}；支付窗内预售只看预售库存合计。
 *
 * <p>与 {@link GoodsPresaleDisplayService} 的 {@code buyable} 库存侧一致（{@code in_progress} 且 {@code presale_stock_total>0}）。
 */
public final class GoodsListHasStockPolicy {

	private static final Set<String> SELLABLE_SKU_STATUSES = Set.of("onsale", "only_show");

	private GoodsListHasStockPolicy() {}

	public static boolean hasStockForListSort(
			boolean presalePaymentInProgress, long presaleStockTotal, Collection<? extends SkuStoreLine> skus) {
		if (presalePaymentInProgress) {
			return presaleStockTotal > 0;
		}
		if (skus == null || skus.isEmpty()) {
			return false;
		}
		for (SkuStoreLine sku : skus) {
			if (sku == null) {
				continue;
			}
			long store = sku.store();
			String status = sku.approveStatus() != null ? sku.approveStatus() : "";
			if (store > 0 && SELLABLE_SKU_STATUSES.contains(status)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 定金/全款支付窗内（{@code in_progress}），与列表卡片 {@code presale_status} 一致。
	 */
	public static boolean presalePaymentInProgress(GoodsPresaleConfig config, int now) {
		if (config == null || !Boolean.TRUE.equals(config.getEnabled()) || !"running".equals(config.getEndStatus())) {
			return false;
		}
		boolean deposit = "deposit".equals(config.getPresaleType());
		Integer wsRaw = deposit ? config.getDepositStart() : config.getFullStart();
		Integer weRaw = deposit ? config.getDepositEnd() : config.getFullEnd();
		if (wsRaw == null || weRaw == null) {
			return false;
		}
		long ws = wsRaw.longValue();
		long we = weRaw.longValue();
		return now >= ws && now <= we;
	}

	/** 供 ES 索引与文档算价共用的 SKU 库存行。 */
	public interface SkuStoreLine {
		long store();

		String approveStatus();
	}
}