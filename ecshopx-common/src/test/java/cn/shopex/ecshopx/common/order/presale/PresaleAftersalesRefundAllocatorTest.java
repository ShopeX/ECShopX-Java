package cn.shopex.ecshopx.common.order.presale;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.common.order.presale.PresaleAftersalesRefundAllocator.Slice;
import java.util.List;
import org.junit.jupiter.api.Test;

class PresaleAftersalesRefundAllocatorTest {

	@Test
	void prefersTailThenDeposit_freightOnlyOnTail() {
		List<Slice> slices = PresaleAftersalesRefundAllocator.splitPreferTail(
				10000, 500, 800, 4000, 200, 8000, 400, true, true);

		assertThat(slices).hasSize(2);
		Slice tail = slices.get(0);
		Slice deposit = slices.get(1);
		assertThat(tail.nodeType()).isEqualTo("tail");
		assertThat(tail.refundFee()).isEqualTo(8000);
		assertThat(tail.refundPoint()).isEqualTo(400);
		assertThat(tail.freight()).isEqualTo(800);
		assertThat(tail.returnFreight()).isEqualTo(1);
		assertThat(deposit.nodeType()).isEqualTo("deposit");
		assertThat(deposit.refundFee()).isEqualTo(2000);
		assertThat(deposit.refundPoint()).isEqualTo(100);
		assertThat(deposit.freight()).isZero();
	}

	@Test
	void reducedAmountStaysOnTailOnly() {
		List<Slice> slices = PresaleAftersalesRefundAllocator.splitPreferTail(
				3000, 100, 0, 4000, 200, 8000, 400, true, true);

		assertThat(slices.get(0).refundFee()).isEqualTo(3000);
		assertThat(slices.get(0).refundPoint()).isEqualTo(100);
		assertThat(slices.get(1).refundFee()).isZero();
		assertThat(slices.get(1).refundPoint()).isZero();
	}
}
