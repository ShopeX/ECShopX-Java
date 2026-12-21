package cn.shopex.ecshopx.employeepurchase.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.port.order.OrderNormalOrderHeaderReadPort;
import cn.shopex.ecshopx.common.port.order.OrderNormalOrderItemsReadPort;
import cn.shopex.ecshopx.employeepurchase.domain.OrdersRelActivity;
import cn.shopex.ecshopx.employeepurchase.mapper.OrdersRelActivityMapper;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseOrderRestoreItemStoreService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchasePrepaidRestoreService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeePurchaseOrderCancelRestorePortImplTest {

	@Mock private OrderNormalOrderHeaderReadPort orderNormalOrderHeaderReadPort;
	@Mock private OrderNormalOrderItemsReadPort orderNormalOrderItemsReadPort;
	@Mock private OrdersRelActivityMapper ordersRelActivityMapper;
	@Mock private EmployeePurchaseOrderRestoreItemStoreService employeePurchaseOrderRestoreItemStoreService;
	@Mock private EmployeePurchasePrepaidRestoreService employeePurchasePrepaidRestoreService;

	@InjectMocks private EmployeePurchaseOrderCancelRestorePortImpl port;

	@Test
	void restoreOnOrderCancelIsIdempotentAcrossRequests() {
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setCancelRestoreDone(false);
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 16L, "num", 1, "item_fee", 100)));

		port.restoreOnOrderCancel(100L, 1L);
		rel.setCancelRestoreDone(true);
		port.restoreOnOrderCancel(100L, 1L);

		verify(employeePurchaseOrderRestoreItemStoreService, times(1))
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
		verify(ordersRelActivityMapper, times(1)).updateById(rel);
	}

	@Test
	void restoreOnOrderCancelRetriesWhenPreviousAttemptDidNotFinish() {
		OrdersRelActivity rel = new OrdersRelActivity();
		rel.setOrderId(100L);
		rel.setCompanyId(1L);
		rel.setEnterpriseId(2L);
		rel.setActivityId(3L);
		rel.setUserId(9L);
		rel.setCancelRestoreDone(false);
		when(ordersRelActivityMapper.selectById(100L)).thenReturn(rel);
		when(orderNormalOrderItemsReadPort.listItems(1L, 100L))
				.thenReturn(List.of(Map.of("item_id", 16L, "num", 1, "item_fee", 100)));
		org.mockito.Mockito.doThrow(new RuntimeException("restore failed"))
				.doNothing()
				.when(employeePurchaseOrderRestoreItemStoreService)
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());

		try {
			port.restoreOnOrderCancel(100L, 1L);
		} catch (RuntimeException ignored) {
			// first restore keeps cancel_restore_done false
		}
		port.restoreOnOrderCancel(100L, 1L);

		verify(employeePurchaseOrderRestoreItemStoreService, times(2))
				.restoreItemStoreAndAggregate(eq(1L), eq(rel), anyInt(), any());
	}
}
