package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import org.junit.jupiter.api.Test;

class OrderPresalePayableNodeResolverOfflineVoucherTest {

	@Test
	void nonPresaleOrderUsesEmptyNodeKey() {
		NormalOrders order = new NormalOrders();
		order.setIsPresale(false);
		assertThat(OrderPresalePayableNodeResolver.resolveOfflineVoucherNodeKey(order)).isEmpty();
	}

	@Test
	void depositPresaleUnpaidUsesDepositKey() {
		NormalOrders order = presale("{\"presale_type\":\"deposit\"}", "NOTPAY");
		assertThat(OrderPresalePayableNodeResolver.resolveOfflineVoucherNodeKey(order)).isEqualTo("deposit");
	}

	@Test
	void fullPresaleUnpaidUsesFullKey() {
		NormalOrders order = presale("{\"presale_type\":\"full\"}", "NOTPAY");
		assertThat(OrderPresalePayableNodeResolver.resolveOfflineVoucherNodeKey(order)).isEqualTo("full");
	}

	@Test
	void advancePaidPresaleUsesTailKey() {
		NormalOrders order = presale("{\"presale_type\":\"deposit\"}", "ADVANCE_PAY");
		assertThat(OrderPresalePayableNodeResolver.resolveOfflineVoucherNodeKey(order)).isEqualTo("tail");
	}

	@Test
	void fullyPaidPresaleUsesEmptyKey() {
		NormalOrders order = presale("{\"presale_type\":\"deposit\"}", "PAYED");
		assertThat(OrderPresalePayableNodeResolver.resolveOfflineVoucherNodeKey(order)).isEmpty();
	}

	private static NormalOrders presale(String snapshot, String payStatus) {
		NormalOrders order = new NormalOrders();
		order.setIsPresale(true);
		order.setPresaleSnapshot(snapshot);
		order.setPayStatus(payStatus);
		return order;
	}
}
