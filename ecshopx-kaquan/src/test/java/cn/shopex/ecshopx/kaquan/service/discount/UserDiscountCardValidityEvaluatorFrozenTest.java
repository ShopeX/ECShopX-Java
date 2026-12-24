package cn.shopex.ecshopx.kaquan.service.discount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.operatorcart.dto.CouponCartItemScope;
import cn.shopex.ecshopx.kaquan.service.discount.dto.UserDiscountNewGetCardListRequest;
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
class UserDiscountCardValidityEvaluatorFrozenTest {

	private static final long ITEM_ID = 6773L;

	@Mock
	private WxShopsListForUserDiscountService wxShopsListForUserDiscountService;

	@Mock
	private UserDiscountCardMatchedAmountService userDiscountCardMatchedAmountService;

	private UserDiscountCardValidityEvaluator evaluator;

	@BeforeEach
	void setUp() {
		evaluator = new UserDiscountCardValidityEvaluator(
				wxShopsListForUserDiscountService, userDiscountCardMatchedAmountService);
		when(wxShopsListForUserDiscountService.listShopsPoi(anyLong(), any())).thenReturn(Map.of("list", List.of()));
		when(userDiscountCardMatchedAmountService.loadScopes(anyLong(), any()))
				.thenReturn(Map.of(ITEM_ID, new CouponCartItemScope(ITEM_ID, ITEM_ID, null, null, Set.of())));
	}

	@Test
	@DisplayName("结算列表中已冻结券判定为不可用")
	void frozenCouponIsInvalidOnCheckoutList() {
		Map<String, Object> card = cashCard(5469616000110278L);
		List<Map<String, Object>> cards = new ArrayList<>();
		cards.add(card);

		evaluator.evaluate(38L, 278L, pickerRequest(), cartItems(), cards);

		assertThat(card.get("valid")).isEqualTo(false);
	}

	@Test
	@DisplayName("本结算 PAYING 快照占用的券仍可用")
	void couponLockedByCurrentCheckoutStaysValid() {
		Map<String, Object> card = cashCard(5471686000570278L);
		List<Map<String, Object>> cards = new ArrayList<>();
		cards.add(card);

		evaluator.evaluate(38L, 278L, pickerRequest(), cartItems(), cards, 5471686000570278L);

		assertThat(card.get("valid")).isEqualTo(true);
	}

	@Test
	@DisplayName("未冻结且在有效期内的券仍可用")
	void unlockedCouponStaysValid() {
		Map<String, Object> card = cashCard(0L);
		List<Map<String, Object>> cards = new ArrayList<>();
		cards.add(card);

		evaluator.evaluate(38L, 278L, pickerRequest(), cartItems(), cards);

		assertThat(card.get("valid")).isEqualTo(true);
	}

	private static Map<String, Object> cashCard(long lockOrderId) {
		long now = System.currentTimeMillis() / 1000L;
		Map<String, Object> card = new LinkedHashMap<>();
		card.put("status", 1);
		card.put("begin_date", now - 10);
		card.put("end_date", now + 86400);
		card.put("card_type", "cash");
		card.put("least_cost", 0);
		card.put("reduce_cost", 10000);
		card.put("use_bound", 0);
		card.put("rel_item_ids", "all");
		card.put("rel_shops_ids", "all");
		card.put("title", "户外100元满减券");
		card.put("code", "REYNVPDCQYE3");
		card.put("card_id", 425L);
		card.put("lock_order_id", lockOrderId);
		return card;
	}

	private static Map<Long, Map<String, Object>> cartItems() {
		Map<Long, Map<String, Object>> items = new LinkedHashMap<>();
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", ITEM_ID);
		line.put("total_fee", 34900L);
		items.put(ITEM_ID, line);
		return items;
	}

	private static UserDiscountNewGetCardListRequest pickerRequest() {
		return new UserDiscountNewGetCardListRequest(
				null,
				null,
				null,
				null,
				null,
				null,
				1,
				10,
				"mall",
				"picker",
				null,
				"129",
				"true",
				"fastbuy",
				null,
				null,
				"0",
				null,
				"true");
	}
}
