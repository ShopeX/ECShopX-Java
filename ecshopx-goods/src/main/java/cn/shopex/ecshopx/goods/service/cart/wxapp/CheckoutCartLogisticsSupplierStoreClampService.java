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

import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.items.CheckoutOwnOccupySupport;
import cn.shopex.ecshopx.goods.service.items.ItemAvailableStoreResolver;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 结算页按配送方式限制可用库存（仅内存参与计价，不回写购物车）：
 * <ul>
 *   <li>{@code receipt_type=logistics}：供应商走供应商库存；standard 自营按规则合并可售 clamp</li>
 *   <li>其他配送方式：自提/同城仅门店池；其余按规则或旧口径</li>
 * </ul>
 */
@Service
public class CheckoutCartLogisticsSupplierStoreClampService {

	private final ItemAvailableStoreResolver itemAvailableStoreResolver;
	private final OnlineRuleInventoryService onlineRuleInventoryService;
	private final ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	private final PresaleCartSellableSupport presaleCartSellableSupport;

	public CheckoutCartLogisticsSupplierStoreClampService(
			ItemAvailableStoreResolver itemAvailableStoreResolver,
			OnlineRuleInventoryService onlineRuleInventoryService,
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver,
			PresaleCartSellableSupport presaleCartSellableSupport) {
		this.itemAvailableStoreResolver = itemAvailableStoreResolver;
		this.onlineRuleInventoryService = onlineRuleInventoryService;
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
		this.presaleCartSellableSupport = presaleCartSellableSupport;
	}

	/**
	 * @return 因库存不足被下调购买数量的明细（不写 DB）；无调整时返回空列表
	 */
	public List<Map<String, Object>> clampIfNeeded(
			long companyId,
			boolean isCheckout,
			Map<String, Object> inputData,
			List<Map<String, Object>> validLines,
			List<Map<String, Object>> invalidLines,
			Map<Long, Map<String, Object>> skuByItem) {
		if (!isCheckout || inputData == null || validLines == null || validLines.isEmpty()) {
			return List.of();
		}
		List<Map<String, Object>> adjustments = new ArrayList<>();
		String receiptType = stringVal(inputData.get("receipt_type"));
		Map<Long, Integer> presaleSellable = presaleCartSellableSupport.activePresaleSellableByItemId(
				companyId, collectItemIds(validLines));
		List<Map<String, Object>> fingerprintLines = snapshotFingerprintLines(validLines);
		clampCheckoutLines(
				companyId,
				inputData,
				fingerprintLines,
				validLines,
				invalidLines,
				skuByItem,
				adjustments,
				receiptType,
				presaleSellable);
		return adjustments;
	}

	private static List<Map<String, Object>> snapshotFingerprintLines(List<Map<String, Object>> validLines) {
		List<Map<String, Object>> copy = new ArrayList<>();
		for (Map<String, Object> line : validLines) {
			if (line == null) {
				continue;
			}
			Map<String, Object> snap = new java.util.LinkedHashMap<>();
			snap.put("item_id", line.get("item_id"));
			snap.put("num", line.get("num"));
			copy.add(snap);
		}
		return copy;
	}

	private static List<Long> collectItemIds(List<Map<String, Object>> lines) {
		if (lines == null || lines.isEmpty()) {
			return List.of();
		}
		List<Long> ids = new ArrayList<>();
		for (Map<String, Object> line : lines) {
			if (line == null) {
				continue;
			}
			long itemId = longVal(line.get("item_id"), 0L);
			if (itemId > 0L) {
				ids.add(itemId);
			}
		}
		return ids;
	}

	/** 按配送方式对结算行做库存 clamp（快递含自营合并可售，与详情/加购一致）。 */
	private void clampCheckoutLines(
			long companyId,
			Map<String, Object> inputData,
			List<Map<String, Object>> fingerprintLines,
			List<Map<String, Object>> validLines,
			List<Map<String, Object>> invalidLines,
			Map<Long, Map<String, Object>> skuByItem,
			List<Map<String, Object>> adjustments,
			String receiptType,
			Map<Long, Integer> presaleSellable) {

		Iterator<Map<String, Object>> it = validLines.iterator();
		while (it.hasNext()) {
			Map<String, Object> line = it.next();
			long itemId = longVal(line.get("item_id"), 0L);
			Map<String, Object> sku = skuByItem != null ? skuByItem.get(itemId) : null;
			if (sku == null && !line.containsKey("store")) {
				continue;
			}
			Map<String, Object> ctx = mergeLineSkuContext(line, sku);
			if (itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(companyId)) {
				ctx.remove("is_total_store");
			}
			long distributorId = longVal(line.get("distributor_id"), 0L);
			if (distributorId <= 0L) {
				distributorId = longVal(line.get("shop_id"), 0L);
			}
			int available = resolveCheckoutAvailable(companyId, receiptType, distributorId, itemId, ctx, presaleSellable);
			available =
					CheckoutOwnOccupySupport.addBack(
							available, inputData, fingerprintLines, itemId, receiptType);
			int logisticsDisplay =
					itemAvailableStoreResolver.resolveLogisticsStoreForDisplay(receiptType, ctx, available);
			applyClamp(line, it, invalidLines, available, logisticsDisplay, adjustments, receiptType);
		}
	}

	/**
	 * 结算可售：供应商行 / platform 旧口径 / 自提同城门店池 / 快递等合并可售（F-235）。
	 */
	private int resolveCheckoutAvailable(
			long companyId,
			String receiptType,
			long distributorId,
			long itemId,
			Map<String, Object> ctx,
			Map<Long, Integer> presaleSellable) {
		if (presaleSellable != null && presaleSellable.containsKey(itemId)) {
			return presaleSellable.getOrDefault(itemId, 0);
		}
		if (ctx != null && Boolean.TRUE.equals(ctx.get("is_presale"))) {
			int book = intVal(ctx.get("presale_stock"), intVal(ctx.get("store"), 0));
			int frozen = intVal(ctx.get("presale_stock_frozen"), 0);
			return Math.max(0, book - frozen);
		}
		if (!itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(companyId)) {
			return itemAvailableStoreResolver.resolveAvailable(companyId, receiptType, ctx);
		}
		if (isStoreOnlyReceipt(receiptType)) {
			return onlineRuleInventoryService.storePoolSellable(companyId, distributorId, itemId);
		}
		return onlineRuleInventoryService.mergedSellable(
				onlineRuleInventoryService.effectiveSource(companyId, distributorId, itemId),
				companyId,
				distributorId,
				itemId);
	}

	/** line 优先（is_total_store / store），其余字段回退 sku。 */
	private static Map<String, Object> mergeLineSkuContext(Map<String, Object> line, Map<String, Object> sku) {
		Map<String, Object> ctx = new HashMap<>();
		if (sku != null) {
			ctx.putAll(sku);
		}
		if (line != null) {
			for (String key : List.of("is_presale", "presale_stock")) {
				if (line.containsKey(key)) {
					ctx.put(key, line.get(key));
				}
			}
			if (line.containsKey("store")) {
				ctx.put("store", line.get("store"));
			}
			if (line.containsKey("store_frozen")) {
				ctx.put("store_frozen", line.get("store_frozen"));
			}
			if (line.containsKey("logistics_store")) {
				ctx.put("logistics_store", line.get("logistics_store"));
			}
			if (line.containsKey("logistics_store_frozen")) {
				ctx.put("logistics_store_frozen", line.get("logistics_store_frozen"));
			}
			if (line.containsKey("presale_stock_frozen")) {
				ctx.put("presale_stock_frozen", line.get("presale_stock_frozen"));
			}
			if (line.containsKey("is_total_store")) {
				ctx.put("is_total_store", line.get("is_total_store"));
			}
			if (line.containsKey("supplier_id")) {
				ctx.put("supplier_id", line.get("supplier_id"));
			}
			if (line.containsKey("supplier_item_id")) {
				ctx.put("supplier_item_id", line.get("supplier_item_id"));
			}
		}
		return ctx;
	}

	private static void applyClamp(
			Map<String, Object> line,
			Iterator<Map<String, Object>> it,
			List<Map<String, Object>> invalidLines,
			int available,
			int logisticsStore,
			List<Map<String, Object>> adjustments,
			String receiptType) {
		int num = intVal(line.get("num"), 0);
		line.put("cart_num", num);
		line.put("logistics_store", Math.max(logisticsStore, 0));
		if (num <= available) {
			return;
		}
		int clamped = Math.max(available, 0);
		// 仅勾选主品写入结算弹窗明细；未勾选行（含仅作赠品 SKU 的失效行）静默下调，避免赠品无货误弹窗
		if (adjustments != null && isCheckedLine(line)) {
			Map<String, Object> tip = new LinkedHashMap<>();
			tip.put("item_id", longVal(line.get("item_id"), 0L));
			tip.put("item_name", stringVal(line.get("item_name")));
			tip.put("original_num", num);
			tip.put("available_num", clamped);
			tip.put("receipt_type", receiptType == null ? "" : receiptType);
			adjustments.add(tip);
		}
		line.put("num", clamped);
		if (clamped <= 0) {
			it.remove();
			if (invalidLines != null) {
				invalidLines.add(line);
			}
		}
	}

	/** 结算弹窗只针对勾选行；缺省视为勾选（兼容未带 is_checked 的线下/快速购路径）。 */
	private static boolean isCheckedLine(Map<String, Object> line) {
		if (line == null || !line.containsKey("is_checked")) {
			return true;
		}
		Object v = line.get("is_checked");
		if (v instanceof Boolean b) {
			return b;
		}
		if (v instanceof Number n) {
			return n.intValue() != 0;
		}
		String s = v == null ? "" : v.toString().trim();
		return !"0".equals(s) && !"false".equalsIgnoreCase(s);
	}

	/** 结算页弹窗文案：全部无库存时引导切换配送，否则提示调整数量。 */
	public static String buildStoreQuantityAdjustTip(
			List<Map<String, Object>> adjustments, boolean blockCheckout, String suggestedReceiptType) {
		if (adjustments == null || adjustments.isEmpty()) {
			return "";
		}
		StringBuilder lines = new StringBuilder();
		for (Map<String, Object> item : adjustments) {
			if (item == null) {
				continue;
			}
			String name = stringVal(item.get("item_name"));
			if (name.isEmpty()) {
				name = "商品" + stringVal(item.get("item_id"));
			}
			int from = intVal(item.get("original_num"), 0);
			int to = intVal(item.get("available_num"), 0);
			if (lines.length() > 0) {
				lines.append('\n');
			}
			if (to <= 0) {
				lines.append('「').append(name).append("」暂无库存");
			} else {
				lines.append('「').append(name).append("」：").append(from).append("件 → ").append(to).append('件');
			}
		}
		if (blockCheckout) {
			String suggestLabel = receiptTypeLabel(suggestedReceiptType);
			if (!suggestLabel.isEmpty()) {
				return lines + "\n确认后将切换为" + suggestLabel;
			}
			return lines + "\n当前配送方式下暂无可结算商品，请返回购物车或切换配送方式";
		}
		return "当前配送方式下部分商品库存不足，确认后将调整本单购买数量：\n" + lines;
	}

	private static String receiptTypeLabel(String receiptType) {
		if (receiptType == null) {
			return "";
		}
		return switch (receiptType.trim()) {
			case "ziti" -> "自提";
			case "logistics" -> "快递";
			case "merchant" -> "同城配送";
			default -> "";
		};
	}

		/** 自提 / 同城配送：结算与下单均只能使用门店库存。 */
		static boolean isStoreOnlyReceipt(String receiptType) {
			if (receiptType == null) {
				return false;
			}
			String t = receiptType.trim();
			return "ziti".equals(t) || "merchant".equals(t);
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
