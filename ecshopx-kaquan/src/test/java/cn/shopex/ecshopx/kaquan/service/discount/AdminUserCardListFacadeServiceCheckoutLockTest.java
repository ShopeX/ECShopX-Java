package cn.shopex.ecshopx.kaquan.service.discount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartAdminSubmitDataService;
import cn.shopex.ecshopx.kaquan.service.discount.dto.CartItemMoneyRow;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminUserCardListFacadeServiceCheckoutLockTest {

	@Mock
	private OperatorCartAdminSubmitDataService operatorCartAdminSubmitDataService;

	@Mock
	private UserDiscountNewCardListService userDiscountNewCardListService;

	@Mock
	private UserDiscountCardValidCheckService userDiscountCardValidCheckService;

	private AdminUserCardListFacadeService service;

	@BeforeEach
	void setUp() {
		service = new AdminUserCardListFacadeService(
				operatorCartAdminSubmitDataService,
				userDiscountNewCardListService,
				userDiscountCardValidCheckService);
	}

	@Test
	@DisplayName("结算查券列表把本结算占用单号传给可用券分页")
	void buildListPassesCheckoutLockOrderId() {
		AtomicReference<Map<String, Object>> captured = new AtomicReference<>();
		when(userDiscountNewCardListService.loadPage(any(), anyInt(), anyInt())).thenAnswer(invocation -> {
			@SuppressWarnings("unchecked")
			Map<String, Object> filter = invocation.getArgument(0);
			captured.set(new HashMap<>(filter));
			return Map.of("list", List.of(), "total_count", 0);
		});

		Map<Long, CartItemMoneyRow> lines = new LinkedHashMap<>();
		lines.put(6773L, new CartItemMoneyRow(1L, 34900L));
		service.buildList(38L, 0L, 278L, 129L, "GMMGWY78DL3F", "", "34900", true, 1, 50, lines, 5471579000500278L);

		assertThat(captured.get()).isNotNull();
		assertThat(captured.get().get("checkout_lock_order_id")).isEqualTo(5471579000500278L);
	}

	@Test
	@DisplayName("未传本结算占用单号时查券列表仍排除冻结券")
	void buildListOmitsCheckoutLockOrderIdWhenUnset() {
		AtomicReference<Map<String, Object>> captured = new AtomicReference<>();
		when(userDiscountNewCardListService.loadPage(any(), anyInt(), anyInt())).thenAnswer(invocation -> {
			@SuppressWarnings("unchecked")
			Map<String, Object> filter = invocation.getArgument(0);
			captured.set(new HashMap<>(filter));
			return Map.of("list", List.of(), "total_count", 0);
		});

		Map<Long, CartItemMoneyRow> lines = new LinkedHashMap<>();
		lines.put(6773L, new CartItemMoneyRow(1L, 34900L));
		service.buildList(38L, 0L, 278L, 129L, "GMMGWY78DL3F", "", "34900", true, 1, 50, lines);

		assertThat(captured.get()).isNotNull();
		assertThat(captured.get().get("checkout_lock_order_id")).isNull();
	}

	@Test
	@DisplayName("本结算占用的冻结券在列表中仍可用于结算")
	void ownCheckoutLockedCouponStaysValidForCheckoutApply() {
		Map<String, Object> card = new HashMap<>();
		card.put("code", "GMMGWY78DL3F");
		card.put("card_type", "cash");
		card.put("least_cost", 0);
		card.put("reduce_cost", 10000);
		card.put("status", 1);
		card.put("begin_date", 1);
		card.put("end_date", Integer.MAX_VALUE);
		card.put("lock_order_id", 5471579000500278L);
		when(userDiscountNewCardListService.loadPage(any(), anyInt(), anyInt()))
				.thenReturn(Map.of("list", new ArrayList<>(List.of(card)), "total_count", 1));

		Map<Long, CartItemMoneyRow> lines = new LinkedHashMap<>();
		lines.put(6773L, new CartItemMoneyRow(1L, 34900L));
		Map<String, Object> result =
				service.buildList(38L, 0L, 278L, 129L, "GMMGWY78DL3F", "", "34900", true, 1, 50, lines, 5471579000500278L);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) result.get("list");
		assertThat(list).hasSize(1);
		assertThat(list.get(0).get("valid")).isEqualTo(true);
		assertThat(list.get(0).get("locked")).isEqualTo(true);
	}
}
