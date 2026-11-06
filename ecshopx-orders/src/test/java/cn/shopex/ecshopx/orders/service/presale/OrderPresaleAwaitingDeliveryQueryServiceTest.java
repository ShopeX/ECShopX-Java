package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import org.junit.jupiter.api.Test;

/** ECX-10969 / F-108 待发货聚合判定（Q9 拍板映射）。 */
class OrderPresaleAwaitingDeliveryQueryServiceTest {

	private NormalOrders order(String payStatus, String orderStatus, String deliveryStatus, String cancelStatus, String zitiStatus) {
		NormalOrders o = new NormalOrders();
		o.setIsPresale(true);
		o.setPayStatus(payStatus);
		o.setOrderStatus(orderStatus);
		o.setDeliveryStatus(deliveryStatus);
		o.setCancelStatus(cancelStatus);
		o.setZitiStatus(zitiStatus);
		return o;
	}

	/** 待发货（PENDING）与部分发货（PARTAIL）都归入聚合。 */
	@Test
	void pendingAndPartialDeliveryBothIncluded() {
		assertThat(OrderPresaleAwaitingDeliveryQueryService.isAwaitingDelivery(
				order("PAYED", "PAYED", "PENDING", "NO_APPLY_CANCEL", "NOTZITI"))).isTrue();
		assertThat(OrderPresaleAwaitingDeliveryQueryService.isAwaitingDelivery(
				order("PAYED", "PAYED", "PARTAIL", "NO_APPLY_CANCEL", "NOTZITI"))).isTrue();
	}

	/** 已取消 / 退款处理中 / 已发货 / 已自提 / 非预售 / 待付尾款 不归入。 */
	@Test
	void excludedStatesNotAggregated() {
		assertThat(OrderPresaleAwaitingDeliveryQueryService.isAwaitingDelivery(
				order("PAYED", "PAYED", "DONE", "NO_APPLY_CANCEL", "NOTZITI"))).isFalse();
		assertThat(OrderPresaleAwaitingDeliveryQueryService.isAwaitingDelivery(
				order("PAYED", "PAYED", "PENDING", "REFUND_PROCESS", "NOTZITI"))).isFalse();
		assertThat(OrderPresaleAwaitingDeliveryQueryService.isAwaitingDelivery(
				order("PAYED", "PAYED", "PENDING", "NO_APPLY_CANCEL", "PENDING"))).isFalse();
		assertThat(OrderPresaleAwaitingDeliveryQueryService.isAwaitingDelivery(
				order("ADVANCE_PAY", "NOTPAY", "PENDING", "NO_APPLY_CANCEL", "NOTZITI"))).isFalse();
		NormalOrders nonPresale = order("PAYED", "PAYED", "PENDING", "NO_APPLY_CANCEL", "NOTZITI");
		nonPresale.setIsPresale(false);
		assertThat(OrderPresaleAwaitingDeliveryQueryService.isAwaitingDelivery(nonPresale)).isFalse();
	}
}
