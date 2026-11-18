package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OrderPresaleEstimatedShipServiceTest {

	private final OrderPresaleEstimatedShipService service = new OrderPresaleEstimatedShipService();

	private static OrderPresalePaymentNode node(String type, String payStatus, Integer payTime) {
		OrderPresalePaymentNode n = new OrderPresalePaymentNode();
		n.setNodeType(type);
		n.setPayStatus(payStatus);
		n.setPayTime(payTime);
		return n;
	}

	@Test
	void specifiedDate_pendingUntilAllNodesPaid() {
		String snap = "{\"presale_type\":\"deposit\",\"ship_rule\":\"specified_date\",\"ship_date\":1800100000}";
		Map<String, Object> shipping =
				service.buildShipping(
						snap, List.of(node("deposit", "PAYED", 1), node("tail", "NOTPAY", null)));

		assertThat(shipping)
				.containsEntry("ship_rule", "specified_date")
				.containsEntry("ship_date", 1800100000)
				.containsEntry("estimated_ship_status", "pending_tail_pay")
				.doesNotContainKey("estimated_ship_at");
	}

	@Test
	void specifiedDate_confirmedWhenAllNodesPaid() {
		String snap = "{\"ship_rule\":\"specified_date\",\"ship_date\":1800100000}";
		Map<String, Object> shipping =
				service.buildShipping(snap, List.of(node("full", "PAYED", 1_790_000_000)));

		assertThat(shipping)
				.containsEntry("estimated_ship_status", "confirmed")
				.containsEntry("estimated_ship_at", 1800100000);
	}

	@Test
	void tailDays_confirmedFromTailPayTime() {
		String snap = "{\"ship_rule\":\"tail_days\",\"ship_days\":7}";
		int tailPaid = 1_790_000_000;
		Map<String, Object> shipping =
				service.buildShipping(
						snap,
						List.of(node("deposit", "PAYED", 1), node("tail", "PAYED", tailPaid)));

		assertThat(shipping)
				.containsEntry("ship_rule", "tail_days")
				.containsEntry("ship_days", 7)
				.containsEntry("estimated_ship_status", "confirmed")
				.containsEntry("estimated_ship_at", tailPaid + 7 * 86_400);
	}

	@Test
	void mirrorConfirmedShipAt_copiesOnlyWhenConfirmed() {
		Map<String, Object> orderInfo = new LinkedHashMap<>();
		Map<String, Object> presaleDetail = new LinkedHashMap<>();
		presaleDetail.put(
				"shipping",
				Map.of("estimated_ship_status", "confirmed", "estimated_ship_at", 1800100000));

		OrderPresaleEstimatedShipService.mirrorConfirmedShipAt(orderInfo, presaleDetail);

		assertThat(orderInfo).containsEntry("estimated_ship_at", 1800100000);
	}

	@Test
	void mirrorConfirmedShipAt_skipsPending() {
		Map<String, Object> orderInfo = new LinkedHashMap<>();
		Map<String, Object> presaleDetail = new LinkedHashMap<>();
		presaleDetail.put("shipping", Map.of("estimated_ship_status", "pending_tail_pay"));

		OrderPresaleEstimatedShipService.mirrorConfirmedShipAt(orderInfo, presaleDetail);

		assertThat(orderInfo).doesNotContainKey("estimated_ship_at");
	}
}