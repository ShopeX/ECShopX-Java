package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import java.util.Map;
import org.springframework.util.StringUtils;

/**
 * 预售 C 端拉起渠道支付时，{@code auto_cancel_time} → 微信 {@code time_expire} 的口径修正。
 *
 * <p>定金预售进入尾款阶段后，订单列 {@code auto_cancel_time} 仍为创单时「未付定金」截止，沿用会导致
 * {@code time_expire} 早于当前（微信报「time_expire 时间过短」）。尾款支付改用 {@code tail_end} /
 * {@code tail_pay_deadline}，并保证不短于微信要求的约 5 分钟。
 */
public final class OrderPresaleWxPayExpireSupport {

	/** 与 {@link cn.shopex.ecshopx.orders.service.payment.OrdersExternalWxPayV2Requests} 回退一致。 */
	private static final long WECHAT_MIN_LEAD_SECONDS = 300L;

	private OrderPresaleWxPayExpireSupport() {}

	public static Object resolveTradeAutoCancelTime(NormalOrders order, Map<String, Object> orderInfoFallback) {
		if (order != null) {
			return resolveFromOrder(order);
		}
		if (orderInfoFallback != null) {
			return orderInfoFallback.get("auto_cancel_time");
		}
		return null;
	}

	private static Object resolveFromOrder(NormalOrders order) {
		if (!OrderPresaleSnapshotSupport.isPresaleFlag(order.getIsPresale())) {
			return order.getAutoCancelTime();
		}
		if (!isDepositPresaleTailPayment(order)) {
			return order.getAutoCancelTime();
		}
		long tailEnd = tailEndEpoch(order);
		if (tailEnd <= 0L) {
			return order.getAutoCancelTime();
		}
		long now = System.currentTimeMillis() / 1000L;
		long minExpire = now + WECHAT_MIN_LEAD_SECONDS;
		long expire = tailEnd;
		if (expire < minExpire) {
			expire = minExpire;
		}
		return String.valueOf(expire);
	}

	/** 定金预售已付定金、待付尾款（主单常仍为 NOTPAY）。 */
	public static boolean isDepositPresaleAwaitingTail(NormalOrders order) {
		return isDepositPresaleTailPayment(order);
	}

	/** 尾款关单截止秒；无则 0。 */
	public static long tailPayDeadlineEpoch(NormalOrders order) {
		return tailEndEpoch(order);
	}

	private static boolean isDepositPresaleTailPayment(NormalOrders order) {
		if (!"deposit".equals(presaleType(order))) {
			return false;
		}
		String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
		return "ADVANCE_PAY".equals(payStatus) || "TAIL_PAY".equals(payStatus);
	}

	private static String presaleType(NormalOrders order) {
		String type = OrderPresaleSnapshotSupport.presaleType(order.getPresaleSnapshot());
		return StringUtils.hasText(type) ? type : "deposit";
	}

	private static long tailEndEpoch(NormalOrders order) {
		if (order.getTailPayDeadline() != null && order.getTailPayDeadline() > 0) {
			return order.getTailPayDeadline().longValue();
		}
		Integer end = OrderPresaleSnapshotSupport.tailEndEpoch(order.getPresaleSnapshot());
		return end == null ? 0L : end.longValue();
	}
}