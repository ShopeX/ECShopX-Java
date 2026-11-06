package cn.shopex.ecshopx.goods.integration;

import cn.shopex.ecshopx.common.goods.GoodsPresaleStatusPort;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

/** 商品预售状态端口实现（ECX-10977）：item → goods → goods_presale_config 进行中判定。 */
@Service
public class GoodsPresaleStatusPortImpl implements GoodsPresaleStatusPort {

	private final ItemsRepository itemsRepository;

	private final GoodsPresaleConfigRepository presaleConfigRepository;

	public GoodsPresaleStatusPortImpl(ItemsRepository itemsRepository, GoodsPresaleConfigRepository presaleConfigRepository) {
		this.itemsRepository = itemsRepository;
		this.presaleConfigRepository = presaleConfigRepository;
	}

	@Override
	public Set<Long> activePresaleItemIds(long companyId, Collection<Long> itemIds) {
		if (itemIds == null || itemIds.isEmpty()) {
			return Set.of();
		}
		List<Items> rows = itemsRepository.listByCompanyAndItemIds(companyId, itemIds);
		Set<Long> goodsIds = new HashSet<>();
		for (Items row : rows) {
			if (row.getGoodsId() != null) {
				goodsIds.add(row.getGoodsId());
			}
		}
		Set<Long> activeGoods = presaleConfigRepository.findActivePresaleGoodsIds(companyId, goodsIds);
		if (activeGoods.isEmpty()) {
			return Set.of();
		}
		Set<Long> activeItems = new HashSet<>();
		for (Items row : rows) {
			if (row.getGoodsId() != null && activeGoods.contains(row.getGoodsId()) && row.getItemId() != null) {
				activeItems.add(row.getItemId());
			}
		}
		return activeItems;
	}
}
