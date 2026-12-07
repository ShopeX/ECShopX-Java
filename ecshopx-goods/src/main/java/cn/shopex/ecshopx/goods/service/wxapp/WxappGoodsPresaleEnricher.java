package cn.shopex.ecshopx.goods.service.wxapp;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigGoodsIdResolver;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleDisplayService;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleEmbedGoodsIdResolver;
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
	private final GoodsPresaleEmbedGoodsIdResolver goodsPresaleEmbedGoodsIdResolver;

	private final GoodsPresaleConfigGoodsIdResolver goodsPresaleConfigGoodsIdResolver;

	public WxappGoodsPresaleEnricher(
			GoodsPresaleDisplayService goodsPresaleDisplayService,
			ItemsRepository itemsRepository,
			GoodsPresaleEmbedGoodsIdResolver goodsPresaleEmbedGoodsIdResolver,
			GoodsPresaleConfigGoodsIdResolver goodsPresaleConfigGoodsIdResolver) {
		this.goodsPresaleDisplayService = goodsPresaleDisplayService;
		this.itemsRepository = itemsRepository;
		this.goodsPresaleEmbedGoodsIdResolver = goodsPresaleEmbedGoodsIdResolver;
		this.goodsPresaleConfigGoodsIdResolver = goodsPresaleConfigGoodsIdResolver;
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
		long configGoodsId = goodsPresaleConfigGoodsIdResolver.resolveActiveConfigGoodsId(companyId, row);
		if (configGoodsId > 0) {
			return configGoodsId;
		}
		long goodsId = toLong(row.get("goods_id"));
		if (goodsId > 0) {
			return goodsId;
		}
		long itemId = toLong(row.get("item_id"));
		if (itemId > 0) {
			Items it = itemsRepository.getByItemIdAndCompany(itemId, companyId);
			if (it != null && it.getGoodsId() != null && it.getGoodsId() > 0) {
				return it.getGoodsId();
			}
		}
		if (isSupplierSourcedRow(row)) {
			long supplierSkuId = toLong(row.get("supplier_item_id"));
			if (supplierSkuId <= 0) {
				supplierSkuId = itemId;
			}
			if (supplierSkuId > 0) {
				return goodsPresaleEmbedGoodsIdResolver.resolveForEmbedSave(companyId, supplierSkuId, "supplier");
			}
		}
		return 0L;
	}

	private static boolean isSupplierSourcedRow(Map<String, Object> row) {
		return toLong(row.get("supplier_id")) > 0L || toLong(row.get("supplier_item_id")) > 0L;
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
