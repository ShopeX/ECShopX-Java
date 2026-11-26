package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OrderPresaleAppInfoSupportTest {

	private static Map<String, Object> appWithButtons(String... types) {
		List<Map<String, Object>> buttons = new ArrayList<>();
		for (String t : types) {
			Map<String, Object> b = new LinkedHashMap<>();
			b.put("type", t);
			b.put("name", t);
			buttons.add(b);
		}
		Map<String, Object> app = new LinkedHashMap<>();
		app.put("buttons", buttons);
		Map<String, Object> detailStatus = new LinkedHashMap<>();
		detailStatus.put("main_msg", "订单待付款");
		app.put("detail_status", detailStatus);
		return app;
	}

	@Test
	@DisplayName("待付定金：保留 payment")
	void notPayDepositKeepsPayment() {
		Map<String, Object> order = new LinkedHashMap<>();
		order.put("is_presale", true);
		order.put("order_status", "NOTPAY");
		order.put("pay_status", "NOTPAY");
		order.put("presale_type", "deposit");
		Map<String, Object> app = appWithButtons("payment", "cancel");
		OrderPresaleAppInfoSupport.adjustPresalePaymentButton(order, app);
		assertThat(buttonTypes(app)).containsExactly("payment", "cancel");
	}

	@Test
	@DisplayName("已付定金且未到尾款窗：去掉 payment，保留 cancel")
	void advancePayBeforeTailWindowHidesPayment() {
		int future = (int) (System.currentTimeMillis() / 1000L) + 86_400;
		int later = future + 86_400;
		Map<String, Object> order = new LinkedHashMap<>();
		order.put("is_presale", true);
		order.put("order_status", "NOTPAY");
		order.put("pay_status", "ADVANCE_PAY");
		order.put("presale_tail_start", future);
		order.put("presale_tail_end", later);
		order.put("order_status_msg", "待付尾款");
		Map<String, Object> app = appWithButtons("payment", "cancel", "markdown");
		OrderPresaleAppInfoSupport.adjustPresalePaymentButton(order, app);
		assertThat(buttonTypes(app)).containsExactly("cancel", "markdown");
	}

	@Test
	@DisplayName("尾款窗内 TAIL_PAY：保留 payment")
	void tailPayInWindowKeepsPayment() {
		int past = (int) (System.currentTimeMillis() / 1000L) - 3600;
		int future = (int) (System.currentTimeMillis() / 1000L) + 86_400;
		Map<String, Object> order = new LinkedHashMap<>();
		order.put("is_presale", true);
		order.put("order_status", "NOTPAY");
		order.put("pay_status", "TAIL_PAY");
		order.put("presale_tail_start", past);
		order.put("presale_tail_end", future);
		Map<String, Object> app = appWithButtons("payment", "cancel");
		OrderPresaleAppInfoSupport.adjustPresalePaymentButton(order, app);
		assertThat(buttonTypes(app)).containsExactly("payment", "cancel");
	}

	@Test
	@DisplayName("C 端详情去掉后管按钮含 refund_deposit")
	void stripAdminOnlyButtons() {
		Map<String, Object> app =
				appWithButtons("payment", "cancel", "markdown", "contact", "refund_deposit");
		OrderPresaleAppInfoSupport.stripAdminOnlyButtons(app);
		assertThat(buttonTypes(app)).containsExactly("payment", "cancel");
	}

	@Test
	@DisplayName("can_apply_cancel=0 时去掉 cancel 按钮")
	void syncCancelButtonRemovesWhenCannotApply() {
		Map<String, Object> order = new LinkedHashMap<>();
		order.put("can_apply_cancel", 0);
		Map<String, Object> app = appWithButtons("payment", "cancel");
		OrderPresaleAppInfoSupport.syncCancelButtonWithCanApplyCancel(order, app);
		assertThat(buttonTypes(app)).containsExactly("payment");
	}

	@SuppressWarnings("unchecked")
	private static List<String> buttonTypes(Map<String, Object> app) {
		List<Map<String, Object>> buttons = (List<Map<String, Object>>) app.get("buttons");
		return buttons.stream()
				.map(b -> String.valueOf(b.get("type")))
				.toList();
	}
}