package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.PresaleOrderContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderPresaleCreatePaymentMountServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long ORDER_ID = 9000001L;

	@Mock
	OrderPresaleNodePaymentService nodePaymentService;

	@Mock
	OrderPresalePaymentStateService paymentStateService;

	OrderPresaleCreatePaymentMountService service;

	@BeforeEach
	void setUp() {
		service = new OrderPresaleCreatePaymentMountService(nodePaymentService, paymentStateService, new ObjectMapper());
	}

	@Test
	void completesZeroCashDepositAfterPointAllocation() {
		PresaleOrderContext ctx = ctx("deposit", 200, 0, 0);
		NormalOrderCreateParams p = params(200, 0, 0, 0, 0, "express");
		p.getOrderData().put("point_fee", 60);

		service.applyFromCreatedOrder(p, ctx, ORDER_ID);

		verify(paymentStateService).completeZeroCashNodeIfNeeded(COMPANY_ID, ORDER_ID, "deposit");
	}

	@Test
	void applyFromCreatedOrderWritesPayableWithFreightOnTail() {
		PresaleOrderContext ctx = ctx("deposit", 20000, 0, 0);
		NormalOrderCreateParams p = params(20000, 3000, 0, 0, 500, "express");

		service.applyFromCreatedOrder(p, ctx, ORDER_ID);

		verify(nodePaymentService)
				.applyPayable(eq(COMPANY_ID), eq(ORDER_ID), eq("deposit"), eq(17000), eq(5100), eq(11900), eq(500), eq("express"));
	}

	@Test
	void applyDeductionsWhenPointFeePresent() {
		PresaleOrderContext ctx = ctx("deposit", 20000, 0, 0);
		NormalOrderCreateParams p = params(20000, 0, 0, 0, 0, "express");
		p.getOrderData().put("point_fee", 1000);
		p.getOrderData().put("point_use", 10);

		service.applyFromCreatedOrder(p, ctx, ORDER_ID);

		// fee 1000 → 300/700；use 10 → 3/7（同比例）
		verify(nodePaymentService)
				.applyDeductions(
						eq(COMPANY_ID),
						eq(ORDER_ID),
						eq("deposit"),
						eq(6000),
						eq(14000),
						eq(3),
						eq(300),
						eq(7),
						eq(700),
						eq(0),
						eq(0));
	}

	@Test
	void applyDeductionsWhenPointFeePresentOnFullPresale() {
		PresaleOrderContext ctx = ctx("full", 500, 0, 0);
		NormalOrderCreateParams p = params(500, 0, 0, 0, 0, "express");
		p.getOrderData().put("point_fee", 300);
		p.getOrderData().put("point_use", 3);

		service.applyFromCreatedOrder(p, ctx, ORDER_ID);

		verify(nodePaymentService)
				.applyDeductions(
						eq(COMPANY_ID),
						eq(ORDER_ID),
						eq("full"),
						eq(0),
						eq(0),
						eq(0),
						eq(0),
						eq(3),
						eq(300),
						eq(0),
						eq(0));
	}

	/** ECX-11760：真实单口径 point_use=3 / point_fee=300 → 定金 use=1 fee=90。 */
	@Test
	void applyDeductionsSplitsPointUseAndPointFeeIndependently() {
		PresaleOrderContext ctx = ctx("deposit", 550, 0, 0);
		NormalOrderCreateParams p = params(550, 0, 0, 0, 0, "express");
		p.getOrderData().put("point_fee", 300);
		p.getOrderData().put("point_use", 3);

		service.applyFromCreatedOrder(p, ctx, ORDER_ID);

		verify(nodePaymentService)
				.applyDeductions(
						eq(COMPANY_ID),
						eq(ORDER_ID),
						eq("deposit"),
						eq(165),
						eq(385),
						eq(1),
						eq(90),
						eq(2),
						eq(210),
						eq(0),
						eq(0));
	}

	@Test
	void resolveMarketingDiscountExcludesMember() {
		Map<String, Object> od = new HashMap<>();
		od.put("coupon_discount", 1000);
		od.put("member_discount", 200);
		od.put("discount_fee", 1500);
		assertThat(OrderPresaleCreatePaymentMountService.resolveMarketingDiscount(od)).isEqualTo(1300);
	}

	/** discount_fee 已含券时不得再加 coupon_discount（否则 A=0、定金变 0）。 */
	@Test
	void resolveMarketingDiscountDoesNotDoubleCountCoupon() {
		Map<String, Object> od = new HashMap<>();
		od.put("coupon_discount", 500);
		od.put("member_discount", 0);
		od.put("discount_fee", 500);
		assertThat(OrderPresaleCreatePaymentMountService.resolveMarketingDiscount(od)).isEqualTo(500);
	}

	/** create 路径偶发仅有 coupon、discount_fee=0 时兜底用券额。 */
	@Test
	void resolveMarketingDiscountFallsBackToCouponWhenDiscountFeeZero() {
		Map<String, Object> od = new HashMap<>();
		od.put("coupon_discount", 3000);
		od.put("member_discount", 0);
		od.put("discount_fee", 0);
		assertThat(OrderPresaleCreatePaymentMountService.resolveMarketingDiscount(od)).isEqualTo(3000);
	}

	private static NormalOrderCreateParams params(
			int itemFee, int coupon, int member, int discountFee, int freight, String receipt) {
		NormalOrderCreateParams p = new NormalOrderCreateParams();
		Map<String, Object> od = p.getOrderData();
		od.put("item_fee", itemFee);
		od.put("coupon_discount", coupon);
		od.put("member_discount", member);
		od.put("discount_fee", discountFee);
		od.put("freight_fee", freight);
		od.put("receipt_type", receipt);
		return p;
	}

	private static PresaleOrderContext ctx(String presaleType, int itemTotal, int deposit, int tail) {
		String snapshot =
				"{\"presale_type\":\"deposit\",\"deposit_mode\":\"ratio\",\"deposit_ratio\":30}";
		return new PresaleOrderContext(
				COMPANY_ID, 9L, 2002L, presaleType, itemTotal, deposit, tail, itemTotal,
				null, 1L, 2L, snapshot, "k", Map.of(1L, 1), null, true, List.of());
	}
}
