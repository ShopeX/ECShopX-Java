package cn.shopex.ecshopx.orders.service.presale;

import java.util.Map;
import org.springframework.util.StringUtils;

/**
 * C 端（买家）预售取消门禁，对齐 {@code 商品预售-取消与退定金-开发约定.md}。
 *
 * <p>后管不走本类；在基础 {@code can_apply_cancel} 已为 1 时再与本结果取交。
 */
public final class OrderPresaleBuyerCancelEligibility {

	private OrderPresaleBuyerCancelEligibility() {}

	/** 非预售恒 true；预售按阶段判定。 */
	public static boolean allowsCancel(Map<String, Object> orderInfo) {
		return allowsCancel(orderInfo, (int) (System.currentTimeMillis() / 1000L));
	}

	public static boolean allowsCancel(Map<String, Object> orderInfo, int nowEpochSeconds) {
		if (orderInfo == null || !OrderPresaleSnapshotSupport.isPresaleFlag(orderInfo.get("is_presale"))) {
			return true;
		}
		String payStatus = str(orderInfo.get("pay_status"));
		// 待付定金/全款：与普通未付一致，允许取消
		if ("NOTPAY".equalsIgnoreCase(payStatus)) {
			return true;
		}
		// 待发货（应付已齐）
		if ("PAYED".equalsIgnoreCase(payStatus)) {
			return true;
		}
		// 定金已付、待付尾款
		if (!"ADVANCE_PAY".equalsIgnoreCase(payStatus) && !"TAIL_PAY".equalsIgnoreCase(payStatus)) {
			return false;
		}
		Integer tailStart = resolveTailStart(orderInfo);
		Integer tailEnd = resolveTailEnd(orderInfo);
		// 未进尾款期：定金窗内已付可取消；过定金窗未开尾款窗不可取消
		if (tailStart != null && nowEpochSeconds < tailStart) {
			return inDepositPaymentWindow(orderInfo, nowEpochSeconds);
		}
		// 已过尾款期：留给系统超时，C 不可取消
		if (tailEnd != null && nowEpochSeconds > tailEnd) {
			return false;
		}
		// 尾款期内：仅配置可退定金才可取消
		if (tailStart != null || tailEnd != null) {
			return depositRefundable(orderInfo);
		}
		// 快照无尾款窗：保守禁止 C 取消
		return false;
	}

	/** 若当前 {@code can_apply_cancel}=1 但不满足买家预售门禁，则置 0。 */
	public static void applyToCanApplyCancel(Map<String, Object> orderInfo) {
		applyToCanApplyCancel(orderInfo, (int) (System.currentTimeMillis() / 1000L));
	}

	public static void applyToCanApplyCancel(Map<String, Object> orderInfo, int nowEpochSeconds) {
		if (orderInfo == null) {
			return;
		}
		if (!isTruthyOne(orderInfo.get("can_apply_cancel"))) {
			return;
		}
		if (!allowsCancel(orderInfo, nowEpochSeconds)) {
			orderInfo.put("can_apply_cancel", 0);
		}
	}

	private static Integer resolveTailStart(Map<String, Object> orderInfo) {
		Integer fromRow = intOrNull(orderInfo.get("presale_tail_start"));
		if (fromRow != null) {
			return fromRow;
		}
		return OrderPresaleSnapshotSupport.tailStartEpoch(snapshotJson(orderInfo));
	}

	private static Integer resolveTailEnd(Map<String, Object> orderInfo) {
		Integer fromRow = intOrNull(orderInfo.get("presale_tail_end"));
		if (fromRow != null) {
			return fromRow;
		}
		return OrderPresaleSnapshotSupport.tailEndEpoch(snapshotJson(orderInfo));
	}

	/** 快照 {@code deposit_start..deposit_end}；缺 end 则不在定金窗。 */
	private static boolean inDepositPaymentWindow(Map<String, Object> orderInfo, int nowEpochSeconds) {
		String json = snapshotJson(orderInfo);
		Integer depositEnd = OrderPresaleSnapshotSupport.depositEndEpoch(json);
		if (depositEnd == null || depositEnd <= 0 || nowEpochSeconds > depositEnd) {
			return false;
		}
		Integer depositStart = OrderPresaleSnapshotSupport.depositStartEpoch(json);
		if (depositStart != null && depositStart > 0 && nowEpochSeconds < depositStart) {
			return false;
		}
		return true;
	}

	private static boolean depositRefundable(Map<String, Object> orderInfo) {
		Object raw = orderInfo.get("deposit_refundable");
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw != null) {
			String t = String.valueOf(raw).trim();
			if ("1".equals(t) || "true".equalsIgnoreCase(t)) {
				return true;
			}
			if ("0".equals(t) || "false".equalsIgnoreCase(t)) {
				return false;
			}
		}
		return OrderPresaleSnapshotSupport.depositRefundable(snapshotJson(orderInfo));
	}

	private static String snapshotJson(Map<String, Object> orderInfo) {
		Object snap = orderInfo.get("presale_snapshot");
		return snap == null ? "" : String.valueOf(snap);
	}

	private static boolean isTruthyOne(Object raw) {
		if (raw instanceof Number n) {
			return n.intValue() == 1;
		}
		return "1".equals(String.valueOf(raw == null ? "" : raw).trim());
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
		if (!StringUtils.hasText(String.valueOf(o))) {
			return null;
		}
		try {
			return Integer.parseInt(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
