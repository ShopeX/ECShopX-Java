package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import org.junit.jupiter.api.Test;

class OrderPresaleWxPayExpireSupportTest {

	private static final String SNAPSHOT =
			"{\"presale_type\":\"deposit\",\"tail_start\":1790000000,\"tail_end\":1790008640}";

	@Test
	void nonPresaleUsesOrderAutoCancel() {
		NormalOrders order = new NormalOrders();
		order.setIsPresale(false);
		order.setAutoCancelTime("1700000900");
		assertThat(OrderPresaleWxPayExpireSupport.resolveTradeAutoCancelTime(order, null))
				.isEqualTo("1700000900");
	}

	@Test
	void depositNotPayUsesOrderAutoCancel() {
		NormalOrders order = presaleOrder("NOTPAY");
		order.setAutoCancelTime("1700000900");
		assertThat(OrderPresaleWxPayExpireSupport.resolveTradeAutoCancelTime(order, null))
				.isEqualTo("1700000900");
	}

	@Test
	void tailPaymentUsesTailEndNotStaleAutoCancel() {
		NormalOrders order = presaleOrder("TAIL_PAY");
		order.setAutoCancelTime("1700000900");
		order.setTailPayDeadline(1_900_000_000);
		assertThat(OrderPresaleWxPayExpireSupport.resolveTradeAutoCancelTime(order, null))
				.isEqualTo("1900000000");
	}

	@Test
	void tailPaymentPrefersSnapshotTailEndWhenDeadlineMissing() {
		NormalOrders order = presaleOrder("ADVANCE_PAY");
		order.setAutoCancelTime("1700000900");
		long tailEnd = System.currentTimeMillis() / 1000L + 3600L;
		order.setPresaleSnapshot("{\"presale_type\":\"deposit\",\"tail_end\":" + tailEnd + "}");
		assertThat(OrderPresaleWxPayExpireSupport.resolveTradeAutoCancelTime(order, null))
				.isEqualTo(String.valueOf(tailEnd));
	}

	private static NormalOrders presaleOrder(String payStatus) {
		NormalOrders o = new NormalOrders();
		o.setIsPresale(true);
		o.setPayStatus(payStatus);
		o.setPresaleSnapshot(SNAPSHOT);
		return o;
	}
}