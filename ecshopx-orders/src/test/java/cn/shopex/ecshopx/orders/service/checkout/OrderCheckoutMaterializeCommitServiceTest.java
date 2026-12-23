package cn.shopex.ecshopx.orders.service.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

class OrderCheckoutMaterializeCommitServiceTest {

	@Test
	void stateMutationsUseRequiresNewTransaction() throws NoSuchMethodException {
		Transactional markStatus =
				OrderCheckoutMaterializeCommitService.class
						.getDeclaredMethod("markStatus", long.class, String.class)
						.getAnnotation(Transactional.class);
		assertEquals(Propagation.REQUIRES_NEW, markStatus.propagation());

		Transactional refund =
				OrderCheckoutMaterializeCommitService.class
						.getDeclaredMethod("refundTrade", cn.shopex.ecshopx.orders.domain.Trade.class, long.class, String.class)
						.getAnnotation(Transactional.class);
		assertEquals(Propagation.REQUIRES_NEW, refund.propagation());
	}
}