package cn.shopex.ecshopx.kaquan.service.discount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCompanyProductModelReader;
import cn.shopex.ecshopx.kaquan.mapper.UserDiscountMapper;
import cn.shopex.ecshopx.kaquan.service.discount.dto.UserDiscountListFilterParams;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserDiscountNewCardListServiceCheckoutLockTest {

	@Mock
	private UserDiscountMapper userDiscountMapper;

	@Mock
	private DiscountCardUserCardIdsByGoodsService discountCardUserCardIdsByGoodsService;

	@Mock
	private OperatorCartCompanyProductModelReader productModelReader;

	private UserDiscountNewCardListService service;

	@BeforeEach
	void setUp() {
		service = new UserDiscountNewCardListService(
				userDiscountMapper, discountCardUserCardIdsByGoodsService, productModelReader);
		when(productModelReader.getProductModel(anyLong())).thenReturn("standard");
	}

	@Test
	@DisplayName("结算查券把本结算占用单号传到可用券查询")
	void loadPagePassesCheckoutLockOrderIdToAvailableCouponQuery() {
		AtomicReference<UserDiscountListFilterParams> captured = new AtomicReference<>();
		when(userDiscountMapper.countNewUserCardListDistinct(any())).thenAnswer(invocation -> {
			captured.set(invocation.getArgument(0));
			return 0L;
		});

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("company_id", 38L);
		filter.put("user_id", 278L);
		filter.put("distributor_id", 129L);
		filter.put("code", "GMMGWY78DL3F");
		filter.put("checkout_lock_order_id", 5471579000500278L);

		service.loadPage(filter, 1, 20);

		assertThat(captured.get()).isNotNull();
		assertThat(captured.get().getCheckoutLockOrderId()).isEqualTo(5471579000500278L);
	}

	@Test
	@DisplayName("未传本结算占用单号时可用券查询保持排除全部冻结券")
	void loadPageOmitsCheckoutLockOrderIdWhenAbsent() {
		AtomicReference<UserDiscountListFilterParams> captured = new AtomicReference<>();
		when(userDiscountMapper.countNewUserCardListDistinct(any())).thenAnswer(invocation -> {
			captured.set(invocation.getArgument(0));
			return 0L;
		});

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("company_id", 38L);
		filter.put("user_id", 278L);
		filter.put("distributor_id", 129L);

		service.loadPage(filter, 1, 20);

		assertThat(captured.get()).isNotNull();
		assertThat(captured.get().getCheckoutLockOrderId()).isNull();
	}

	@Test
	@DisplayName("本结算占用单号为零时不放宽冻结券过滤")
	void loadPageIgnoresZeroCheckoutLockOrderId() {
		AtomicReference<UserDiscountListFilterParams> captured = new AtomicReference<>();
		when(userDiscountMapper.countNewUserCardListDistinct(any())).thenAnswer(invocation -> {
			captured.set(invocation.getArgument(0));
			return 0L;
		});

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("company_id", 38L);
		filter.put("user_id", 278L);
		filter.put("checkout_lock_order_id", 0L);

		service.loadPage(filter, 1, 20);

		assertThat(captured.get()).isNotNull();
		assertThat(captured.get().getCheckoutLockOrderId()).isNull();
	}
}
