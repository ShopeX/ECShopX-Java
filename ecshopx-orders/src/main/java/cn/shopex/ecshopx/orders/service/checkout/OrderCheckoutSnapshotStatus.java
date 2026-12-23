package cn.shopex.ecshopx.orders.service.checkout;

public final class OrderCheckoutSnapshotStatus {
	public static final String PAYING = "PAYING";
	public static final String PAY_FAILED_RETRYABLE = "PAY_FAILED_RETRYABLE";
	public static final String TIMED_OUT = "TIMED_OUT";
	public static final String PAID_WAIT_ORDER = "PAID_WAIT_ORDER";
	public static final String ORDERED = "ORDERED";
	public static final String VOIDED = "VOIDED";
	public static final String REFUNDED = "REFUNDED";
	public static final String REFUND_FAILED = "REFUND_FAILED";
	public static final String SCOPE_FRONT = "FRONT";
	public static final String SCOPE_SHOPADMIN = "SHOPADMIN";

	private OrderCheckoutSnapshotStatus() {}

	public static boolean occupiesResources(String status) {
		return PAYING.equals(status) || PAID_WAIT_ORDER.equals(status);
	}

	public static boolean keepsRowForLatePay(String status) {
		return TIMED_OUT.equals(status) || VOIDED.equals(status) || REFUND_FAILED.equals(status);
	}

	public static boolean isActiveFrontMutex(String status) {
		return PAYING.equals(status)
				|| PAY_FAILED_RETRYABLE.equals(status)
				|| TIMED_OUT.equals(status)
				|| PAID_WAIT_ORDER.equals(status);
	}
}