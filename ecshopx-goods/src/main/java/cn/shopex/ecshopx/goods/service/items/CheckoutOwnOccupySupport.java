package cn.shopex.ecshopx.goods.service.items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 结算页把当前用户 PAYING 快照占用加回可售。 */
public final class CheckoutOwnOccupySupport {

	public static final String FINGERPRINT = "checkout_occupy_fingerprint";
	public static final String ITEMS = "checkout_occupy_items";
	public static final String LINE_NUM = "checkout_own_occupy_num";
	public static final String LINE_STORE_POOL_NUM = "checkout_own_store_pool_num";
	public static final String LINE_STORE_SPLIT = "checkout_own_store_split_persisted";

	private CheckoutOwnOccupySupport() {}

	public static boolean matchesCurrentGoods(Map<String, Object> inputData, List<Map<String, Object>> lines) {
		if (inputData == null || !(inputData.get(ITEMS) instanceof List<?> occupy) || occupy.isEmpty()) {
			return false;
		}
		String expected = itemIdFingerprintFromOccupy(occupy);
		return !expected.isEmpty() && expected.equals(itemIdFingerprint(lines));
	}

	public static int addBack(
			int publicAvailable,
			Map<String, Object> inputData,
			List<Map<String, Object>> lines,
			long itemId,
			String receiptType) {
		if (!matchesCurrentGoods(inputData, lines) || itemId <= 0L) {
			return Math.max(0, publicAvailable);
		}
		return Math.max(0, publicAvailable) + occupyQty(inputData, itemId, receiptType);
	}

	public static int addBackFromLine(int publicAvailable, Map<String, Object> ctx, String receiptType) {
		int available = Math.max(0, publicAvailable);
		if (ctx == null) {
			return available;
		}
		int num = intVal(ctx.get(LINE_NUM), 0);
		if (num <= 0) {
			return available;
		}
		if (isStoreOnlyReceipt(receiptType) && truthy(ctx.get(LINE_STORE_SPLIT))) {
			return available + Math.max(0, intVal(ctx.get(LINE_STORE_POOL_NUM), 0));
		}
		return available + num;
	}

	public static void stampLines(Map<String, Object> inputData, List<Map<String, Object>> lines) {
		if (!matchesCurrentGoods(inputData, lines) || lines == null) {
			return;
		}
		stampOccupyByItemId(inputData, lines);
	}

	public static void stampOccupyByItemId(Map<String, Object> inputData, List<Map<String, Object>> lines) {
		if (inputData == null || lines == null || !(inputData.get(ITEMS) instanceof List<?> occupy) || occupy.isEmpty()) {
			return;
		}
		Map<Long, int[]> occupyByItem = occupyByItem(inputData);
		for (Map<String, Object> line : lines) {
			if (line == null) {
				continue;
			}
			long itemId = longVal(line.get("item_id"), 0L);
			int[] occupyQty = occupyByItem.get(itemId);
			if (occupyQty == null) {
				continue;
			}
			line.put(LINE_NUM, occupyQty[0]);
			line.put(LINE_STORE_POOL_NUM, occupyQty[1]);
			line.put(LINE_STORE_SPLIT, occupyQty[2] == 1);
		}
	}

	public static int occupyQty(Map<String, Object> inputData, long itemId, String receiptType) {
		if (inputData == null || itemId <= 0L) {
			return 0;
		}
		Object raw = inputData.get(ITEMS);
		if (!(raw instanceof List<?> list)) {
			return 0;
		}
		int qty = 0;
		boolean storeOnly = isStoreOnlyReceipt(receiptType);
		for (Object row : list) {
			if (!(row instanceof Map<?, ?> map) || longVal(map.get("item_id"), 0L) != itemId) {
				continue;
			}
			int num = intVal(map.get("num"), 0);
			if (num <= 0) {
				continue;
			}
			if (storeOnly && truthy(map.get("store_pool_split_persisted"))) {
				qty += Math.max(0, intVal(map.get("store_pool_num"), 0));
			} else {
				qty += num;
			}
		}
		return qty;
	}

	private static Map<Long, int[]> occupyByItem(Map<String, Object> inputData) {
		Map<Long, int[]> out = new LinkedHashMap<>();
		Object raw = inputData.get(ITEMS);
		if (!(raw instanceof List<?> list)) {
			return out;
		}
		for (Object row : list) {
			if (!(row instanceof Map<?, ?> map)) {
				continue;
			}
			long itemId = longVal(map.get("item_id"), 0L);
			int num = intVal(map.get("num"), 0);
			if (itemId <= 0L || num <= 0) {
				continue;
			}
			int[] acc = out.computeIfAbsent(itemId, ignored -> new int[] {0, 0, 0});
			acc[0] += num;
			acc[1] += Math.max(0, intVal(map.get("store_pool_num"), 0));
			if (truthy(map.get("store_pool_split_persisted"))) {
				acc[2] = 1;
			}
		}
		return out;
	}

	private static String itemIdFingerprint(List<Map<String, Object>> lines) {
		if (lines == null || lines.isEmpty()) {
			return "";
		}
		List<String> parts = new ArrayList<>();
		for (Map<String, Object> line : lines) {
			if (line == null) {
				continue;
			}
			long itemId = longVal(line.get("item_id"), longVal(line.get("itemId"), 0L));
			if (itemId > 0L) {
				parts.add(String.valueOf(itemId));
			}
		}
		parts.sort(String::compareTo);
		return String.join(",", parts);
	}

	private static String itemIdFingerprintFromOccupy(List<?> occupy) {
		List<Map<String, Object>> lines = new ArrayList<>();
		for (Object row : occupy) {
			if (row instanceof Map<?, ?> map) {
				Map<String, Object> line = new LinkedHashMap<>();
				line.put("item_id", map.get("item_id"));
				lines.add(line);
			}
		}
		return itemIdFingerprint(lines);
	}

	private static boolean isStoreOnlyReceipt(String receiptType) {
		if (receiptType == null) {
			return false;
		}
		String t = receiptType.trim();
		return "ziti".equals(t) || "merchant".equals(t);
	}

	private static boolean truthy(Object v) {
		if (v instanceof Boolean b) {
			return b;
		}
		if (v instanceof Number n) {
			return n.intValue() != 0;
		}
		String s = v == null ? "" : v.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static long longVal(Object v, long def) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v == null) {
			return def;
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static int intVal(Object v, int def) {
		if (v instanceof Number n) {
			return n.intValue();
		}
		if (v == null) {
			return def;
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}
}
