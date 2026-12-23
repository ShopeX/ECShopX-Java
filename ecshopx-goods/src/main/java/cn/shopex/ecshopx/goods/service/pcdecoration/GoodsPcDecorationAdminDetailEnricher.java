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

package cn.shopex.ecshopx.goods.service.pcdecoration;

import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.repository.GoodsPcDecorationRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 管理端商品详情回显轻量挂载器：仅查询元数据列输出 {@code pc_decoration_status}，不加载 {@code widgets_json} 大字段。
 */
@Service
public class GoodsPcDecorationAdminDetailEnricher {

	private final GoodsPcDecorationRepository decorationRepository;

	public GoodsPcDecorationAdminDetailEnricher(
			GoodsPcDecorationRepository decorationRepository) {
		this.decorationRepository = decorationRepository;
	}

	public void applyToAdminDetail(long companyId, Map<String, Object> detail) {
		if (companyId <= 0L || detail == null || detail.isEmpty()) {
			return;
		}
		long goodsId = resolveGoodsId(detail);
		if (goodsId <= 0L) {
			return;
		}
		long distributorId = parseNonNegativeLong(detail.get("distributor_id"));
		GoodsPcDecoration statusRow =
				decorationRepository.findStatusOnly(companyId, goodsId, distributorId);

		int widgetCount =
				statusRow != null && statusRow.getWidgetCount() != null
						? Math.max(0, statusRow.getWidgetCount())
						: 0;
		int isEnabled =
				statusRow != null && statusRow.getIsEnabled() != null
						? statusRow.getIsEnabled()
						: 0;
		int version =
				statusRow != null && statusRow.getVersion() != null
						? statusRow.getVersion()
						: 0;

		Map<String, Object> status = new LinkedHashMap<>();
		status.put("configured", widgetCount > 0);
		status.put("is_enabled", isEnabled);
		status.put("widget_count", widgetCount);
		status.put("version", version);
		status.put("updated", statusRow != null ? statusRow.getUpdated() : null);
		detail.put("pc_decoration_status", status);
	}

	private static long resolveGoodsId(Map<String, Object> detail) {
		long gid = parseNonNegativeLong(detail.get("goods_id"));
		if (gid > 0L) {
			return gid;
		}
		long defId = parseNonNegativeLong(detail.get("default_item_id"));
		if (defId > 0L) {
			return defId;
		}
		return parseNonNegativeLong(detail.get("item_id"));
	}

	private static long parseNonNegativeLong(Object raw) {
		if (raw instanceof Number n) {
			return Math.max(0L, n.longValue());
		}
		if (raw != null) {
			try {
				return Math.max(0L, Long.parseLong(raw.toString().trim()));
			} catch (NumberFormatException ignored) {
				return 0L;
			}
		}
		return 0L;
	}
}
