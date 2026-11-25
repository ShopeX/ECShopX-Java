package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OrderPresaleBuyerCancelEligibilityTest {

	private static final int NOW = 1_700_000_100;

	@Test
	@DisplayName("非预售不限制")
	void nonPresaleAlwaysAllowed() {
		Map<String, Object> o = new LinkedHashMap<>();
		o.put("is_presale", false);
		o.put("pay_status", "ADVANCE_PAY");
		assertThat(OrderPresaleBuyerCancelEligibility.allowsCancel(o, NOW)).isTrue();
	}

	@Test
	@DisplayName("待付定金 NOTPAY 可取消")
	void unpaidDepositAllowed() {
		assertThat(OrderPresaleBuyerCancelEligibility.allowsCancel(presale("NOTPAY", null, null, false), NOW))
				.isTrue();
	}

	@Test
	@DisplayName("未进尾款期不可取消")
	void beforeTailWindowDenied() {
		Map<String, Object> o = presale("ADVANCE_PAY", NOW + 1000, NOW + 2000, true);
		assertThat(OrderPresaleBuyerCancelEligibility.allowsCancel(o, NOW)).isFalse();
	}

	@Test
	@DisplayName("尾款期内可退定金则可取消")
	void inTailWindowRefundableAllowed() {
		Map<String, Object> o = presale("TAIL_PAY", NOW - 10, NOW + 1000, true);
		assertThat(OrderPresaleBuyerCancelEligibility.allowsCancel(o, NOW)).isTrue();
	}

	@Test
	@DisplayName("尾款期内不可退定金不可取消")
	void inTailWindowNonRefundableDenied() {
		Map<String, Object> o = presale("TAIL_PAY", NOW - 10, NOW + 1000, false);
		assertThat(OrderPresaleBuyerCancelEligibility.allowsCancel(o, NOW)).isFalse();
	}

	@Test
	@DisplayName("已过尾款期不可取消")
	void afterTailWindowDenied() {
		Map<String, Object> o = presale("ADVANCE_PAY", NOW - 2000, NOW - 100, true);
		assertThat(OrderPresaleBuyerCancelEligibility.allowsCancel(o, NOW)).isFalse();
	}

	@Test
	@DisplayName("待发货 PAYED 可取消（含不可退定金）")
	void payedAwaitingShipAllowedEvenIfNonRefundable() {
		Map<String, Object> o = presale("PAYED", NOW - 2000, NOW - 1000, false);
		assertThat(OrderPresaleBuyerCancelEligibility.allowsCancel(o, NOW)).isTrue();
	}

	@Test
	@DisplayName("applyToCanApplyCancel 仅在原为1时降为0")
	void applyIntersect() {
		Map<String, Object> o = presale("ADVANCE_PAY", NOW + 100, NOW + 200, true);
		o.put("can_apply_cancel", 1);
		OrderPresaleBuyerCancelEligibility.applyToCanApplyCancel(o, NOW);
		assertThat(o.get("can_apply_cancel")).isEqualTo(0);

		Map<String, Object> already = presale("PAYED", null, null, false);
		already.put("can_apply_cancel", 0);
		OrderPresaleBuyerCancelEligibility.applyToCanApplyCancel(already, NOW);
		assertThat(already.get("can_apply_cancel")).isEqualTo(0);
	}

	private static Map<String, Object> presale(
			String payStatus, Integer tailStart, Integer tailEnd, boolean depositRefundable) {
		Map<String, Object> o = new LinkedHashMap<>();
		o.put("is_presale", true);
		o.put("pay_status", payStatus);
		o.put("order_status", "PAYED".equals(payStatus) ? "PAYED" : "NOTPAY");
		if (tailStart != null) {
			o.put("presale_tail_start", tailStart);
		}
		if (tailEnd != null) {
			o.put("presale_tail_end", tailEnd);
		}
		o.put("deposit_refundable", depositRefundable);
		o.put(
				"presale_snapshot",
				"{\"presale_type\":\"deposit\",\"deposit_refundable\":"
						+ depositRefundable
						+ (tailStart != null ? ",\"tail_start\":" + tailStart : "")
						+ (tailEnd != null ? ",\"tail_end\":" + tailEnd : "")
						+ "}");
		return o;
	}
}
