package cn.shopex.ecshopx.promotions.service;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.GoodsPresaleStatusPort;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 促销写路径预售商品硬校验（ECX-11325）：复用 {@link GoodsPresaleStatusPort}，与限购 F-211 同口径。
 */
@Service
public class PresalePromotionItemGuard {

	private final GoodsPresaleStatusPort goodsPresaleStatusPort;

	public PresalePromotionItemGuard(GoodsPresaleStatusPort goodsPresaleStatusPort) {
		this.goodsPresaleStatusPort = goodsPresaleStatusPort;
	}

	/** 选品/赠品中含进行中预售 SKU 则拒绝。 */
	public void assertNoActivePresaleItems(long companyId, Collection<Long> itemIds, String message) {
		List<Long> norm = distinctPositive(itemIds);
		if (norm.isEmpty()) {
			return;
		}
		Set<Long> presale = goodsPresaleStatusPort.activePresaleItemIds(companyId, norm);
		if (presale != null && !presale.isEmpty()) {
			throw new ResourceException(message == null || message.isBlank() ? "预售商品不可加入该促销活动" : message);
		}
	}

	private static List<Long> distinctPositive(Collection<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		for (Long id : ids) {
			if (id != null && id > 0 && !out.contains(id)) {
				out.add(id);
			}
		}
		return out;
	}
}
