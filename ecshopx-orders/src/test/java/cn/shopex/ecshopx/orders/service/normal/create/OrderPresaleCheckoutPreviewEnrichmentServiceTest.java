package cn.shopex.ecshopx.orders.service.normal.create;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.OrderCreatePresaleCartPort;
import cn.shopex.ecshopx.common.order.normal.PresaleCheckoutPayableRule;
import cn.shopex.ecshopx.common.order.normal.PresaleCheckoutPayableRulePort;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreateState;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-10824 补充：结算预览 presale_payable_fee。 */
@ExtendWith(MockitoExtension.class)
class OrderPresaleCheckoutPreviewEnrichmentServiceTest {

	private static final long COMPANY_ID = 38L;
	private static final long GOODS_ID = 9001L;

	@Mock OrderCreatePresaleCartPort presaleCartPort;

	@Mock PresaleCheckoutPayableRulePort payableRulePort;

	OrderPresaleCheckoutPreviewEnrichmentService service;

	@BeforeEach
	void setUp() {
		service = new OrderPresaleCheckoutPreviewEnrichmentService(presaleCartPort, payableRulePort);
	}

	@Test
	void depositPresaleWritesPayableFeeAfterMarketingDiscount() {
		NormalOrderCreateState state = stateWithItem();
		Map<String, Object> od = state.getOrderData();
		od.put("item_fee", 29900);
		od.put("discount_fee", 1000);
		od.put("coupon_discount", 0);
		od.put("member_discount", 0);

		when(presaleCartPort.isPresaleCart(state)).thenReturn(true);
		when(presaleCartPort.firstPresaleGoodsId(state)).thenReturn(GOODS_ID);
		when(payableRulePort.findRule(COMPANY_ID, GOODS_ID))
				.thenReturn(Optional.of(new PresaleCheckoutPayableRule("deposit", "ratio", 30, null)));

		service.enrich(state);

		assertThat(od.get("is_presale")).isEqualTo(true);
		assertThat(od.get("presale_item_payable")).isEqualTo(28900);
		assertThat(od.get("presale_deposit_fee")).isEqualTo(8670);
		assertThat(od.get("presale_tail_fee")).isEqualTo(20230);
		assertThat(od.get("presale_payable_fee")).isEqualTo(8670);
		assertThat(od.get("presale_tail_payable_fee")).isEqualTo(20230);
	}

	/** 券与 discount_fee 同值时仍按一次优惠拆定金（比例 20% → A=500、D≥1）。 */
	@Test
	void depositPresaleCouponSameAsDiscountFeeDoesNotZeroDeposit() {
		NormalOrderCreateState state = stateWithItem();
		Map<String, Object> od = state.getOrderData();
		od.put("item_fee", 1000);
		od.put("discount_fee", 500);
		od.put("coupon_discount", 500);
		od.put("member_discount", 0);

		when(presaleCartPort.isPresaleCart(state)).thenReturn(true);
		when(presaleCartPort.firstPresaleGoodsId(state)).thenReturn(GOODS_ID);
		when(payableRulePort.findRule(COMPANY_ID, GOODS_ID))
				.thenReturn(Optional.of(new PresaleCheckoutPayableRule("deposit", "ratio", 20, null)));

		service.enrich(state);

		assertThat(od.get("presale_item_payable")).isEqualTo(500);
		assertThat(od.get("presale_deposit_fee")).isEqualTo(100);
		assertThat(od.get("presale_tail_fee")).isEqualTo(400);
		assertThat(od.get("presale_payable_fee")).isEqualTo(100);
		assertThat(od.get("presale_tail_payable_fee")).isEqualTo(400);
	}

	/** 全额积分：金额 D/T 仍回写，现金应付字段显式为 0。 */
	@Test
	void depositPresaleFullPointsWritesZeroCashPayable() {
		NormalOrderCreateState state = stateWithItem();
		Map<String, Object> od = state.getOrderData();
		od.put("item_fee", 1000);
		od.put("discount_fee", 0);
		od.put("point_fee", 1000);
		od.put("member_discount", 0);

		when(presaleCartPort.isPresaleCart(state)).thenReturn(true);
		when(presaleCartPort.firstPresaleGoodsId(state)).thenReturn(GOODS_ID);
		when(payableRulePort.findRule(COMPANY_ID, GOODS_ID))
				.thenReturn(Optional.of(new PresaleCheckoutPayableRule("deposit", "amount", null, 10)));

		service.enrich(state);

		assertThat(od.get("presale_item_payable")).isEqualTo(1000);
		assertThat(od.get("presale_deposit_fee")).isEqualTo(10);
		assertThat(od.get("presale_tail_fee")).isEqualTo(990);
		assertThat(od.get("presale_payable_fee")).isEqualTo(0);
		assertThat(od.get("presale_tail_payable_fee")).isEqualTo(0);
	}

	@Test
	void nonPresaleCartNoOp() {
		NormalOrderCreateState state = stateWithItem();
		when(presaleCartPort.isPresaleCart(state)).thenReturn(false);

		service.enrich(state);

		assertThat(state.getOrderData()).doesNotContainKey("presale_payable_fee");
		assertThat(state.getOrderData()).doesNotContainKey("presale_tail_payable_fee");
	}

	private static NormalOrderCreateState stateWithItem() {
		NormalOrderCreateState state = new NormalOrderCreateState();
		state.getParams().put("company_id", COMPANY_ID);
		Map<String, Object> line = new LinkedHashMap<>();
		line.put("goods_id", GOODS_ID);
		line.put("item_id", 1L);
		line.put("num", 1);
		state.getOrderData().put("items", List.of(line));
		return state;
	}
}