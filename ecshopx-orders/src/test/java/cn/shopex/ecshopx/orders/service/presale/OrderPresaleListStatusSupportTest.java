package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.Mockito.mock;

import cn.shopex.ecshopx.orders.service.admin.AdminOrderDetailStatusAppApplier;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OrderPresaleListStatusSupportTest {

	private final AdminOrderDetailStatusAppApplier applier =
			new AdminOrderDetailStatusAppApplier(mock(OrderPresaleRefundDepositButtonSupport.class));

	@Test
	void depositNotPayShowsWaitDeposit() {
		Map<String, Object> row = presaleRow("deposit", "NOTPAY", "NOTPAY");
		applier.apply(row, Map.of(), "", "front_list");
		assertThat(row.get("order_status_msg")).isEqualTo("待付定金");
		assertThat(row.get("order_status_des")).isEqualTo("PRESALE_WAIT_DEPOSIT");
	}

	@Test
	void fullNotPayShowsWaitFull() {
		Map<String, Object> row = presaleRow("full", "NOTPAY", "NOTPAY");
		applier.apply(row, Map.of(), "", "front_list");
		assertThat(row.get("order_status_msg")).isEqualTo("待付全款");
		assertThat(row.get("order_status_des")).isEqualTo("PRESALE_WAIT_FULL");
	}

	@Test
	void tailPhaseShowsWaitTail() {
		Map<String, Object> row = presaleRow("deposit", "NOTPAY", "TAIL_PAY");
		applier.apply(row, Map.of(), "", "front_list");
		assertThat(row.get("order_status_msg")).isEqualTo("待付尾款");
		assertThat(row.get("order_status_des")).isEqualTo("PRESALE_WAIT_TAIL");
	}

	@Test
	void advancePayAlsoShowsWaitTail() {
		Map<String, Object> row = presaleRow("deposit", "NOTPAY", "ADVANCE_PAY");
		applier.apply(row, Map.of(), "", "front_list");
		assertThat(row.get("order_status_msg")).isEqualTo("待付尾款");
	}

	@Test
	void advancePayCancelWaitProcessShowsRefundPendingAndConfirmButton() {
		Map<String, Object> row = presaleRow("deposit", "NOTPAY", "ADVANCE_PAY");
		row.put("cancel_status", "WAIT_PROCESS");
		row.put("order_id", 1L);
		row.put("company_id", 1L);
		row.put("update_time", 1796623815);
		applier.apply(row, Map.of(), "shop", "api");
		assertThat(row.get("order_status_msg")).isEqualTo("退款处理中");
		assertThat(row.get("order_status_des")).isEqualTo("PAYED_WAIT_PROCESS");
		@SuppressWarnings("unchecked")
		Map<String, Object> appInfo = (Map<String, Object>) row.get("app_info");
		@SuppressWarnings("unchecked")
		java.util.List<Map<String, Object>> buttons =
				(java.util.List<Map<String, Object>>) appInfo.get("buttons");
		assertThat(buttons).anyMatch(b -> "confirmcancel".equals(b.get("type")));
	}

	@Test
	void frontListTailWindowNonRefundableDepositClearsCanApplyCancel() {
		int now = (int) (System.currentTimeMillis() / 1000L);
		Map<String, Object> row = presaleRow("deposit", "NOTPAY", "TAIL_PAY");
		row.put("can_apply_cancel", 1);
		row.put("deposit_refundable", false);
		row.put("presale_tail_start", now - 60);
		row.put("presale_tail_end", now + 86_400);
		applier.apply(row, Map.of(), "", "front_list");
		assertThat(row.get("can_apply_cancel")).isEqualTo(0);
	}

	@Test
	void payedUsesFulfillmentMessage() {
		Map<String, Object> row = presaleRow("deposit", "PAYED", "PAYED");
		row.put("delivery_status", "PENDING");
		applier.apply(row, Map.of(), "", "front_list");
		assertThat(row.get("order_status_msg")).isEqualTo("待发货");
	}

	@Test
	void nonPresaleUnchanged() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("is_presale", false);
		row.put("order_status", "NOTPAY");
		row.put("pay_status", "NOTPAY");
		applier.apply(row, Map.of(), "", "front_list");
		assertThat(row.get("order_status_msg")).isEqualTo("待支付");
	}

	@Test
	void depositPaidPresaleDoesNotUseNormalAutoCancel() {
		assertThat(OrderPresaleSnapshotSupport.depositPaidStatus("ADVANCE_PAY")).isTrue();
		assertThat(OrderPresaleSnapshotSupport.depositPaidStatus("TAIL_PAY")).isTrue();
		assertThat(OrderPresaleSnapshotSupport.depositPaidStatus("NOTPAY")).isFalse();
	}

	private static Map<String, Object> presaleRow(String type, String orderStatus, String payStatus) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("is_presale", true);
		row.put("presale_type", type);
		row.put("order_status", orderStatus);
		row.put("pay_status", payStatus);
		row.put("receipt_type", "express");
		row.put("cancel_status", "NO_APPLY_CANCEL");
		return row;
	}
}
