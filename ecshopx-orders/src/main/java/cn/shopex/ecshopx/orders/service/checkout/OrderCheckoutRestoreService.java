package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class OrderCheckoutRestoreService {

	private static final ObjectMapper FALLBACK_JSON = new ObjectMapper();

	private final OrderCheckoutSnapshotService snapshotService;
	private final ObjectMapper objectMapper;

	public OrderCheckoutRestoreService(
			OrderCheckoutSnapshotService snapshotService, ObjectMapper objectMapper) {
		this.snapshotService = snapshotService;
		this.objectMapper = objectMapper != null ? objectMapper : FALLBACK_JSON;
	}

	public void attachActiveFrontCouponLock(long companyId, long userId, Map<String, Object> params) {
		if (params == null) {
			return;
		}
		Optional<OrderCheckoutSnapshot> active =
				snapshotService.findActive(companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		if (active.isEmpty()) {
			return;
		}
		OrderCheckoutSnapshot snap = active.get();
		if (!OrderCheckoutSnapshotStatus.PAYING.equals(snap.getStatus())) {
			return;
		}
		Long reservedOrderId = snap.getReservedOrderId();
		if (reservedOrderId != null && reservedOrderId > 0L) {
			params.put("checkout_lock_order_id", reservedOrderId);
		}
		attachOwnOccupy(snap, params);
	}

	private void attachOwnOccupy(OrderCheckoutSnapshot snap, Map<String, Object> params) {
		Map<String, Object> orderData = parseJsonMap(snap.getOrderDataJson());
		String fingerprint = goodsFingerprint(orderData);
		if (!goodsFingerprintComparable(fingerprint)) {
			return;
		}
		List<Map<String, Object>> occupyItems = occupyItemsOf(orderData);
		if (occupyItems.isEmpty()) {
			return;
		}
		params.put("checkout_occupy_fingerprint", fingerprint);
		params.put("checkout_occupy_items", occupyItems);
	}

	private static List<Map<String, Object>> occupyItemsOf(Map<String, Object> orderData) {
		Object lines = orderData.get("items");
		if (!(lines instanceof List<?> list)) {
			return List.of();
		}
		List<Map<String, Object>> occupyItems = new ArrayList<>();
		for (Object row : list) {
			if (!(row instanceof Map<?, ?> map)) {
				continue;
			}
			Object itemId = map.get("item_id");
			if (itemId == null) {
				itemId = map.get("itemId");
			}
			Object num = map.get("num");
			if (itemId == null || num == null) {
				continue;
			}
			Map<String, Object> occupy = new LinkedHashMap<>();
			occupy.put("item_id", itemId);
			occupy.put("num", num);
			if (map.get("store_pool_num") != null) {
				occupy.put("store_pool_num", map.get("store_pool_num"));
			}
			if (map.get("store_pool_split_persisted") != null) {
				occupy.put("store_pool_split_persisted", map.get("store_pool_split_persisted"));
			}
			occupyItems.add(occupy);
		}
		return occupyItems;
	}

	public Map<String, Object> restoreFrontCheckout(
			long companyId, long userId, Map<String, Object> currentCart) {
		Optional<OrderCheckoutSnapshot> active =
				snapshotService.findActive(companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_FRONT);
		if (active.isEmpty()) {
			return Map.of("restore_snapshot", false, "checkout", currentCart);
		}
		OrderCheckoutSnapshot snap = active.get();
		String snapGoods = goodsFingerprint(snap);
		String cartGoods = goodsFingerprint(currentCart);
		boolean sameGoods =
				goodsFingerprintComparable(snapGoods)
						&& goodsFingerprintComparable(cartGoods)
						&& snapGoods.equals(cartGoods);
		if (sameGoods) {
			return Map.of(
					"restore_snapshot", true,
					"order_data", parseJson(snap.getOrderDataJson()),
					"params", parseJson(snap.getParamsJson()));
		}
		return Map.of(
				"restore_snapshot", false,
				"keep_old_snapshot", true,
				"checkout", currentCart);
	}

	static String goodsFingerprint(OrderCheckoutSnapshot snap) {
		return goodsFingerprint(parseJsonMap(snap != null ? snap.getOrderDataJson() : null));
	}

	static boolean goodsFingerprintComparable(String fingerprint) {
		return fingerprint != null && !fingerprint.isEmpty();
	}

	static String goodsFingerprint(Map<String, Object> source) {
		if (source == null || source.isEmpty()) {
			return "";
		}
		Object lines = source.get("lines");
		if (lines == null) {
			lines = source.get("items");
		}
		if (!(lines instanceof List<?> list)) {
			return "";
		}
		List<String> parts = new ArrayList<>();
		for (Object row : list) {
			if (!(row instanceof Map<?, ?> map)) {
				continue;
			}
			Object itemId = map.get("item_id");
			if (itemId == null) {
				itemId = map.get("itemId");
			}
			Object num = map.get("num");
			if (itemId != null && num != null) {
				parts.add(String.valueOf(itemId) + "x" + num);
			}
		}
		parts.sort(String::compareTo);
		return String.join(",", parts);
	}

	private Map<String, Object> parseJson(String raw) {
		return parseJsonMap(raw);
	}

	private static Map<String, Object> parseJsonMap(String raw) {
		if (raw == null || raw.isBlank()) {
			return new LinkedHashMap<>();
		}
		try {
			Map<String, Object> parsed =
					FALLBACK_JSON.readValue(raw, new TypeReference<LinkedHashMap<String, Object>>() {});
			return parsed != null ? parsed : new LinkedHashMap<>();
		} catch (JsonProcessingException e) {
			return new LinkedHashMap<>();
		}
	}
}