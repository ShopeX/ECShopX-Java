package cn.shopex.ecshopx.orders.service.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.aftersales.domain.AftersalesRefund;
import cn.shopex.ecshopx.aftersales.service.AftersalesRefundService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;

@ExtendWith(MockitoExtension.class)
class AdminOrderConfirmCancelServicePresaleReadyLoopTest {

	@Mock
	ApplicationContext applicationContext;

	@Mock
	AftersalesRefundService aftersalesRefundService;

	@Mock
	AdminOrderPassRefundService adminOrderPassRefundService;

	AdminOrderConfirmCancelService service;

	@BeforeEach
	void setUp() {
		service =
				new AdminOrderConfirmCancelService(
						applicationContext, aftersalesRefundService, adminOrderPassRefundService);
	}

	@Test
	void confirmCancel_withoutRefundBn_passesAllReadyAsc() {
		AftersalesRefund deposit = new AftersalesRefund();
		deposit.setRefundBn(101L);
		deposit.setRefundStatus("READY");
		AftersalesRefund tail = new AftersalesRefund();
		tail.setRefundBn(102L);
		tail.setRefundStatus("READY");
		when(aftersalesRefundService.listReadyCancelRefundsAsc(1L, 200L, 0L))
				.thenReturn(List.of(deposit, tail));
		when(adminOrderPassRefundService.passRefund(anyMap(), any(), anyMap()))
				.thenReturn(Map.of("ok", true));

		Map<String, Object> params = new LinkedHashMap<>();
		params.put("check_cancel", "1");
		params.put("order_type", "normal");

		Map<String, Object> out = service.confirmOrderCancel(1L, "admin", 9L, "200", params);

		assertThat(out).containsEntry("ok", true);
		verify(adminOrderPassRefundService, times(2)).passRefund(anyMap(), any(), anyMap());
		verify(aftersalesRefundService, never())
				.findSingleForConfirmCancel(anyLong(), anyLong(), anyLong(), any(), any());
	}

	@Test
	void confirmCancel_withRefundBn_onlyPassesThatOne() {
		AftersalesRefund one = new AftersalesRefund();
		one.setRefundBn(101L);
		one.setRefundStatus("READY");
		when(aftersalesRefundService.findSingleForConfirmCancel(
						eq(1L), eq(200L), eq(0L), eq("101"), any()))
				.thenReturn(one);
		when(adminOrderPassRefundService.passRefund(anyMap(), eq(one), anyMap()))
				.thenReturn(Map.of("ok", true));

		Map<String, Object> params = new LinkedHashMap<>();
		params.put("check_cancel", "1");
		params.put("order_type", "normal");
		params.put("refund_bn", "101");

		service.confirmOrderCancel(1L, "admin", 9L, "200", params);

		verify(adminOrderPassRefundService, times(1)).passRefund(anyMap(), eq(one), anyMap());
		verify(aftersalesRefundService, never()).listReadyCancelRefundsAsc(anyLong(), anyLong(), anyLong());
	}
}
