package cn.shopex.ecshopx.orders.service.normal.create;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.point.service.PointMemberBalanceReadService;
import cn.shopex.ecshopx.point.service.PointMemberRuleReadService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NormalOrderPointDeductFormatterAvailablePointTest {

	private PointMemberBalanceReadService balanceReadService;
	private NormalOrderCheckoutPointDeductService checkoutPointDeductService;
	private NormalOrderPointDeductFormatter formatter;

	@BeforeEach
	void setUp() {
		PointMemberRuleReadService ruleReadService = mock(PointMemberRuleReadService.class);
		balanceReadService = mock(PointMemberBalanceReadService.class);
		checkoutPointDeductService = mock(NormalOrderCheckoutPointDeductService.class);
		formatter =
				new NormalOrderPointDeductFormatter(
						ruleReadService, balanceReadService, checkoutPointDeductService);
		when(ruleReadService.getIsOpenPoint(anyLong())).thenReturn(true);
		when(ruleReadService.getPointRule(anyLong())).thenReturn(Map.of("name", "积分"));
		when(balanceReadService.getPointBalance(38L, 278L)).thenReturn(26988L);
		when(balanceReadService.getAvailablePoint(38L, 278L)).thenReturn(26888L);
	}

	@Test
	void applyIfNeededUsesAvailablePointMinusFrozen() {
		NormalOrderCreateParams p = new NormalOrderCreateParams();
		Map<String, Object> od = new LinkedHashMap<>();
		od.put("company_id", 38L);
		od.put("user_id", 278L);
		od.put("pay_type", "wxpayh5");
		od.put("point_use", 100);
		od.put("total_fee", 349000L);
		p.setOrderData(od);
		p.getParams().put("pay_type", "wxpayh5");
		p.getParams().put("point_use", 100);

		formatter.applyIfNeeded(p);

		verify(checkoutPointDeductService)
				.applyCheckoutPointDeduct(
						eq(od), eq(p.getParams()), eq(38L), eq(278L), any(), eq(26888L));
	}
}
