package cn.shopex.ecshopx.orders.service.presale;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.util.StringUtils;

/**
 * 预售订单详情 {@code app_info}：按支付阶段控制「收款」按钮，C 端过滤后管按钮。
 */
public final class OrderPresaleAppInfoSupport {

		private static final Set<String> ADMIN_ONLY_BUTTON_TYPES = Set.of(
				"contact",
				"mark",
				"confirmdeliverystaff",
				"canceldeliverystaff",
				"confirmpackag",
				"delivery",
				"delivery2",
				"updatedelivery",
				"consume",
				"accept",
				"confirmcancel",
				"refund_deposit",
				"markdown");

	private OrderPresaleAppInfoSupport() {}

	/** 小程序详情：去掉后管操作按钮。 */
	public static void stripAdminOnlyButtons(Map<String, Object> appInfo) {
		if (appInfo == null) {
			return;
		}
		removeButtonTypes(appInfo, ADMIN_ONLY_BUTTON_TYPES);
	}

	/** C 端：{@code can_apply_cancel!=1} 时去掉取消按钮。 */
	public static void syncCancelButtonWithCanApplyCancel(Map<String, Object> orderInfo, Map<String, Object> appInfo) {
		if (orderInfo == null || appInfo == null) {
			return;
		}
		Object raw = orderInfo.get("can_apply_cancel");
		boolean allowed = raw instanceof Number n ? n.intValue() == 1 : "1".equals(String.valueOf(raw == null ? "" : raw).trim());
		if (!allowed) {
			removeButtonTypes(appInfo, Set.of("cancel"));
		}
	}

	/**
	 * 预售未全款前：已付定金且未到/已过尾款窗时不展示 {@code payment}；全款或待付定金/全款保持默认可付。
	 */
	public static void adjustPresalePaymentButton(Map<String, Object> orderInfo, Map<String, Object> appInfo) {
		if (appInfo == null || orderInfo == null) {
			return;
		}
		if (!OrderPresaleSnapshotSupport.isPresaleFlag(orderInfo.get("is_presale"))) {
			return;
		}
		String orderStatus = str(orderInfo.get("order_status"));
		if (!"NOTPAY".equals(orderStatus)
				&& !"WAIT_PAID_CONFIRM".equals(orderStatus)
				&& !"PART_PAYMENT".equals(orderStatus)) {
			return;
		}
		String payStatus = str(orderInfo.get("pay_status"));
		if (!shouldShowPaymentButton(orderInfo, payStatus)) {
			removeButtonTypes(appInfo, Set.of("payment"));
		}
		syncPresaleDetailStatusMessage(orderInfo, appInfo);
	}

	static boolean shouldShowPaymentButton(Map<String, Object> orderInfo, String payStatus) {
		if ("NOTPAY".equals(payStatus)) {
			return true;
		}
		if ("ADVANCE_PAY".equals(payStatus) || "TAIL_PAY".equals(payStatus)) {
			return inTailWindow(orderInfo);
		}
		return false;
	}

	static boolean inTailWindow(Map<String, Object> order) {
		Integer start = intOrNull(order.get("presale_tail_start"));
		Integer end = intOrNull(order.get("presale_tail_end"));
		if (start == null && end == null) {
			Object snap = order.get("presale_snapshot");
			String json = snap == null ? "" : String.valueOf(snap);
			if (StringUtils.hasText(json)) {
				start = OrderPresaleSnapshotSupport.tailStartEpoch(json);
				end = OrderPresaleSnapshotSupport.tailEndEpoch(json);
			}
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		if (start != null && now < start) {
			return false;
		}
		if (end != null && now > end) {
			return false;
		}
		return start != null || end != null;
	}

	private static void syncPresaleDetailStatusMessage(Map<String, Object> orderInfo, Map<String, Object> appInfo) {
		Object msg = orderInfo.get("order_status_msg");
		if (msg == null || !StringUtils.hasText(String.valueOf(msg))) {
			return;
		}
		String text = String.valueOf(msg);
		appInfo.put("list_status_mag", text);
		@SuppressWarnings("unchecked")
		Map<String, Object> detailStatus =
				appInfo.get("detail_status") instanceof Map<?, ?> m
						? (Map<String, Object>) m
						: null;
		if (detailStatus != null) {
			detailStatus.put("main_msg", text);
		}
	}

	private static void removeButtonTypes(Map<String, Object> appInfo, Set<String> types) {
		Object raw = appInfo.get("buttons");
		if (!(raw instanceof List<?> list)) {
			return;
		}
		List<Map<String, Object>> kept = new ArrayList<>();
		for (Object row : list) {
			if (!(row instanceof Map<?, ?> m)) {
				continue;
			}
			Object typeObj = m.get("type");
			String type = typeObj == null ? "" : String.valueOf(typeObj);
			if (!types.contains(type)) {
				@SuppressWarnings("unchecked")
				Map<String, Object> copy = (Map<String, Object>) row;
				kept.add(copy);
			}
		}
		appInfo.put("buttons", kept);
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
	}

	private static Integer intOrNull(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}
}