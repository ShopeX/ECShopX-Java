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
					"snapshot_id", snap.getSnapshotId(),
					"order_data", parseJson(snap.getOrderDataJson()),
					"params", parseJson(snap.getParamsJson()));
		}
		return Map.of(
				"restore_snapshot", false,
				"snapshot_id", snap.getSnapshotId(),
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