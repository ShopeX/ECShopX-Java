package cn.shopex.ecshopx.orders.service.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.orders.mapper.TradeRateMapper;
import cn.shopex.ecshopx.orders.service.admin.dto.TradeRateAdminListQuery;
import cn.shopex.ecshopx.superadmin.service.ShopMenuService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@DisplayName("运营端评价列表 is_top 置顶过滤")
class TradeRateAdminListIsTopFilterTest {

	private static final long COMPANY_ID = 1L;

	private TradeRateAdminListQuery queryCapturedFor(String isTopRaw) {
		ShopMenuService shopMenuService = mock(ShopMenuService.class);
		when(shopMenuService.resolveProductModelKeyForCompany(COMPANY_ID)).thenReturn("standard");

		TradeRateMapper mapper = mock(TradeRateMapper.class);
		when(mapper.countTradeRateListAdminSimple(eq(COMPANY_ID), any())).thenReturn(0L);
		when(mapper.selectTradeRateListAdminPageSimple(eq(COMPANY_ID), any(), anyLong(), anyLong()))
				.thenReturn(List.of());

		TradeRateAdminListService service =
				new TradeRateAdminListService(shopMenuService, mapper, mock(MemberAccountService.class));

		HttpServletRequest request = mock(HttpServletRequest.class);
		when(request.getParameterMap()).thenReturn(Map.of());
		when(request.getParameter("is_top")).thenReturn(isTopRaw);

		service.getTradeRateList(COMPANY_ID, Map.of(), request);

		ArgumentCaptor<TradeRateAdminListQuery> captor = ArgumentCaptor.forClass(TradeRateAdminListQuery.class);
		org.mockito.Mockito.verify(mapper).countTradeRateListAdminSimple(eq(COMPANY_ID), captor.capture());
		return captor.getValue();
	}

	@Test
	@DisplayName("is_top=true/1 只看置顶")
	void isTop_true_filtersTopOnly() {
		assertThat(queryCapturedFor("true").getIsTop()).isTrue();
		assertThat(queryCapturedFor("1").getIsTop()).isTrue();
		assertThat(queryCapturedFor("TRUE").getIsTop()).isTrue();
	}

	@Test
	@DisplayName("is_top=false/0 只看未置顶")
	void isTop_false_filtersNonTopOnly() {
		assertThat(queryCapturedFor("false").getIsTop()).isFalse();
		assertThat(queryCapturedFor("0").getIsTop()).isFalse();
	}

	@Test
	@DisplayName("is_top 不传/空白/非法不过滤")
	void isTop_missingOrInvalid_noFilter() {
		assertThat(queryCapturedFor(null).getIsTop()).isNull();
		assertThat(queryCapturedFor(" ").getIsTop()).isNull();
		assertThat(queryCapturedFor("yes").getIsTop()).isNull();
	}
}
