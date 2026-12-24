package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class OrderCheckoutResourceService {

	private final OrderStockResourcePort stockPort;
	private final OrderCouponResourcePort couponPort;
	private final OrderPointResourcePort pointPort;
	private final OrderQuotaResourcePort quotaPort;
	private final OrderResourceLineFactory lineFactory;
	private final OrderCheckoutSnapshotService snapshotService;
	private final ObjectMapper objectMapper;

	public OrderCheckoutResourceService(
			OrderStockResourcePort stockPort,
			OrderCouponResourcePort couponPort,
			OrderPointResourcePort pointPort,
			OrderQuotaResourcePort quotaPort,
			OrderResourceLineFactory lineFactory,
			OrderCheckoutSnapshotService snapshotService,
			ObjectMapper objectMapper) {
		this.stockPort = stockPort;
		this.couponPort = couponPort;
		this.pointPort = pointPort;
		this.quotaPort = quotaPort;
		this.lineFactory = lineFactory;
		this.snapshotService = snapshotService;
		this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
	}

	public void occupy(OrderCheckoutSnapshot snap) {
		NormalOrderCreateState state = restoreState(snap);
		List<OrderResourceLine> lines = lineFactory.fromCreateParams(state);
		List<String> codes = lineFactory.couponCodesOf(state);
		int point = lineFactory.pointOf(state);
		long companyId = snap.getCompanyId();
		long userId = snap.getUserId();
		long orderId = snap.getReservedOrderId();
		boolean stockOk = false;
		boolean couponOk = false;
		boolean pointOk = false;
		try {
			stockPort.freezeStock(companyId, orderId, lines);
			stockOk = true;
			couponPort.freezeCoupon(companyId, userId, orderId, codes);
			couponOk = true;
			pointPort.freezePoint(companyId, userId, orderId, point);
			pointOk = true;
			quotaPort.reserveQuota(companyId, userId, orderId, lines);
			persistDualSplitToSnapshot(snap, state, lines);
		} catch (RuntimeException ex) {
			if (pointOk) {
				pointPort.releasePoint(companyId, userId, orderId, point, false);
			}
			if (couponOk) {
				couponPort.releaseCoupon(companyId, userId, orderId, false);
			}
			if (stockOk) {
				stockPort.releaseStock(companyId, orderId, lines);
			}
			throw ex;
		}
	}

	public void releaseUnconfirmed(OrderCheckoutSnapshot snap) {
		if (snap == null || !stillOccupiesResources(snap)) {
			return;
		}
		NormalOrderCreateState state = restoreState(snap);
		List<OrderResourceLine> lines = lineFactory.fromCreateParams(state);
		stockPort.releaseStock(snap.getCompanyId(), snap.getReservedOrderId(), lines);
		couponPort.releaseCoupon(snap.getCompanyId(), snap.getUserId(), snap.getReservedOrderId(), false);
		pointPort.releasePoint(
				snap.getCompanyId(),
				snap.getUserId(),
				snap.getReservedOrderId(),
				lineFactory.pointOf(state),
				false);
		quotaPort.releaseQuota(snap.getCompanyId(), snap.getUserId(), snap.getReservedOrderId(), lines);
	}

	public void confirmAfterOrder(OrderCheckoutSnapshot snap) {
		NormalOrderCreateState state = restoreState(snap);
		couponPort.confirmCoupon(snap.getCompanyId(), snap.getUserId(), snap.getReservedOrderId());
		pointPort.confirmPoint(
				snap.getCompanyId(),
				snap.getUserId(),
				snap.getReservedOrderId(),
				lineFactory.pointOf(state));
		quotaPort.confirmQuota(snap.getCompanyId(), snap.getReservedOrderId());
	}

	private NormalOrderCreateState restoreState(OrderCheckoutSnapshot snap) {
		NormalOrderCreateState state = new NormalOrderCreateState();
		mergeJson(snap.getParamsJson(), state.getParams());
		mergeJson(snap.getOrderDataJson(), state.getOrderData());
		long orderId = snap.getReservedOrderId();
		state.getOrdersInsertResult().put("order_id", orderId);
		return state;
	}

	private void persistDualSplitToSnapshot(
			OrderCheckoutSnapshot snap, NormalOrderCreateState state, List<OrderResourceLine> lines) {
		if (snap == null || lines == null || lines.isEmpty()) {
			return;
		}
		Map<String, Object> orderData = state.getOrderData();
		Object itemsRaw = orderData == null ? null : orderData.get("items");
		if (!(itemsRaw instanceof List<?> items) || items.isEmpty()) {
			return;
		}
		boolean wrote = false;
		boolean[] used = new boolean[items.size()];
		for (OrderResourceLine line : lines) {
			if (line == null || !line.isStorePoolSplitPersisted() || !isDualPool(line.getPoolType())) {
				continue;
			}
			int index = findMatchingItemIndex(items, used, line);
			if (index < 0) {
				continue;
			}
			Object raw = items.get(index);
			if (!(raw instanceof Map<?, ?>)) {
				continue;
			}
			@SuppressWarnings("unchecked")
			Map<String, Object> item = (Map<String, Object>) raw;
			item.put("store_pool_num", line.getStorePoolNum());
			item.put("store_pool_split_persisted", true);
			used[index] = true;
			wrote = true;
		}
		if (!wrote) {
			return;
		}
		try {
			String json = objectMapper.writeValueAsString(orderData);
			snap.setOrderDataJson(json);
			if (snapshotService != null && snap.getSnapshotId() != null && snap.getSnapshotId() > 0L) {
				snapshotService.updateOrderDataJson(snap.getSnapshotId(), json);
			}
		} catch (IOException ex) {
			throw new IllegalStateException("Invalid checkout snapshot JSON", ex);
		}
	}

	private static boolean isDualPool(String poolType) {
		return "DUAL".equalsIgnoreCase(poolType) || "MERGED".equalsIgnoreCase(poolType);
	}

	private static int findMatchingItemIndex(List<?> items, boolean[] used, OrderResourceLine line) {
		for (int i = 0; i < items.size(); i++) {
			if (used[i] || !(items.get(i) instanceof Map<?, ?> item)) {
				continue;
			}
			if (longVal(item.get("item_id")) != line.getItemId()) {
				continue;
			}
			String itemType = stringVal(item.get("order_item_type"));
			if (itemType.isEmpty()) {
				itemType = truthy(item.get("is_gift")) || truthy(item.get("gift")) ? "gift" : "normal";
			}
			if (itemType.equalsIgnoreCase(line.getOrderItemType())) {
				return i;
			}
		}
		return -1;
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

	private static String stringVal(Object raw) {
		return raw == null ? "" : String.valueOf(raw).trim();
	}

	private static boolean truthy(Object raw) {
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			return n.intValue() != 0;
		}
		String text = stringVal(raw);
		return "1".equals(text) || "true".equalsIgnoreCase(text);
	}

	private static boolean stillOccupiesResources(OrderCheckoutSnapshot snap) {
		String status = snap.getStatus();
		if (status == null || status.isBlank()) {
			return true;
		}
		return OrderCheckoutSnapshotStatus.occupiesResources(status);
	}

	private void mergeJson(String raw, Map<String, Object> target) {
		if (raw == null || raw.isBlank()) {
			return;
		}
		try {
			Map<String, Object> parsed =
					objectMapper.readValue(raw, new TypeReference<LinkedHashMap<String, Object>>() {});
			if (parsed != null) {
				target.putAll(parsed);
			}
		} catch (IOException ex) {
			throw new IllegalStateException("Invalid checkout snapshot JSON", ex);
		}
	}
}