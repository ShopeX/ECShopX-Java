package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.payment.service.orderclose.CloseOutcome;
import cn.shopex.ecshopx.payment.service.orderclose.PaymentChannelClosePort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class OrderCheckoutReplaceService {

	public static final String CHECKOUT_ACTION_CONTINUE_PAY = "continue_pay";

	private static final ObjectMapper FALLBACK_JSON = new ObjectMapper();
	private static final Set<String> ORDER_DATA_PRESENTATION_KEYS =
			Set.of("fingerprint", "receiver_address");

	private final PaymentChannelClosePort closePort;
	private final OrderCheckoutResourceService resourceService;
	private final OrderCheckoutSnapshotService snapshotService;
	private final OrderCheckoutMaterializeService materializeService;
	private final TradeMapper tradeMapper;
	private final ObjectMapper objectMapper;

	public OrderCheckoutReplaceService(
			PaymentChannelClosePort closePort,
			OrderCheckoutResourceService resourceService,
			OrderCheckoutSnapshotService snapshotService,
			OrderCheckoutMaterializeService materializeService,
			TradeMapper tradeMapper,
			ObjectMapper objectMapper) {
		this.closePort = closePort;
		this.resourceService = resourceService;
		this.snapshotService = snapshotService;
		this.materializeService = materializeService;
		this.tradeMapper = tradeMapper;
		this.objectMapper = objectMapper;
	}

	/**
	 * After the old trade was paid and materialized: create a new {@code PAYING} snapshot from the
	 * current checkout page and occupy resources (no channel close).
	 */
	public OrderCheckoutSnapshot createPayingSnapshotForContinuePay(
			long companyId,
			long userId,
			String scope,
			String payType,
			int totalFee,
			long expireAt,
			String paramsJson,
			String orderDataJson) {
		Map<String, Object> currentPage = buildContinuePayPage(payType, totalFee, paramsJson, orderDataJson);
		String resolvedPayType = StringUtils.hasText(payType) ? payType : "wxpay";
		String resolvedParams = resolveParamsJson(currentPage);
		String resolvedOrderData = toJson(mergeOrderDataMap("{}", currentPage));
		OrderCheckoutSnapshot neu =
				snapshotService.createPayingSnapshot(
						companyId,
						userId,
						scope,
						resolvedPayType,
						totalFee,
						expireAt,
						resolvedParams,
						resolvedOrderData);
		try {
			resourceService.occupy(neu);
		} catch (RuntimeException ex) {
			snapshotService.markStatus(neu.getSnapshotId(), OrderCheckoutSnapshotStatus.VOIDED);
			throw ex;
		}
		return neu;
	}

	private Map<String, Object> buildContinuePayPage(
			String payType, int totalFee, String paramsJson, String orderDataJson) {
		Map<String, Object> page = new LinkedHashMap<>();
		page.put("pay_type", payType);
		page.put("total_fee", totalFee);
		mergeJsonInto(page, paramsJson);
		mergeJsonInto(page, orderDataJson);
		return page;
	}

	private void mergeJsonInto(Map<String, Object> target, String raw) {
		if (raw == null || raw.isBlank()) {
			return;
		}
		ObjectMapper mapper = objectMapper != null ? objectMapper : FALLBACK_JSON;
		try {
			@SuppressWarnings("unchecked")
			Map<String, Object> parsed = mapper.readValue(raw, LinkedHashMap.class);
			if (parsed != null) {
				target.putAll(parsed);
			}
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Invalid checkout payload", e);
		}
	}

	public ReplaceResult repay(OrderCheckoutSnapshot oldSnap, Map<String, Object> currentPage) {
		if (oldSnap == null) {
			throw new ResourceException("结算快照不存在");
		}
		if (!isMaterialChange(oldSnap, currentPage)) {
			String mergedOrderData = mergeOrderDataJson(oldSnap.getOrderDataJson(), currentPage);
			snapshotService.updateOrderDataJson(oldSnap.getSnapshotId(), mergedOrderData);
			oldSnap.setOrderDataJson(mergedOrderData);
			String mergedParams = resolveParamsJson(currentPage);
			snapshotService.updateParamsJson(oldSnap.getSnapshotId(), mergedParams);
			oldSnap.setParamsJson(mergedParams);
			return ReplaceResult.ok(oldSnap);
		}
		return replaceWithMaterialChange(oldSnap, currentPage);
	}

	public AbandonResult abandonForCreateFirst(OrderCheckoutSnapshot oldSnap) {
		if (oldSnap == null) {
			throw new ResourceException("结算快照不存在");
		}
		if (OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER.equals(oldSnap.getStatus())) {
			throw new ResourceException("支付处理中，请稍后查询");
		}
		if (StringUtils.hasText(oldSnap.getTradeId())) {
			CloseOutcome outcome =
					closePort.closeUnpaidTrade(
							oldSnap.getCompanyId(), oldSnap.getPayType(), oldSnap.getTradeId());
			if (outcome == CloseOutcome.STILL_UNPAID) {
				throw new ResourceException("关闭旧支付失败，请稍后重试");
			}
			if (outcome == CloseOutcome.ALREADY_PAID) {
				Trade trade = loadTrade(oldSnap.getTradeId());
				if (trade == null) {
					throw new ResourceException("支付处理中，请稍后查询");
				}
				materializeService.onPaidTrade(trade);
				return AbandonResult.popup(oldSnap.getReservedOrderId());
			}
		}
		if (OrderCheckoutSnapshotStatus.occupiesResources(oldSnap.getStatus())) {
			resourceService.releaseUnconfirmed(oldSnap);
		}
		snapshotService.markStatus(oldSnap.getSnapshotId(), OrderCheckoutSnapshotStatus.VOIDED);
		return AbandonResult.abandoned();
	}

	private ReplaceResult replaceWithMaterialChange(
			OrderCheckoutSnapshot oldSnap, Map<String, Object> currentPage) {
		AbandonResult abandoned = abandonForCreateFirst(oldSnap);
		if (abandoned.needPopup()) {
			return ReplaceResult.popup(abandoned.oldOrderId(), oldSnap);
		}
		int snapshotFee =
				intVal(
						currentPage.get("pay_fee"),
						intVal(currentPage.get("total_fee"), oldSnap.getTotalFee()));
		String payType = resolvePayType(oldSnap, currentPage);
		String orderDataJson = toJson(mergeOrderDataMap(oldSnap.getOrderDataJson(), currentPage));
		String scope =
				StringUtils.hasText(oldSnap.getScope())
						? oldSnap.getScope()
						: OrderCheckoutSnapshotStatus.SCOPE_FRONT;
		long expireAt =
				oldSnap.getExpireAt() != null && oldSnap.getExpireAt() > 0L
						? oldSnap.getExpireAt()
						: 0L;
		String paramsJson = resolveParamsJson(currentPage);
		OrderCheckoutSnapshot neu =
				snapshotService.createPayingSnapshot(
						oldSnap.getCompanyId(),
						oldSnap.getUserId(),
						scope,
						payType,
						snapshotFee,
						expireAt,
						paramsJson,
						orderDataJson);
		try {
			resourceService.occupy(neu);
		} catch (RuntimeException ex) {
			snapshotService.markStatus(neu.getSnapshotId(), OrderCheckoutSnapshotStatus.VOIDED);
			throw ex;
		}
		return ReplaceResult.ok(neu);
	}

	boolean isMaterialChange(OrderCheckoutSnapshot oldSnap, Map<String, Object> currentPage) {
		String newPayType = str(currentPage.get("pay_type"));
		if (StringUtils.hasText(oldSnap.getPayType())
				&& StringUtils.hasText(newPayType)
				&& !oldSnap.getPayType().equalsIgnoreCase(newPayType)) {
			return true;
		}
		int newFee = intVal(currentPage.get("total_fee"), oldSnap.getTotalFee());
		if (oldSnap.getTotalFee() != null && oldSnap.getTotalFee() != newFee) {
			return true;
		}
		Map<String, Object> oldOrderData = parseJsonMap(oldSnap.getOrderDataJson());
		Map<String, Object> oldParams = parseJsonMap(oldSnap.getParamsJson());
		String oldFingerprint = str(oldOrderData.get("fingerprint"));
		String newFingerprint = str(currentPage.get("fingerprint"));
		if (!Objects.equals(normalize(oldFingerprint), normalize(newFingerprint))) {
			return true;
		}
		if (!Objects.equals(lineFingerprintMerged(oldParams, oldOrderData), lineFingerprint(currentPage))) {
			return true;
		}
		if (!Objects.equals(couponFingerprintMerged(oldParams, oldOrderData), couponFingerprint(currentPage))) {
			return true;
		}
		if (!Objects.equals(pointValueMerged(oldParams, oldOrderData), pointValue(currentPage))) {
			return true;
		}
		String oldWarehouse = warehouseStoreFingerprint(oldParams, oldOrderData);
		String newWarehouse = warehouseStoreFingerprint(currentPage);
		return !Objects.equals(oldWarehouse, newWarehouse);
	}

	private static String warehouseStoreFingerprint(Map<String, Object>... sources) {
		TreeSet<String> parts = new TreeSet<>();
		if (sources != null) {
			for (Map<String, Object> source : sources) {
				collectWarehouseStoreKeys(source, parts);
			}
		}
		return String.join("|", parts);
	}

	private static final Set<String> WAREHOUSE_STORE_KEYS =
			Set.of("distributor_id", "shop_id", "receipt_type", "warehouse_id", "store_id");

	private static void collectWarehouseStoreKeys(Map<String, Object> source, TreeSet<String> parts) {
		if (source == null || source.isEmpty()) {
			return;
		}
		for (String key : WAREHOUSE_STORE_KEYS) {
			Object raw = source.get(key);
			if (raw == null) {
				continue;
			}
			String value = String.valueOf(raw).trim();
			if (!value.isEmpty()) {
				parts.add(key + "=" + value);
			}
		}
	}

	private Trade loadTrade(String tradeId) {
		if (!StringUtils.hasText(tradeId)) {
			return null;
		}
		return tradeMapper.selectById(tradeId.trim());
	}

	private static String resolvePayType(OrderCheckoutSnapshot oldSnap, Map<String, Object> currentPage) {
		String payType = str(currentPage.get("pay_type"));
		if (StringUtils.hasText(payType)) {
			return payType;
		}
		return oldSnap.getPayType();
	}

	private String resolveParamsJson(Map<String, Object> currentPage) {
		if (currentPage == null || currentPage.isEmpty()) {
			return "{}";
		}
		Object checkoutParams = currentPage.get("checkout_params");
		if (checkoutParams != null) {
			return serializeCheckoutParams(checkoutParams);
		}
		Map<String, Object> params = new LinkedHashMap<>();
		for (Map.Entry<String, Object> entry : currentPage.entrySet()) {
			String key = entry.getKey();
			if (isParamsMetaKey(key) || ORDER_DATA_PRESENTATION_KEYS.contains(key)) {
				continue;
			}
			params.put(key, entry.getValue());
		}
		return toJson(params);
	}

	private String serializeCheckoutParams(Object checkoutParams) {
		if (checkoutParams instanceof String raw) {
			return raw.isBlank() ? "{}" : raw;
		}
		if (checkoutParams instanceof Map<?, ?> map) {
			Map<String, Object> normalized = new LinkedHashMap<>();
			for (Map.Entry<?, ?> entry : map.entrySet()) {
				if (entry.getKey() != null) {
					normalized.put(String.valueOf(entry.getKey()), entry.getValue());
				}
			}
			return toJson(normalized);
		}
		return "{}";
	}

	private static boolean isParamsMetaKey(String key) {
		return "pay_type".equals(key) || "total_fee".equals(key) || "checkout_params".equals(key);
	}

	private static String mergeOrderDataJson(String existingJson, Map<String, Object> currentPage) {
		Map<String, Object> merged = mergeOrderDataMap(existingJson, currentPage);
		ObjectMapper mapper = FALLBACK_JSON;
		try {
			return mapper.writeValueAsString(merged);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Invalid checkout order data", e);
		}
	}

	private static Map<String, Object> mergeOrderDataMap(String existingJson, Map<String, Object> currentPage) {
		Map<String, Object> existing = parseJsonMap(existingJson);
		Map<String, Object> merged = new LinkedHashMap<>(existing);
		if (currentPage != null) {
			merged.putAll(currentPage);
		}
		restorePersistedDualSplit(existing, merged);
		return merged;
	}

	private static void restorePersistedDualSplit(Map<String, Object> existing, Map<String, Object> merged) {
		Object oldRaw = existing.get("items");
		if (oldRaw == null) {
			oldRaw = existing.get("lines");
		}
		String itemsKey = "items";
		Object newRaw = merged.get("items");
		if (newRaw == null) {
			newRaw = merged.get("lines");
			itemsKey = "lines";
		}
		if (!(oldRaw instanceof List<?> oldItems) || !(newRaw instanceof List<?> newItems)) {
			return;
		}
		boolean[] used = new boolean[oldItems.size()];
		List<Object> rewritten = new ArrayList<>();
		for (Object raw : newItems) {
			if (!(raw instanceof Map<?, ?> itemMap)) {
				rewritten.add(raw);
				continue;
			}
			Map<String, Object> item = new LinkedHashMap<>();
			for (Map.Entry<?, ?> entry : itemMap.entrySet()) {
				if (entry.getKey() != null) {
					item.put(String.valueOf(entry.getKey()), entry.getValue());
				}
			}
			int index = findMatchingPersistedItem(oldItems, used, item);
			if (index >= 0
					&& oldItems.get(index) instanceof Map<?, ?> oldItem
					&& truthySplitFlag(oldItem.get("store_pool_split_persisted"))) {
				item.put("store_pool_num", oldItem.get("store_pool_num"));
				item.put("store_pool_split_persisted", true);
				used[index] = true;
			}
			rewritten.add(item);
		}
		merged.put(itemsKey, rewritten);
	}

	private static int findMatchingPersistedItem(
			List<?> oldItems, boolean[] used, Map<String, Object> item) {
		long itemId = longVal(item.get("item_id") != null ? item.get("item_id") : item.get("itemId"));
		String itemType = itemTypeOf(item);
		for (int i = 0; i < oldItems.size(); i++) {
			if (used[i] || !(oldItems.get(i) instanceof Map<?, ?> oldItem)) {
				continue;
			}
			long oldItemId =
					longVal(oldItem.get("item_id") != null ? oldItem.get("item_id") : oldItem.get("itemId"));
			if (oldItemId != itemId) {
				continue;
			}
			if (itemType.equalsIgnoreCase(itemTypeOf(oldItem))) {
				return i;
			}
		}
		return -1;
	}

	private static String itemTypeOf(Map<?, ?> item) {
		String itemType = str(item.get("order_item_type"));
		if (itemType.isEmpty()) {
			itemType = str(item.get("orderItemType"));
		}
		if (itemType.isEmpty()) {
			itemType = truthySplitFlag(item.get("is_gift")) || truthySplitFlag(item.get("gift")) ? "gift" : "normal";
		}
		return itemType;
	}

	private static boolean truthySplitFlag(Object raw) {
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			return n.intValue() != 0;
		}
		String text = str(raw);
		return "1".equals(text) || "true".equalsIgnoreCase(text);
	}

	private static long longVal(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw == null) {
			return 0L;
		}
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException ex) {
			return 0L;
		}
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

	private String toJson(Map<String, Object> map) {
		ObjectMapper mapper = objectMapper != null ? objectMapper : FALLBACK_JSON;
		try {
			return mapper.writeValueAsString(map);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Invalid checkout payload", e);
		}
	}

	private static String lineFingerprintMerged(Map<String, Object> a, Map<String, Object> b) {
		String fromA = lineFingerprint(a);
		if (!fromA.isEmpty()) {
			return fromA;
		}
		return lineFingerprint(b);
	}

	private static String couponFingerprintMerged(Map<String, Object> a, Map<String, Object> b) {
		String fromA = couponFingerprint(a);
		if (!fromA.isEmpty()) {
			return fromA;
		}
		return couponFingerprint(b);
	}

	private static Integer pointValueMerged(Map<String, Object> a, Map<String, Object> b) {
		Integer fromA = pointValue(a);
		if (fromA != null) {
			return fromA;
		}
		return pointValue(b);
	}

	private static String lineFingerprint(Map<String, Object> source) {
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

	private static String couponFingerprint(Map<String, Object> source) {
		if (source == null || source.isEmpty()) {
			return "";
		}
		TreeSet<String> codes = new TreeSet<>();
		collectCouponCodes(source.get("coupon_codes"), codes);
		collectCouponCodes(source.get("couponCodes"), codes);
		collectCouponCodes(source.get("coupons"), codes);
		return String.join(",", codes);
	}

	private static void collectCouponCodes(Object raw, TreeSet<String> codes) {
		if (raw instanceof List<?> list) {
			for (Object item : list) {
				if (item != null) {
					String code = String.valueOf(item).trim();
					if (!code.isEmpty()) {
						codes.add(code);
					}
				}
			}
		}
	}

	private static Integer pointValue(Map<String, Object> source) {
		if (source == null || source.isEmpty()) {
			return null;
		}
		Object point = source.get("point");
		if (point == null) {
			point = source.get("points");
		}
		if (point == null) {
			point = source.get("use_point");
		}
		if (point == null) {
			return null;
		}
		return intVal(point, 0);
	}

	private static String normalize(String s) {
		return s == null ? "" : s.trim();
	}

	private static String nullToEmpty(String s) {
		return s == null ? "" : s;
	}

	private static int intVal(Object o, Integer defaultValue) {
		int fallback = defaultValue != null ? defaultValue : 0;
		if (o == null) {
			return fallback;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
	}

	public record ReplaceResult(OrderCheckoutSnapshot snapshot, boolean needPopup, Long oldOrderId) {

		public static ReplaceResult ok(OrderCheckoutSnapshot snapshot) {
			return new ReplaceResult(snapshot, false, null);
		}

		public static ReplaceResult popup(long oldOrderId, OrderCheckoutSnapshot snapshot) {
			return new ReplaceResult(snapshot, true, oldOrderId);
		}
	}

	public record AbandonResult(boolean needPopup, Long oldOrderId) {

		public static AbandonResult abandoned() {
			return new AbandonResult(false, null);
		}

		public static AbandonResult popup(Long oldOrderId) {
			return new AbandonResult(true, oldOrderId);
		}
	}
}