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

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * SKU 预售库存服务（ECX-10822 / F-205）。
 *
 * <p>单扣独立池（2026-11-05 拍板）：预售下单只校验/扣减/释放预售库存，
 * 普通库存不参与；机制对齐现有现货库存（DB 条件原子 UPDATE，下单即扣，无 Redis 计数器）。
 * 预售结束清零由结束处理 job（10820 遗留部分）调用 {@link #clearByGoods}。
 *
 * <p>供应商编辑态（ECX-11603）：无平台 SKU 时落 {@code supplier_items.presale_stock}，
 * 已有平台副本时双写 {@code items.presale_stock}。
 */
@Service
public class GoodsPresaleStockService {

	private static final int MIN_STOCK = 0;
	private static final int MAX_STOCK = 999_999;
	private static final ObjectMapper SPEC_ITEMS_JSON = new ObjectMapper();

	private final ItemsRepository itemsRepository;
	private final SupplierItemsRepository supplierItemsRepository;
	private final GoodsPresaleSupplierEndTargetResolver supplierEndTargetResolver;

	public GoodsPresaleStockService(
			ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository,
			GoodsPresaleSupplierEndTargetResolver supplierEndTargetResolver) {
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
		this.supplierEndTargetResolver = supplierEndTargetResolver;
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

	/**
	 * 商品保存报文（S1 嵌入）中的预售库存提取与保存（ECX-10822 对齐 spec_items 结构）。
	 *
	 * <p>多规格 = spec_items[].presale_stock（按 item_id 或 item_bn 对应 SKU）；
	 * 单规格（nospec）= 顶层 presale_stock（唯一 SKU）；enabled=false 忽略（S4）。
	 *
	 * @return 写入的 SKU 数
	 */
	public int saveStocksFromGoodsSave(
			long companyId, long goodsId, Map<?, ?> presale, Map<?, ?> merged) {
		if (!truthy(presale.get("enabled"))) {
			return 0;
		}
		List<Map<String, Object>> specItems = asMapList(merged.get("spec_items"));
		if (isSupplierOperator(merged)) {
			return saveSupplierPresaleStocks(companyId, goodsId, specItems, presale, merged);
		}
		List<cn.shopex.ecshopx.goods.domain.Items> skus =
				itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
		Map<Long, Integer> stockByItemId = collectPlatformStocks(specItems, skus, presale, merged);
		if (stockByItemId.isEmpty()) {
			return 0;
		}
		validateStockRange(stockByItemId);
		for (Map.Entry<Long, Integer> e : stockByItemId.entrySet()) {
			itemsRepository.updatePresaleStockByCompanyAndItem(companyId, e.getKey(), e.getValue());
		}
		return stockByItemId.size();
	}

	private int saveSupplierPresaleStocks(
			long companyId,
			long goodsId,
			List<Map<String, Object>> specItems,
			Map<?, ?> presale,
			Map<?, ?> merged) {
		Map<Long, Integer> stockBySupplierItemId = collectSupplierStocks(specItems, presale, merged);
		if (stockBySupplierItemId.isEmpty()) {
			return 0;
		}
		validateStockRange(stockBySupplierItemId);
		List<Long> allSupplierSkuIds = supplierItemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId).stream()
				.map(s -> s.getItemId())
				.filter(id -> id != null && id > 0)
				.toList();
		if (!allSupplierSkuIds.isEmpty()
				&& !Set.copyOf(allSupplierSkuIds).equals(stockBySupplierItemId.keySet())) {
			throw new ResourceException("请为全部 SKU 填写 0-999999 的预售库存");
		}
		int n = 0;
		for (Map.Entry<Long, Integer> e : stockBySupplierItemId.entrySet()) {
			long supplierItemId = e.getKey();
			int stock = e.getValue();
			supplierItemsRepository.updatePresaleStockByCompanyAndItem(companyId, supplierItemId, stock);
			for (cn.shopex.ecshopx.goods.domain.Items platformSku :
					itemsRepository.listByCompanyIdAndSupplierItemIds(companyId, List.of(supplierItemId))) {
				if (platformSku.getItemId() != null && platformSku.getItemId() > 0) {
					itemsRepository.updatePresaleStockByCompanyAndItem(companyId, platformSku.getItemId(), stock);
				}
			}
			n++;
		}
		return n;
	}

	private Map<Long, Integer> collectSupplierStocks(
			List<Map<String, Object>> specItems, Map<?, ?> presale, Map<?, ?> merged) {
		Map<Long, Integer> stockBySupplierItemId = new LinkedHashMap<>();
		if (!specItems.isEmpty()) {
			for (Map<String, Object> row : specItems) {
				Object stockRaw = row.get("presale_stock");
				if (stockRaw == null) {
					continue;
				}
				long supplierItemId = supplierItemIdFromRow(row);
				if (supplierItemId > 0) {
					stockBySupplierItemId.put(supplierItemId, toInt(stockRaw));
				}
			}
			return stockBySupplierItemId;
		}
		Object stockRaw = presale.get("presale_stock") != null ? presale.get("presale_stock") : merged.get("presale_stock");
		if (stockRaw != null) {
			long supplierItemId = toLong(merged.get("item_id"));
			if (supplierItemId > 0) {
				stockBySupplierItemId.put(supplierItemId, toInt(stockRaw));
			}
		}
		return stockBySupplierItemId;
	}

	private Map<Long, Integer> collectPlatformStocks(
			List<Map<String, Object>> specItems,
			List<cn.shopex.ecshopx.goods.domain.Items> skus,
			Map<?, ?> presale,
			Map<?, ?> merged) {
		Map<Long, Integer> stockByItemId = new LinkedHashMap<>();
		if (!specItems.isEmpty()) {
			for (Map<String, Object> row : specItems) {
				Object stockRaw = row.get("presale_stock");
				if (stockRaw == null) {
					continue;
				}
				long itemId = resolveSkuItemId(row, skus);
				if (itemId > 0) {
					stockByItemId.put(itemId, toInt(stockRaw));
				}
			}
		} else if (skus.size() == 1) {
			Object stockRaw = presale.get("presale_stock") != null ? presale.get("presale_stock") : merged.get("presale_stock");
			if (stockRaw != null) {
				stockByItemId.put(skus.get(0).getItemId(), toInt(stockRaw));
			}
		}
		return stockByItemId;
	}

	private static void validateStockRange(Map<Long, Integer> stockByItemId) {
		for (Integer stock : stockByItemId.values()) {
			if (stock == null || stock < MIN_STOCK || stock > MAX_STOCK) {
				throw new ResourceException("请输入 0-999999 的预售库存");
			}
		}
	}

	private static boolean isSupplierOperator(Map<?, ?> merged) {
		Object op = merged.get("operator_type");
		return op != null && "supplier".equals(op.toString().trim());
	}

	private static long supplierItemIdFromRow(Map<String, Object> row) {
		Object idRaw = row.get("item_id");
		if (idRaw instanceof Number n && n.longValue() > 0) {
			return n.longValue();
		}
		if (idRaw != null && StringUtils.hasText(idRaw.toString()) && idRaw.toString().trim().matches("\\d+")) {
			return Long.parseLong(idRaw.toString().trim());
		}
		return 0L;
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

	private static List<Map<String, Object>> asMapList(Object raw) {
		if (raw instanceof List<?> list) {
			List<Map<String, Object>> out = new java.util.ArrayList<>();
			for (Object o : list) {
				if (o instanceof Map<?, ?> m) {
					out.add((Map<String, Object>) m);
				}
			}
			return out;
		}
		if (raw instanceof String s && StringUtils.hasText(s)) {
			try {
				List<Map<String, Object>> parsed =
						SPEC_ITEMS_JSON.readValue(s.trim(), new TypeReference<List<Map<String, Object>>>() {});
				return parsed != null ? parsed : List.of();
			} catch (Exception ignored) {
				return List.of();
			}
		}
		return List.of();
	}

	private static long resolveSkuItemId(Map<String, Object> row, List<cn.shopex.ecshopx.goods.domain.Items> skus) {
		Object idRaw = row.get("item_id");
		if (idRaw instanceof Number n && n.longValue() > 0) {
			return n.longValue();
		}
		Object bn = row.get("item_bn");
		if (bn != null) {
			String b = String.valueOf(bn).trim();
			for (cn.shopex.ecshopx.goods.domain.Items it : skus) {
				if (b.equals(it.getItemBn())) {
					return it.getItemId();
				}
			}
		}
		return 0L;
	}

	private static int toInt(Object v) {
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private static boolean truthy(Object value) {
		if (value == null) {
			return false;
		}
		if (value instanceof Boolean b) {
			return b;
		}
		String s = String.valueOf(value);
		return "true".equalsIgnoreCase(s) || "1".equals(s);
	}

	/** 预售下单扣减，库存不足返回 false（AC-005；条件原子更新，并发下不为负）。 */
	public boolean tryDecrease(long itemId, int qty) {
		return itemsRepository.decreasePresaleStock(itemId, qty);
	}

	/** 释放/回补预售库存（超时释放、取消；不碰普通库存）。 */
	public int release(long itemId, int qty) {
		return itemsRepository.increasePresaleStock(itemId, qty);
	}

	/** 预售结束清零该商品全部 SKU 预售库存（AC-006），平台与供应商 SKU 均清零，返回受影响行数合计。 */
	public int clearByGoods(long companyId, long goodsId) {
		int platform = itemsRepository.clearPresaleStockByCompanyAndGoods(companyId, goodsId);
		var supplierItemIds = supplierEndTargetResolver.resolveSupplierItemIds(companyId, goodsId);
		int supplier = supplierItemsRepository.clearPresaleStockByCompanyAndItemIds(companyId, supplierItemIds);
		return platform + supplier;
	}
}