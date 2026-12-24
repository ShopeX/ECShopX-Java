package cn.shopex.ecshopx.kaquan.service.order.normal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.operatorcart.dto.CouponCartItemScope;
import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.kaquan.service.discount.AdminUserCardListFacadeService;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountCardMatchedAmountService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NormalOrderCheckoutCouponFacadeFrozenTest {

	private static final long ITEM_ID = 6773L;

	@Mock
	private AdminUserCardListFacadeService adminUserCardListFacadeService;

	@Mock
	private UserDiscountCardMatchedAmountService userDiscountCardMatchedAmountService;

	private NormalOrderCheckoutCouponFacade facade;

	@BeforeEach
	void setUp() {
		facade = new NormalOrderCheckoutCouponFacade(
				adminUserCardListFacadeService, userDiscountCardMatchedAmountService);
		lenient().when(userDiscountCardMatchedAmountService.loadScopes(anyLong(), any()))
				.thenReturn(Map.of(ITEM_ID, new CouponCartItemScope(ITEM_ID, ITEM_ID, null, null, Set.of())));
	}

	@Test
	@DisplayName("显式选择已冻结券时不扣减")
	void explicitFrozenCouponIsNotApplied() {
		when(adminUserCardListFacadeService.buildList(
						anyLong(), anyLong(), anyLong(), anyLong(), anyString(), anyString(), anyString(),
						anyBoolean(), anyInt(), anyInt(), any(), anyLong()))
				.thenReturn(Map.of("list", new ArrayList<>(List.of(cashCard("FROZEN-1", 10000, 5469616000110278L)))));

		NormalOrderCreateParams p = checkoutParams("FROZEN-1");
		long totalBefore = (long) p.getOrderData().get("total_fee");
		facade.applyOptimalCouponAndSilentDeduction(p);

		assertThat(p.getOrderData().get("total_fee")).isEqualTo(totalBefore);
		assertThat(p.getOrderData().get("coupon_discount")).isNull();
	}

	@Test
	@DisplayName("本结算占用的冻结券再次结算仍扣减")
	void couponLockedByCurrentCheckoutIsStillApplied() {
		Map<String, Object> frozen = cashCard("FROZEN-1", 10000, 5471579000500278L);
		frozen.put("valid", false);
		frozen.put("locked", true);
		@SuppressWarnings("unchecked")
		Map<String, Object> coupon = (Map<String, Object>) frozen.get("coupon");
		coupon.put("valid", false);
		when(adminUserCardListFacadeService.buildList(
						anyLong(), anyLong(), anyLong(), anyLong(), anyString(), anyString(), anyString(),
						anyBoolean(), anyInt(), anyInt(), any(), org.mockito.ArgumentMatchers.eq(5471579000500278L)))
				.thenReturn(Map.of("list", new ArrayList<>(List.of(frozen))));

		NormalOrderCreateParams p = checkoutParams("FROZEN-1");
		p.getParams().put("checkout_lock_order_id", 5471579000500278L);
		facade.applyOptimalCouponAndSilentDeduction(p);

		assertThat(((Number) p.getOrderData().get("total_fee")).longValue()).isEqualTo(24900L);
		assertThat(((Number) p.getOrderData().get("coupon_discount")).intValue()).isEqualTo(10000);
	}

	@Test
	@DisplayName("自动选最优券跳过冻结券并使用下一张可用券")
	void autoPickSkipsFrozenCoupon() {
		when(adminUserCardListFacadeService.buildList(
						anyLong(), anyLong(), anyLong(), anyLong(), anyString(), anyString(), anyString(),
						anyBoolean(), anyInt(), anyInt(), any(), anyLong()))
				.thenReturn(Map.of(
						"list",
						new ArrayList<>(List.of(
								cashCard("FROZEN-1", 10000, 5469616000110278L),
								cashCard("FREE-2", 5000, 0L)))));

		NormalOrderCreateParams p = checkoutParams("");
		facade.applyOptimalCouponAndSilentDeduction(p);

		assertThat(p.getParams().get("coupon_discount")).isEqualTo("FREE-2");
		assertThat(((Number) p.getOrderData().get("coupon_discount")).intValue()).isEqualTo(5000);
	}

	private static Map<String, Object> cashCard(String code, int reduceCost, long lockOrderId) {
		Map<String, Object> card = new HashMap<>();
		card.put("card_type", "cash");
		card.put("least_cost", 0);
		card.put("reduce_cost", reduceCost);
		card.put("use_bound", 0);
		card.put("rel_item_ids", "all");
		card.put("valid", true);
		card.put("code", code);
		card.put("card_id", 425L);
		card.put("title", "满减券");
		card.put("lock_order_id", lockOrderId);
		Map<String, Object> coupon = new HashMap<>();
		coupon.put("valid", true);
		coupon.put("code", code);
		card.put("coupon", coupon);
		return card;
	}

	private static NormalOrderCreateParams checkoutParams(String couponCode) {
		NormalOrderCreateParams p = new NormalOrderCreateParams();
		p.getParams().put("not_use_coupon", 0);
		p.getParams().put("user_id", 278L);
		p.getParams().put("company_id", 38L);
		p.getParams().put("is_online_order", true);
		p.getParams().put("coupon_discount", couponCode);
		Map<String, Object> od = p.getOrderData();
		od.put("company_id", 38L);
		od.put("distributor_id", 129L);
		od.put("total_fee", 34900L);
		od.put("freight_fee", 0);
		List<Map<String, Object>> items = new ArrayList<>();
		Map<String, Object> line = new LinkedHashMap<>();
		line.put("item_id", ITEM_ID);
		line.put("num", 1);
		line.put("total_fee", 34900);
		items.add(line);
		od.put("items", items);
		return p;
	}
}
