package cn.shopex.ecshopx.goods.service.wxapp;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleDisplayService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** C 端（wxapp）商品列表/详情挂载预售展示（ECX-10967 / F-100、F-101）。 */
@Service
public class WxappGoodsPresaleEnricher {

	private final GoodsPresaleDisplayService goodsPresaleDisplayService;
	private final ItemsRepository itemsRepository;

	public WxappGoodsPresaleEnricher(
			GoodsPresaleDisplayService goodsPresaleDisplayService, ItemsRepository itemsRepository) {
		this.goodsPresaleDisplayService = goodsPresaleDisplayService;
		this.itemsRepository = itemsRepository;
	}

	public void enrichListRows(long companyId, List<Map<String, Object>> rows) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		int now = (int) Instant.now().getEpochSecond();
		goodsPresaleDisplayService.applyPresaleToListRows(companyId, rows, now, this::resolveGoodsId);
	}

	public void enrichDetail(long companyId, Map<String, Object> detail) {
		if (detail == null || detail.isEmpty() || isEmptyItemStub(detail)) {
			return;
		}
		int now = (int) Instant.now().getEpochSecond();
		long goodsId = resolveGoodsId(companyId, detail);
		goodsPresaleDisplayService.applyPresaleToDetail(companyId, goodsId, now, detail);
	}

	long resolveGoodsId(long companyId, Map<String, Object> row) {
		long goodsId = toLong(row.get("goods_id"));
		if (goodsId > 0) {
			return goodsId;
		}
		long itemId = toLong(row.get("item_id"));
		if (itemId <= 0) {
			return 0L;
		}
		Items it = itemsRepository.getByItemIdAndCompany(itemId, companyId);
		if (it == null || it.getGoodsId() == null) {
			return 0L;
		}
		return it.getGoodsId();
	}

	private static boolean isEmptyItemStub(Map<String, Object> detail) {
		return toLong(detail.get("item_id")) == 0L;
	}

	private static long toLong(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw != null && StringUtils.hasText(raw.toString()) && raw.toString().trim().matches("\\d+")) {
			return Long.parseLong(raw.toString().trim());
		}
		return 0L;
	}
}
