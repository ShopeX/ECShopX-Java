package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OrderPresaleSnapshotSupportTest {

	private static final String SNAPSHOT =
			"{\"presale_type\":\"deposit\",\"deposit_refundable\":true,\"tail_start\":1790000000,\"tail_end\":1790008640}";

	@Test
	void parsesShipRuleFields() {
		String snap = "{\"ship_rule\":\"tail_days\",\"ship_days\":14}";
		assertThat(OrderPresaleSnapshotSupport.shipRule(snap)).isEqualTo("tail_days");
		assertThat(OrderPresaleSnapshotSupport.shipDays(snap)).isEqualTo(14);
		assertThat(OrderPresaleSnapshotSupport.shipDateEpoch(snap)).isNull();
	}

	@Test
	void parsesPresaleTypeAndTailWindow() {
		assertThat(OrderPresaleSnapshotSupport.presaleType(SNAPSHOT)).isEqualTo("deposit");
		assertThat(OrderPresaleSnapshotSupport.tailStartEpoch(SNAPSHOT)).isEqualTo(1790000000);
		assertThat(OrderPresaleSnapshotSupport.tailEndEpoch(SNAPSHOT)).isEqualTo(1790008640);
	}

	@Test
	void putListPresaleFieldsForNonPresale() {
		Map<String, Object> m = new LinkedHashMap<>();
		OrderPresaleSnapshotSupport.putListPresaleFields(m, false, SNAPSHOT);
		assertThat(m).containsEntry("is_presale", false).doesNotContainKey("presale_type");
	}

	@Test
	void putListPresaleFieldsForPresaleDeposit() {
		Map<String, Object> m = new LinkedHashMap<>();
		OrderPresaleSnapshotSupport.putListPresaleFields(m, true, SNAPSHOT);
		assertThat(m)
				.containsEntry("is_presale", true)
				.containsEntry("presale_type", "deposit")
				.containsEntry("presale_tail_start", 1790000000)
				.containsEntry("presale_tail_end", 1790008640)
				.containsEntry("deposit_refundable", true);
	}

	@Test
	void putListPresaleFieldsDepositRefundableDefaultsFalse() {
		Map<String, Object> m = new LinkedHashMap<>();
		OrderPresaleSnapshotSupport.putListPresaleFields(
				m, true, "{\"presale_type\":\"deposit\",\"tail_start\":1,\"tail_end\":2}");
		assertThat(m).containsEntry("deposit_refundable", false);
	}
}