package cn.shopex.ecshopx.kaquan.service.discount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.distribution.service.distributor.DistributorCouponListAppendService;
import cn.shopex.ecshopx.kaquan.mapper.UserDiscountMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserDiscountMyUserCardListServiceFrozenDisplayTest {

	@Mock
	private UserDiscountMapper userDiscountMapper;

	@Mock
	private CompanyDefaultCurrencyService companyDefaultCurrencyService;

	@Mock
	private DiscountCardAppendDistributorIdForListService discountCardAppendDistributorIdForListService;

	@Mock
	private DistributorCouponListAppendService distributorCouponListAppendService;

	private UserDiscountMyUserCardListService service;

	@BeforeEach
	void setUp() {
		service = new UserDiscountMyUserCardListService(
				userDiscountMapper,
				companyDefaultCurrencyService,
				discountCardAppendDistributorIdForListService,
				distributorCouponListAppendService);
		when(userDiscountMapper.countMyUserCardListDistinct(any())).thenReturn(1L);
		when(companyDefaultCurrencyService.getCur(anyLong())).thenReturn(new CurrencyExchangeRate());
	}

	@Test
	@DisplayName("已使用列表把冻结券展示为已使用")
	void frozenCouponOnUsedTabLooksUsed() {
		when(userDiscountMapper.selectMyUserCardListPage(any(), anyLong(), anyInt()))
				.thenReturn(List.of(frozenRow()));

		Map<String, Object> body = service.build(38L, 278L, "15601636091", "2", null, "all", null, null, 1, 10);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) body.get("list");
		assertThat(list).hasSize(1);
		assertThat(list.get(0).get("code")).isEqualTo("REYNVPDCQYE3");
		assertThat(list.get(0).get("status")).isEqualTo(2);
		assertThat(list.get(0).get("tagClass")).isEqualTo("used");
	}

	private static Map<String, Object> frozenRow() {
		long now = System.currentTimeMillis() / 1000L;
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("id", 3353L);
		row.put("code", "REYNVPDCQYE3");
		row.put("status", 1);
		row.put("lock_order_id", 5469616000110278L);
		row.put("card_id", 425L);
		row.put("title", "户外100元满减券");
		row.put("card_type", "cash");
		row.put("begin_date", (int) (now - 10));
		row.put("end_date", (int) (now + 86400));
		row.put("least_cost", 100000);
		row.put("reduce_cost", 10000);
		return row;
	}
}
