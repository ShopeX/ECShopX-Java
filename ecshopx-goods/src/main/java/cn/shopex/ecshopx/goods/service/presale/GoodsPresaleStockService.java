package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * SKU 预售库存服务（ECX-10822 / F-205）。
 *
 * <p>单扣独立池（2026-11-05 拍板）：预售下单只校验/扣减/释放预售库存，
 * 普通库存不参与；机制对齐现有现货库存（DB 条件原子 UPDATE，下单即扣，无 Redis 计数器）。
 * 预售结束清零由结束处理 job（10820 遗留部分）调用 {@link #clearByGoods}。
 */
@Service
public class GoodsPresaleStockService {

	private static final int MIN_STOCK = 0;
	private static final int MAX_STOCK = 999_999;

	private final ItemsRepository itemsRepository;

	public GoodsPresaleStockService(ItemsRepository itemsRepository) {
		this.itemsRepository = itemsRepository;
	}

	/**
	 * 保存 SKU 预售库存（管理端，F-205 AC-002/003）。
	 *
	 * <p>enabled=true 时全量必传：必须覆盖该商品全部 SKU，每个值 0～999999。
	 */
	public void saveStocks(long companyId, long goodsId, Map<Long, Integer> stockByItemId) {
		if (stockByItemId == null || stockByItemId.isEmpty()) {
			throw new ResourceException("请输入 0-999999 的预售库存");
		}
		for (Map.Entry<Long, Integer> e : stockByItemId.entrySet()) {
			Integer stock = e.getValue();
			if (stock == null || stock < MIN_STOCK || stock > MAX_STOCK) {
				throw new ResourceException("请输入 0-999999 的预售库存");
			}
		}
		List<Long> allItemIds = itemsRepository.listItemIdsByCompanyAndGoods(companyId, goodsId);
		if (!allItemIds.isEmpty() && !Set.copyOf(allItemIds).equals(stockByItemId.keySet())) {
			throw new ResourceException("请为全部 SKU 填写 0-999999 的预售库存");
		}
		for (Map.Entry<Long, Integer> e : stockByItemId.entrySet()) {
			itemsRepository.updatePresaleStockByCompanyAndItem(companyId, e.getKey(), e.getValue());
		}
	}

	/** 预售下单扣减，库存不足返回 false（AC-005；条件原子更新，并发下不为负）。 */
	public boolean tryDecrease(long itemId, int qty) {
		return itemsRepository.decreasePresaleStock(itemId, qty);
	}

	/** 释放/回补预售库存（超时释放、取消；不碰普通库存）。 */
	public int release(long itemId, int qty) {
		return itemsRepository.increasePresaleStock(itemId, qty);
	}

	/** 预售结束清零该商品全部 SKU 预售库存（AC-006），返回受影响行数。 */
	public int clearByGoods(long companyId, long goodsId) {
		return itemsRepository.clearPresaleStockByCompanyAndGoods(companyId, goodsId);
	}
}
